package app.morphe.patches.balatro.layout

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkUtils.applyTo
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnlockPatchTest {
    @Test
    fun `adds individual controls without changing the save engine`(@TempDir workspace: File) {
        val inputs = System.getenv("BALATRO_APKS").orEmpty().split(File.pathSeparator).filter { it.isNotBlank() }
        assumeTrue(inputs.isNotEmpty(), "Set BALATRO_APKS to local Balatro APK paths")

        inputs.forEachIndexed { index, path ->
            val output = workspace.resolve("patched-$index.apk")
            Patcher(PatcherConfig(File(path), workspace.resolve("work-$index"), validate = true)).use { patcher ->
                patcher += setOf(unlockPatch)
                runBlocking {
                    patcher().collect { result -> result.exception?.let { throw it } }
                }
                patcher.get().applyTo(output)
            }

            ZipFile(output).use { apk ->
                val main = apk.lua("main.lua")
                for (item in listOf("deck", "stake", "card", "challenge", "icon")) {
                    assertEquals(1, main.split("G.FUNCS.morphe_unlock_$item = function").size - 1)
                }
                val rows = main.substringAfter("local challenge_page =").substringBefore("local description =")
                assertTrue("button = 'change_challenge_description'" in rows)
                assertTrue("morphe_unlock_challenge" !in rows)
                assertTrue("button = 'morphe_unlock_challenge'" in main.substringAfter("local description ="))
                val card = apk.lua("card.lua")
                assertTrue(card.indexOf("self.children.morphe_unlock:draw()") > card.indexOf("add_to_drawhash(self)"))
                val ui = apk.lua("functions/UI_definitions.lua")
                assertTrue("G.UIDEF.morphe_stake_button()" in ui)
                assertTrue("G.FUNCS.morphe_challenge_count()" in ui)
                assertTrue("G.UIDEF.morphe_icon(temp_tag_ui" in ui)
                assertTrue("v, 'blinds')" in ui)
                ZipFile(path).use { original ->
                    assertEquals(original.lua("game.lua"), apk.lua("game.lua"))
                    assertEquals(original.lua("engine/string_packer.lua"), apk.lua("engine/string_packer.lua"))
                }
            }
        }
    }

    private fun ZipFile.lua(path: String) = getInputStream(getEntry("assets/$path")).bufferedReader().use { it.readText() }
}

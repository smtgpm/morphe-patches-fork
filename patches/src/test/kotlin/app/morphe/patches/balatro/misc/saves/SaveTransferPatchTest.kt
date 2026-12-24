package app.morphe.patches.balatro.misc.saves

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkUtils.applyTo
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patches.balatro.layout.modsPatch
import app.morphe.patches.balatro.layout.unlockPatch
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SaveTransferPatchTest {
    @Test
    fun `save controls coexist with mods and individual unlocks without changing permissions`(@TempDir workspace: File) {
        val inputs = System.getenv("BALATRO_APKS").orEmpty().split(File.pathSeparator).filter { it.isNotBlank() }
        assumeTrue(inputs.isNotEmpty(), "Set BALATRO_APKS to local Balatro APK paths")

        inputs.forEachIndexed { index, path ->
            val output = workspace.resolve("patched-$index.apk")
            fun permissions(file: File): Set<String> {
                val names = mutableSetOf<String>()
                val inspect = patch {
                    execute {
                        resourceXml("AndroidManifest.xml").use { manifest ->
                            manifest.elements("uses-permission").forEach {
                                names.add(requireNotNull(it.attribute("android:name")))
                            }
                        }
                    }
                }
                Patcher(PatcherConfig(file, workspace.resolve("manifest-$index-${file.name}"))).use { patcher ->
                    patcher += setOf(inspect)
                    runBlocking {
                        patcher().collect { result -> result.exception?.let { throw it } }
                    }
                }
                return names
            }
            Patcher(PatcherConfig(File(path), workspace.resolve("work-$index"), validate = true)).use { patcher ->
                patcher += setOf(saveTransferPatch, unlockPatch, modsPatch)
                runBlocking {
                    patcher().collect { result -> result.exception?.let { throw it } }
                }
                patcher.get().applyTo(output)
            }
            assertEquals(permissions(File(path)), permissions(output))
            ZipFile(output).use { apk ->
                val ui = apk.getInputStream(apk.getEntry("assets/functions/UI_definitions.lua"))
                    .bufferedReader().use { it.readText() }
                assertEquals(1, ui.split("label = 'Saves'").size - 1)
                assertEquals(1, ui.split("label = 'Mods'").size - 1)
                val entryPoint = apk.getInputStream(apk.getEntry("assets/main.lua"))
                    .bufferedReader().use { it.readText() }
                assertTrue("G.FUNCS.morphe_action_label = function" in entryPoint)
                assertTrue("G.FUNCS.morphe_shop_card = function" in entryPoint)
                assertTrue("G.FUNCS.morphe_enabled('scoring')" in entryPoint)
                assertTrue("G.FUNCS.morphe_enabled('seed')" in ui)
                assertTrue(apk.getEntry("assets/morphe-last-hand.png").size > 0)
                assertTrue("G.MORPHE_CONTENT.register{" in entryPoint)
                assertTrue("p_morphe_grove" in entryPoint)
                assertTrue("G.FUNCS.morphe_backup_content = function" in ui)
                assertTrue("G.FUNCS.morphe_export = function" in ui)
                assertTrue("G.FUNCS.morphe_import = function" in ui)
                assertTrue("G.FUNCS.morphe_challenge_count()" in ui)
                ZipFile(path).use { original ->
                    val entry = "assets/engine/string_packer.lua"
                    assertEquals(original.getEntry(entry).crc, apk.getEntry(entry).crc, entry)
                }
            }
        }
    }
}

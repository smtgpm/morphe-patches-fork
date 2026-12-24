package app.morphe.patches.balatro.misc.gms

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkUtils.applyTo
import app.morphe.patches.shared.misc.gms.GMS_CORE_VENDOR_GROUP_ID
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CloudSavesPatchTest {
    @Test
    fun `routes Play Games and retains the native save client`(@TempDir workspace: File) {
        val inputs = System.getenv("BALATRO_APKS").orEmpty().split(File.pathSeparator).filter { it.isNotBlank() }
        assumeTrue(inputs.isNotEmpty(), "Set BALATRO_APKS to local Balatro APK paths")

        inputs.forEachIndexed { index, path ->
            val output = workspace.resolve("patched-$index.apk")
            Patcher(PatcherConfig(File(path), workspace.resolve("work-$index"), validate = true)).use { patcher ->
                patcher += setOf(cloudSavesPatch)
                runBlocking {
                    patcher().collect { result -> result.exception?.let { throw it } }
                }
                patcher.get().applyTo(output)
            }

            ZipFile(output).use { apk ->
                val classes = apk.entries().asSequence().filter { it.name.matches(Regex("classes[0-9]*[.]dex")) }
                    .flatMap { entry ->
                        apk.getInputStream(entry).buffered().use {
                            DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes
                        }
                    }.toList()
                val activity = classes.single { it.type == "Lorg/love2d/android/PlatformActivity;" }
                assertTrue(activity.fields.any { it.name == "_snapshotsClient" })
                assertTrue(activity.methods.any { it.name == "loadSaveGame" })
                assertTrue(activity.methods.any { it.name == "writeSaveGame" })

                val actions = classes.asSequence().flatMap { it.methods }
                    .flatMap { it.implementation?.instructions ?: emptyList() }
                    .filterIsInstance<ReferenceInstruction>()
                    .mapNotNull { (it.reference as? StringReference)?.string }
                    .filter { it.endsWith(".games.service.START") }.toList()
                assertFalse("com.google.android.gms.games.service.START" in actions, path)
                // Both the availability probe and the SDK must target Morphe.
                assertTrue(actions.count { it == "$GMS_CORE_VENDOR_GROUP_ID.android.gms.games.service.START" } >= 2, path)
            }
        }
    }
}

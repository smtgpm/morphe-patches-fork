package app.morphe.patches.balatro.misc.saves

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO
import app.morphe.util.inputStreamFromBundledResource

private const val BRIDGE = "Lapp/morphe/extension/balatro/SaveDocuments;"

@Suppress("unused")
val saveTransferPatch = patch(
    name = "Export and import saves",
    description = "Adds a Saves tab in Settings for backing up the active profile and run through Android's file picker.",
    default = false
) {
    compatibleWith(COMPATIBILITY_BALATRO)
    extendWith("extensions/balatro.mpe")

    execute {
        val ui = resourceFile("assets/functions/UI_definitions.lua")
        val source = ui.readText()
        val anchor = "tab_definition_function_args = 'Audio'"
        val index = source.indexOf(anchor)
        if (index < 0 || index != source.lastIndexOf(anchor)) throw PatchException("Settings audio tab not found")
        val script = inputStreamFromBundledResource("balatro", "saves.lua")
            ?.bufferedReader()?.use { it.readText() } ?: throw PatchException("Missing save transfer script")
        val tab = """
            $anchor
              }
              tabs[#tabs+1] = {
                label = 'Saves',
                tab_definition_function = G.UIDEF.morphe_saves
        """.trimIndent()
        ui.writeText(source.replace(anchor, tab) + "\ndo\n$script\nend\n")

        // SDL handles LÖVE's openURL calls. Leave regular links and unrelated activity results alone.
        val sdl = mutableClassDefBy("Lorg/libsdl/app/SDLActivity;")
        val open = sdl.methods.single { it.name == "openURL" && it.returnType == "I" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") }
        open.addInstructions(
            0,
            """
                sget-object v0, Lorg/libsdl/app/SDLActivity;->mSingleton:Lorg/libsdl/app/SDLActivity;
                invoke-static {v0, p0}, $BRIDGE->open(Landroid/app/Activity;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
                :original
                nop
            """
        )
        val activity = mutableClassDefBy("Lorg/love2d/android/PlatformActivity;")
        activity.methods.single {
            it.name == "onActivityResult" && it.parameterTypes.map(CharSequence::toString) ==
                    listOf("I", "I", "Landroid/content/Intent;")
        }.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2, p3}, $BRIDGE->result(Landroid/app/Activity;IILandroid/content/Intent;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """
        )
    }
}

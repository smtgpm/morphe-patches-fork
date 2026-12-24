package app.morphe.patches.balatro.layout

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO
import app.morphe.util.inputStreamFromBundledResource

@Suppress("unused")
val modsPatch = patch(
    name = "In-game mods",
    description = "Adds a Mods tab to Settings with optional LastHand indicators for play and discard buttons.",
    default = false
) {
    compatibleWith(COMPATIBILITY_BALATRO)

    execute {
        val script = inputStreamFromBundledResource("balatro", "mods.lua")
            ?.bufferedReader()?.use { it.readText() } ?: throw PatchException("Missing Balatro mods script")
        val ui = resourceFile("assets/functions/UI_definitions.lua")
        val anchor = "local t = create_UIBox_generic_options({back_func = 'options',contents = {create_tabs("
        val tab = "tabs[#tabs + 1] = {label = 'Mods', tab_definition_function = G.UIDEF.morphe_mods}"
        val definitions = ui.readText()
        if (definitions.indexOf(anchor) < 0 || definitions.indexOf(anchor) != definitions.lastIndexOf(anchor)) {
            throw PatchException("Expected one Balatro settings tab list")
        }
        val preview = inputStreamFromBundledResource("balatro", "last-hand.png")
            ?.use { it.readBytes() } ?: throw PatchException("Missing LastHand preview")
        resourceFile("assets/morphe-last-hand.png", false).writeBytes(preview)
        ui.writeText(definitions.replace(anchor, "$tab\n  $anchor") + "\ndo\n$script\nend\n")
    }
}

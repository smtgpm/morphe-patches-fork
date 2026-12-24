package app.morphe.patches.balatro.layout

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO
import app.morphe.util.inputStreamFromBundledResource

private fun String.replaceOnce(anchor: String, replacement: String): String {
    val index = indexOf(anchor)
    if (index < 0 || index != lastIndexOf(anchor)) {
        throw PatchException("Expected one Balatro Lua anchor: $anchor")
    }
    return replaceRange(index, index + anchor.length, replacement)
}

@Suppress("unused")
val unlockPatch = patch(
    name = "Individual unlock buttons",
    description = "Adds Unlock buttons for decks, stakes, challenge previews and hidden Collection entries. " +
            "Changes are saved to the active profile.",
    default = false
) {
    compatibleWith(COMPATIBILITY_BALATRO)

    execute {
        val script = inputStreamFromBundledResource("balatro", "unlocks.lua")
            ?.bufferedReader()?.use { it.readText() } ?: throw PatchException("Missing Balatro unlock script")
        val main = resourceFile("assets/main.lua")
        val ui = resourceFile("assets/functions/UI_definitions.lua")
        val loader = "require \"challenges\""
        val entry = main.readText().replaceOnce(loader, "$loader\ndo\n$script\nend")
        val definitions = ui.readText()
            .replaceOnce("math.min(max_stake+1, 8)", "#G.P_CENTER_POOLS.Stake")
            .replaceOnce(
                "math.min(max_stake+1, G.viewed_stake)",
                "math.min(#G.P_CENTER_POOLS.Stake, G.viewed_stake)"
            )
            .replaceOnce(
                "{n=G.UIT.C, config={align = \"cm\", minw = 2.5}, nodes={}}",
                "G.UIDEF.morphe_stake_button()"
            )
            .replaceOnce(
                "      temp_tag_ui,",
                "      G.UIDEF.morphe_icon(temp_tag_ui, v, 'tags'),"
            )
            .replaceOnce(
                "local temp_blind = AnimatedSprite(0,0,1.3,1.3,",
                "local size = discovered and 1.3 or 0.8\n    local temp_blind = AnimatedSprite(0,0,size,size,"
            )
            .replaceOnce(
                "{n=G.UIT.O, config={object = temp_blind, focus_with_object = true}}",
                "G.UIDEF.morphe_icon({n=G.UIT.O, config={object = temp_blind, focus_with_object = true}}, v, 'blinds')"
            )
            .replaceOnce(
                "unlocked = G.PROFILES[G.SETTINGS.profile].challenges_unlocked}",
                "unlocked = G.FUNCS.morphe_challenge_count()}"
            )

        // The last object drawn receives the tap first. Keep the card tooltip behind Unlock.
        val card = resourceFile("assets/card.lua")
        val drawing = card.readText()
            .replaceOnce(
                "k ~= 'h_popup' then v:draw()",
                "k ~= 'h_popup' and k ~= 'morphe_unlock' then v:draw()"
            )
            .replaceOnce(
                "add_to_drawhash(self)",
                "add_to_drawhash(self)\n        if self.children.morphe_unlock then self.children.morphe_unlock:draw() end"
            )

        card.writeText(drawing)
        main.writeText(entry)
        ui.writeText(definitions)
    }
}

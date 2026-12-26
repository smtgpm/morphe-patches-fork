import unittest

from build import android_asset, pattern, regex, target_path


class CompilerTest(unittest.TestCase):
    def test_mobile_profile_has_two_metadata_blocks(self):
        rule = dict(pattern='if * then\nend', match_indent=True, position='after', payload='init()', times=1)
        source = '  if a then\n  end\nif b then\nend\n'
        result, matches = pattern(source, rule)
        self.assertEqual(matches, 2)
        self.assertEqual(result, '  if a then\n  end\n  init()\nif b then\nend\n')

    def test_named_target_and_indentation(self):
        rule = dict(pattern=r'(?<indent> +)(?<root>old)', line_prepend='$indent',
                    root_capture='$root', position='at', payload='local value = "$root"')
        self.assertEqual(regex('  old', rule), ('    local value = "old"', 1))

    def test_steamodded_target(self):
        self.assertEqual(target_path('=[SMODS _ "src/utils.lua"]'), 'Mods/Steamodded/src/utils.lua')

    def test_title_shortcut_preserves_steamodded_back(self):
        source = b'back_func = "mods_button", button = "mods_button",'
        result = android_asset('assets/Mods/Steamodded/src/ui.lua', source)
        self.assertIn(b'back_func = "mods_button"', result)
        self.assertIn(b'button = "morphe_open_mods"', result)

    def test_pokermon_back_routes_only_catalog_and_sprite_pages(self):
        back = b'G.ACTIVE_MOD_UI and "openModUI_"..G.ACTIVE_MOD_UI.id or '
        source = (back + b"'your_collection'" + back + b"'exit_overlay_menu'"
                  + b'G.FUNCS.pokermon_individual_sprites = function(e)' + back + b"'exit_overlay_menu'")
        result = android_asset('assets/Mods/Pokermon/pokeui.lua', source)
        self.assertEqual(result.count(b'morphe_poke_back'), 2)
        self.assertEqual(result.count(back), 3)

    def test_loader_runs_after_sprite_initialization(self):
        call = b'require "SMODS.preflight.loader".initSteamodded()'
        anchor = b'G.STAGE_OBJECT_INTERRUPT = false'
        data = android_asset('assets/game.lua', call + b'\n' + anchor)
        self.assertEqual(data.count(call), 1)
        self.assertGreater(data.index(call), data.index(anchor))


if __name__ == '__main__':
    unittest.main()

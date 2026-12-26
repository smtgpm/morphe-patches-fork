# Pokermon for Balatro AN1 1.9

## Settings

Open **Settings → Mods → Cards & packs → Pokermon** in a build that includes the pack.
Enable it and back out of Options at the main menu. The Android app relaunches automatically.
During a run the change waits for the next launch. A failed startup returns to the normal catalog on the next launch.

The two modes share settings. Each has its own three profiles, collection progress and checkpoints.
Switch back to resume a run in its original mode. Import backups in the mode where they were made.
Export important saves before testing.

| Switch | Effect |
|---|---|
| Pokermon Jokers only | Turn off to allow ordinary Jokers in the pool too. |
| Hazard Jokers | Include Pokermon Jokers with the hazard attribute. |
| Unlimited Energy | Remove the Energy cap. This also affects Energy voucher availability. |

Use the title-screen Mods menu for upstream Pokermon options such as generation selection.

## Build the combined clone

Use Python 3.11 or newer. Supply trusted copies of Pokermon 3.9.2-1221a and Steamodded 26.1223.0
as `Pokermon-main.zip` and `smods-26.1223.0.zip` in the same folder.
The compiler applies the supplied Lovely rules locally. No Linux injector is needed.

Start with an offline AN1 1.9 clone patched with the updated **In-game mods** and
**Export and import saves** patches from the general Morphe branch. The latter provides the
Android reload bridge. Enable **Settings → Mods → Cheats → Unlocks** for individual unlock buttons.
Run the following before final APK alignment and signing.

```sh
python3 tools/pokermon/build.py /path/to/morphe-clone.apk /path/to/balatroMods /tmp/catalog.apk
python3 -m unittest discover -s tools/pokermon
(cd tools/pokermon && texlua tests.lua)
```

The output is unsigned and preserves the input package ID. Align it and sign it with your clone key.
Keep builds private because they contain game files and executable mod code. Preserve upstream licenses.
Once installed, switching modes requires no further patching.

## Compatibility

This experimental adapter supports a subset of the Lovely 0.9 API. Its rules CSV lists match counts before limits.
The combined test build had 61 unmatched rules out of 1,147. One shiny shader fell back on the emulator.
The first-run tutorial can start a new game directly until completed. Individual cards and all mod combinations
have not been exhaustively tested.

## Credits

[Pokermon](https://github.com/InertSteak/Pokermon) and [Steamodded](https://github.com/Steamodded/smods) include GPLv3 license files.
The build tool reads manifests in the format defined by [Lovely](https://github.com/ethangreen-dev/lovely-injector) by Ethan Green and contributors (MIT).
Pokermon also acknowledges [Cryptid](https://github.com/SpectralPack/Cryptid) and [Betmma’s mods](https://github.com/betmma/my_balatro_mods).

The following credits come from Pokermon 3.9.2-1221a. See the in-game Credits tab for guest artists and the [upstream credits](https://github.com/InertSteak/Pokermon#credits) for updates.

| Role | Contributors |
|---|---|
| Lead developer | InertSteak |
| Developers | SDM0, Jevonnissocoolman, Ishtech, Fem, MathIsFun_, Kek, Eternalnacho, Emma |
| Graphic design | GayCoonie, Joey J. Jester, Larantula, The Kuro, Lemmanade, Yamper, MyDude, Numbuh 214, SMG9000, Sonfive, PrincessRoxie, Catzzadilla, bt, KatRoman |
| Game design | Xilande, Lemmanade, PrincessRoxie, Catzzadilla, bt, Emma |
| Sound | Dread |
| QA | Lemmanade, drspectred |
| Localization | Rafael, PainKiller, FlamingRok, Mr. Onyx, PIPIKAI, PanbimboGD, HuyCorn, IlPastaio, heyctf |
| Community management | Astra, Kaethela |
| Special thanks | Marie\|Tsunami, CBMX, 64x64 Pokémon Sprite Resource and the community |

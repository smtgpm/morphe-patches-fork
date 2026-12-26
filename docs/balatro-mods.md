# Balatro mods

Tap **Mods** on the title screen or open **Settings → Mods**. Both open the same catalog.
The 16 individual mods and [Pocket Grove](#pocket-grove) are disabled by default. You can enable any combination without patching again.
Green means enabled and blue means disabled. Your choices persist between sessions.
Use the filters for quality of life, gameplay, cheats or cards and packs. Back keeps the selected filter.

The screenshots show the combined Android build with Pokermon and save transfer installed. Tap an image to enlarge it.

| Title screen | Mod catalog |
|---|---|
| ![Mods next to Collection on the Pokermon title screen](balatro/title.png) | ![All mods with filters and green buttons for enabled mods](balatro/catalog.png) |

## Individual mods

| Mod | What it does |
|---|---|
| LastHand | Labels the first and last hand of each round on the Play button. You can also mark the first discard. |
| Fast-forward scoring | Tap the blue arrows during scoring to speed through the remaining card and Joker effects. |
| Faster Cash Out | Counts your end-of-round earnings at four times your selected game speed. |
| Faster Planet Cards | Skips the long level-up animation when you use a Planet card. |
| Always Show Seed | Displays the current run’s seed in Options with a button to copy it. |
| System Clock | Shows local time in the top-right corner during a run. |
| Joker Suit Badges | Shows a suit in the lower-right corner of owned suit-specific Jokers. The badge follows Ancient Joker, Castle and The Idol as their suits change. |
| Boss Blind Reminder | Shows the boss name and power for four seconds at blind selection, including after a reroll. |
| Choose First Shop Joker | Browse five unlocked Jokers at a time or search by name. Tap a card to read its power, then tap **Choose** to put it in the first shop of a new run. Tutorial shops and banned cards keep their usual rules. |
| Lock the Deal | Tap a price in the main shop row to hold a card through rerolls and future shops. Tap the green price to release it. Turning the mod off releases all holds. |
| Uncap Hermit | Lets The Hermit double your positive cash balance beyond the usual $20 payout cap. |
| Easier Wheel of Fortune | Choose a base chance of 1 in 4, 1 in 3, 1 in 2 or guaranteed success. Probability bonuses still apply. |
| Handy | Double-tap to buy, use a consumable, select a pack card or highlight matching ranks in your hand. Double-tap selling for owned Jokers has a separate switch. |
| Easy Mode | Set starting money, hands, discards, Joker slots and consumable slots for new runs. Deck, stake and challenge effects apply afterward. |
| Unlocks | Reveal individual decks, stakes, challenges and hidden Collection entries including packs. Open a locked challenge first, then tap Unlock. **Unlock All** requires confirmation and permanently disables achievements for the active profile. Turning the mod off hides the buttons and preserves progress. |
| Extra Slots | Set Joker and consumable slots separately for new runs. Default keeps your normal or Easy Mode setting. Choose up to 100 starting slots or Unlimited. Unlimited adds space as you fill the row, so the counter shows the current capacity. |

Use **Back** to return to the same catalog filter. Press it again to return to the title screen or Options, depending on where you started.

## Screenshots

| LastHand | Save transfer |
|---|---|
| ![First hand, last hand and first discard label controls](balatro/lasthand.png) | ![Export and import controls for the active profile](balatro/saves.png) |

| Choose First Shop Joker | Inspect before choosing |
|---|---|
| ![Five Jokers per page with a name search](balatro/picker.png) | ![Lusty Joker power and the separate Choose button](balatro/joker.png) |

| Extra Slots | Unlocks |
|---|---|
| ![Unlimited Jokers and three consumable slots](balatro/slots.png) | ![Individual unlocks enabled with a separate Unlock All button](balatro/unlocks.png) |

## Pocket Grove

In **Mods → Cards & packs → Pocket Grove**, turn on **New runs** before starting a game.
Tap a card preview to see its effect, type, base price and rarity where applicable. Back returns to the same page. You can inspect cards before enabling the pack.
The pack is off by default. It works alongside the 16 individual mods and uses the second booster slot in each shop.

![Pocket Grove card previews and New runs switch](balatro/grove.png)

A **Grove Pack** costs $4. Choose one of its two cards.

| Card | Effect |
|---|---|
| Mossling | A Joker that adds +4 Mult to each scored hand. |
| Sun Dew | Use immediately to evolve your leftmost Mossling into **Bloomhorn** for +12 Mult. If you have no Mossling, gain $6 instead. |

Take Mossling first, then pick Sun Dew in a later shop. Evolving keeps the Joker in the same slot with its edition and stickers.
The pack cards stay out of the regular random pools and collection totals.

A saved run keeps the pack selection it started with. Switching the pack off only affects new runs.
Keep the content patch installed until you finish a Pocket Grove run. Continuing requires a compatible pack version.

Changing the pack setting creates a backup of the current profile and last checkpoint.
With **Export and import saves** installed, open **Settings → Saves → Load pre-pack backup** from the main menu to review the latest backup before restoring it.
Without the Saves tab, the backup is local to the app (`morphe-content-<profile>.jkr`) and has no in-game restore button.

## Pokermon

In a [combined AN1 build](../tools/pokermon/README.md), open **Mods → Cards & packs → Pokermon**.
Turn on **Enable** and close the menu to reload. During a run, the switch waits until the next launch.
Normal and Pokermon runs have separate profiles. Switch back to resume a run or import its backup.

After the reload, open **Pokermon** again. The six buttons open Pokermon’s own settings. **Back** saves your choices and returns to Pokermon.

| Pokermon settings | Joker Pool |
|---|---|
| ![Three settings groups for immediate changes and three requiring a restart](balatro/pokermon.png) | ![Pokémon-only mode, individual generations and Hazard Jokers](balatro/pool.png) |

- **Joker Pool** controls which generations appear, whether ordinary Jokers can appear and whether Hazard Jokers are allowed.
- **Energy** controls the Energy cap and precise scaling.
- **Interface** controls tooltips, collection order, stickers, counters and other display options.
- **Content**, **Visuals** and **Discovery** apply after reloading. Close the menu from the title screen to reload, or finish your current session first.

| Visuals | Individual Sprites |
|---|---|
| ![Title art, animations, sprite sheet and Individual Sprites](balatro/visuals.png) | ![Tap a card in the art browser to cycle its available sprites](balatro/sprites.png) |

Tap a card in **Visuals → Individual Sprites** to cycle its artwork. Changing the default sprite sheet resets individual choices.
**Steamodded & credits** opens the original loader menu.
New runs use the standard deck arrows with the stake selector underneath by default.

# TFA QOL

[English](README.md) · [Português](README.pt-BR.md) · [Español](README.es.md)

Open RuneLite → Configuration, search for **TFA QOL**, then open its settings. In **Language / Idioma**, choose **English** (default), **Português** or **Español**. Each plugin remembers its own choice. Switch languages without leaving the party. The settings panel follows the selection while the plugin is active. Hover over a setting for help.

Click **Developed by Loxorion** at the bottom of the sidebar to open this version's source on GitHub. Hover over the credit in Configuration to see its URL.

**Hub review build** · The Fractured Archive

Track total damage by player, read boss health and estimated Defence, and compare special attack results while fighting or spectating. Choose how much information stays above NPCs and how much moves to panels.

| Guide | What you will find |
| --- | --- |

**Reading a page with a long commit number in the URL?** That page shows a fixed snapshot. Bookmark the guide for your build above to follow documentation changes.

[Manual markers](#manual-markers) · [Setup](#first-raid) · [Layouts](#choose-a-layout) · [Party damage](#party-damage) · [Boss stats](#read-a-boss-badge) · [Settings](#settings-reference) · [Troubleshooting](#troubleshooting)

## Raid layouts

The P1 radius and the Ezekiel Tank layout start enabled for new profiles. Your saved choices take precedence. Manual marks work independently.

| Option | What you see |
| --- | --- |
| Ocellus P1 radius | A continuous range reference like Radius Markers, centred on the P1 NPC. The default extends three tiles from the centre, excluding the middle 3×3. Change the radius (2–8), color, fill and border opacity separately, and border width (1–4 px). Set fill to 0% for just the outline. The radius is a visual estimate and stays on between attacks. |
| TFA Ocellus P2 Solve | All 60 numbered mirror tiles together, with the original colors and labels. |
| Hide mirrors after P2 | Enabled by default. When the mirror pack is on, show its tiles only while the P2 boss is present. Disable to keep them for the entire room. |
| TFA Ezekiel Tank | The 29 tank, DPS, reset and movement markers in the Ezekiel room. |
| Ocellus tank tiles | P3 marks line up with the boss's inner face. The outline and label disappear when the platform collapses. |
| Ocellus Void corners | Enabled by default. Marks up to three visible, walkable corners per P3 platform, avoiding pools and gaps. |
| Censers | Outlines available censers and shows only the god's name. Saradomin is blue, Bandos green, Armadyl gold and Zaros purple. Used censers lose both the outline and the label. Adjust the size with Censer indicators (%). |

Use the pack opacity controls to reduce fill and outline separately. Turn off labels to hide the numbers and names, or change the font (9–22 px). The two Tile Packs layouts are bundled locally. Disable duplicate layouts in Tile Packs if you see overlapping labels. These options leave the other plugins' settings alone.

[Tile Packs source, layouts 90 and 94](https://github.com/TrevorMDev/tile-packs/blob/88e8839038fa007a6163975c6ee7e40caaa33971/src/main/resources/com/tilepacks/tilePacks.jsonc) · [BSD 2-Clause notice](src/main/resources/tfaassist/tile-packs-license.txt) · [Radius Markers reference](https://runelite.net/plugin-hub/show/radius-markers)

## First raid

1. Open RuneLite's plugin configuration and search for **TFA QOL**. Enable it in your client, then open the gear icon. Check the preset when switching builds. The Hub configuration uses `tfaqol` and the development version uses `tfaassist`.
2. For team totals, have teammates join the same **RuneLite Party** on the same world before combat. Enable **Party damage** and use TFA QOL or **DPS Counter** on each contributing client. A raid group alone does not connect the clients.
3. Start with **General → Overlay preset → Custom**. Check **Boss door names** at the entrances. In combat, compare the damage list with the raid roster and check for missing reports beside each player.
4. Open the TFA QOL sidebar for a grouped display. Try **Side Panel** if text overlaps the fight. Use the encounter sections to hide individual statistics without disabling the entire plugin.

## Choose a layout

| Overlay preset | How to use it |
| --- | --- |
| **Custom** (default) | Set **Boss status location** and **Minion status location** separately. For example, use a screen panel for boss stats and overhead labels for small enemies. |
| **All on Boss Overlay** | Keep NPC badges over the actors. Increase **Overhead height offset** if a health bar covers a badge. |
| **All Screen Overlay** | Move eligible status displays into panels. Hold **Alt** and drag a movable overlay to reposition it. Some small NPCs stay overhead. |
| **Side Panel** | Open the sidebar to see party damage and boss summaries. Minions are omitted from the boss list. |

**For a small screen**, lower **Small monster size (%)** and **Badge background opacity (%)** first. Adjust **Side panel text (%)** if the sidebar feels crowded. **Damage text size** changes the font of the damage list, while **Party damage (%)** scales the movable damage display as a whole.

**For one noisy room**, keep the global switches enabled and open the encounter's section. For example, keep **Boss Defence** and **Boss special results** enabled for the Guardian, then disable **Minion Defence** and **Minion special results** to leave just HP on its minions. A room switch cannot restore a field disabled globally.

## Party damage

**Join the same RuneLite Party and enter the same TFA raid.** Both lists must contain a player before the plugin includes them. The local player also needs a party. A spectator can follow eligible teammates without receiving a row for watching. If either list is unavailable, the tracker waits for confirmed names.

| Display | Meaning |
| --- | --- |
| `1,250` | Total damage recorded for this participant during the raid. Hits of 35 and 42 add 77 regardless of attack speed. |
| `--` | No damage data received yet. This row contributes nothing to the total. |
| **Party damage** | Sum of the displayed players' known damage, sorted by each player's total. |

The client counts its own hits once and ignores its own Party echo. Teammates must send DPS Counter messages via **DPS Counter** or **TFA QOL** with **Party damage** enabled. Anonymous hits are never split among visible attackers. Joining late can yield partial totals. Leaving the roster or party removes that player's row. Switching party or returning to the lobby resets the session.

## Special attack results

Enable **Special Attack Counter** for each teammate who should share results. Only eligible senders in the same world with a matching player and target in the viewed scene contribute remote results. Spectators use those reports. Other players' graphics, projectiles and anonymous hitsplats cannot add extra hits.

Each weapon has its own icon and count. Green `x2` means two landed hits. Grey `x0` means no successes recorded. A separate red **MISS** is temporary and leaves Defence unchanged. A charged Ralos special can land zero, one or two hits. One successful projectile and one block add one hit and one miss. Two teammates landing both projectiles each add four hits total, even if the same report arrives twice in quick succession.

## Read a boss badge

| Display | How to interpret it |
| --- | --- |
| HP | A percentage derived from observed health. It can differ from the exact HP shown by the game's boss bar. |
| Defence | A base level or an estimate after observed drains. For a base of 250, `~150 (60%)` means about 150 Defence remains. The percentage describes Defence, independently of HP. |
| Weapon icon and count | Landed special hits for that weapon on the tracked target. A multi-hit special can contribute more than one successful hit. |
| MISS | A short-lived missed special. It leaves the estimated Defence and successful hit count unchanged. |

**Ralos, Elder maul and Dragon warhammer.** Read each weapon separately. Two Ralos hits and one hammer hit represent three landed hits. The reduction depends on the weapon, the target and its minimum Defence. A hit can land even when the target has reached its floor.

Hover over a supported boss entry in the sidebar for the estimated minimum and remaining drain. If the Ralos drain is known, the tooltip gives a best-case count. For example, 45 levels remaining at up to 20 per hit requires at least three damaging hits, or two charged specials if the hits land. Missing hits, ambiguous targets and transformations can affect the result. The server can have a different value.

**Lobby doors.** Enable **Boss door names** to identify the fixed encounter entrances. Resize the names independently under **Overlay scale (%)**. The labels identify the doors even when your group chooses a different room order.

## Manual markers

The sidebar opens directly on raid totals and boss statistics. Previously saved personal notes stay in your RuneLite profile.

### Mark a tile yourself

1. Under **Personal markers**, enable **Manual tile labels**. The switch starts off. Choose **Mirror skip** in **Label**.
2. In the raid, hold **Shift** and right-click the ground where **Walk here** is available. Choose **Mark TFA tile**. The label is attached to the tile you clicked.
3. Choose another label for your next tile. Existing marks keep their text. Turn off **Show label text** to keep the outline and fill. Adjust **Fill opacity (%)** if the terrain is hard to see.
4. Shift-right-click a marked tile and choose **Clear TFA mark**. Clearing and marking again changes an existing tile's label. Reloading the scene or disabling manual marks clears temporary tiles.

**Available labels** — Mirror skip, Bork, Moia, Ocellus, Guardian, Start, Tank, Stack, In, Out.

## Party data

While party damage is active, the plugin uses RuneLite Party to share hit amounts and a boss flag. It lets the built-in DPS Counter send its own events when active to avoid duplicate broadcasts. It also reads party DPS and Special Attack Counter updates. Special reports depend on the sender, world, weapon and target matching the observed fight. The damage panel requires both RuneLite Party and a matching raid roster.

## Troubleshooting

| Symptom | First checks |
| --- | --- |
| Only my damage appears | Confirm **Party damage**, party membership and the same world on each client. Ask one teammate to enable DPS Counter before the next fight. |
| Boss HP is visible but weapon results are missing | Check **Successful specials**, **Missed specials** and the room's **Boss special results**. A miss disappears quickly. |
| A minion is missing from a screen panel | Check the minion switches and location. Inert Guardians, Moia's small minions and Xarth's corpses are excluded from movable status panels. |
| The screen looks empty | Check whether **Side Panel** is selected and open the sidebar. Raid overlays are scoped to the raid. |
| No **Mark TFA tile** option | Enable manual labels, hold Shift and right-click walkable ground in the active raid scene. Existing marks show **Clear TFA mark** instead. |

## Which setting changes which display?

| Goal | Check these settings together |
| --- | --- |
| Keep HP only over small enemies | Enable **Monster status labels** and **Monster HP**. In the encounter section leave **Minion HP** on and switch the other minion fields off. |
| Hide all monster badges | Disable **Monster status labels**, **Successful specials** and **Missed specials** together. Special results can render independently of the health and Defence row. |
| Keep the boss bar clear | Choose **Custom**, move **Boss status location** to **Screen panel**, and leave **Minion status location** on **Overhead**. |
| Enlarge the weapon icons only | Change **Special attack icon size**. Increasing the entire boss panel also enlarges HP and Defence. |
| Check the tower independently | In the Bork encounter section, use the tower HP, Defence and special controls. These are separate from the main boss settings. |
| Share a readable damage summary while spectating | Enable **Party damage** and use **Side Panel**. Check the party roster and look for missing reports before comparing players. |

## Verify the language

With the plugin active, change Language / Idioma and expand a boss section. Check the translated HP and Defence labels before entering a room. Switch back to English to follow the English reference below.

## Settings reference

### Quick settings

| Setting | Default | How it works |
| --- | --- | --- |
| Language / Idioma | English | Plugin display language / Idioma do plugin / Idioma del complemento |

### General

| Setting | Default | How it works |
| --- | --- | --- |
| Overlay preset | Custom | Choose overhead labels, movable screen panels, the RuneLite side panel, or individual locations. |
| Boss door names | On | Labels each encounter entrance. |
| Party damage | On | Total damage for RuneLite Party members on the raid roster. Enable DPS Counter or TFA QOL on each client. -- means no data. |
| Damage text size | 13 | Text size of the party damage overlay. |

### Personal markers

| Setting | Default | How it works |
| --- | --- | --- |
| Manual tile labels | Off | Shift-right-click a tile to label or clear it. Marks last until the scene changes. |
| Label | Mirror skip | Pick the label for your next manual mark. Existing marks keep their label. |
| Label color | #71CEC0 | Color for manually placed labels and tile edges. |
| Fill opacity (%) | 8 | Fill opacity on tiles you mark by hand. |
| Show label text | On | Turn off to keep just the tile outline and fill. |
| Label font size | 12 | Text size on manually selected tiles. |

### Appearance

| Setting | Default | How it works |
| --- | --- | --- |
| Badge background opacity (%) | 74 | Background opacity for NPC labels and status panels. |

### Monster indicators

| Setting | Default | How it works |
| --- | --- | --- |
| Minion status location | Overhead | Custom placement for small monster labels. |
| Monster status labels | On | Enables HP and Defence labels. |
| Boss status location | Overhead | Choose overhead boss labels or a movable screen panel. Small monsters keep compact overhead labels. |
| Monster HP | On | Shows the health percentage. |
| Monster Defence | On | Shows current Defence and reductions. |
| Successful specials | On | Landed specials from party raiders only. Teammates need Special Attack Counter. Ralos counts each landed projectile. |
| Missed specials | On | Briefly displays missed party specials in red. Misses never drain Defence. |
| Special attack icon size | 25 | Size of the weapon icons in special attack rows. |
| Monster text size | 14 | Text size above combat NPCs. |
| Small monster size (%) | 70 | Relative label size for small monsters and Guardian pillars. |
| Overhead height offset | 64 | Distance above the monster's head. |

### Archive Guardian

| Setting | Default | How it works |
| --- | --- | --- |
| Boss HP | On | Shows health percentage for Guardian boss. |
| Boss Defence | On | Shows Defence value for Guardian boss. |
| Boss special results | On | Shows special attack results for Guardian boss. |
| Minion HP | On | Shows health percentage for Guardian minions. |
| Minion Defence | Off | Shows Defence value for Guardian minions. |
| Minion special results | Off | Shows special attack results for Guardian minions. |

### Bork and the Smorks

| Setting | Default | How it works |
| --- | --- | --- |
| Boss HP | On | Shows health percentage for Bork boss. |
| Boss Defence | On | Shows Defence value for Bork boss. |
| Boss special results | On | Shows special attack results for Bork boss. |
| Minion HP | On | Shows health percentage for Bork minions. |
| Minion Defence | On | Shows Defence value for Bork minions. |
| Minion special results | On | Shows special attack results for Bork minions. |
| Tower HP | On | Shows the Smorks' health percentage. |
| Tower Defence | On | Shows the Smorks' Defence value. |
| Tower special results | On | Shows the Smorks' special attack results. |

### Moia

| Setting | Default | How it works |
| --- | --- | --- |
| Boss HP | On | Shows health percentage for Moia boss. |
| Boss Defence | On | Shows Defence value for Moia boss. |
| Boss special results | On | Shows special attack results for Moia boss. |
| Minion HP | On | Shows health percentage for Moia minions. |
| Minion Defence | Off | Shows Defence value for Moia minions. |
| Minion special results | Off | Shows special attack results for Moia minions. |

### Ocellus

| Setting | Default | How it works |
| --- | --- | --- |
| Boss HP | On | Shows health percentage for Ocellus boss. |
| Boss Defence | On | Shows Defence value for Ocellus boss. |
| Boss special results | On | Shows special attack results for Ocellus boss. |
| Minion HP | On | Shows health percentage for Ocellus minions. |
| Minion Defence | Off | Shows Defence value for Ocellus minions. |
| Minion special results | Off | Shows special attack results for Ocellus minions. |

### Overlay scale (%)

| Setting | Default | How it works |
| --- | --- | --- |
| Minion status panel (%) | 100 | Scale of the movable minion status panel. |
| Side panel text (%) | 100 | Text and icon size of the RuneLite side panel. |
| Monster overhead labels (%) | 100 | HP, Defence and special attack indicators above NPCs. |
| Boss status panel (%) | 100 | Movable boss status panel. |
| Party damage (%) | 100 | Movable total damage panel. |
| Boss door names (%) | 100 | Labels at encounter entrances. |

### Ezekiel

| Setting | Default | How it works |
| --- | --- | --- |
| Boss HP | On | Shows health percentage for Ezekiel boss. |
| Boss Defence | On | Shows Defence value for Ezekiel boss. |
| Boss special results | On | Shows special attack results for Ezekiel boss. |
| Minion HP | On | Shows health percentage for Ezekiel minions. |
| Minion Defence | On | Shows Defence value for Ezekiel minions. |
| Minion special results | On | Shows special attack results for Ezekiel minions. |

### Dagon'hai Trio

| Setting | Default | How it works |
| --- | --- | --- |
| Boss HP | On | Shows health percentage for Dagon'hai boss. |
| Boss Defence | On | Shows Defence value for Dagon'hai boss. |
| Boss special results | On | Shows special attack results for Dagon'hai boss. |
| Minion HP | On | Shows health percentage for Dagon'hai minions. |
| Minion Defence | On | Shows Defence value for Dagon'hai minions. |
| Minion special results | On | Shows special attack results for Dagon'hai minions. |

### Dreadnoth

| Setting | Default | How it works |
| --- | --- | --- |
| Boss HP | On | Shows health percentage for Dreadnoth boss. |
| Boss Defence | On | Shows Defence value for Dreadnoth boss. |
| Boss special results | On | Shows special attack results for Dreadnoth boss. |
| Minion HP | On | Shows health percentage for Dreadnoth minions. |
| Minion Defence | Off | Shows Defence value for Dreadnoth minions. |
| Minion special results | Off | Shows special attack results for Dreadnoth minions. |

### Xarth

| Setting | Default | How it works |
| --- | --- | --- |
| Boss HP | On | Shows health percentage for Xarth boss. |
| Boss Defence | On | Shows Defence value for Xarth boss. |
| Boss special results | On | Shows special attack results for Xarth boss. |
| Minion HP | On | Shows health percentage for Xarth minions. |
| Minion Defence | Off | Shows Defence value for Xarth minions. |
| Minion special results | Off | Shows special attack results for Xarth minions. |

## Sources and tests

The small table of base Defence and Magic levels uses factual values from
the [OSRS Wiki](https://oldschool.runescape.wiki/) monster infoboxes and
RuneLite NPC IDs. Unknown values fall back to the client cache.

Run Gradle 8 with a JDK supporting Java 11 and execute `gradle clean test jar`.
See LICENSE for the Plugin Hub distribution terms.

## Support

[![Buy me a coffee](https://img.shields.io/badge/Buy_me_a_coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=222222)](https://streamlabs.com/loxorion) &nbsp; [Twitch · Loxorion](https://www.twitch.tv/Loxorion) · [Official site · Loxorion.com](https://www.loxorion.com)

Thanks for following the channel, subscribing on Twitch and supporting the project. Every coffee helps me set aside time to test fixes and improve these guides.

---

<sub>[Developed by Loxorion](https://github.com/Loxorion/TFA-QOL)</sub>

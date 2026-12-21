# Elemental Tomes (Fabric, Minecraft 26.3)

Seven spell books - Fire, Water, Wind, Lightning, Void, Earth, Ice. Every tome knows **five moves** and you
equip **three** of them. Change the loadout at the **Spell Altar**.

## Using the books
- **Right-click** casts the selected move. **Shift + right-click** cycles through your three equipped moves.
- The action bar shows the selected move and any remaining cooldown.
- Craft a tome: **Book + element item + Lapis Lazuli** (shapeless), or find them in creative.

## The Spell Altar
- Craft: `L B L / O D O / O O O` with L = Lapis, B = Book, O = Obsidian, D = Diamond (also in the Functional Blocks tab).
- Right-click it to open the GUI (holding a tome opens that tome's page). Top row: pick a tome. Middle: your 3 moves -
  click one to choose which slot to replace. Bottom: click a move to equip it. Equipping a move you already
  have in another slot swaps the two.
- Loadouts are saved per player in `config/elemental_tomes_loadouts.json`.

## Moves (first three are the defaults)
| Tome | Default moves | Extra moves |
|---|---|---|
| Fire | Fire Burst, Flame Lance, Inferno | Phoenix Rising, Flame Wall |
| Water | Water Jet, Tidal Wave, Healing Rain | Bubble Prison, Geyser |
| Wind | Gust, Air Dash, Cyclone | Updraft, Razor Wind |
| Lightning | Spark, Chain Lightning, Thunder Strike | Static Field, Overcharge |
| Void | Void Pull, Shadow Step, Void Rift | Phase Shift, Dimensional Swap |
| Earth | Stone Spike, Earthen Armor, Quake | Rockfall, Earth Wall |
| Ice | Frost Bolt, Frost Nova, Ice Bridge | Glacial Spikes, Blizzard |

Highlights: **Spark** fires a bolt and calls real lightning down where it lands. **Stone Spike** raises the
ground under the target into a pillar that lifts them skyward, then crumbles. **Inferno** marks the ground and
then erupts. **Tidal Wave**, **Quake** and **Cyclone** unfold over time. Terrain changes (Stone Spike, Earth Wall,
Glacial Spikes, Ice Bridge) are temporary and clean themselves up.

## Building
Push to GitHub; the Actions workflow builds the jar (artifact `elemental-tomes`). Version lines live in
`gradle.properties`. This project was written without being compiled, so the first build may need small API fixes.

## Where to look if the build fails
- `AltarMenu`: `ChestMenu.clicked(...)`, `setCarried`, `sendAllDataToRemote`, `DataComponents.CUSTOM_NAME` / `LORE`, `ItemLore`.
- `SpellAltarBlock`: `useWithoutItem` signature. `ModBlocks`: `Properties.setId`, `useBlockDescriptionPrefix`.
- `Fx`/`Spells`: `hurtMarked`, `igniteForSeconds`, `onGround()`, `clearFire()`, `displayClientMessage`.
- `ElementalTomesClient`: vanilla particle `Provider` classes. `ElementalTomes`: Fabric `ServerTickEvents`, `ItemGroupEvents`.
- Sounds, potion effects, lightning and teleporting run through vanilla commands so they do not depend on changing Java APIs.

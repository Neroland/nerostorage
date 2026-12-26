# Pouches

Pouches are small bags for one kind of item. Each takes only what its tag allows, so a server or a datapack can change
what goes in.

| Pouch | Slots | Takes (item tag) |
|-------|-------|------------------|
| Ore Pouch | 18 | Ores and raw materials (`nerostorage:pouch/ores`) |
| Seed Pouch | 18 | Seeds (`nerostorage:pouch/seeds`) |
| Tool Roll | 9 | Pickaxes, axes, shovels, hoes and shears (`nerostorage:pouch/tools`) |
| Charge Pouch | 18 | Arrows, fire charges, firework rockets and wind charges (`nerostorage:pouch/charges`) |

The tags start with vanilla's items and the shared `c:` tags (`c:ores`, `c:raw_materials`, `c:seeds`), so ores and seeds
from other mods that use those tags go in too. NeroAgriculture's resource seeds go into the Seed Pouch when that mod is
installed.

## Using a pouch

- **Open it:** use the pouch while holding it. It opens in the [storage screen](Storage-Screen.md), with search,
  sorting and slot locks.
- **Switch it on or off:** sneak and use it. On an Ore, Seed or Charge Pouch this turns **collecting** on or off; on the
  Tool Roll it turns **tool swapping** on or off. The tooltip shows which.
- Contents travel with the pouch as part of the item, like a pack's.

A pouch can go inside a [pack](Backpacks.md): it is the one item a pack accepts that is itself storage. A pouch never
goes inside another pouch, a Freight Crate or a Bulk Bin.

## Collecting pick-ups

A pouch that is switched on takes the items it accepts when you pick them up, from your inventory or from inside your
worn pack. The order is:

1. Your worn pack's [Void Filter](Pack-Modules.md), if fitted.
2. Your worn pack's Pickup Filter, if fitted.
3. Your pouches: first those in your inventory, then those in your worn pack.
4. Your worn pack's [Uplink](Pack-Modules.md), if fitted, linked and in range.
5. Your inventory, as usual.

Up to eight pouches are tried for each pick-up.

## The Tool Roll

When you start breaking a block, a Tool Roll that is switched on can put the right tool in your hand: one that is the
correct tool for the block and digs it faster than what you hold. Nearly broken tools are skipped. What you held goes
into the tool's place in the roll if the roll accepts it, otherwise into a free inventory slot; with no room for it, no
swap happens. The server decides every swap.

The Tool Roll never swaps:

- while you are using an item (eating, drawing a bow, blocking with a shield);
- for three seconds after you hit a mob;
- more than twice a second;
- in creative or spectator mode.

Players can turn swapping off for themselves with `toolRollAutoSwap=false` in their own
`config/nerostorage.properties`. A server can turn it off for everyone with `toolRollSwapEnabled=false`.

## Recipes

Each pouch is leather with string at the top corners and one sample of what it holds in the middle (raw iron, wheat
seeds or an arrow). The Tool Roll is two rows of leather around string and an iron ingot. Each unlocks in the recipe
book once you hold its sample item (leather for the Tool Roll).

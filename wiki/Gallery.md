# Gallery

![The gallery's row of blocks with packs and modules above it](https://raw.githubusercontent.com/Neroland/nerostorage/main/art/gallery/nerostorage_gallery_01_overview.png)

The gallery places every NeroStorage block in a row, filled with sample contents, and shows every pack and module above
it, so you can look at them all at once: for screenshots, testing a resource pack or checking a modpack.

## Commands

- `/nerostorage gallery` places the gallery in front of you.
- `/nerostorage gallery clear` removes every gallery block and pack display within 32 blocks of you.

Both need operator permission, and you must be a player in creative mode.

## What it places

Starting three blocks in front of you, facing you, two blocks apart:

1. A Freight Crate holding both crate kits in locked slots, torches and bread.
2. A Reinforced Freight Crate with sample items and a locked slot.
3. A Heavy Freight Crate with sample items and a locked slot.
4. A Small Bulk Bin with 1,500 wheat seeds.
5. A Bulk Bin with 6,400 cobblestone, locked.
6. A Large Bulk Bin with 40,000 redstone and two Capacity Modules.
7. A [Pack Station](Pack-Station.md) with a Field Pack docked on it, dyed blue.
8. A [Locker](Shared-Storage.md), a Drop Box and a Supply Cache with a small kit. These three are on display only: they
   have no owner and do not open.
9. A [Bin Linker](Bin-Linker.md). It touches nothing there, so it shows that nothing is joined.

Two blocks to the left of the row, starting one block nearer to you, is a [camp](Camp.md): a Satchel pitched as a Camp
Pack with its bedroll running away from you. The gallery's camp belongs to nobody, so anyone may open it.

Above the row, two and a half blocks up, float item displays of the Pack Harness, the Satchel, the Field Pack, the
Expedition Pack and the Void Pack (each pack holding torches, bread and a compass). Four blocks up float the seven
[pack modules](Pack-Modules.md) and a Void Pack fitted with a Magnet Module, a Core Range Module and both filters.
Five and a half blocks up float the four [pouches](Pouches.md), each holding samples (raw iron and coal ore, seeds, an
iron pickaxe and shovel, arrows and fire charges), a [Crate Dolly](Crate-Dolly.md) carrying a Freight Crate, a
[Pack Tether](Progression.md) and an [Item Finder](Item-Finder.md).

The gallery only places blocks into air. If something is in the way, it places nothing and tells you so.

## Clearing it

`clear` removes only the blocks and displays the gallery placed (the camp and its bedroll included), with their
contents and without drops; anything you
built nearby is left alone. A gallery block you break by hand is removed like any other block and drops its contents.

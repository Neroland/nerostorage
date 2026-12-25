# Item Finder

The Item Finder tells you which containers around you hold an item, and outlines them through walls.

![Two crates and a bin outlined after a search](https://raw.githubusercontent.com/Neroland/nerostorage/main/art/gallery/nerostorage_gallery_13_item_finder.png)

## Making one

A compass in the middle with a Nero Alloy ingot on each side, an amethyst shard above and redstone below.

## Using it

- **Use it** to open a small search box. Type part of an item's name, an item id such as `minecraft:iron_ingot`, or
  `@` and a mod's name, then press Enter or **Find**. Items renamed on an anvil are found by their given name too.
- **Sneak and use it** with an item in your other hand to search for that item.
- **Sneak and use it** with your other hand empty to repeat your last search.

Every container that holds the item is outlined for 15 seconds, also through walls, and a short message tells you how
many items were found, in how many places, and how far away the nearest one is. You can search again after one second.

## What it searches

It reads chests, barrels, hoppers, NeroStorage crates and bins, and other mods' containers within 32 blocks. A pack,
pouch, shulker box, crate or bin that lies inside a container is searched too. A double chest counts as one place.

It leaves out:

- containers you may not open: on land claimed by someone else, behind a lock, or near the protected world spawn,
- [Lockers, Drop Boxes and Supply Caches](Shared-Storage.md), because what is in them belongs to players,
- loot chests that nobody has opened yet,
- pitched [camps](Camp.md), and anything in parts of the world that are not loaded.

Tools, armour and items with their own data are matched by what they are, not by their exact wear or enchantments.

## Privacy

Only you see the answer. The server compares your search and forgets it: neither what you searched for nor what was
found is stored or logged. Your last search is kept in your own game until you leave the world.

## Server settings

`itemFinderRadius` (default `32`, from 8 to 64) sets how far the finder looks, in blocks.

See also the [Bin Linker](Bin-Linker.md) and the [Storage Screen](Storage-Screen.md).

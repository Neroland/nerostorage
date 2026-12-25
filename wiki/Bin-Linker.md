# Bin Linker

The Bin Linker joins the Freight Crates and Bulk Bins that touch it, and the ones that touch those, into one group.
What you put into any of them goes to the place that already holds that item.

It is a local tool for one wall of storage. It has no terminal, no wires and no reach beyond the containers that touch.

![A Bin Linker with bins above it and crates beside it, the group outlined](https://raw.githubusercontent.com/Neroland/nerostorage/main/art/gallery/nerostorage_gallery_10_bin_linker.png)

## Making one

Four Nero Alloy ingots in the corners, a hopper at the top, a comparator in the middle with an iron ingot on each
side, and redstone at the bottom.

## Joining containers

Place the linker so that it touches a crate or a bin, face to face. Every NeroStorage crate and bin connected to it
through other crates and bins joins too, nearest first, up to 32 of them. Each Neroland Core **Range Module** in the
linker (it has two slots) joins 16 more.

The front lights up while the linker works. Use the linker to open its screen, which shows:

- whether it is working, off, on standby or has nothing joined,
- how many containers are joined and how many it can join, and how many are bins and crates,
- whether the group is larger than it can join, or some containers were left out on protected ground,
- **On / Off**, which switches the linker,
- **Outline**, which shows an outline around every joined container for 15 seconds, only to you.

Two linkers on one group never compete: the one at the lower position works and the other shows **Standby**.

## Where items go

An item that arrives in a joined container, or in the linker itself, is filed in this order:

1. a bin that already holds it,
2. an empty bin locked to it,
3. a crate that already holds it.

If none of these has room, the item stays where you put it. The linker itself also uses free space in a joined crate; if
there is none, it does not take the item.

It does not matter how the item arrives: by hand, by quick stack, by hopper or by pipe. Filing takes up to half a
second.

- **Use an item on the linker** to file the stack in your hand, or put items in its nine slots.
- **Point a hopper or pipe at the linker** to file everything it brings.
- **Use an item on a joined bin** that holds something else, and the item goes to its own place instead.

Some things stay put on purpose:

- Only new items move. What was in a container when it joined, and what settled there, stays.
- A crate you have open is left alone until you close it.
- Two crates that hold the same item never pass it back and forth. Only a bin is a better place than a crate that
  already holds the item.
- Locked slots are never filled or emptied, a locked bin only takes its own item, and a container whose side
  configuration forbids automation everywhere is not filled or emptied by the linker.

## Hoppers, pipes and automation

Hoppers and pipes can put items into the linker from every side, and never take any out. Use Neroland Core's
**Configurator** on the linker to close sides.

## Protected ground

On claimed ground a crate or bin joins only when someone who may use it there says so. That happens by itself when
such a player opens the linker's screen, or places the linker or the container. The linker remembers which blocks were
approved, never by whom.

## Breaking it

A broken linker keeps the items in its slots and its modules. The joined containers and their contents are not touched.

## Server settings

`binLinkerMaxMembers` (default `32`, from 1 to 64) sets how many containers a linker joins without Range Modules.

See also [Bulk Bins](Bulk-Bins.md), [Freight Crates](Freight-Crates.md) and the [Item Finder](Item-Finder.md).

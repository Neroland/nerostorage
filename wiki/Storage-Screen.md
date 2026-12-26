# Storage Screen

Every [Freight Crate](Freight-Crates.md), every [pack](Backpacks.md) and the [shared storage](Shared-Storage.md) blocks open the same storage screen. The buttons sit
in a column to the right of the screen; hover a button to see what it does.

## Search

Type in the search box at the top right. Slots whose item does not match are dimmed; nothing moves.

- A plain word matches the item's name: `iron` finds Iron Ingots and Iron Ore.
- `@` and a word matches the mod the item comes from: `@minecraft`, `@nerostorage`.
- Several words must all match: `@minecraft ore`.

The search keeps its text while you move items, and is cleared when you close the screen. While the search box is
selected, keys type into it instead of closing the screen; press Escape to close.

## Sorting

- **Az, sort by name:** merges stacks and sorts them A to Z.
- **#, sort by count:** merges stacks and puts the largest amounts first.
- **@, sort by mod:** merges stacks and groups them by the mod they come from.

Locked slots keep their place and their contents when you sort.

## Slot locks

Press **L** to turn lock mode on, then click storage slots to lock or unlock them. A padlock marks a locked slot.
Press **L** again to go back to moving items.

A locked slot keeps its place when sorting, and quick stack and automation (hoppers, pipes) never touch it. You can
still move items in and out of a locked slot by hand. Locks are kept when the crate is broken or upgraded.

## Quick stack

**QS** moves items from your main inventory (not your hotbar or armour) into storage that already holds the same
item: first the open crate, then NeroStorage crates and bins within 8 blocks. Only storage you are allowed to open on
claimed ground is used, and never a Locker, Drop Box or Supply Cache. A message tells you how many items went into how many containers.

## Settings (Drop Box and Supply Cache)

The owner of a Drop Box or Supply Cache has one more button, **Set**, which opens its settings: who is let in, and how it
works for everyone else. See [Shared Storage](Shared-Storage.md).

To find an item in storage you do not have open, use the [Item Finder](Item-Finder.md).

## Modules tab (packs)

A pack's screen has one more button, **Mod**, which swaps the storage slots for the pack's module slots, its filter
lists and the switches of the fitted modules. Press it again to go back. See [Pack Modules](Pack-Modules.md).

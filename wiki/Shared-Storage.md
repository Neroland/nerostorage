# Shared Storage

Three blocks for bases that more than one player uses: a Locker where everyone has their own space, a Drop Box that
takes deliveries, and a Supply Cache that hands out kits.

![A Locker, a Drop Box and a Supply Cache in a row](https://raw.githubusercontent.com/Neroland/nerostorage/main/art/gallery/nerostorage_gallery_07_shared_storage.png)

| Block | What it does | Made from |
|-------|--------------|-----------|
| Locker | 27 slots for every player who opens it, each seeing only their own | Nero Alloy ingot, iron ingots and two chests |
| Drop Box | Anyone puts items in, only its owner takes them out | Hopper, chest, Nero Alloy ingots and iron ingots |
| Supply Cache | Gives every player one kit, then makes them wait | Dispenser, chest, Nero Alloy ingots and iron ingots |

All three open the [storage screen](Storage-Screen.md), with search, sorting and slot locks. They respect claimed
ground: where you may not open a chest, you may not open these.

## Locker

A Locker is two blocks tall. Everyone who opens it gets a compartment of their own with 27 slots, and nobody can see or
reach anyone else's. One Locker by the door serves the whole server.

- You can keep things in up to 16 lockers at a time. A compartment you empty no longer counts.
- Hoppers, pipes and comparators find nothing in a Locker.
- **If a Locker is broken, nothing is lost and nothing spills.** The block drops empty, and your things move into the
  next Locker you open. If they do not all fit, the rest wait until there is room.
- The Crate Dolly does not lift a Locker.

## Drop Box

The player who places a Drop Box owns it.

- **You and the players you let in** open its 27 slots and use them like a crate.
- **Everyone else** sees one slot to put items in. What goes in cannot be taken back, and they never see what is inside.
- When something arrives while you are online, a notice tells you how many items came in. It does not say who left them.
- Hoppers and pipes can put items in. They can take items out only when you turn **Hopper** on in the settings.
- Only you, players you let in and operators can break it, and explosions do not harm it. It keeps its contents.

## Supply Cache

Fill it once, and new players help themselves without emptying it.

1. Place it, open it and put stock in its 27 slots.
2. Press **Set** to open the settings and lay out the kit in the nine kit slots. Click a slot with an item to add it
   (nothing is used up), right-click for one less, or click with an empty hand to clear it.
3. Press the button at the top to choose how long a player waits between kits: one hour, six hours, one day (the
   default), one week or 30 days.

Everyone else who opens it sees the kit, how many are left and one button to take one. A kit is given whole or not at
all: if the stock runs short or their inventory is too full, nothing is taken and the wait does not start. Hoppers can
restock a cache, but never take anything out. It is protected from other players and explosions like a Drop Box.

![The settings of a Supply Cache, with a kit laid out](https://raw.githubusercontent.com/Neroland/nerostorage/main/art/gallery/nerostorage_gallery_09_supply_cache_settings.png)

## Letting players in

The **Set** button on a Drop Box or Supply Cache is there for its owner. It lists the players you have let in, then the
players online now; press **Let in** or **Remove** beside a name. You can let in up to 16 players per block. They can
open, fill, empty and break it, but not change its settings.

A Drop Box or Supply Cache with no owner belongs to the next player who opens it. That happens when its owner's data is
erased or expires.

## What is stored

The server keeps who owns a Drop Box or Supply Cache, whom they let in, when each player may take their next kit, and
what each player keeps in each Locker. It never keeps where the blocks are or who put something in a Drop Box.

- `sharedStorageRetentionDays` (default `365`, a server setting): an owner's record or a locker compartment nobody used
  for this many days is removed, **and items in that compartment go with it**. Set it to `0` to keep them for ever.
- Erasing your data empties your locker compartments and leaves your Drop Boxes and Supply Caches without an owner. Take
  your things out first.

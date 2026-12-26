# NeroStorage privacy notice

NeroStorage follows the Neroland family's privacy rules (POPIA and GDPR): store as little as possible, keep it no
longer than needed, and let every player export, erase and opt out.

## What NeroStorage stores

Freight Crates and Bulk Bins hold items, their side settings and (for a bin) its lock and modules; none of it names
who placed, opened or used them. Packs hold items, slot locks and their modules (with the filter lists and switches, a
battery's charge and the position of the block an Uplink Module is linked to), never an owner; a dyed pack also
holds its colour. The Pack Station holds its docked pack and side settings, and a
Camp Pack block holds the pack and an opaque camp number; neither names a player. Pouches hold items and a collect or swap switch;
a Crate Dolly holds the block it carries and that block's own data. All of it is part of the item and names nobody.
The Bin Linker holds the items and modules in it, its side settings and, on protected ground, which crate and bin
positions were approved; it never records who approved them. NeroStorage's screens and keys send only menu button
presses, which are not stored.

The Item Finder sends the server what a player typed and the item types it matches. The server uses it for that one
search, answers only that player with the places and amounts it found, and stores and logs none of it.

A player's Tool Roll opt-out (the client setting `toolRollAutoSwap`) reaches the server as a menu button press and is
kept in memory only while they are online, with the time of their last swap. Neither is written to disk or logged.

NeroStorage's milestones are Neroland Core record gates (such as "first pouch opened"). They are kept in Core's own
progression store, not by NeroStorage, and are exported and erased with the rest of the player's Core data.

Pack modules keep a little state in memory for a player while they are online (the pack being worked on, the hotbar
slot being watched for a refill, how many items were just voided, when the last notice was shown). None of it is
written to disk or logged, it ends when the player leaves, and erasure clears it at once. The notices a module shows
go only to the player whose pack it is, and carry a notice kind and a count, nothing else.

With Nerospace installed, the Oxygen Reservoir Module reads whether its wearer has a sealed suit on and how much air it
holds, at the moment it tops the suit up; the air it stores is a number on the pack item. With NeroPower installed,
NeroStorage hands it the items inside the packs, pouches, crates and bins a player carries, in memory, for its radiation
check. With NeroCreatures installed, a pack on a mount is kept by the mount like any item. NeroStorage stores and logs
nothing about the player for any of this.

NeroStorage keeps three kinds of player data: the back slot, the pack record store and the shared storage store.

### The back slot

- whether the player has unlocked it with a Pack Harness (one yes/no flag), and
- the pack worn in it (an item, like any inventory item).

Both are written into the player's own save file (`playerdata`), next to the vanilla inventory, and kept for as long
as the server keeps that file. Other players' clients learn only the worn pack's tier and whether the slot is
unlocked, and its colour, so they can draw the pack on the player; nothing else is sent. No UUID, name or position is
involved.

- **Export:** Neroland Core's player data export includes, in the `nerostorage` section, the unlock flag and the worn
  pack's tier, for a player who is online when the export runs (the data lives in their save, which is read while
  they are online).
- **Erasure:** Neroland Core's player data erasure locks the back slot again for an online player. The worn pack is
  an item and, like the rest of the inventory, is left where it is. For an offline player the flag stays in their
  save file, which the server operator removes with the rest of that player's data.

### The pack record store

One saved data store per world, `nerostorage:pack_records`, holds two kinds of row:

- **Lost-pack markers.** When a player's worn pack drops on death: the player's UUID, the dimension, the block
  position where it fell and the time. Only that player is shown the marker (on a map mod's "Lost packs" layer,
  through Neroland Core's map API with owner scope). The dropped item carries only an opaque marker number. A marker is
  deleted as soon as anyone picks the pack up, after `lostPackRetentionDays` (7 days by default, at most 30), and on
  erasure. A player has at most eight markers; a new one replaces the oldest.
- **Camp locks.** When a player pitches a camp: the player's UUID, an opaque camp number and the time, so that only
  that player (and operators) may open the camp or pack it up. The camp's position is not stored with it. A lock is
  deleted when the camp is packed up, after `campLockDays` (30 days by default, at most 90), and on erasure; the camp
  then opens for everyone.

Expired rows are swept at most once a minute while the store is in use.

- **Export:** the `nerostorage` export section includes `pack_records` with the player's own markers (dimension,
  position and time) and camp locks (camp number and time), online or offline. No other player's rows are included.
- **Erasure:** every marker and camp lock of the player is deleted, online or offline, and Neroland Core's backup copy
  of the store is refreshed straight away so the erased rows do not survive there.

This store exists so that a player can find their own pack again and keep their own camp; the legal basis is the
legitimate interest of providing that feature with the minimum data (GDPR Art. 6(1)(f); POPIA s11(1)(f)).

### The shared storage store

One saved data store per world, `nerostorage:shared_storage`, holds what the Locker, Drop Box and Supply Cache need to
tell players apart. Each block is named by an opaque number; its dimension and position are not stored with it.

- **Owners.** For a Drop Box or Supply Cache: the owner's UUID, the UUIDs of the players they let in (at most 16) and
  when one of them last used it (written at most once a day). Deleted when the block is broken, after
  `sharedStorageRetentionDays` without use (365 days by default; 0 keeps it), and on erasure. The block then has no
  owner until the next player opens it.
- **Kits taken.** For a Supply Cache: the UUID of a player who took a kit and the time they may take the next one (at
  most 30 days ahead). Deleted once that time has passed, when the block is broken, and on erasure.
- **Locker compartments.** For a Locker: the player's UUID, the items and slot locks in their compartment and when they
  last used it. An empty compartment leaves no row. Deleted, with its items, after `sharedStorageRetentionDays` without
  use and on erasure.

What a player puts in a Drop Box is not recorded against them, and its owner's notice holds a number of items and nothing
else. The settings screen sends the owner the names of the players they let in and of the players online, looked up when
the screen opens; the names are never stored or logged, and nobody else is sent them. Expired rows are swept at most once
an hour while the store is in use.

- **Export:** the `nerostorage` export section includes `shared_storage` with the player's own blocks (their number, how
  many players are let in and when they were last used), how many blocks of others they are let into, their kit waits and
  the items in their lockers, online or offline. No other player is named.
- **Erasure:** every owner, helper, kit and locker row of the player is deleted, online or offline, with the items in
  their locker compartments, and Neroland Core's backup copy of the store is refreshed straight away. Items lying in a
  Drop Box or Supply Cache stay in that block.

The store exists so that players can share a base without sharing their belongings; the legal basis is the legitimate
interest of providing that feature with the minimum data (GDPR Art. 6(1)(f); POPIA s11(1)(f)).

### The NeroLink app

On a server with the NeroLink mod, a player who paired the app can read their own worn pack (tier, colour, items,
pouches, modules, and only while they are online) and their own lost-pack markers (dimension, position, time and
expiry). The server answers only for the player who asks, and sends item types and counts, never a name given on an
anvil. When a pack is lost or recovered, that player's app is told that it changed and how many markers are left,
nothing more. NeroStorage stores nothing for this. The server setting `linkModuleEnabled=false` switches it off.

NeroStorage's logs and crash reports never contain a UUID, a player name, a position or free text; the lost-pack
markers' locations are never logged.

## Crash reports (telemetry)

NeroStorage sends anonymous crash reports about its own errors to Sentry (EU servers):

- It is on by default and you can turn it off: set `telemetryEnabled=false` in `config/nerostorage.properties`
  (takes effect on restart). This setting is yours; a server cannot change it.
- A report holds the stack trace, the NeroStorage, Minecraft, loader, operating system and Java versions, and
  the ids and versions of your other installed mods.
- It never holds your IP address, username, UUID, position, world data or chat. File paths are scrubbed of your
  account name. Only errors from NeroStorage code are sent, at most ten per session.
- NeroStorage reports through its own Sentry client, separate from every other mod's, so no other mod can
  silence it or receive its reports.

## Contact

Questions or requests: <info@neroland.co.za>, or open an issue at <https://github.com/Neroland/nerostorage/issues>.

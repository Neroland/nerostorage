# Changelog

All notable changes to NeroStorage are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses
[Semantic Versioning](https://semver.org/).

## [Unreleased]

### Fixed

- For contributors: `tools/launch.py`, which the Run, Debug and Server tasks use, also starts on Python 3.8.

## [0.2.0] - 2026-12-28

### Changed

- Block textures have new, slightly brighter shading. Every block keeps its own colours.
- Requires Neroland Core 1.39.2.
- For contributors: block textures are finished by `tools/neroland_style.py` (`--check`).
- For contributors: the Run, Debug and Server tasks in the workspace now build the Neroland mods they need before the game
  starts, through `tools/launch.py`, and the Fabric jars Gradle asks for whichever loader you start. They also cover
  Minecraft 26.4.1.

## [0.1.0] - 2026-12-27

The first full release: storage that keeps its contents, packs worn on your back, and shared storage for servers.

### Fixed

- Opening a world in a newer Minecraft version no longer loses items from crates, bins, packs, pouches, lockers, Drop
  Boxes and Supply Caches, or enchantments and names on the items inside them. The fix is in Neroland Core 1.38.2,
  which NeroStorage now requires. Back up your world before you move it to a newer Minecraft version.

### Changed

- Requires Neroland Core 1.38.2.
- Dependencies: Nerospace 2.23.1, NeroCreatures 0.15.1, NeroLogistics 0.19.1, neroland-gradle 0.6.3.

## [0.1.0-beta.8] - 2026-12-26

### Fixed

- The Bulk Bin screen: the module slots no longer cover the end of the "Modules" label.
- Crashes caused by another mod's broken mixin are no longer reported as NeroStorage's.

### Changed

- Requires Neroland Core 1.38.1.
- Dependencies: NeoForge 26.4.1.7-beta, Nerospace 2.23.0, NeroLogistics 0.19.0.

## [0.1.0-beta.7] - 2026-12-25

### Added

- **Oxygen Reservoir Module** (with Nerospace 2.22.0 or later): a worn pack stores air wherever you can breathe and
  tops up your sealed space suit from it, enough for one more full suit. The pack's tooltip shows how much is left. The
  server setting `oxygenReservoirCapacity` changes how much it holds; 0 switches it off.
- **Shielded Lining Module** (with NeroPower 0.14.0 or later): radioactive items in the pack no longer irradiate you,
  on your back or in your inventory.
- **Packs as saddlebags** (with NeroCreatures 0.15.0 or later): use any pack on your saddled mount to hang it there, and
  open it in the usual pack screen with its modules and slot locks.
- The gallery shows the two new modules.

### Changed

- With NeroPower 0.14.0 or later, radioactive items inside packs, pouches, and crates or bins you carry as items
  irradiate you like loose ones do. The Shielded Lining Module stops that for a pack.

## [0.1.0-beta.6] - 2026-12-25

### Added

- **The Quartermaster's Store.** With NeroColonies 1.0.0 or later, a colony can build a NeroStorage storehouse in three
  levels, from supplied materials only. It adds room to colony storage, trains Quartermasters and, from level II,
  Haulers, and stands ready with empty Freight Crates and Bulk Bins and, at level III, a Pack Station for you to use.
- **Packed and Ready, a quest chapter.** With NeroQuests installed, 15 quests lead from your first Freight Crate and
  Satchel through modules, camps, pouches and the Crate Dolly to the Void Pack. They reward XP and a few useful items,
  and never lock anything.

### Changed

- Updated the NeoForm build for Minecraft 26.1.2.

## [0.1.0-beta.5] - 2026-12-25

### Added

- **Bin Linker.** A block that joins up to 32 touching Freight Crates and Bulk Bins. New items put into any of them, or
  into the linker, go to the bin or crate that already holds them. Range Modules join more, the screen shows the group
  and can outline it, and two linkers on one group never compete. The server setting `binLinkerMaxMembers` sets the
  limit.
- **Item Finder.** An item that outlines, through walls, the containers within 32 blocks that hold what you name. It
  only shows containers you may open, only to you, and stores nothing. The server setting `itemFinderRadius` sets the
  distance.
- **Battery Module.** A pack module that holds Nero energy and charges the energy items you hold, wear and carry. It
  fills from power cells you carry (item tag `nerostorage:battery_sources`), from NeroTech Induction Chargers in reach
  and, with the pack docked, on the Pack Station, which shows its charge.
- **Uplink Module.** A pack module that sends picked-up items into a NeroLogistics network. Sneak and use it on a
  network block to link it. It reaches 32 blocks, further with Range Modules, and what the network cannot take goes into
  your inventory. A button sends the pack's contents. It needs NeroLogistics.
- Server settings `batteryCapacity`, `batteryTransferPerTick`, `uplinkEnabled` and `uplinkRange`.
- The gallery command shows the new block, item and modules, and the demo exhibit shows the new modules.

### Changed

- Server and clients need the same version: the mod's network protocol is now 4.

### Fixed

- Breaking a filled Freight Crate, or a Pack Station with a filled pack on it, no longer also spills the contents beside
  the dropped block on Minecraft 1.21.5 and newer. The contents are on the dropped item only.

## [0.1.0-beta.4] - 2026-12-25

### Added

- **Locker.** Two blocks tall, with 27 slots for every player who opens it; each player sees only their own. Break it and
  nothing spills: everyone's things wait in the next Locker they open. You can keep things in up to 16 lockers.
- **Drop Box.** Anyone can put items in, and only the owner and the players they let in can take them out. The owner gets
  a notice with the number of items when something arrives. Hoppers may take items out only when the owner allows it.
- **Supply Cache.** The owner stocks it and lays out a kit of up to nine items; every other player can take one kit, then
  waits an hour, six hours, a day, a week or 30 days for the next.
- A settings screen for the owner of a Drop Box or Supply Cache, to let in up to 16 players. Other players cannot break
  either block, and explosions do not harm them.
- The server setting `sharedStorageRetentionDays` (default 365, 0 for never): unused locker compartments and owner
  records are removed after this many days. Owners, kit waits and lockers are part of Neroland Core's data export and
  erasure.
- The gallery command shows the three new blocks.

### Changed

- Requires Neroland Core 1.37.4.
- Server and clients need the same version: the mod's network protocol is now 3.

## [0.1.0-beta.3] - 2026-12-24

### Added

- **NeroLink app support.** On a server with NeroLink, the app can show you the pack on your back (its items, pouches,
  modules and magnet) while you are in the game, and your lost-pack markers at any time. You see only your own pack and
  markers, and nothing can be changed from the app. The server setting `linkModuleEnabled=false` switches it off.

## [0.1.0-beta.2] - 2026-12-24

### Added

- A NeroStorage exhibit in Neroland Core's demo world (Singleplayer, Nero Mods Demo) on Minecraft 26.3 and newer:
  stocked Freight Crates, a wall of Bulk Bins with a hopper moving items between two of them, every pack and pack
  module with a chest to take them from, a Pack Station with a dyed pack on it, and a camp, each with a short sign.

### Changed

- Requires Neroland Core 1.37.3.
- Updated the Neroland build plugins to 0.6.1.
- Rewritten store page description: shorter, current, with a first-hour guide.

### Fixed

- The creative inventory no longer crashes when a Forge client joins a server without NeroStorage.
- The Pack Station screen no longer hides the Dock label under its slot or a colour under the Clear button.

## [0.1.0-beta.1] - 2026-12-24

### Added

- **Pouches.** The Ore Pouch, Seed Pouch and Charge Pouch (18 slots each) and the Tool Roll (9 slots) each take only the
  items in their own item tag (`nerostorage:pouch/ores`, `seeds`, `charges` and `tools`), which a datapack can change.
  The tags start with vanilla's items and the shared `c:ores`, `c:raw_materials` and `c:seeds` tags; NeroAgriculture's
  resource seeds join the Seed Pouch when it is installed.
  - Use a pouch to open it in the storage screen; its contents travel with the item.
  - A pouch may sit inside a pack, the one storage item a pack accepts. A pouch never goes inside another pouch, a crate
    or a bin.
  - Sneak and use to switch collecting on or off. A pouch that collects takes the items it accepts as you pick them up,
    from your inventory or your worn pack, after the worn pack's Void and Pickup Filters, up to eight pouches per
    pick-up.
- **Tool Roll swap.** When you start breaking a block, a Tool Roll can put the correct, faster tool in your hand; what
  you held goes back into the roll if it fits there, otherwise into your inventory. The server decides every swap. No
  swap while you use an item, for three seconds after you hit a mob, more than twice a second, or in creative or
  spectator mode. Sneak and use the roll to switch it off; each player can opt out with the client setting
  `toolRollAutoSwap`, and a server with `toolRollSwapEnabled`.
- **Crate Dolly.** Sneak and use it on a container to lift the block with its contents, and use it again to set it
  down, facing you. Carrying a loaded dolly slows you. It lifts NeroStorage's crates, bins and Pack Station, chests,
  barrels, shulker boxes and the `nerostorage:dolly_allowed` block tag (any container with `dollyAllowAnyContainer`),
  never a block in `nerostorage:dolly_blacklist`, an unbreakable or two-block block, or a container you could not open.
  Both ends respect Neroland Core's claim checks and spawn protection. `dollyEnabled` turns it off.
- **Pack Tether.** A charm, carried or kept in your worn pack, that keeps the worn pack on your back when you die. One is
  used up each time it works; none is used when the server already keeps packs or your inventory.
  `packTetherEnabled` turns it off.
- **Record gates and trophies.** Nine Neroland Core record gates (`first_pack`, `first_module`, `first_upgrade`,
  `void_pack`, `first_camp`, `first_pouch`, `tool_roll_swap`, `first_dolly_move`, `tether_saved`) for quest packs, each
  with a NeroTrophies trophy, and the Outfitter collection with its Quartermaster trophy. Gates never lock anything.
- Recipes for every new item, unlocked in the recipe book.
- The gallery shows the four pouches with sample contents, a Crate Dolly carrying a Freight Crate and a Pack Tether;
  `gallery clear` removes them.
- New server settings: `toolRollSwapEnabled`, `dollyEnabled`, `dollyAllowAnyContainer` and `packTetherEnabled`. New
  client setting: `toolRollAutoSwap`.

### Privacy

- Nothing new is stored. A pouch's contents and a dolly's load are part of the item. The Tool Roll opt-out is held only
  while the player is online. Record gates live in Neroland Core's own progression store and are exported and erased
  with it. See `PRIVACY.md`.

## [0.0.5-alpha.2] - 2026-12-24

### Fixed

- **Forge 26.4 and 26.4.1:** the game no longer crashes on launch with "Adding duplicate value ... to registry" while
  the storage screens are set up.

### Changed

- Crash reports name two tags differently (`mc_side` and `build`), because Sentry reserves the old names. They carry
  the same values as before.
- Requires Neroland Core 1.37.1.
- Updated the loaders this version is built with: NeoForge 26.4.1.5-beta, Forge 50.2.17 (1.20.6), 52.1.22 (1.21.1),
  61.2.6 (1.21.11), 64.1.8 (26.1.2), 65.1.10 (26.2), 66.1.13 (26.3) and 68.0.2 (26.4.1), and Fabric API 0.170.0 (26.3)
  and 0.170.1 (26.4.1).

## [0.0.5-alpha.1] - 2026-12-24

### Added

- **Pack Station.** A workbench for packs, crafted from leather, a smithing table, Nero Alloy ingots, a chest and iron
  ingots (it unlocks once you have a Satchel). Use it with a pack to dock the pack; use it empty-handed to open it.
  - **Upgrade** the docked pack to the next tier with the same materials as the smithing table. Its contents, slot
    locks, modules and colour stay inside.
  - **Colour** it in any finish of Neroland Core's shared palette (the sixteen dye colours, Nero Alloy, Starsteel, Void
    Crystal, Plasma Glass and any finish another Neroland mod adds), using one dye; **Clear** takes the colour off.
  - **Open** the docked pack's own screen to fit and remove its modules.
  - Hoppers, pipes and other mods' item transport reach the docked pack's slots on every loader, with Core
    Configurator side settings like a crate.
  - Breaking the station keeps the docked pack on the station item.
- **Pack colours.** A dyed pack keeps its colour as part of the item. It shows on the item in the inventory and on the
  pack drawn on a player's back.
- **Camps.** Sneak and use a pack on the ground, or sneak and press Open Pack with a pack on your back, to set it down
  as a Camp Pack with a Bedroll in front of it. Use the Camp Pack to open the pack; sneak and use it with an empty hand
  to pack up and get the same pack back.
  - The bedroll lets you sleep through the night where a bed would, but never sets your spawn point and never
    explodes.
  - A camp needs three free blocks with solid ground, respects claimed ground, and is limited to four per player.
  - Only the player who pitched a camp and operators may open it or pack it up, for `campLockDays` (30 by default).
    Camps can be turned off with `campEnabled`.
- **Lost-pack markers.** When your worn pack drops on death, its place shows on the **Lost packs** layer of any map mod
  that draws Neroland Core's map layers, for you alone. The dropped pack waits for you instead of despawning. The
  marker goes when the pack is picked up, after `lostPackRetentionDays` (7 by default) and when your data is erased.
- The gallery adds a Pack Station with a dyed Field Pack docked on it and a camp; `gallery clear` removes both.
- New server settings: `campEnabled`, `campLockDays` and `lostPackRetentionDays`.

### Changed

- Pack items are drawn as a body in the pack's colour with a separate trim, so a dye changes the body only.
- The network protocol is now version 2: a worn pack's colour reaches other players with its tier. Clients and
  servers must both run 0.0.5.

### Privacy

- NeroStorage's first saved data store, `nerostorage:pack_records`, holds lost-pack markers and camp locks. Both are
  included in Neroland Core's player data export and deleted on erasure, and Core's backup of the store is refreshed
  straight after. Markers and locks never appear in logs or crash reports. See `PRIVACY.md`.

### Fixed

- Forge 1.21 and newer: the back slot, pack modules, pick-up filters, the worn-pack layer and every other pack hook
  did not work. Forge reads mixin configs only from the jar manifest, which did not name them, so these mixins never ran
  there. The jar now lists them (Neroland convention plugins 0.6.0).
## [0.0.4-alpha.5] - 2026-12-20

### Added

- Minecraft 26.4.1 on NeoForge, Fabric and Forge.

### Changed

- The Minecraft 26.4 builds now declare 26.4 only; 26.4.1 has its own builds.
- Requires Neroland Core 1.37.0.
- Updated NeoForge for 26.4 to 26.4.0.34-beta and Forge for 26.4 to 26.4-67.0.8.
- Updated the Neroland build plugins to 0.6.0.

## [0.0.4-alpha.4] - 2026-12-17

### Fixed

- The game no longer crashes at startup on Fabric 26.4 when registering screens: the crates and packs share one
  screen, and each now registers it separately, as on NeoForge.

### Added

- Gallery images: `./gradlew :fabric:26.4:captureGallery` opens the game, builds the `/nerostorage gallery` scene and
  writes the images in `art/gallery/` (see `art/gallery/README.md`). A local developer task; nothing of it ships.

## [0.0.4-alpha.3] - 2026-12-15

### Changed

- Build: Gradle 9.9.4.
- Dependencies: Sentry 8.68.0.
- CI: every GitHub Action now follows its latest major tag.

## [0.0.4-alpha.2] - 2026-12-14

### Fixed

- The game no longer crashes at startup on NeoForge 26.4. NeoForge refuses synced data that another mod adds to the
  player, so the worn pack and the back slot's lock state now reach other players through NeroStorage's own network
  channel instead: you see a pack on another player's back as soon as they come into view, and your own back slot shows
  the right state after joining, respawning and changing dimension.
- The game no longer crashes at startup on NeoForge 26.4 when registering screens: the crates and packs share one
  screen, and each now registers it separately.
- The game no longer crashes when a world finishes loading on Minecraft 26.4, and **Open Pack** is on B there again
  (it was on F9). The unbound Toggle Pack Magnet key now uses the game's own "not bound" value.
- The back slot now shows in the creative inventory's Survival Inventory tab too, to the right of the armour slots.
  Packs put there in creative mode stay on your back.

### Changed

- Built against Neroland Core 1.35.2, NeoForge 26.4.0.31-beta and the latest Fabric API on the 26.x lines.

## [0.0.4-alpha.1] - 2026-12-14

### Added

- **Pack modules.** Every pack has module slots: one on the Satchel, two on the Field Pack, three on the Expedition
  Pack and four on the Void Pack. Fit them in the new **Modules** tab of the pack screen; an empty module slot shows
  which modules it takes when you hover over it. Modules work while the pack is worn on your back, and they travel
  with the pack as part of the item.
- **Magnet Module**: pulls dropped items within 4 blocks to you. Each Neroland Core Range Module adds 2 blocks (up to
  the server's `magnetMaxRadius`, 10 by default) and each Core Speed Module makes it pull more often and more items at
  a time. It leaves alone items that cannot be picked up yet, items meant for another player and items another mod
  marks `PreventRemoteMovement`. Turn it on and off in the Modules tab or with the **Toggle Pack Magnet** key (unbound
  by default).
- **Pickup Filter Module**: items you pick up that match its list go straight into the pack. Nine list entries, an
  allow or deny list, and four ways to match: the item, the exact item with its data, a shared tag or the mod.
- **Void Filter Module**: destroys items you pick up that match its list. It matches only by the item or the exact
  item, never by tag or mod, never touches storage items, and voids a named or enchanted item only by an exact match.
  Its tooltip carries a warning.
- **Refill Module**: when the stack in your selected hotbar slot runs out, it is refilled from the pack (the exact
  same item first, then a tool of the same kind).
- **Compactor Module**: turns items in the pack into their compact form when vanilla or a mod has a 3x3 or 2x2 recipe
  that can be undone (nine nuggets to an ingot, nine ingots to a block). Locked slots, named and enchanted items are
  left alone.
- On-screen notices through Neroland Core's notification stack: magnet on or off, the pack full for filtered items,
  and how many items the Void Filter destroyed.
- Recipes for the five modules, unlocked once you hold a Satchel.
- The gallery shows the five modules and a fitted Void Pack.
- Server settings `magnetEnabled`, `magnetMaxRadius` and `magnetScanInterval`.

### Changed

- NeroStorage now has its own network channel, `nerostorage:main`, for the notices.

## [0.0.3-alpha.1] - 2026-12-14

### Added

- **Packs** in four tiers: the Satchel (18 slots), the Field Pack (27), the Expedition Pack (45) and the Void Pack (63).
  Use a pack in your hand to open it in the storage screen, with search, sorting and slot locks. A pack keeps its
  contents as an item, so it can be dropped, stored in an ender chest or handed to another player whole. A pack
  cannot hold another pack, and no NeroStorage storage takes a pack.
- Upgrade a pack on the smithing table: Satchel to Field Pack (Nero Alloy ingot, chest), Field Pack to Expedition
  Pack (Nero Alloy plate, Starsteel ingot), Expedition Pack to Void Pack (Void Crystal, ender chest). The contents and
  slot locks come along.
- **The back slot** on the inventory screen, next to the offhand slot: one pack worn on your back. Sneak and use a
  pack to put it on, or place it in the slot. Press **Open Pack** (B by default, under the NeroStorage key category)
  to open the worn pack. The back slot is locked until you use a **Pack Harness**; servers can open it for everyone
  with `backSlotRequiresHarness=false`.
- A worn pack stays with you through relogging, changing dimension and respawning when it is kept. When you die, it
  drops as one item with its contents inside, unless the world keeps inventories or the server sets
  `keepPackOnDeath=true`.
- Other players see the pack on your back, in its tier's colour, on Minecraft 1.21.2 and later.
- Recipes for the Satchel and the Pack Harness, unlocked in the recipe book once you hold leather.
- The gallery now also shows the Pack Harness and the four packs, as item displays above the block row.
- Player data export and erasure through Neroland Core cover the back slot: export reports whether it is unlocked and
  which pack is worn; erasure locks it again.

### Changed

- The storage screen is shared by crates and packs.

## [0.0.2-alpha.1] - 2026-12-13

### Added

- **Freight Crates** in three tiers: the Freight Crate (27 slots), the Reinforced Freight Crate (54) and the Heavy
  Freight Crate (81). The Reinforced and Heavy Crate Kits upgrade a placed crate in place, keeping its contents and
  side settings.
- **Bulk Bins** in three sizes: the Small Bulk Bin (32 stacks of one item), the Bulk Bin (128) and the Large Bulk Bin
  (512). The front shows the stored item and its count. Use an item on a bin to store it, use it with an empty hand to
  store every matching item you carry, hit it to take a stack (sneak to take one), and sneak-use it to open it. A bin
  can be locked to its item so it keeps it when emptied.
- Bulk Bins take up to four of Neroland Core's Capacity Modules; each one makes the bin hold more.
- **The storage screen**, shared by every crate: search by name or by mod (`@mod`), sort by name, count or mod, lock
  slots so sorting, quick stack and automation leave them alone, and quick stack your inventory into the crate and
  into storage within 8 blocks that already holds the same items.
- Crates and bins keep their contents when broken: the dropped block carries everything inside, and its tooltip says
  what. Filled storage cannot be put inside other storage.
- Side settings with Neroland Core's Configurator: choose per face whether hoppers and pipes may insert, extract or
  both.
- Crates and bins work with hoppers, pipes and other mods' item transport on NeoForge, Forge and Fabric.
- Recipes for every block and kit, unlocked in the recipe book once you hold an ingredient.
- `/nerostorage gallery` (operators, creative mode): places every NeroStorage block with sample contents in front of
  you; `/nerostorage gallery clear` removes them.
- The creative tab now shows the Freight Crate as its icon.

## [0.0.1-alpha.1] - 2026-12-13

### Added

- The NeroStorage project: one entry point per loader (NeoForge, Forge, Fabric), the numbered common init, the
  NeroStorage creative tab, `config/nerostorage.properties` and anonymous, opt-out crash reporting (Sentry, EU servers).
- Builds for Minecraft 1.20 through 26.4: Fabric on every line, NeoForge from 1.20.2 and Forge on every line but
  1.20.5. 26.4 is the main target.
- Requires Neroland Core 1.35.1.
- The NeroStorage logo, the wiki home page and the store page text.

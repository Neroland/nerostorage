# NeroStorage

NeroStorage is the storage and backpack mod of the Neroland mod family, built on Neroland Core.

**Current version: 0.1.0-beta.7.** The beta adds [shared storage](Shared-Storage.md): the Locker, the Drop Box and the Supply Cache.
Version 0.1.0 also adds pouches (with the Tool Roll's automatic tool swap), the Crate Dolly, the Pack Tether and record
gates with trophies. They join the Pack Station, camps, lost-pack markers, pack modules, packs and the back slot, and
the storage core (crates, bins and the screen they share).

## Pages

- [Freight Crates](Freight-Crates.md): three tiers of crate and the kits that upgrade them.
- [Bulk Bins](Bulk-Bins.md): large amounts of one item, shown on the front, with Capacity Modules.
- [Shared Storage](Shared-Storage.md): the Locker, the Drop Box and the Supply Cache, for bases with more than one player.
- [Bin Linker](Bin-Linker.md): joins touching crates and bins, so new items go where that item already is.
- [Item Finder](Item-Finder.md): name an item and see which containers around you hold it.
- [Storage Screen](Storage-Screen.md): search, sorting, slot locks and quick stack.
- [Packs](Backpacks.md): four tiers of carried storage, opened from your hand or your back.
- [Back Slot](Back-Slot.md): where a pack is worn, the Pack Harness and what happens when you die.
- [Pack Modules](Pack-Modules.md): the magnet, filters, refill, compactor, battery, network uplink, air reservoir and
  radiation lining a pack can run.
- [Pack Station](Pack-Station.md): dock a pack to upgrade it, dye it or fit its modules, and let hoppers reach it.
- [Camp](Camp.md): set a pack down with a bedroll to sleep through the night away from home.
- [Pouches](Pouches.md): the Ore, Seed and Charge Pouches and the Tool Roll, which collect pick-ups and swap tools.
- [Crate Dolly](Crate-Dolly.md): move a full container with everything in it.
- [Progression](Progression.md): the record gates, their trophies, the quest chapter and the Pack Tether.
- [Quartermaster's Store](Colony-Quartermasters-Store.md): the storehouse a NeroColonies colony can build.
- [Companion App](Companion-App.md): your worn pack and your lost packs in the NeroLink app.
- [Demo World](Demo-World.md): walk through a stocked NeroStorage exhibit from the Singleplayer menu.
- [Gallery](Gallery.md): every NeroStorage block in a creative world, for server owners and pack makers.

## Requirements

- Minecraft 1.20 to 26.4.1 on NeoForge (1.20.2 and later), Forge (all but 1.20.5) or Fabric with Fabric API.
- Neroland Core 1.37.4 or later.

Optional, for the features named: Nerospace 2.22.0 or later (Oxygen Reservoir Module), NeroPower 0.14.0 or later
(Shielded Lining Module) and NeroCreatures 0.15.0 or later (packs as [saddlebags](Backpacks.md)).

## Configuration

`config/nerostorage.properties` holds these settings:

- `telemetryEnabled` (default `true`): anonymous crash reports about NeroStorage's own errors. Set it to `false` to
  opt out. It is your own setting; a server cannot change it.
- `backSlotRequiresHarness` (default `true`) and `keepPackOnDeath` (default `false`): server settings for the
  [back slot](Back-Slot.md).
- `magnetEnabled` (default `true`), `magnetMaxRadius` (default `10`) and `magnetScanInterval` (default `10`): server
  settings for the [Magnet Module](Pack-Modules.md).
- `batteryCapacity` (default `500000`), `batteryTransferPerTick` (default `1000`), `uplinkEnabled` (default `true`) and
  `uplinkRange` (default `32`): server settings for the [Battery and Uplink Modules](Pack-Modules.md).
- `oxygenReservoirCapacity` (default `900`): server setting for the [Oxygen Reservoir Module](Pack-Modules.md).
- `campEnabled` (default `true`) and `campLockDays` (default `30`): server settings for [camps](Camp.md).
- `lostPackRetentionDays` (default `7`): how long a [lost-pack marker](Back-Slot.md) is kept.
- `sharedStorageRetentionDays` (default `365`): how long an unused locker compartment, or the owner's record of a Drop
  Box or Supply Cache, is kept. Unused locker items are removed with it; `0` keeps them for ever. See
  [Shared Storage](Shared-Storage.md).
- `toolRollSwapEnabled` (default `true`): server switch for the [Tool Roll](Pouches.md)'s swap. `toolRollAutoSwap`
  (default `true`) is each player's own opt-out; a server cannot change it.
- `dollyEnabled` (default `true`) and `dollyAllowAnyContainer` (default `false`): server settings for the
  [Crate Dolly](Crate-Dolly.md).
- `binLinkerMaxMembers` (default `32`): how many crates and bins a [Bin Linker](Bin-Linker.md) joins.
- `itemFinderRadius` (default `32`): how far the [Item Finder](Item-Finder.md) looks, in blocks.
- `packTetherEnabled` (default `true`): server switch for the [Pack Tether](Progression.md).
- `linkModuleEnabled` (default `true`): server switch for the [Companion App](Companion-App.md). It takes effect after a
  restart.

## Privacy

Crates, bins, the Bin Linker and the Pack Station hold items and their settings, never who placed or used them, and
the [Item Finder](Item-Finder.md) stores nothing. Player data is the
back slot (whether it is unlocked and the pack worn in it, kept in the player's own save), lost-pack markers (kept
for the owner only, for 7 days by default) and camp locks (who pitched a camp, for 30 days by default). See
[Back Slot](Back-Slot.md) and [Camp](Camp.md). For [shared storage](Shared-Storage.md) the server keeps who owns a Drop
Box or Supply Cache, whom they let in, when you may take your next kit, and what you keep in lockers. Pack modules, their lists and a pack's colour are part of the pack
item, and a pouch's contents and a dolly's load are part of those items. The Tool Roll opt-out lasts only while you are
online.

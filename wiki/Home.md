# NeroStorage

NeroStorage is the storage and backpack mod of the Neroland mod family, built on Neroland Core.

**Current version: 0.1.0-beta.2.** It has the storage core (crates, bins and the screen they share), packs and the back
slot, pack modules, the Pack Station (upgrade, colour and fit modules to a docked pack), camps with a bedroll, and
lost-pack markers on the map.

## Pages

- [Freight Crates](Freight-Crates.md): three tiers of crate and the kits that upgrade them.
- [Bulk Bins](Bulk-Bins.md): large amounts of one item, shown on the front, with Capacity Modules.
- [Storage Screen](Storage-Screen.md): search, sorting, slot locks and quick stack.
- [Packs](Backpacks.md): four tiers of carried storage, opened from your hand or your back.
- [Back Slot](Back-Slot.md): where a pack is worn, the Pack Harness and what happens when you die.
- [Pack Modules](Pack-Modules.md): the magnet, filters, refill and compactor a worn pack can run.
- [Pack Station](Pack-Station.md): dock a pack to upgrade it, dye it or fit its modules, and let hoppers reach it.
- [Camp](Camp.md): set a pack down with a bedroll to sleep through the night away from home.
- [Demo World](Demo-World.md): walk through a stocked NeroStorage exhibit from the Singleplayer menu.
- [Gallery](Gallery.md): every NeroStorage block in a creative world, for server owners and pack makers.

## Requirements

- Minecraft 1.20 to 26.4.1 on NeoForge (1.20.2 and later), Forge (all but 1.20.5) or Fabric with Fabric API.
- Neroland Core 1.37.2 or later.

## Configuration

`config/nerostorage.properties` holds these settings:

- `telemetryEnabled` (default `true`): anonymous crash reports about NeroStorage's own errors. Set it to `false` to
  opt out. It is your own setting; a server cannot change it.
- `backSlotRequiresHarness` (default `true`) and `keepPackOnDeath` (default `false`): server settings for the
  [back slot](Back-Slot.md).
- `magnetEnabled` (default `true`), `magnetMaxRadius` (default `10`) and `magnetScanInterval` (default `10`): server
  settings for the [Magnet Module](Pack-Modules.md).
- `campEnabled` (default `true`) and `campLockDays` (default `30`): server settings for [camps](Camp.md).
- `lostPackRetentionDays` (default `7`): how long a [lost-pack marker](Back-Slot.md) is kept.

## Privacy

Crates, bins and the Pack Station hold items and their settings, never who placed or used them. Player data is the
back slot (whether it is unlocked and the pack worn in it, kept in the player's own save), lost-pack markers (kept
for the owner only, for 7 days by default) and camp locks (who pitched a camp, for 30 days by default). See
[Back Slot](Back-Slot.md) and [Camp](Camp.md). Pack modules, their lists and a pack's colour are part of the pack
item.

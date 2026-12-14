# NeroStorage

NeroStorage is the storage and backpack mod of the Neroland mod family, built on Neroland Core.

Version 0.0.3-alpha.1 adds packs and the back slot to the storage core (crates, bins and the screen they share). The
Pack Station and the extra upgrades arrive in later versions, and each one gets its own page here.

## Pages

- [Freight Crates](Freight-Crates.md): three tiers of crate and the kits that upgrade them.
- [Bulk Bins](Bulk-Bins.md): large amounts of one item, shown on the front, with Capacity Modules.
- [Storage Screen](Storage-Screen.md): search, sorting, slot locks and quick stack.
- [Packs](Backpacks.md): four tiers of carried storage, opened from your hand or your back.
- [Back Slot](Back-Slot.md): where a pack is worn, the Pack Harness and what happens when you die.
- [Gallery](Gallery.md): every NeroStorage block in a creative world, for server owners and pack makers.

## Requirements

- Minecraft 1.20 to 26.4 on NeoForge (1.20.2 and later), Forge (all but 1.20.5) or Fabric with Fabric API.
- Neroland Core 1.35.1 or later.

## Configuration

`config/nerostorage.properties` holds these settings:

- `telemetryEnabled` (default `true`): anonymous crash reports about NeroStorage's own errors. Set it to `false` to
  opt out. It is your own setting; a server cannot change it.
- `backSlotRequiresHarness` (default `true`) and `keepPackOnDeath` (default `false`): server settings for the
  [back slot](Back-Slot.md).

## Privacy

Crates and bins hold items and their settings, never who placed or used them. The only player data is the back slot:
whether it is unlocked and the pack worn in it, kept in the player's own save. See [Back Slot](Back-Slot.md).

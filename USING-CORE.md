# Using Neroland Core

NeroStorage hard-depends on **Neroland Core** and on nothing else. Milestones from the other Nero mods reach
NeroStorage only through Core's APIs and event buses, plus the optional sibling APIs listed in the design (always behind `isModLoaded` and a `compat/*` façade).

## Version pin and floor

`nerolandcore_version` in `gradle.properties` (currently **1.37.4**) is the Core version NeroStorage compiles
against. Every manifest derives its floor from it, so the loader refuses a Core older than the one NeroStorage
was built against:

- NeoForge / Forge: `versionRange = "[${nerolandcoreVersion},2.0)"`
- Fabric: `"nerolandcore": ">=${nerolandcore_version} <2.0.0"`

Pin a **tagged** Core release, never a working-tree version.

## Resolving Core

Core is consumed per cell as `za.co.neroland.nerolandcore:nerolandcore-<loader>-<mc>:<version>`, resolved
from:

1. `mavenLocal()` — run Core's `publishToMavenLocal` for local development, or
2. GitHub Packages (`NerolandCoreGitHubPackages` in `stonecutter.gradle.kts`) — needs `gpr.user` / `gpr.key`
   Gradle properties, or `GITHUB_ACTOR` / `GITHUB_TOKEN` in the environment (CI has both).

## Core APIs NeroStorage uses

| Core API | Used for |
|----------|----------|
| `config.ConfigSchema` / `ConfigManager` / `ConfigValue` | `config/nerostorage.properties` |
| `registry.RegistrationProvider` | Cross-loader registration: blocks, items, block entity types, menus, data components, the creative tab |
| `registry.PropertiesCompat`, `BlockEntityTypeCompat`, `BlockCodecs` | Block properties, block entity types and block codecs across Minecraft lines |
| `sideconfig.SideConfig` / `SideConfigComponent` / `SideConfigured` / `SidePreset` / `SlotGroup` / `Channel` | Per-face insert and extract settings on crates and bins (the storage preset) |
| `sideconfig.ConfiguratorTool` | Using the Configurator on a crate or bin edits its side settings instead of opening it |
| `upgrade.UpgradeContainer`, `UpgradeModules.CLASSIFIER`, `UpgradeType`, `UpgradeModifiers` | The Bulk Bin's four module slots and its capacity multiplier from Capacity Modules |
| `upgrade.HintedSlot`, `UpgradeHints` | The hover hint on an empty bin module slot and on the empty back slot |
| `upgrade.UpgradeModules.typeOf` | Core's Range and Speed Modules fit in pack module slots and strengthen the Magnet Module |
| `upgrade.HintedSlot`, `UpgradeHints` (packs) | The hover hint on an empty pack module slot |
| `client.UpgradeSlotTooltip` | Draws the back slot's hint in the inventory screen and the pack module slots' hint in the storage screen |
| `client.notify.NeroNotifications`, `HudNotification` | Pack module notices (magnet on or off, pack full, items voided) and the Drop Box notice in Core's notification corner |
| `client.notify.NeroNotifications`, `HudNotification` | Pack module notices (magnet on or off, pack full, items voided) in Core's notification corner |
| `energy.ItemEnergyLookup`, `NeroEnergyStorage` | The Battery Module charges carried energy items and drains power cells through it, and registers itself so that chargers can fill it |
| `energy.EnergyConversions` | Turns the Forge Energy of NeroTech's wireless chargers into Nero energy for the Battery Module |
| `protection.ClaimChecks` (Uplink) | Asked when an Uplink Module is linked and again on every deposit |
| `registry.ModItems.RANGE_MODULE` | The gallery's fitted Void Pack |
| `data.PlayerDataErasure` | Erasure deletes the player's lost-pack markers, camp locks and shared storage rows and locks an online player's back slot again (`data/StorageData`) |
| `data.PlayerDataExport` | The `nerostorage` export section: back-slot unlock flag, worn pack tier, and the player's own lost-pack markers, camp locks and shared storage rows |
| `data.SavedDataRecovery`, `SavedDataCompat` | The pack record store (`nerostorage:pack_records`) and the shared storage store (`nerostorage:shared_storage`): loaded through the recovery guard, its backup refreshed after every erasure |
| `data.ErasureConformance` | `StorageDataErasureTest` runs Core's conformance fixture over both stores |
| `protection.ClaimChecks` | Opening, inserting, taking, quick stack, crate kits, the Pack Station, pitching a camp, the shared storage blocks and both ends of a Crate Dolly move respect claimed ground. NeroSecurity's installations register with this check, so the dolly asks it without any NeroSecurity dependency |
| `progression.ProgressionGates` | `progression/StorageMilestones` opens the nine player-scope record gates under `data/nerostorage/neroland_gates/`; they are never read for access |
| `palette.PaletteRegistry`, `Finish` | The Pack Station's colour swatches: every registered finish, stored on the pack as a dyed colour |
| `map.MapLayerProvider`, `MapLayerRegistry`, `MapLayerInfo`, `MapScope.OWNER`, `MapMarker`, `MapLabel`, `MapViewer`, `MapBounds`, `MapLayerSink` | The owner-only `nerostorage:lost_packs` map layer (`map/LostPackMapLayer`); no map mod is a dependency |
| `map.MapLayerConformance` | `LostPackMapLayerTest` runs Core's map layer conformance fixture |
| `link.NeroLinkRegistry`, `LinkSnapshotProvider`, `LinkModuleInfo`, `LinkEvent` | The read-only `nerostorage` link module for the NeroLink app (`link/`, contract in [USING-NEROLINK.md](USING-NEROLINK.md)); NeroLink itself is no dependency |
| `oxygen.BreathableAir` | The Oxygen Reservoir Module fills where its wearer can breathe |
| `registry.ModItems.CAPACITY_MODULE` | The gallery's sample Large Bulk Bin |

On lines below 1.21.6 the block entities save through Core's `ValueInput` / `ValueOutput` compatibility classes
(a build-time rename).

Below 1.21.6 the back slot is saved into the player's tag through the same compatibility classes.

NeroStorage registers only the pack modules Core does not have (Magnet, Pickup Filter, Void Filter, Refill,
Compactor, Battery, Uplink, Oxygen Reservoir and Shielded Lining; never a Core module id), adds nothing to Core's
creative tab and nothing to Core's network channel: its payloads go on its own `nerostorage:main` channel. Its two saved
data stores, `nerostorage:pack_records` (lost-pack markers and camp locks) and `nerostorage:shared_storage` (owners, kits
and lockers), are read only through `data.SavedDataRecovery`; the back slot lives in the player's save.

## Optional siblings

Five sibling APIs are compiled against (`compileOnly`, pins in `gradle.properties`) and used only when the mod is
installed. None is in a manifest. Each has a façade that checks `isModLoaded` and catches a missing or older API, and
one bridge class that names the sibling (`compat/`):

| Sibling | API | Used for |
|---------|-----|----------|
| Nerospace 2.22.0 | `api.NerospaceSuits` | Topping up a sealed suit from the Oxygen Reservoir Module |
| NeroPower 0.14.0 | `api.CarriedRadiation` | Reporting radioactive items inside carried storage, except in a shielded pack |
| NeroLogistics 0.17.0 | `api.NeroLogisticsStorage` | Sending items into an item network with the Uplink Module |
| NeroTech 0.19.0 | `api.WirelessCharging` | Filling the Battery Module from Induction Chargers in reach |
| NeroCreatures 0.15.0 | `api.Saddlebags`, `SaddlebagType`, `WornSaddlebag` | Packs as saddlebags on a mount |

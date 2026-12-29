# NeroStorage — agent guide

> Distribution: uploads go to CurseForge and GitHub Releases only. Do not add references to any other mod-hosting platform.

NeroStorage is the storage and backpack mod of the Neroland mod family, built on **Neroland Core**. It adds base
storage (Freight Crates, the Bulk Bin, the Pack Station) and field packs worn in their own back slot, with upgrades that
use Core's shared modules and tie-ins to the other Nero mods through their public APIs. It never duplicates a sibling:
networked storage, cells and terminals are NeroLogistics', the single-type bulk vault is NeroTech's Singularity Vault,
plain chests, tanks and trash cans are Core's, the lockable chest is NeroSecurity's Secure Chest.

**Status: 0.2.0** (`mod_version`; Core pin 1.39.2, whose data upgrade keeps stored items through a Minecraft version change, so every store and
component keeps a namespaced key and saves items with `ItemStack`'s own codec): the storage core, packs, pack modules, the Pack Station,
camps, lost-pack markers, pouches, the Crate Dolly, the Pack Tether and record gates. Freight Crates (three tiers,
upgrade kits), Bulk Bins (three sizes, face renderer, Core Capacity Modules), the shared storage screen (search, sort,
slot locks, quick stack), contents kept on break (a data component on the dropped item, empty loot tables), Core
Configurator side config, platform item handlers on every loader and the `/nerostorage gallery`. 0.0.3 adds four pack
tiers (Satchel 18, Field Pack 27, Expedition Pack 45, Void Pack 63 slots; contents in the `nerostorage:pack_contents`
component, a legacy tag below 1.20.5; smithing upgrades keep contents), the back slot (a slot added to the player's
`InventoryMenu`, locked until a Pack Harness is used unless `backSlotRequiresHarness=false`; saved in the player's own
data; drops on death unless keepInventory or `keepPackOnDeath`), the Open Pack key (B; a vanilla inventory-menu button,
id 99) and the worn-pack render layer (1.21.2+). 0.0.4 adds pack modules: module slots by tier (1/2/3/4,
`PackModuleRules`), stored with the filter lists and switches in the `nerostorage:pack_modules` component (a legacy tag
below 1.20.5); NeroStorage's Magnet, Pickup Filter, Void Filter, Refill, Compactor, Battery and Uplink Modules plus Core's Range and
Speed Modules; the Modules tab of the pack screen (`PackStorageMenu`, Core `HintedSlot` hints, ghost filter slots);
modules work only while the pack is worn (`PackModuleTicker`, from `ServerPlayerMixin` tick and `ItemEntityMixin`).
The Toggle Pack Magnet key is inventory-menu button 98. Clientbound payloads on `nerostorage:main` (protocol 4):
`PackNotice` posts notices to Core's notification stack, and `BackState` carries a player's back-state byte (worn tier,
unlocked) and the worn pack's colour; never synced entity data, which NeoForge refuses on `Player` from another mod.
0.0.5 adds the Pack Station (`station/`: a docked pack exposed to automation as the pack's own slots; tier upgrades
with the smithing materials (`StationRules`), dye from Core's `PaletteRegistry` stored as the pack's dyed colour
(`PackDye`, `content/PackColour`, shown by the item tint and the worn layer), modules through the docked pack's own
screen; breaking it keeps the pack on the item), camps (`camp/`: sneak-use a pack on the ground, or sneak + Open Pack
with a worn pack, places a Camp Pack block and a two-part Bedroll in front; `ClaimChecks` on every cell, at most
`CampRules.MAX_CAMPS`; the bedroll sleeps without setting spawn, never explodes; access is the placer and operators
for `campLockDays`; sneak-use packs up and returns the same stack) and lost-pack markers (`lost/`: the first
`SavedData`, `nerostorage:pack_records`, through `SavedDataRecovery`; a marker (owner, dimension, position, time) per
worn pack dropped on death, the dropped item tagged with the opaque `nerostorage:lost_marker` id and given unlimited
lifetime; cleared on pickup, after `lostPackRetentionDays` and on erasure; shown on the OWNER map layer
`nerostorage:lost_packs`, `map/LostPackMapLayer`). Player data: the back slot, in the player's save, and the pack record store (markers and camp locks,
erased and exported through `data/StorageData`, backup refreshed after erasure), and since 0.1.0-beta.4 the shared storage store; module state is item data, and the per-player runtime (`PackRuntime`) is session memory, dropped on erasure.
0.1.0 adds pouches (`pouch/`: Ore, Seed and Charge Pouches of 18 slots and the 9-slot Tool Roll, `PouchKind`; each takes
only its item tag `nerostorage:pouch/<ores|seeds|tools|charges>`; contents in `nerostorage:pouch_contents`, the switch
in `nerostorage:pouch_auto`, legacy tags below 1.20.5; a pouch may sit in a pack (`StorageComponents.refusedInPack`,
`PouchRules.mayGoInPack`) but never in another pouch, crate or bin; pick-ups go Void filter, Pickup filter, pouches
(inventory, then the worn pack, at most `PouchRules.MAX_POUCHES_PER_PICKUP`), vanilla (`PouchRules.ORDER`,
`PackModuleTicker.onPickup` then `Pouches.collect`)), the Tool Roll swap (`ToolRolls.onStartBreaking` from
`ServerPlayerGameModeMixin` on START_DESTROY_BLOCK; `ToolSwapRules` gate: server `toolRollSwapEnabled`, the player's
client opt-out `toolRollAutoSwap` sent as inventory-menu buttons 97 (off) and 96 (on) into session-only `PackRuntime`,
the roll's switch, not using an item, no mob hit for `COMBAT_TICKS`, `SWAP_COOLDOWN`; the held item goes back into the
roll only where the roll accepts it, else a free inventory slot, else no swap), the Crate Dolly (`dolly/Dollies`,
`item/DollyItem`, `content/DollyLoad` in `nerostorage:dolly_load`; pure `DollyRules`; lift saves the block entity with
full metadata, empties it and removes the block without drops, so contents exist once; both ends ask
`ServerPlayer.mayInteract` and Core `ClaimChecks` (NeroSecurity registers there; no NeroSecurity dependency); block tags
`nerostorage:dolly_blacklist` (always wins) and `nerostorage:dolly_allowed` (or any container with
`dollyAllowAnyContainer`); Slowness while a loaded dolly is carried), the Pack Tether (`item/PackTetherItem`, pure
`TetherRules`; `BackSlots.tetherOnDeath` from the `InventoryMixin` HEAD: one tether from the inventory, else the worn
pack, keeps the worn pack; never used when `keepPackOnDeath`; `packTetherEnabled`) and nine player record gates
(`progression/StorageMilestones`, `data/nerostorage/neroland_gates/`, never read for access) with a NeroTrophies pack
(`neroland_trophies/`, the `outfitter` collection). Nothing new is stored.
0.1.0-beta.4 adds shared storage (`shared/`, pure `SharedRules` and `SharedTable`): the Locker (two blocks tall; a
27-slot compartment per player that lives only in the store, never on the block; no automation; the goods of a removed
locker become "loose" and move into the next locker that player opens), the Drop Box and the Supply Cache (owner = the
placer, helpers, visitors with one drop slot or one kit per wait; a block without an owner is claimed by the next player who
opens it; visitors cannot break either). Both are `isPrivate()`: quick stack skips them and an unsided automation query gets
nothing. The second `SavedData`, `nerostorage:shared_storage`, names blocks by an opaque id and never by place; a depositor
is never recorded or named; `sharedStorageRetentionDays`. The owner's settings screen gets names through the clientbound
`SharedPeople`, resolved when it opens, never stored or logged.
0.1.0-beta.5 adds two pack modules. **Battery** (`item/BatteryModuleItem`, `pack/PackBattery`, pure `BatteryRules`; NE in
`nerostorage:battery_charge`): one pass a second drains carried `nerostorage:battery_sources`, takes NeroTech wireless
charge (`compat/nerotech`) and tops up carried energy items through Core's `ItemEnergyLookup`; sources and batteries are
never charged; a docked pack only takes in (`PackBattery.tickDocked`, the station's server ticker). The charge has one
owner: the open pack menu's module items, else the pack's component. **Uplink** (`item/UplinkModuleItem`,
`pack/PackUplink`, pure `UplinkRules`; linked block in `nerostorage:uplink_target`): pick-ups go to a NeroLogistics
network (`compat/nerologistics`) after the pouches; `mayInteract` and Core `ClaimChecks` are asked on linking and on every
deposit; loaded chunks only; exactly what the network took leaves the stack. `compat/<mod>`: a façade behind
`isModLoaded` that turns itself off after a `RuntimeException` or `LinkageError`, plus one bridge class.
It also adds the Bin Linker (`linker/`, pure `LinkerRules`; crates and bins only) and the Item Finder (`finder/`, pure
`FinderRules`): both skip a block that `isPrivate()`.
0.1.0-beta.6 adds two data-only tie-ins, with no Java or manifest dependency on either mod. The **Quartermaster's Store**
for NeroColonies: three blueprint levels under `data/nerostorage/nerocolonies/blueprints/`, generated by
`tools/gen_colony_blueprints.py` (stdlib only; `--check` fails on drift); then run
`python3 ../nerocolonies/tools/check_blueprints.py --mod nerostorage <that blueprints folder>`. Its crates and bins are
placed empty and keep their plot cell on every level; never a camp, a pouch or an upgraded crate (kits only, no recipe).
The **Packed and Ready** NeroQuests chapter (15 quests, `data/nerostorage/neroquests/`): its quests and the building's
names live in `tools/ecosystem_content.py`, which `tools/gen_resources.py` writes; a quest on a gate a server setting
can switch off is never a prerequisite. Edit the Python, never the JSON. `colony/ColonyBlueprintsTest` and
`progression/QuestPackTest` check both. The gallery is unchanged (NeroColonies' own shows the building).
0.1.0-beta.7 adds the optional sibling integrations in `compat/` (init step 5a, `Siblings.start`: `isModLoaded`, then one
bridge class per sibling, off for good on a `RuntimeException` or `LinkageError`): the Oxygen Reservoir Module (Nerospace
`NerospaceSuits`; `PackModules.air` on the pack item, pure `OxygenRules`, `PackModuleTicker.oxygen` every 40 ticks, fills
where Core's `BreathableAir` says so, `oxygenReservoirCapacity`; `PackModuleContainer.save` keeps the stack's live air),
the Shielded Lining Module (NeroPower `CarriedRadiation`; `compat/neropower/CarriedContents` reports what packs, pouches,
crate and bin items hold, and nothing for a lined pack, worn or carried) and packs as saddlebags (NeroCreatures
`Saddlebags`; a `PackSource` over the mount's own stack). Both modules are always registered; their recipes need the item
tags `nerostorage:oxygen_tanks` / `radiation_shielding`, which only the sibling fills, and `PackModuleKind.requiredMod`
keeps them out of the creative tab and the slot hint without it.
0.1.0-beta.3 adds the read-only NeroLink module (`link/`, contract in `USING-NEROLINK.md`): the requester's own worn pack
(online only) and own lost-pack markers; nothing stored, no actions, item type names only (never an anvil name).
0.1.0-beta.2 adds `demo/NeroStorageDemoModule`, the exhibit for Core's Nero Mods Demo world (`>=26.3` only): crates,
bins, a Pack Station and a camp with id 0, so it has no owner and no lock row; its packs and modules come from
`StorageGallery`, so a change there changes the exhibit; check it with `:fabric:26.4.1:captureDemo` (shots in
`fabric/src/gametest/resources/demo_shots.json`, images in `art/demo/`).
0.1.0-beta.5 adds the Bin Linker (`linker/`, pure `storage/LinkerRules`): a face-to-face flood from the linker through
crates and bins, loaded chunks only (`getChunkNow`), capped by `binLinkerMaxMembers` plus 16 per Core Range Module.
Every 4 ticks it compares the containers whose `StorageBlockEntity.revision` changed with its last look and files only
what arrived (`LinkerRules.Rank`, `Source`), at most 512 items a pass, in its own tick and never inside an insert, so a
loader transaction can roll back; a crate someone has open waits. `LinkerGroups` marks a group stale on a change near
it; a slow rescan runs every 100 ticks. The lower position of two linkers works, the other stands by. Containers on
protected ground join only once a player whom `ClaimChecks` allows there opened the screen or placed the block; the
linker saves approved block positions, never a player. It also adds the Item Finder (`finder/Finder` on the server,
`client/finder/` for the screen, the outlines and the notice, pure `storage/FinderRules`): it skips containers the player may not open and
unopened loot, answers only that player and stores nothing.

## Repository layout

| Path | What lives there |
|------|------------------|
| `common/src/main/java/za/co/neroland/nerostorage/` | Loader-agnostic code (vanilla + Core APIs only, no loader imports) |
| `common/src/main/resources/` | Shared assets, lang, mixin config, `pack.mcmeta`, mod-list logo (asset and data JSON is generated by `tools/`; edit the generator) |
| `common/src/main/resources-26.3/` | The 26.3+ recipe-unlock format (`recipes` in the `recipe_unlocked` trigger), written by `tools/gen_resources.py` |
| `common/src/test/java/` | Plain-JVM JUnit 5 tests (the pure `storage` rules, lang keys and assets), run in every NeoForge cell |
| `fabric/`, `forge/`, `neoforge/` | One branch per loader: entry points, `PlatformInfo` implementation, manifest templates |
| `tools/` | `ecj.prefs` (analyzer settings), `gen_logo.py` (family logo), `gen_resources.py` (blockstates, models, item definitions, loot tables, recipes, recipe unlocks, tags, `en_us.json`; stdlib, `--check`), `ecosystem_content.py` (the quest chapter and building names it writes), `gen_colony_blueprints.py` (the NeroColonies building; stdlib, `--check`), `gen_textures.py` (block (station, camp pack and bedroll included), kit, pack (a greyscale body tinted by the dye plus a fixed trim layer) and harness textures and the worn-pack entity texture; Pillow, `--check`), `neroland_style.py` (the shared finishing step for block textures; Pillow, `--check`), the Gradle MCP server |
| `art/` | Logo outputs |
| `wiki/` | Player-facing wiki pages, published to the public GitHub wiki |

Common packages so far:

| Package | What lives there |
|---------|------------------|
| (root) | `NeroStorageCommon`: `MOD_ID`, `LOGGER`, the numbered `init()` |
| `platform` | `PlatformInfo` (loader facts, `preventsRemoteMovement` from the loader's persistent data), `NetworkPlatform` (per-loader payload send) and `Services` (resolved once during init) |
| `network` | `StorageNetwork` (channel `nerostorage:main`, protocol 4, payloads declared once, loaders register them), `StoragePayloads` (clientbound `PackNotice`: notice kind and a count; clientbound `BackState`: entity id, the back-state byte and the worn pack's colour; clientbound `SharedPeople`: the names shown on a Drop Box or Supply Cache owner's settings screen; clientbound `Highlight`: block positions to outline for the player who asked; serverbound `FinderSearch`), `ClientSink` (where clientbound payloads land; common code never touches client classes) |
| `linker` | `BinLinkerBlock` (`lit` while it works), `BinLinkerBlockEntity` (the group, filing, nine intake slots in only, modules), `Member` (one joined container: rank, insert, remove, last look), `KindCounts`, `LinkerGroups` (loaded linkers per level, memory only), `BinLinkerMenu` (buttons 0 on/off, 1 outline) |
| `finder` | `Finder` (the server's search: loaded chunks, radius, permissions, cooldown, one level into carried containers) |
| `client.finder` | `ClientFinder` (search text to item ids, last search, notice), `FinderScreen`, `Highlights` (what is outlined, 15 s, memory only), `HighlightRenderer` (bars through blocks with vanilla's see-through text type) |
| `config` | `NeroStorageConfig` (Core `ConfigSchema`, file `config/nerostorage.properties`: `telemetryEnabled`; server keys `backSlotRequiresHarness`, `keepPackOnDeath`, `magnetEnabled`, `magnetMaxRadius`, `magnetScanInterval`, `oxygenReservoirCapacity`, `batteryCapacity`, `batteryTransferPerTick`, `uplinkEnabled`, `uplinkRange`, `campEnabled`, `campLockDays`, `lostPackRetentionDays`, `sharedStorageRetentionDays`, `toolRollSwapEnabled`, `packTetherEnabled`, `binLinkerMaxMembers`, `itemFinderRadius`, `dollyEnabled`, `dollyAllowAnyContainer`, `linkModuleEnabled`; client-local `toolRollAutoSwap`) |
| `telemetry` | `NeroStorageTelemetry` (opt-out Sentry, NeroStorage's EU DSN), `SentryLogAppender`, `ForeignMixinFailure` |
| `storage` | Pure rules, unit-tested: `CrateTier`, `BinSize`, `CapacityMath`, `BinMath`, `SlotLocks`, `StorageSort`, `SearchFilter`, `QuickStackRules`, `ClickLimiter` (menu-button rate limit), `GalleryRules`, `PackTier` (the four packs: slots, colour, trim), `PackRules` (back slot open, harness use, death drop, the synced byte, slot placement on open), `PackModuleKind`, `PackModuleRules` (slots by tier, one of each NeroStorage module, filter rows), `MagnetMath` (radius, interval, per-scan budget), `FilterRules` (four match modes, allow/deny), `VoidRules` (explicit matches only, never storage items, personal stacks only exactly), `RefillRules` (when a slot ran out, which stack refills it), `CompactRules` (reversible 3x3 then 2x2, batches), `StationRules` (upgrade costs and outcomes, material lang keys), `PackDye` (palette swatches, recolour outcomes), `CampRules` (cells, pitch refusals, access, lock length), `LostPackRules` (retention, sweep cadence, the eight-marker cap), `PouchKind` (the four pouches: slots, tag), `PouchRules` (what a pouch takes, pouches in packs, pick-up order, which pouch), `ToolSwapRules` (when a swap is considered, the better tool, where the held item goes), `DollyRules` (lift and place refusals, Slowness), `TetherRules` (who keeps the worn pack on death), `OxygenRules` (reservoir fill and suit top-up steps) |
| `compat` | `Siblings` (start guarded, one log line on failure), `nerospace` (`NerospaceCompat`, `NerospaceBridge`), `neropower` (`NeroPowerCompat`, `NeroPowerBridge`, `CarriedContents`), `nerocreatures` (`NeroCreaturesCompat`, `NeroCreaturesBridge`); only a `*Bridge` names a sibling type |
| `content` | `CrateContents` and `BinContents` (the item components that carry contents when a block is broken), `StorageComponents`, `Stacks` (also the filter key of a stack: id, mod, components, `c:` tags), `PackModules` (the module component: fitted modules, two filter lists, magnet switch, deny flag, match modes), `PackColour` (a pack's dyed colour, `DyedItemColor` from 1.20.5, a legacy tag below), `DollyLoad` (the block state and block entity data a dolly carries) |
| `blockentity` | `StorageBlockEntity` (shared base: `WorldlyContainer`, Core `SideConfigured`, keep-contents drop from `preRemoveSideEffects` on 1.21.5+, gallery flag), `FreightCrateBlockEntity` (slots + `SlotLocks`), `BulkBinBlockEntity` (count of one item, two-slot automation buffer, Core `UpgradeContainer`, lock, throttled sync) |
| `block` | `StorageBlock` (facing, open through `MenuOpener`, drops its contents item from `onRemove` below 1.21.5), `FreightCrateBlock`, `BulkBinBlock` (use, empty-hand insert, hit to take) |
| `item` | `StorageBlockItem` (contents tooltip, the station's docked pack, no nesting), `CrateUpgradeItem` (the two crate kits; upgrade in place), `PackItem` (use opens, sneak-use wears, sneak-use on a block pitches a camp), `PackHarnessItem` (unlocks the back slot; consumed), `PackModuleItem` (the pack modules; tooltips, the Void Filter warning, `available` = the sibling it needs is installed), `PouchItem` (use opens, sneak-use flips the collect or swap switch), `DollyItem` (sneak-use lifts, use places), `PackTetherItem` |
| `menu` | `MenuOpener` (the only way any NeroStorage GUI is opened), `StorageMenu` (crates and packs: buttons 0-2 sort, 3 quick stack, 16+slot lock; a pack's own inventory slot is fixed), `SlotStore` (a container with slot locks: crates and packs), `StorageActions` (sort and quick stack on the server), `PackMenu` (a pack's menu over `PackContainer` and `PackModuleContainer`), `PackStorageMenu` (a pack's `StorageMenu` with the Modules tab: module slots, ghost filter slots; buttons 100-103 switches, 122 uplink switch, 123 send contents, 104-112 pickup list, 113-121 void list), `BinMenu` (module slots, the show slot, the lock button), `PouchMenu` (a pouch's `StorageMenu`; one menu type per pouch) |
| `command` | `StorageCommands` (the `/nerostorage` root), `StorageGallery` (`gallery` / `gallery clear`: operators, creative, air only, loaded chunks only; blocks flagged, pack and module item displays tagged `nerostorage_gallery`; a station with a docked dyed Field Pack and an ownerless camp; `operators()` is the shared operator check) |
| `pack` | `PackHolder` (what `PlayerMixin` adds to a player), `BackContainer` (the one-slot back container), `BackSlots` (every back-slot decision: wear, open, harness, death drop, respawn copy, save/load, erasure), `BackSlot` (the inventory-menu slot; Core `HintedSlot`), `PackContainer` (a pack's slots, saved to its item on every change; valid only while the very stack stays in its hand or on the back), `PackSource` (main hand, offhand, back, or a shared source such as a docked or pitched pack), `PackModuleSet` (a cached view of the worn pack's modules), `PackModuleContainer` (module slots and the two ghost lists over `pack_modules`), `PackModuleTicker` (magnet, refill, oxygen reservoir, compactor, pick-up routing, notices, the magnet toggle), `PackCompactor` (cached reversible crafting-recipe plans per item), `PackRuntime` (per-player session state), `PackNotices`, `PickupTarget` |
| `pouch` | `PouchContainer` (a pouch's slots over `pouch_contents`, saved on every change; held in hand or inside a worn pack), `Pouches` (pick-up collection and opening), `ToolRolls` (the server-side swap) |
| `dolly` | `Dollies` (lift, place, the Slowness tick) |
| `progression` | `StorageMilestones` (the nine record gates; `record` opens one once, failures go to telemetry without the player) |
| `station` | `PackStationBlock` (`docked` state; use with a pack docks it, empty hand opens), `PackStationBlockEntity` (a `StorageBlockEntity` over the docked pack's slots, side config, keeps the pack on break), `DockedPack` (the pack item and its shared view), `PackStationMenu` (dock, two material slots and a dye slot, returned on close; buttons 0 upgrade, 1 open the docked pack's screen, 2 clear the colour, 10+ swatch) |
| `shared` | `LockerBlock` + `LockerBlockEntity`, `SharedBlock` (Drop Box and Supply Cache) + `SharedBlockEntity` with `DropBoxBlockEntity` and `SupplyCacheBlockEntity`, `SharedTable` (pure rows), `SharedStore` (the `SavedData`), `SharedRecords` (ids, roles, kits, compartments, sweep, erasure with `backupNow`, export; `useDetachedForTest`), `LockerView` (one open compartment), menus `SharedMenu` (storage; button 100 opens the settings), `SharedSettingsMenu`, `DropMenu`, `KitMenu` |
| `camp` | `Camps` (pitch, place, open, pack up, access), `CampPackBlock` + `CampPackBlockEntity` (a plain block entity: no item handler; the pack, the camp id and the gallery flag), `BedrollBlock` (`AbstractBedBlock` from 26.3 with a bed rule that never sets spawn and never destroys; a `BedBlock` with its own sleep path below) |
| `lost` | `PackRecordTable` (pure rows: markers and camp locks, cap, sweep, erase), `PackRecordStore` (the `SavedData`, `nerostorage:pack_records`, through `SavedDataRecovery`), `PackRecords` (death drop, pickup, sweep, erasure with `backupNow`, export; `useDetachedForTest`) |
| `map` | `LostPackMapLayer` (Core map API: the OWNER layer `nerostorage:lost_packs`; registered in init step 5, a failure is logged and skipped) |
| `link` | The `nerostorage` NeroLink module, schema 1, registered last (init step 7) in a try/catch and off with `linkModuleEnabled=false`: `StorageLinkModule`, `StorageLinkSnapshots` (`pack`, `lost_packs`), `StorageLinkEvents` (owner-only `lost_packs`: change and count), the `StorageLinkSource` seam and `ServerStorageLinkSource` (server handle set and cleared by each loader's server started / stopping hook). Bump `SCHEMA_VERSION` on any section shape change |
| `data` | `StorageData` (Core `PlayerDataErasure` eraser and `PlayerDataExport` section for the back slot, the pack record store and the shared storage store) |
| `client.pack` | `PackKeys` (Open Pack and Toggle Pack Magnet keys, client tick), `BackSlotView` (the back slot's well, icons and hint, in the inventory screen and the creative inventory tab), `PackModel` (the worn pack's model and its colour), `PackItemColour` (the pack item tint below 1.21.4, where items have no `dye` tint source), `PackLayer` (the render layer, 1.21.2+), `PackClientSink` (posts `PackNotice` to Core's `NeroNotifications`, applies `BackState` to the player with that entity id) |
| `client.screen` | `StorageScreen` (also the pack Modules tab; Core `UpgradeSlotTooltip` on empty module slots), `BinScreen`, `PackStationScreen`, `Gui` (the flat panel style) |
| `client.render` | `BinRenderer` (the bin face: item and count; culls by range, facing and view cone), `compat` (render-state shims for lines below 1.21.9) |
| `registry` | `ModCreativeTab` (id `nerostorage`, title `itemGroup.nerostorage`, through Core's `RegistrationProvider`), `StorageIds`, `ModBlocks`, `ModItems`, `ModBlockEntities`, `ModMenus`, `ModDataComponents`, `ModTags` (`nerostorage:no_nesting`, which lists every pack; the pouch item tags; `dolly_blacklist` and `dolly_allowed`) |
| `mixin` | See "Mixins" below |

Loader branches add the item handlers (`NeoForgeStorageCapabilities`, `ForgeStorageCapabilities`, Fabric
`ItemStorage.SIDED` in `NeroStorageFabric`) and the client wiring (`NeoForgeStorageClient`, `ForgeStorageClient` +
`ForgeClientRegistries`, `NeroStorageFabricClient`: screens for `ModMenus.storageScreens()`, the pack keys and their
client tick) and the payload registration (`NeoForgeStorageNetwork`, `ForgeStorageNetwork`, `FabricStorageNetwork`,
each with a `META-INF/services` entry for `NetworkPlatform`).

## Mixins

All in `nerostorage-common.mixins.json` (common), the same on every loader; no access transformer or widener entries.
Where a target differs on an older line, the mixin carries a `//?` block.

| Mixin | Side | Target | Why |
|-------|------|--------|-----|
| `mixin.PlayerMixin` | both | `Player`: implements `PackHolder` (the back-state byte is a plain field, never synced entity data); `addAdditionalSaveData` / `readAdditionalSaveData` TAIL (`ValueOutput` / `ValueInput` from 1.21.6, `CompoundTag` below, wrapped in Core's compat value classes) | Holds the back slot and the unlock flag, saves them with the player, and holds the back-state byte (worn tier, unlocked) that `BackState` carries to every client that sees the player. |
| `mixin.ServerEntityMixin` | both (server logic) | `ServerEntity.addPairing(ServerPlayer)` TAIL; shadows the private `entity` | When a player starts seeing another player, sends the viewer that player's back-state byte (when not 0). |
| `mixin.ServerGamePacketListenerImplMixin` | both (server logic) | `ServerGamePacketListenerImpl.handleSetCreativeModeSlot` HEAD, cancellable; shadows `player` | Vanilla accepts creative slot edits only for menu indexes 1-45; on the server thread a packet for the back slot goes to `BackSlots.setFromCreative` (instabuild, `mayPlace`, one item) instead. |
| `mixin.ServerPlayerMixin` | both (server logic) | `ServerPlayer.restoreFrom(ServerPlayer, boolean)` TAIL; `ServerPlayer.tick()` TAIL | Respawn and the End exit move the worn pack (when kept) and the unlock flag to the new player. The tick sends the player's own client its back-state byte when it or the level changed since the last send, then runs the worn pack's modules (`PackModuleTicker.tick`; a reference compare when nothing is fitted) and the dolly's Slowness (`Dollies.tick`). |
| `mixin.ServerPlayerGameModeMixin` | both (server logic) | `ServerPlayerGameMode.handleBlockBreakAction(BlockPos, Action, Direction, int, int)` HEAD; shadows `player` | On START_DESTROY_BLOCK, lets a Tool Roll swap the right tool into the hand before the break starts (`ToolRolls.onStartBreaking`). |
| `mixin.ItemEntityMixin` | both (server logic) | `ItemEntity`: implements `PickupTarget` (shadows the private `target`); `playerTouch(Player)` HEAD, cancellable | Routes a pick-up through the worn pack's Void Filter, then its Pickup Filter, before vanilla; leaves vanilla alone otherwise. A lost pack's marker id is taken off the stack first; once the item is gone (picked up whole) the marker is cleared, otherwise the id goes back on (also at a TAIL inject). |
| `mixin.BaseContainerBlockEntityAccessor` | both | `BaseContainerBlockEntity.lockKey` | The Item Finder asks a container's lock without playing the locked sound. |
| `mixin.RandomizableContainerBlockEntityAccessor` | both | `RandomizableContainerBlockEntity.lootTable` | Below 1.20.4: whether a loot container was opened yet. |
| `mixin.InventoryMixin` | both (server logic) | `Inventory.dropAll()` HEAD and TAIL | Called only when keepInventory is off. HEAD uses a Pack Tether first (`BackSlots.tetherOnDeath`, before the inventory drops); TAIL drops the worn pack as one item, unless kept by `keepPackOnDeath` or a tether, and records its lost-pack marker. |
| `mixin.InventoryMenuMixin` | both | `InventoryMenu.<init>` TAIL; overrides `clickMenuButton` | Adds the back slot (index 46) at 77, 44; button 99 (rate-limited, server only) opens the worn pack; button 98 toggles the worn pack's magnet; buttons 97 and 96 carry the player's Tool Roll opt-out (off, on). Shift-click never targets the back slot. |
| `mixin.client.AbstractContainerScreenAccessor` | client | `AbstractContainerScreen.leftPos` / `topPos` | Where to draw the back slot. |
| `mixin.client.CreativeModeInventoryScreenMixin` | client | `CreativeModeInventoryScreen`: `@ModifyArg` x/y of the `SlotWrapper(Slot, int, int, int)` built in `showTab` (26.4) / `selectTab` (below); background and render like `InventoryScreenMixin` | Puts the back slot in the creative inventory tab at 127, 20 (right of the armour) and draws its well and hint. |
| `mixin.client.InventoryScreenMixin` | client | `InventoryScreen` background and render (`extractBackground` / `extractRenderState` on 26.x, with the 26.1-26.3 four-argument forms; `renderBg` / `render` below) | Draws the back slot's well, padlock or pack outline, and its hint. |
| `mixin.client.LevelRendererMixin` | client | `LevelRenderer.submitFeatures` HEAD (26.2+), `submitBlockEntities` HEAD (1.21.9+), `renderBlockEntities` HEAD (1.21.2+, two injections in one `@Group`: Forge has one more parameter), `renderLevel` at `popPush("blockentities")` below | Draws the outlines of the Item Finder and the Bin Linker. |
| `mixin.client.LivingEntityRendererInvoker` | client | `LivingEntityRenderer.addLayer` (invoker) | Adds the pack layer. |
| `mixin.client.PlayerRendererMixin` | client | `AvatarRenderer.<init>` (1.21.9+) / `PlayerRenderer.<init>` TAIL | Adds `PackLayer` on 1.21.2+; does nothing below. |

## Build

Stonecutter produces 60 cells, the same matrix as Neroland Core: Fabric on every `mc_versions` line (1.20 through
1.20.6, 1.21.1, 1.21.3, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4), Forge on all
but 1.20.5 (no Forge release exists for it), and NeoForge from 1.20.2. Source is written for 26.x (26.4 is the main target, `stonecutter active "26.4"`); older lines use `//?` blocks,
`legacyRenames` in `stonecutter.gradle.kts` or `common/src/main/resources-<mc>` overlays. Java 25 for 26.x, Java 21
bytecode for 1.20.5-1.21.x, Java 17 for 1.20-1.20.4.

Every build script is Kotlin DSL: `settings.gradle.kts`, `stonecutter.gradle.kts` (the real root script; there is no
root `build.gradle.kts`) and each loader's `build.gradle.kts`, which is the central script for all of its nodes.

The scripts apply the `za.co.neroland.*` convention plugins from
[neroland-gradle](https://github.com/Neroland/neroland-gradle) (`settings`, `controller`, `neoforge`, `forge`, `fabric`)
and hold only what this mod does differently, through the `neroland { }` extension. Change shared build behaviour in
neroland-gradle, not here; plugin and loader-tool versions are pinned there.

Never run a plain `build`: the root `:fabric`, `:forge` and `:neoforge` projects are vestigial containers. Build
the cells explicitly, 26.x first, then 1.21.11 down to 1.21.1:

```text
./gradlew :neoforge:26.4:build :fabric:26.4:build :forge:26.4:build \
          :neoforge:26.3:build :fabric:26.3:build :forge:26.3:build ...
./gradlew :fabric:26.4:ecjCheck
```

All 60 cells must build and `:fabric:26.4:ecjCheck` must pass at every gate. `ecjCheck` runs the Eclipse
analyzer with `tools/ecj.prefs` (the same settings VS Code uses) and fails only on errors. Any unit tests in
`common/src/test/java` run as part of every NeoForge cell build.

Neroland Core is resolved from `mavenLocal()` or GitHub Packages; see [USING-CORE.md](USING-CORE.md).

## Ground rules

- **POPIA/GDPR.** Player data is the back slot (unlock flag and worn pack) in the player's own save, and the pack
  record store (`nerostorage:pack_records`: lost-pack markers with owner, dimension, position and time, 7 days by
  default; camp locks with owner and time, 30 days by default) and the shared storage store
  (`nerostorage:shared_storage`: owners and helpers of a Drop Box or Supply Cache, kit waits and locker compartments with
  their items, 365 days without use by default), all erased and exported through `data/StorageData`
  (`backupNow` after erasing; `StorageDataErasureTest` runs Core's `ErasureConformance`). Crates, bins, the station,
  camps and packs hold items only; the gallery flag and camp ids are world data. A new store needs an owner decision
  and lands with its erasure, export, retention and `PRIVACY.md` entry in the same change. Logs, telemetry, alerts and pushes
  carry no personal data: no UUIDs, names, coordinates or free text. A pack's position is location data: shown only to
  its owner.
- **Neroland Core is the only hard dependency.** No sibling mod in any manifest and no reflection into a
  sibling. Siblings are reached through Core's APIs and buses, optional tags (`"required": false`) and their
  public APIs (NeroLogistics `insertIntoNetwork`, NeroTech `WirelessCharging`, NeroSecurity `SecurityAccess`)
  behind `isModLoaded` plus a `compat/*` façade guarded against `LinkageError`.
- **Server-authoritative everything.** Inventories, pack contents, upgrades and ownership resolve on the server.
  Never use nearest-player lookups for ownership or recipients. Every client-to-server payload is validated against
  the sender and rate-limited.
- **Upgrades are Core's first.** Speed, Efficiency, Range and Capacity are Core's modules (`UpgradeModules.CLASSIFIER`,
  `HintedSlot` hints); NeroStorage registers only modules Core lacks, and never re-registers a Core module id.
- **English only for new text**, and every string lives in the lang file. No datagen: JSON is hand-authored or
  produced by Python tools in `tools/`.

## Conventions

- **Core floor is derived, never hardcoded.** `nerolandcore_version_range: "[${nerolandcoreVersion},2.0)"` in
  the NeoForge and Forge builds, `">=${nerolandcore_version} <2.0.0"` in `fabric.mod.json`. Pin
  `nerolandcore_version` to a tagged Core release.
- **Every `SavedData` goes through Core's `SavedDataRecovery`.** A corrupt `.dat` must never become a repeating
  crash. Use Core's guard, never a local copy.
- **Player data routes through Core's `PlayerDataErasure`** (POPIA/GDPR): minimise it, set retention limits,
  support export, erasure and opt-out.
- **Own network channel `nerostorage:main`** (`network/StorageNetwork`); never add to Core's network registry. It
  carries four clientbound payloads (`PackNotice`, `BackState`, `SharedPeople`, `Highlight`) and one serverbound (`FinderSearch`:
  bounded, needs a finder in the sender's hand, on the item's cooldown). Every other screen and key sends vanilla menu
  buttons, checked against the open menu and `ClickLimiter`.
- **Platform seam.** Loader facts come from `Services.PLATFORM`, resolved during init and never lazily on a tick
  path.
- **Numbered init.** `NeroStorageCommon.init()` runs fixed, numbered steps; new work fills the reserved slot.
- **One `MenuOpener` for every GUI** once screens arrive. Never call `Player#openMenu` directly.
- **Block-entity renderers cull by distance and frustum** and never return a blanket `true` from `shouldRender`.
- **Block textures go through `tools/neroland_style.py`** (`save_block`; `--check` fails on an unfinished one), which
  `tools/gen_textures.py` calls. It keeps every pixel's colour and only changes shading; natural blocks are skipped by
  name. Never run a hue change over a block. The file is the same in every Neroland mod: do not edit it here.
- **Item highlight tags** (`neroland:highlight/*`) on every item.
- **Gallery.** The operator-only `/nerostorage gallery` (and `clear`) in `command/StorageGallery` shows every block (a docked station and a camp included);
  update it in the same change as every later block, item or pack feature.
- **Config through Core's `ConfigSchema`** (`config/nerostorage.properties`).
- **Opt-out Sentry telemetry** with no personal data. The DSN is a compile-time constant in
  `NeroStorageTelemetry` (the NeroStorage EU project). Keep the placeholder guard so a fork that blanks the DSN
  stays silent.
- **`publish.yml` rules.** Direct-curl CurseForge upload with `max-parallel: 1` and the 4-attempt 5xx retry
  loop. The CurseForge project id is the `CURSEFORGE_PROJECT_ID` secret (project 1872110). No automatic
  dependency-update workflow.
- **Own creative tab** (`registry/ModCreativeTab`, id `nerostorage`, title `itemGroup.nerostorage`). Never add
  items to Core's tab.
- **Never commit, tag or push.** Leave version control to the owner.
- **The wiki is public.** Everything under `wiki/` is published as is; keep private planning material out of it
  and out of the repository. `wiki.yml` runs a guard that fails on such references.
- **`CLAUDE.md` and `AGENTS.md` stay byte-identical.** Update `wiki/`, `CHANGELOG.md` and `PRIVACY.md` in the
  same change as the feature.

## Translation workflow

English is the source language for new and changed text. Community translations are intended to be contributed through Weblate; other-language translations are not required when implementing a feature. Preserve existing translations. This supersedes older instructions that require translating every change.

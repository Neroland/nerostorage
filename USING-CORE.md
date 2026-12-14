# Using Neroland Core

NeroStorage hard-depends on **Neroland Core** and on nothing else. Milestones from the other Nero mods reach
NeroStorage only through Core's APIs and event buses, plus the optional sibling APIs listed in the design (always behind `isModLoaded` and a `compat/*` façade).

## Version pin and floor

`nerolandcore_version` in `gradle.properties` (currently **1.35.1**) is the Core version NeroStorage compiles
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
| `upgrade.HintedSlot`, `UpgradeHints` | The hover hint on an empty bin module slot |
| `protection.ClaimChecks` | Opening, inserting, taking, quick stack and crate kits respect claimed ground |
| `registry.ModItems.CAPACITY_MODULE` | The gallery's sample Large Bulk Bin |

On lines below 1.21.6 the block entities save through Core's `ValueInput` / `ValueOutput` compatibility classes
(a build-time rename).

NeroStorage registers no upgrade module of its own (the bins use Core's Capacity Module), adds nothing to Core's
creative tab and nothing to Core's network channel. It stores no saved data and no player data yet, so
`data.PlayerDataErasure` and `data.SavedDataRecovery` are not used; they arrive with the first store.

# NeroStorage — agent guide

> Distribution: uploads go to CurseForge and GitHub Releases only. Do not add references to any other mod-hosting platform.

NeroStorage is the storage and backpack mod of the Neroland mod family, built on **Neroland Core**. It adds base
storage (Freight Crates, the Bulk Bin, the Pack Station) and field packs worn in their own back slot, with upgrades that
use Core's shared modules and tie-ins to the other Nero mods through their public APIs. It never duplicates a sibling:
networked storage, cells and terminals are NeroLogistics', the single-type bulk vault is NeroTech's Singularity Vault,
plain chests, tanks and trash cans are Core's, the lockable chest is NeroSecurity's Secure Chest.

**Status: 0.0.1-alpha.1** (`mod_version`; Core pin 1.35.1): the empty scaffold. One entry class per loader, common
init, the creative tab, config and opt-out telemetry. No blocks, items, payloads or saved data yet.

## Repository layout

| Path | What lives there |
|------|------------------|
| `common/src/main/java/za/co/neroland/nerostorage/` | Loader-agnostic code (vanilla + Core APIs only, no loader imports) |
| `common/src/main/resources/` | Shared assets, lang, mixin config, `pack.mcmeta`, mod-list logo |
| `fabric/`, `forge/`, `neoforge/` | One branch per loader: entry points, `PlatformInfo` implementation, manifest templates |
| `tools/` | `ecj.prefs` (analyzer settings), `gen_logo.py` (family logo), the Gradle MCP server |
| `art/` | Logo outputs |
| `wiki/` | Player-facing wiki pages, published to the public GitHub wiki |

Common packages so far:

| Package | What lives there |
|---------|------------------|
| (root) | `NeroStorageCommon`: `MOD_ID`, `LOGGER`, the numbered `init()` |
| `platform` | `PlatformInfo` (loader facts) and `Services` (resolved once during init) |
| `config` | `NeroStorageConfig` (Core `ConfigSchema`, file `config/nerostorage.properties`; only `telemetryEnabled` so far) |
| `telemetry` | `NeroStorageTelemetry` (opt-out Sentry, placeholder DSN), `SentryLogAppender`, `ForeignMixinFailure` |
| `menu` | `MenuOpener`: the only way any NeroStorage GUI is opened |
| `registry` | `ModCreativeTab` (id `nerostorage`, title `itemGroup.nerostorage`, through Core's `RegistrationProvider`) |

## Build

Stonecutter produces 57 cells, the same matrix as Neroland Core: Fabric on every `mc_versions` line (1.20 through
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

All 57 cells must build and `:fabric:26.4:ecjCheck` must pass at every gate. `ecjCheck` runs the Eclipse
analyzer with `tools/ecj.prefs` (the same settings VS Code uses) and fails only on errors. Any unit tests in
`common/src/test/java` run as part of every NeoForge cell build.

Neroland Core is resolved from `mavenLocal()` or GitHub Packages; see [USING-CORE.md](USING-CORE.md).

## Ground rules

- **POPIA/GDPR.** The mod stores no player data yet. The first store (a pack's owner, the lost-pack marker) lands
  with its erasure, export, retention and `PRIVACY.md` entry in the same change. Logs, telemetry, alerts and pushes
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
- **Own network channel `nerostorage:main`** when payloads arrive (phase 1); never add to Core's network registry.
- **Platform seam.** Loader facts come from `Services.PLATFORM`, resolved during init and never lazily on a tick
  path.
- **Numbered init.** `NeroStorageCommon.init()` runs fixed, numbered steps; new work fills the reserved slot.
- **One `MenuOpener` for every GUI** once screens arrive. Never call `Player#openMenu` directly.
- **Block-entity renderers cull by distance and frustum** and never return a blanket `true` from `shouldRender`.
- **Item highlight tags** (`neroland:highlight/*`) on every item.
- **Gallery.** When the first block or item arrives, add an operator-only `/nerostorage gallery` (and `clear`), and
  update it in the same change as every later block, item or pack feature.
- **Config through Core's `ConfigSchema`** (`config/nerostorage.properties`).
- **Opt-out Sentry telemetry** with no personal data. The DSN is a compile-time constant in
  `NeroStorageTelemetry`; it is still the placeholder, so the build sends nothing. Keep the placeholder guard so
  a fork stays silent.
- **`publish.yml` rules.** Direct-curl CurseForge upload with `max-parallel: 1` and the 4-attempt 5xx retry
  loop. The CurseForge project id is the `CURSEFORGE_PROJECT_ID` secret (not created yet). No automatic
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

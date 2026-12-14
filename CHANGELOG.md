# Changelog

All notable changes to NeroStorage are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses
[Semantic Versioning](https://semver.org/).

## [Unreleased]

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

### Changed

- Build: Gradle 9.9.4 and the Neroland convention plugins 0.5.0 (Stonecutter 0.10.1, Fabric Loom 1.20.2,
  ForgeGradle 7.0.42).
- Dependencies: NeoForge 26.4.0.31-beta, Fabric API 0.155.5+26.1.2, 0.161.2+26.2, 0.169.4+26.3 and 0.169.4+26.4,
  Sentry 8.68.0.
- CI: every GitHub Action now follows its latest major tag.

## [0.0.1-alpha.1] - 2026-12-13

### Added

- The NeroStorage project: one entry point per loader (NeoForge, Forge, Fabric), the numbered common init, the
  NeroStorage creative tab, `config/nerostorage.properties` and anonymous, opt-out crash reporting (Sentry, EU servers).
- Builds for Minecraft 1.20 through 26.4: Fabric on every line, NeoForge from 1.20.2 and Forge on every line but
  1.20.5. 26.4 is the main target.
- Requires Neroland Core 1.35.1.
- The NeroStorage logo, the wiki home page and the store page text.

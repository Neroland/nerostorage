# NeroStorage

![NeroStorage](art/logo/nerostorage_logo_400.png)

NeroStorage is the storage and backpack mod of the Neroland mod family, built on **Neroland Core**. It adds
crates, bins and lockers for the base, and field packs for the road that work with the other Nero mods: Core's
upgrade modules, NeroLogistics networks, NeroTech wireless charging, NeroSecurity access and more.

**Status: 0.1.0,** the first full release. It has the storage core (Freight Crates, Bulk Bins and the storage screen), shared storage (Locker, Drop Box, Supply Cache), the Bin Linker and Item Finder, packs, the back slot,
pack modules, the Pack Station, camps, lost-pack markers, pouches, the Crate Dolly, the Pack Tether and record gates with
trophies.

## In this version

- **Freight Crates** in three tiers (27, 54 and 81 slots), upgraded in place with crate kits.
- **Bulk Bins** in three sizes (32, 128 and 512 stacks of one item) that show their item and count on the front and
  take Neroland Core's Capacity Modules.
- **Shared storage:** a **Locker** with a private compartment for every player, a **Drop Box** that anyone can put items
  in and only its owner can empty, and a **Supply Cache** that gives each player one kit at a time.
- **The Bin Linker** joins touching crates and bins and files new items with the ones that already hold them.
- **The Item Finder** outlines, through walls, the nearby containers that hold what you name.
- **The storage screen:** search, sorting, slot locks and quick stack to nearby storage.
- Crates and bins keep their contents when broken, take side settings from Core's Configurator and work with hoppers,
  pipes and other mods' item transport on every loader.
- **Packs** in four tiers (Satchel 18, Field Pack 27, Expedition Pack 45 and Void Pack 63 slots), opened from your
  hand in the storage screen and upgraded on the smithing table with their contents kept.
- **The back slot:** wear one pack on your back, open it with a key (B by default), unlocked with a Pack Harness.
- **Pack modules** for a worn pack: a magnet, pickup and void filters, refill, a compactor, a battery that charges what
  you carry and an uplink into a NeroLogistics network, plus Neroland Core's Range and Speed Modules.
- **Better with other Nero mods, none of them required:** with Nerospace a pack carries air for your space suit, with
  NeroPower a lined pack keeps radiation in, and with NeroCreatures any pack hangs on your mount as a saddlebag.
- **The Pack Station:** dock a pack to upgrade it, dye it in Neroland Core's palette or fit its modules, with its
  contents kept; hoppers and pipes fill and empty the docked pack.
- **Camps:** set a pack down with a bedroll to sleep through the night away from home, without moving your spawn
  point.
- **Lost-pack markers:** when your worn pack drops on death, its place shows on any map mod that draws Neroland Core's
  map layers, for you alone, until it is picked up.
- **A demo exhibit:** Singleplayer, Nero Mods Demo opens a world with everything stocked and ready to try (Minecraft
  26.3 and newer).
- **Pouches:** the Ore, Seed and Charge Pouches collect what they accept as you pick it up, and the **Tool Roll**
  hands you the right tool when you start digging. Each takes a datapack-editable item tag, and pouches fit in a pack.
- **The Crate Dolly:** lift a full container with everything in it and set it down elsewhere, within claim rules.
- **The Pack Tether:** a charm that keeps your worn pack on your back through a death.
- **Record gates and trophies** for quest packs and NeroTrophies; they never lock anything.
- **NeroLink app support:** see your worn pack and your lost-pack markers on your phone, on a server with NeroLink.
- **The Quartermaster's Store:** with NeroColonies, a colony can build a three-level store with crates, bins and a
  Pack Station, and train a Quartermaster in it.
- **Packed and Ready:** with NeroQuests, a chapter of 15 quests that leads from the first crate to the Void Pack.
- `/nerostorage gallery` shows every block, pack, module, pouch and the dolly, a docked pack and a camp in a creative
  world.

See the [wiki](https://github.com/Neroland/nerostorage/wiki) for how each one works.

## Planned

- **More for packs:** a beacon that leads you back to a lost pack.
- **More modules:** a feeder, and Core's modules on more of NeroStorage's storage.

## Requirements

- Minecraft 1.20 to 26.4.1 on NeoForge (1.20.2 and later), Forge (all but 1.20.5) or Fabric with Fabric API.
- **Neroland Core** 1.38.2 or later. No other mod is required.

## Privacy

NeroStorage keeps the back slot (whether it is unlocked, and the pack worn in it) in the player's own save, and in one
server store the player's lost-pack markers (7 days by default) and camp locks (30 days by default). A second store holds who
owns a Drop Box or Supply Cache, whom they let in, kit waits and locker contents (365 days without use by default). All of it is
exported and erased through Neroland Core. Crash reporting is anonymous and opt-out; see [PRIVACY.md](PRIVACY.md).

## Links

- [Wiki](https://github.com/Neroland/nerostorage/wiki)
- [Changelog](CHANGELOG.md)
- [Using Neroland Core](USING-CORE.md)

## License

All rights reserved; modpacks are allowed. See [LICENSE](LICENSE).

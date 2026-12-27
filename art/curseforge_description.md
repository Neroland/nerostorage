# NeroStorage

**Pick up a full chest and walk off with everything still inside.** NeroStorage is a Minecraft storage crates and backpacks mod with crates that keep their contents, bins that swallow 512 stacks, and packs you wear on your back.

![Freight Crates in three sizes with metal trim, stacked side by side](https://raw.githubusercontent.com/Neroland/nerostorage/main/art/gallery/nerostorage_gallery_02_freight_crates.png)

Moving base should not mean twenty trips with a full inventory. Break the crate, carry it, put it down, done. And when you head out, your pack picks things up, throws out the junk and even becomes your camp for the night.

## Why you'll want it

- 📦 **Crates you can move.** Freight Crates hold 27, 54 or 81 stacks and keep them when broken. Upgrade kits make them bigger without emptying them.
- 🎒 **A backpack with its own slot.** Four packs carry from 18 up to 63 stacks. Wear one, press B, and your armour slots stay free.
- 🧲 **A pack that works for you.** Add modules to pull in nearby items, bin the rubble, refill your hand or squash nuggets into ingots. A battery keeps the energy items you carry charged, and with NeroLogistics an uplink sends what you pick up straight into your storage network.
- 🪨 **One bin, all the cobble.** A Bulk Bin holds up to 512 stacks of a single item and shows the item and count on its face.
- 👝 **Pouches that sort for you.** Ore, Seed and Charge Pouches collect what belongs in them, and the Tool Roll puts the right tool in your hand when you start digging.
- 🛒 **Move other storage too.** The Crate Dolly lifts a full chest, barrel or bin with everything in it.
- 🔐 **Made for servers.** One Locker gives every player a private compartment. A Drop Box takes deliveries only you can open, and a Supply Cache hands each newcomer one kit.
- ⛺ **Camp anywhere.** Set your pack down and it unfolds into a camp with a bedroll. Skip the night without losing your home spawn.
- 🔎 **Never dig through slots.** Search, sort, lock slots, and send matching items to nearby crates with one click.
- 🔗 **A wall of storage that sorts itself.** A Bin Linker joins touching crates and bins, and new items go to the one that already holds them.
- 👀 **"Where did I put that?"** Name an item in the Item Finder and the containers around you that hold it light up through the walls.

![Four coloured packs displayed with their pack modules](https://raw.githubusercontent.com/Neroland/nerostorage/main/art/gallery/nerostorage_gallery_06_packs_and_modules.png)

## Your first hour

1. Craft a **Freight Crate**: a chest in the middle, planks on the sides and iron ingots in the corners.
2. Make a **Small Bulk Bin** from a barrel, planks and iron for all that cobblestone.
3. Stitch a **Satchel** from leather and string.
4. Craft a **Pack Harness** from string, leather and an iron ingot, and use it once to unlock your back slot. Wear the Satchel and press **B**.
5. When it gets dark, sneak and use the pack on the ground to make camp.

## Even better together

All of these are optional:

- **[NeroMaps](https://www.curseforge.com/minecraft/mc-mods/neromaps)** marks where you dropped your pack when you died, on your own map only.
- **[NeroEvents](https://www.curseforge.com/minecraft/mc-mods/neroevents)** brings supply drops and wrecks that can carry Nero Alloy and Starsteel for bigger crates, bins and packs.
- **[NeroRuins](https://www.curseforge.com/minecraft/mc-mods/neroruins)** hides more of those upgrade materials in its vaults.
- **[NeroColonies](https://www.curseforge.com/minecraft/mc-mods/nerocolonies)** lets your colony build the Quartermaster's Store, a storehouse with crates, bins and a Pack Station.
- **[NeroQuests](https://www.curseforge.com/minecraft/mc-mods/neroquests)** adds Packed and Ready, 15 quests from your first crate to the Void Pack.
- **[NeroTrophies](https://www.curseforge.com/minecraft/mc-mods/nerotrophies)** adds the Outfitter, a trophy collection for your pack milestones.
- **[Nerospace](https://www.curseforge.com/minecraft/mc-mods/nerospace)** is a source of Void Crystal for the biggest pack, and lets a pack carry spare air for your space suit.
- **[NeroPower](https://www.curseforge.com/minecraft/mc-mods/neropower)** makes nuclear fuel dangerous to carry. A Shielded Lining keeps the radiation inside your pack.
- **[NeroCreatures](https://www.curseforge.com/minecraft/mc-mods/nerocreatures)** gives you mounts, and your pack hangs on them as a saddlebag.

## Good to know

- **Moving to a newer Minecraft version** keeps what is in your crates, bins, packs and lockers. Back up your world first, as always.
- **Minecraft 1.20 to 26.4.1** on NeoForge (1.20.2 and up), Forge (every version except 1.20.5) and Fabric.
- **Required:** [Neroland Core](https://www.curseforge.com/minecraft/mc-mods/neroland-core), plus Fabric API on Fabric.
- **Bigger tiers need another mod.** The first crate, bin and pack, the pouches and the Tool Roll use only Minecraft items. Upgrades, the Pack Station, pack modules, shared storage, the Crate Dolly and the Pack Tether use Nero Alloy and other Neroland materials, which have no recipe from scratch in Neroland Core. NeroEvents and Nerospace are both good sources.
- **Lost packs do not despawn** when you die and drop them. Carry a Pack Tether and the pack stays on your back instead; each one works once.
- **Seeing packs on players' backs** needs Minecraft 1.21.2 or newer. The packs themselves work everywhere.
- **Multiplayer:** install it on the server and every client. Hoppers can fill and empty crates and bins.
- **See it working:** creative operators can run `/nerostorage gallery`.
- **Modpacks are welcome.** No need to ask, just credit "NeroStorage by Neroland" and link this page and the [GitHub repository](https://github.com/Neroland/nerostorage).

## Links

- [NeroStorage on nerolandmc.net](https://nerolandmc.net/mods/nerostorage/)
- [Wiki](https://github.com/Neroland/nerostorage/wiki)
- [Discord](https://discord.gg/ArPXvYUzJG)
- [Issues](https://github.com/Neroland/nerostorage/issues)
- [Changelog](https://github.com/Neroland/nerostorage/blob/main/CHANGELOG.md)
- [NeroLink app](https://nerolandmc.net/nerolink/): the companion app for the Nero mods. On a server with NeroLink it can show your worn pack and where you lost one.

**Privacy:** NeroStorage sends anonymous crash reports: the error, mod, game, loader, Java and system versions, and the ids and versions of other mods, never your name, IP or position. Turn them off with `telemetryEnabled=false` in `config/nerostorage.properties`. Your worn pack is saved with your player. The server also keeps where and when you lost a pack (7 days by default, shown only to you), who owns a camp (30 days by default), and who owns shared storage, their kit waits and locker items (365 days without use by default). `/neroland data eraseme` erases those records, including what is in your lockers; the pack itself stays with you, like the rest of your inventory. Details: [PRIVACY.md](https://github.com/Neroland/nerostorage/blob/main/PRIVACY.md).

*Created by Neroland. The project logo was made with the help of AI image tools; in-game art is generated by the project's own tooling and refined by hand.*

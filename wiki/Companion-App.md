# Companion App

The NeroLink app can show you your pack while you are away from your computer. The server needs the
[NeroLink](https://nerolandmc.net/nerolink/) mod next to NeroStorage 0.1.0-beta.3 or later, and your phone needs an app
version with the Backpack screen, paired with that server.

![The Backpack screen: an Expedition Pack with 20 of 45 slots used, its modules, the magnet and a list of items](https://raw.githubusercontent.com/Neroland/nerostorage/main/art/app/nerostorage_app_backpack.png)

## Your pack

While you are in the game, the app shows the pack in your [back slot](Back-Slot.md):

- its tier and colour, and how many slots are used,
- what is in it, with a search,
- each [pouch](Pouches.md) inside it and what the pouch holds,
- its [modules](Pack-Modules.md) and whether the magnet is on.

A pack in your inventory, in a [Pack Station](Pack-Station.md) or set down as a [camp](Camp.md) is not shown. When you
leave the game the server can no longer read your back slot, so the app cannot refresh it until you are back.

## Lost packs

If your worn pack drops when you die, the app shows where it fell and how long the marker stays, even when you are not
in the game. It is the same marker your map shows. It goes away when somebody picks the pack up or after
`lostPackRetentionDays`.

## Privacy and settings

- You see only your own pack and your own markers. Nobody else can see them through the app.
- The app only looks: it cannot move, take or change anything.
- NeroStorage stores nothing extra for it.
- A server owner can switch it off with `linkModuleEnabled=false` in `config/nerostorage.properties`, then a restart.

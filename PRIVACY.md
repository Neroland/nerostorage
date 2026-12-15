# NeroStorage privacy notice

NeroStorage follows the Neroland family's privacy rules (POPIA and GDPR): store as little as possible, keep it no
longer than needed, and let every player export, erase and opt out.

## What NeroStorage stores

Freight Crates and Bulk Bins hold items, their side settings and (for a bin) its lock and modules; none of it names
who placed, opened or used them. Packs hold items, slot locks and their modules (with the filter lists and switches),
never an owner. NeroStorage keeps no saved data of its own, and its screens and keys send only menu button presses,
which are not stored.

Pack modules keep a little state in memory for a player while they are online (the pack being worked on, the hotbar
slot being watched for a refill, how many items were just voided, when the last notice was shown). None of it is
written to disk or logged, it ends when the player leaves, and erasure clears it at once. The notices a module shows
go only to the player whose pack it is, and carry a notice kind and a count, nothing else.

The one thing NeroStorage keeps per player is the **back slot**:

- whether the player has unlocked it with a Pack Harness (one yes/no flag), and
- the pack worn in it (an item, like any inventory item).

Both are written into the player's own save file (`playerdata`), next to the vanilla inventory, and kept for as long
as the server keeps that file. Other players' clients learn only the worn pack's tier and whether the slot is
unlocked, so they can draw the pack on the player; nothing else is sent. No UUID, name or position is involved.

- **Export:** Neroland Core's player data export includes a `nerostorage` section with the unlock flag and the worn
  pack's tier, for a player who is online when the export runs (the data lives in their save, which is read while
  they are online).
- **Erasure:** Neroland Core's player data erasure locks the back slot again for an online player. The worn pack is
  an item and, like the rest of the inventory, is left where it is. For an offline player the flag stays in their
  save file, which the server operator removes with the rest of that player's data.

NeroStorage's logs never contain a UUID, a player name, a position or free text.

## Crash reports (telemetry)

NeroStorage sends anonymous crash reports about its own errors to Sentry (EU servers):

- It is on by default and you can turn it off: set `telemetryEnabled=false` in `config/nerostorage.properties`
  (takes effect on restart). This setting is yours; a server cannot change it.
- A report holds the stack trace, the NeroStorage, Minecraft, loader, operating system and Java versions, and
  the ids and versions of your other installed mods.
- It never holds your IP address, username, UUID, position, world data or chat. File paths are scrubbed of your
  account name. Only errors from NeroStorage code are sent, at most ten per session.
- NeroStorage reports through its own Sentry client, separate from every other mod's, so no other mod can
  silence it or receive its reports.

## Contact

Questions or requests: <info@neroland.co.za>, or open an issue at <https://github.com/Neroland/nerostorage/issues>.

# NeroStorage privacy notice

NeroStorage follows the Neroland family's privacy rules (POPIA and GDPR): store as little as possible, keep it no
longer than needed, and let every player export, erase and opt out.

## What NeroStorage stores

Nothing about players. Freight Crates and Bulk Bins hold items, their side settings and (for a bin) its lock and
modules; none of it names who placed, opened or used them. NeroStorage keeps no saved data of its own, and its
screens send only menu button presses, which are not stored.

When later versions add storage that records a player (a pack's owner, for example), this notice will say exactly
what is kept, for how long, and how to export or erase it, in the same release.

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

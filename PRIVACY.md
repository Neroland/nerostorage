# NeroStorage privacy notice

NeroStorage follows the Neroland family's privacy rules (POPIA and GDPR): store as little as possible, keep it no
longer than needed, and let every player export, erase and opt out.

## What NeroStorage stores

Nothing about players yet. This version has no blocks, items or saved data. When later versions add storage
that records a player (a pack's owner, for example), this notice will say exactly what is kept, for how long,
and how to export or erase it, in the same release.

NeroStorage's logs never contain a UUID, a player name, a position or free text.

## Crash reports (telemetry)

NeroStorage can send anonymous crash reports about its own errors to Sentry (EU servers). In this build no
reporting project is configured, so **nothing is sent**. When reporting is switched on in a later build:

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

# Using NeroLink

NeroStorage registers a link module with Neroland Core's `NeroLinkRegistry`. The **NeroLink** bridge mod serves it to
the NeroLink app; without the bridge the module is registered but nobody reads it. NeroStorage needs no NeroLink
classes: it depends only on Core's `link` API. The module is registered last in `NeroStorageCommon.init()` (step 7),
inside a try/catch, so a link problem never stops the mod loading or reaches gameplay. `linkModuleEnabled=false` in
`config/nerostorage.properties` leaves it out (read at start-up).

- **Module id:** `nerostorage`, schema **1**.
- **Scope:** the requesting player only: the pack on their own back and their own lost-pack markers. Never another
  player's pack or marker, never a crate, bin, station or camp, and no player id or name.
- **Read only:** there are no actions.
- **Stores:** none. Each answer is read from the player's back slot and the pack record store when it is asked for.
- **Requires:** the Core version pinned in `gradle.properties`.

## Snapshot sections

Every section starts with `schema_version` (1) and `player_online`.

### `pack`

The worn pack. It lives in the player's own save, so it can be read only while the player is **online**; offline the
section holds `player_online: false` and nothing else.

| Field | Contents |
|---|---|
| `back_slot_open` | Whether the player can wear a pack (harness used, or not needed on this server). |
| `worn` | Whether a pack is worn. Everything below is present only when it is. |
| `tier` | `satchel`, `field_pack`, `expedition_pack` or `void_pack`. |
| `colour` | The colour the pack shows, as an `0xRRGGBB` number. |
| `slots`, `slots_used` | Slot counts. A pouch counts as one used slot. |
| `item_count` | All items in the pack's own slots, added up, without pouches and what they hold. |
| `items` | One row per item type: `{item, name, count}`, largest count first. Pouches are listed under `pouches` instead. |
| `pouches` | One row per pouch in the pack: `{kind, slots, slots_used, auto, items}`; `kind` is `ore_pouch`, `seed_pouch`, `charge_pouch` or `tool_roll`, `auto` is its collect or swap switch and `items` is as above. |
| `modules` | One row per fitted module: `{item, name}`. |
| `module_slots` | How many module slots the tier has. |
| `magnet` | `off`, `on` or `disabled` (the server switched magnets off); absent without a Magnet Module. |

`name` is the item's ordinary name, never a name a player gave it on an anvil.

### `lost_packs`

The player's own lost-pack markers, newest first, **online or offline**.

| Field | Contents |
|---|---|
| `available` | `false` when the server is not ready to answer; the rest is then absent. |
| `retention_days` | How long a marker is kept (`lostPackRetentionDays`). |
| `count` | How many rows `packs` holds (at most eight). |
| `packs` | `{id, dimension, x, y, z, lost_at, expires_at}`; `id` is an opaque string, the times are epoch milliseconds. |

This is the only location the module sends, and only to the player whose pack it is: it is the same marker their map
shows. Unknown sections, and a request with no player, answer `{}`.

## Events

| Topic | Who gets it | When | Payload |
|---|---|---|---|
| `lost_packs` | The marker's owner | A worn pack dropped on death (`lost`), or somebody picked a lost pack up (`recovered`). | `{change, count}` |

`count` is how many markers the player has left. No place, item, name or id, and nothing about who picked the pack up.
Expiry and erasure publish nothing. The event carries no notification text, and none is published while
`linkModuleEnabled=false`.

## Changing the module

- Bump `StorageLinkModule.SCHEMA_VERSION` whenever a section's shape changes, and update this page and
  `wiki/Companion-App.md`.
- `link/StorageLinkTest` checks that a stranger gets nothing and that no answer or event contains a UUID or another
  player's marker.

# Camp

Set your pack down and roll out a bedroll: a camp is a place to sleep through the night away from home, with your pack
open beside you.

## Pitching a camp

- **From your hand:** sneak and use a pack on the ground.
- **From your back:** sneak and press **Open Pack** (B by default).

The camp takes three blocks in a line in front of you: the pack in the first, then the bedroll's foot and head. All
three must be free and have solid ground beneath them, and you must be allowed to build in each of them (claims from
any mod that uses Neroland Core's claim checks are respected). You may have up to four camps at a time.

The pack becomes a **Camp Pack** block. Nothing is taken out of it: the items, slot locks, modules and colour stay as
they were. While a pack is pitched its modules do not run.

## Using a camp

- **Open the pack:** use the Camp Pack. It opens in the [storage screen](Storage-Screen.md), as if you held it.
- **Sleep:** use the bedroll. It works like a bed where beds work (at night, in a world where you could sleep in a
  bed), so you can skip the night with everyone else. It **never sets your spawn point**. Where a bed would explode or
  is not allowed, the bedroll only tells you that you cannot sleep there.
- **Pack up:** sneak and use the Camp Pack with an empty hand. You get the very same pack back (in your
  inventory, or at your feet if it is full), and the bedroll is rolled away with it.

In survival the Camp Pack and the bedroll cannot be broken or blown up; pack the camp up instead. Hoppers and pipes
do not reach into a camp.

## Who may use a camp

A camp belongs to the player who pitched it. Only that player and server operators may open it or pack it up. After
`campLockDays` (30 days by default) the lock lapses and anyone may open it or pack it up; the same happens at once if
the player's data is erased.

## Settings

- `campEnabled` (default `true`): turn camps off on a server. Pitching then says so and nothing is placed.
- `campLockDays` (default `30`, 1 to 90): how long a camp stays locked to the player who pitched it.

## What is stored

For each camp the server keeps who pitched it, when, and a camp number, so that only they can open it. The camp's
place is not stored with it. These rows go when the camp is packed up, when the lock lapses and when the player's data
is erased, and they are included in the player's data export.

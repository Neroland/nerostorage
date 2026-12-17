# Crate Dolly

The Crate Dolly moves a full container: the block and everything in it.

## Using it

- **Lift:** sneak and use an empty dolly on a container. The block is lifted onto the dolly with its contents and
  settings, and the space it leaves is empty (or water, if it was waterlogged). Nothing drops.
- **Set down:** use the loaded dolly on a block face. The container is placed there, turned to face you, with
  everything that was in it.
- While you carry a loaded dolly anywhere in your inventory you move slowly.

The contents exist in one place at a time: inside the dolly while you carry it, inside the block once it is set down.

A loaded dolly cannot go into a crate, a bin, a pack or a pouch.

## What it lifts

By default the dolly lifts NeroStorage's crates, bins and Pack Station, chests, trapped chests, barrels and shulker
boxes, and anything in the `nerostorage:dolly_allowed` block tag (which also takes the shared `c:chests` and
`c:barrels` tags). A server can set `dollyAllowAnyContainer=true` to let it lift any block that holds items.

It never lifts:

- blocks in the `nerostorage:dolly_blacklist` block tag: spawners, vaults, beacons, conduits, portals, command and
  structure blocks, camps, and blocks of other Neroland mods that must stay put (security devices, multiblock parts,
  ship helms, launch and cargo pads, colony beacons and colony storage), plus any block in `c:relocation_not_supported`;
- unbreakable blocks;
- doors, beds and other two-block blocks;
- a container you could not open (locked).

## Protection

Lifting and setting down both respect claimed and protected ground: Neroland Core's claim checks (which include any
protection mod that registers with Core, NeroSecurity among them) and vanilla's spawn protection. You can only lift a
container where you may use it and set it down where you may build.

## Settings

| Setting | Default | What it does |
|---------|---------|--------------|
| `dollyEnabled` | `true` | Turns the Crate Dolly on or off. |
| `dollyAllowAnyContainer` | `false` | Lets the dolly lift any container that is not blacklisted. |

## Recipe

Iron ingots for the handle and frame, planks for the toe plate and two Nero Alloy ingots for wheels. It unlocks once
you hold a Freight Crate.

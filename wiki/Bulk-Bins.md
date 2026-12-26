# Bulk Bins

A Bulk Bin holds a large amount of a single item. The front of the bin shows the item and how many it holds.

| Bin | Holds | Made from |
|-----|-------|-----------|
| Small Bulk Bin | 32 stacks of one item | Planks, iron ingots and a barrel |
| Bulk Bin | 128 stacks | Nero Alloy ingots, iron ingots and a Small Bulk Bin |
| Large Bulk Bin | 512 stacks | Starsteel ingots, Nero Alloy plates and a Bulk Bin |

A "stack" is the item's own stack size: a Small Bulk Bin holds 2,048 cobblestone (32 x 64) or 512 snowballs
(32 x 16). Items that do not stack cannot go in a bin.

## Using a bin

- **Use an item on the bin** to store the stack in your hand.
- **Use the bin with an empty hand** to store every matching item you carry.
- **Hit the bin** to take a stack out. **Sneak and hit** to take one item. (In creative mode, hitting breaks the bin
  instead.)
- **Sneak and use with an empty hand** to open the bin's screen.

An empty bin takes whatever item you give it first. If the bin is full or holds a different item, a message tells
you so.

## The bin screen

The screen shows the stored item, the count and the capacity, and a fill bar.

- **Lock** keeps the bin set to its item when it is emptied, so it only ever takes that item. A locked bin shows its
  count in amber, with a star.
- **Capacity modules:** four slots for Neroland Core's Capacity Module. Each module raises what the bin holds (Core
  sets the amount: by default half the base capacity again per module, up to eight times the base; a server can set
  Core to give later modules less). A module cannot be taken out while the bin holds more than it could keep without
  it. Other modules do not fit.

## Breaking a bin

A broken bin keeps its item, its count, its lock and its modules: the dropped bin's tooltip shows what it holds.
A filled bin cannot be put inside a crate or another bin.

## Hoppers, pipes and automation

Bins work with hoppers, pipes and other mods' item transport on NeoForge, Forge and Fabric. Automation puts items in
and takes them out one stack at a time; a locked bin only accepts its own item. Use Neroland Core's
**Configurator** on a bin to choose, face by face, whether automation may insert, extract or both.

A [Bin Linker](Bin-Linker.md) that touches your bins sends new items to the bin that already holds them.

## Protected ground

On claimed ground, only players the claim allows can store items in a bin, take items out or open it.

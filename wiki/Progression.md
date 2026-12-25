# Progression

NeroStorage keeps a few personal milestones as Neroland Core **record gates**. They never lock anything: every block,
item and recipe works without them. Quest packs read them, and NeroTrophies turns each one into a trophy.

| Gate | Opens when you | Trophy |
|------|----------------|--------|
| `nerostorage:first_pack` | wear a pack in your back slot | Shouldered |
| `nerostorage:first_module` | fit a module to a pack | Kitted Out |
| `nerostorage:first_upgrade` | upgrade a pack at a Pack Station | A Bigger Bag |
| `nerostorage:void_pack` | wear a Void Pack | Into the Void |
| `nerostorage:first_camp` | pitch a camp | Under Canvas |
| `nerostorage:first_pouch` | open a pouch | Sorted |
| `nerostorage:tool_roll_swap` | let a Tool Roll swap your tool | The Right Tool |
| `nerostorage:first_dolly_move` | set down a container with a Crate Dolly | Heavy Lifting |
| `nerostorage:tether_saved` | keep your pack through a death with a Pack Tether | Lifeline |

Earning all nine completes the **Outfitter** collection and its trophy, **Quartermaster**.

Gates are kept by Neroland Core, with the rest of your Core progression. NeroStorage stores nothing for them.

## Packed and Ready, the quest chapter

With **NeroQuests** installed, the quest book gains a NeroStorage chapter of 15 quests, **Packed and Ready**. It has
three starting points, so you can begin with crates, packs or pouches. NeroStorage does not need NeroQuests, and no
quest locks a block, item or recipe.

| Quest | What to do | Comes after | Reward |
|-------|------------|-------------|--------|
| Somewhere to Put It | Craft a Freight Crate. It sorts and searches, and keeps its contents when you break it. | nothing | 50 XP, 2 Item Frames |
| By the Thousand | Craft a Small Bulk Bin. It holds one kind of item, and a lot of it. | Somewhere to Put It | 50 XP, Hopper |
| Room for a Mountain | Craft a Large Bulk Bin, the biggest bin there is. | By the Thousand | 150 XP |
| Room to Grow | Craft a Reinforced Crate Kit, then use it on a Freight Crate to double its slots. | Somewhere to Put It | 75 XP |
| Moving Day | Lift a container with a Crate Dolly and set it down somewhere else, contents and all. | Somewhere to Put It | 100 XP, Freight Crate |
| Pack a Bag | Craft a Satchel, and a Pack Harness to unlock your back slot. | nothing | 50 XP, 6 Bread |
| Shoulder It | Wear a pack in your back slot. Sneak and use the pack, then press the Open Pack key. | Pack a Bag | 75 XP, 16 Torchs |
| Under the Stars | Pitch a camp: sneak and use your pack on open ground. | Shoulder It | 100 XP, Campfire |
| Kitted Out | Fit a module in the Modules tab of a pack. | Shoulder It | 100 XP |
| Never Let Go | Craft a Pack Tether. Carry it, and one death will not cost you your worn pack. | Shoulder It | 100 XP, 2 Ender Pearls |
| The Workbench | Craft a Pack Station to upgrade, dye and fit out your packs. | Pack a Bag | 75 XP |
| A Bigger Bag | Upgrade a pack at a Pack Station. Its contents and modules stay inside. | The Workbench | 150 XP |
| Into the Void | Wear a Void Pack, the largest pack of all. | A Bigger Bag | 300 XP, Pack Tether |
| Sorted | Craft an Ore Pouch, then open any pouch. It collects what it accepts as you pick it up. | nothing | 50 XP |
| The Right Tool | Put your tools in a Tool Roll, start digging, and let it hand you the right one. | Sorted | 100 XP |

Under the Stars, Moving Day and The Right Tool need something a server can switch off (`campEnabled`, `dollyEnabled`
and `toolRollSwapEnabled`). No other quest waits for them, so the rest of the chapter can always be finished.

## Pack Tether

A Pack Tether is a charm that keeps your worn pack on your back when you die. Carry it in your inventory or keep it
inside your worn pack. When it works, one tether is used up and your pack stays with you when you respawn.

- If the server already keeps packs on death (`keepPackOnDeath=true`), or keeps your whole inventory, no tether is used.
- A server can turn tethers off with `packTetherEnabled=false`.

The tether is string, Nero Alloy ingots, ender pearls and a lead. It unlocks once you hold a Satchel.

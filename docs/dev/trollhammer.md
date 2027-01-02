# Trollhammer

A tool for the [cave troll's](cave-troll.md) item slot. With it, a rider digs out 3 × 3 × 7 blocks at a time. The plan is in
[the design page](../design/cave-troll-gear.md).

**Built:** the Murynstil trollhammer, digging, its damage and its animation.
**Not built:** the other six tiers, recipes, the colossal sword, and the 12 block range for a rider's own items.

| Class | Role |
| --- | --- |
| `item.custom.TrollhammerItem` | The item, for any tier. Extends vanilla `MiningToolItem`. |
| `item.custom.MurynstilTrollhammer` | Adds the `MurynstilToolItem` marker |
| `entity.dig.TrollDigging` | One per troll. Receives the key, times the digs, and runs the animation state on clients. |
| `entity.dig.TrollDigPrism` | Which blocks a dig breaks, and how many ticks it takes |
| `entity.dig.TrollDigBreaker` | Breaks the blocks, then handles durability, items and experience |
| `entity.dig.TrollDigDrops` | Catches drops before they enter the world, through `ServerWorldMixin` |
| `entity.client.TrollDigClient` | Blocks the normal left click and reports the key |
| `entity.client.TrollDigPose` | The digging pose |
| `entity.client.TrollToolFeature` | Draws the hammer on the `item_right` bone |
| `entity.inventory.TrollToolSlot` | The slot. Accepts only trollhammers. |

`CaveTroll1Entity` only holds the hooks: the tracked data `TOOL` and `DIGGING`, and a `TrollDigging` that it ticks.

## The item

- The block tag `orcsntrolls:mineable/trollhammer` joins vanilla's pickaxe, axe, shovel and hoe tags. Vanilla's tool code does the rest, so tiers and enchantments work as on any tool.
- `trollDamage` is what a troll deals with it. The ordinary attack damage and speed only count [in a player's hand](#in-a-players-hand).
- **Adding a tier:** register another `TrollhammerItem` in `ModItems` with its tool material, the troll's damage from the design page, and 4 attack damage for players. Then add a model whose parent is `orcsntrolls:item/trollhammer`, a name, and the [item tags](murynstil.md#item-tags).

### In a player's hand

`TrollhammerItem` sets these for every tier:

| | How |
| --- | --- |
| Attack cooldown | 60 ticks: `TROLL_MELEE_TICKS` × 1.5, turned into an attack speed of 1/3 per second. Keep the constant equal to the length of `CAVE_TROLL_1_MELEE_1`. |
| Damage | Player 1 + `attackDamage` 4 + material. 10 for Murynstil. |
| Mining speed | `getMiningSpeedMultiplier` returns half the material's speed. Vanilla adds Efficiency, Haste and the rest afterwards, so those are not halved. |
| Blocks for none of the four tools, such as wool | Hand speed, like any wrong tool. Not halved. |
| Right click | `useOnBlock` passes the click to vanilla's netherite axe, hoe and shovel. They wear out the stack in the context, which is the trollhammer. While sneaking, the shovel goes before the hoe. |

- **The troll digs at full speed.** `TrollDigPrism` uses `getTrollMiningSpeed`, which is not halved.
- **Wood:** half its speed is exactly 1, and vanilla ignores Efficiency unless the speed is above 1. The result is therefore kept just above 1.
- **With Efficiency the gap shrinks**, because its bonus is the same for both tools. With Efficiency V, a Murynstil trollhammer mines at 86% of the pickaxe's speed.

### Models

`models/item/murynstil_trollhammer.json` is the Blockbench export. `models/item/trollhammer.json` is its parent, and holds only
the display settings for hands, inventory, ground and item frame.

**When exporting again from Blockbench,** set the parent model to `orcsntrolls:item/trollhammer`. The project file still says
`trollhammer`, which the game looks for under `minecraft:` and does not find.

## Digging

1. `TrollDigClient` cancels the normal attack through `ClientPreAttackCallback`, and sends `DIG_PACKET` when the attack key goes down or up. Opening a screen counts as up.
2. Each tick, `TrollDigging` looks up to 12 blocks along the rider's view **on the server**, and builds a `TrollDigPrism` around the block it hits.
3. Progress grows by 1 / `ticks`. At 1, `TrollDigBreaker.dig` runs, followed by a pause of 5 ticks as in vanilla.

- **Progress is kept when the aimed block changes.** Vanilla resets it, but a walking troll would then never finish a dig.
- `ClientPreAttackCallback` runs before vanilla checks for item use, so the troll also digs while the rider draws a bow.
- A saddle is not needed for digging, only for steering.

### Which blocks

| Block | What happens |
| --- | --- |
| Air, water, lava, bubble columns | Skipped |
| Negative hardness, such as bedrock | Stays |
| Made for one of the four tools, but of too high a tier | Stays, also when aimed at |
| Can hold items: a vanilla `Inventory`, or anything Fabric's `ItemStorage.SIDED` finds | Stays, unless it is the aimed block |
| Protected by spawn protection, adventure mode, or a mod that cancels `PlayerBlockBreakEvents.BEFORE` | Stays |
| Hardness 0, such as plants and torches | Broken, but not counted in the time |
| Made for none of the tools, such as wool | Broken at hand speed |

### Time

`30 × hardness / speed` for each counted block, averaged and rounded up. Efficiency adds its level squared, plus 1. Blocks that
would drop nothing by hand, such as cobwebs, use 100 instead of 30, as in vanilla. Haste and other effects are ignored.

### Breaking a block

`TrollDigBreaker.breakBlock` repeats the steps of vanilla's `ServerPlayerInteractionManager.tryBreakBlock`, because that one
always uses the main hand's item. It works from top to bottom, so plants go before the ground below them.

- **Drops:** while a dig runs, `TrollDigDrops` catches every `ItemEntity` and `ExperienceOrbEntity` that is about to spawn. This also covers a chest's contents and torches that fall off a wall. Blocks that break a tick later, such as cactus, drop as usual.
- **Items** go to [troll storage](cave-troll.md#troll-storage), which [sorts them](cave-troll.md#sorting) into shulker boxes. What does not fit drops at the troll's feet.
- **Experience** repairs the hammer first if it has Mending. The rest appears as an orb at the rider.
- **Durability:** 1 per dig.
- **Hunger:** unchanged, because the troll does the work.
- **Creative mode:** nothing is worn out and blocks drop nothing, but contents are still collected.
- **Effects:** only one in 4 blocks shows particles and plays its sound. 63 at once would be very loud.

## Attacking

- Without a rider, `applyAttack` deals `trollDamage` instead of the random crush damage. Difficulty does not change it, except that vanilla scales every mob's damage against players.
- Each hit that lands costs 1 durability.
- With a rider, `tryAttack` and `shouldAttack` refuse, so the troll never attacks on its own.
- Combat enchantments such as Sharpness can be put on the hammer, but do nothing in the troll's hand.

## On clients

- **`getSyncedTool`, not `getToolStack`.** Clients only know the real inventory while the troll's screen is open. The server copies the slot to `TOOL` whenever it changes.
- **The hammer** is drawn at 3 times its size, with its origin on the pivot of `item_right`. At that size its shaft covers the bar that is part of the bone.
- The hammer is never put in the main hand slot. It used to be, and was then dropped twice on death.

`TrollDigPose` runs after all other animations and changes `CAVE_TROLL_1_MINE` in code, so a new Blockbench export keeps working:

- **Repeating:** its copy loops, and ends in the pose it starts with. The last swing is finished before it stops.
- **Aiming:** the shoulder is turned until the hammer points along the rider's view: not at all at 0 s, fully at 0.1 s, back to nothing at 0.4 s. It uses the rider's pitch only, because a saddled troll already faces the same way.
- **Walking legs:** the legs hang on the torso, which leans 60 degrees. Leaving them out of the animation would swing them backwards, so they are turned back by the torso's lean and keep the walking pose.

Keep `TrollDigging.ANIMATION_TICKS` equal to the length of `CAVE_TROLL_1_MINE`.

## Decisions taken from proposals

The design page had open questions when this was built. These follow its proposals and can still change: the prism lines up with
the block grid, what counts as having contents, blocks that no tool is made for, which blocks count towards the time, full
storage, experience, holding the key, and wear from fighting.

## Testing

Seen working in a development copy of the game on 2027-01-01, in singleplayer:

- Digging with the real attack key, the dig times above, and blocks that stay: bedrock and a barrel next to the aimed block.
- Chest contents, wall torches, Fortune, Mending, experience and full storage.
- The damage of 20, no attacks while ridden, and a single hammer dropped on death.
- The swing seen from the side: level, up, down and while walking.

Checked with an automated test in a development copy on 2027-01-01, not by hand in the game:

- In a player's hand: 10 damage, a cooldown of 60 ticks, and half the speed of the Murynstil pickaxe, axe, shovel and hoe. Also with a temporary wooden trollhammer, and with Efficiency V and Haste II.
- The troll's time for deepslate is still 9 ticks.
- Right click on logs, grass, podzol, copper and a campfire, with 1 durability each.
- **Silk Touch and Fortune,** for a digging troll and in a player's hand. Silk Touch gives the block itself and no experience. Fortune gave 2.2 diamonds per ore at level III and 2.7 at IV, as vanilla's formula predicts. The enchantments on the rider's own held item make no difference.
- **Unbreaking,** for the troll only. Digs and hits both cost durability about 1 in 4 times at level III and 1 in 5 at IV, as in vanilla.
- A trollhammer that breaks during a dig: the slot is emptied, and that last dig still counts its enchantments. The break sound was not checked.

**Not tested:** how the trollhammer feels in a player's hand, two players on a dedicated server (the mod does start without client classes), spawn protection, containers of
other mods, and how digging feels while riding through a tunnel.

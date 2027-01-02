# Cave troll gear

Two items for a tamed cave troll: a trollhammer, which lets its rider dig out huge blocks of ground, and a colossal sword for combat.

**State:** partly built. The Murynstil trollhammer works, without a recipe. The other tiers, the colossal sword and the
12 block range for a rider's own items are planned. See [how it is built](../dev/trollhammer.md).

## Requirements

### The troll's own inventory

| Slot | Holds |
| --- | --- |
| Saddle | A saddle |
| Armour | The troll's armour |
| Item | A trollhammer or a colossal sword |

Players can craft both items. The troll uses the trollhammer for mining and the colossal sword for combat.

### What the item slot changes

| Item slot | With a rider | Without a rider |
| --- | --- | --- |
| Empty | The player uses their own items as normal, with a range of 12 blocks | The troll fights on its own with its crush attack, as today |
| Trollhammer | Left click [digs](#digging) | The troll fights on its own with the same crush attack, but deals the trollhammer's damage |
| Colossal sword | Left click [swings the sword](#colossal-sword) | The troll fights on its own with the sword |

- With an item in the slot, a ridden troll never attacks on its own. The item replaces its automatic crush attack.
- The trollhammer changes only the damage of the crush attack. The area it hits and its animation stay the same.

### Trollhammer

- There is one for every tool tier: wood, stone, iron, gold, diamond, netherite and Murynstil.
- It works as a pickaxe, shovel, axe and hoe of its tier.
- It can be enchanted. Enchantments such as Fortune affect every block it mines.
- Each dig costs 1 durability, however many blocks it breaks.

### In a player's own hand

A player can also use the trollhammer without a troll, but the troll handles it better.

- **Mining:** it works as an ordinary pickaxe, shovel, axe and hoe, one block at a time.
- **Speed:** half the base speed of the best tool of the same tier. A wooden trollhammer mines cobblestone at half the speed of a wooden pickaxe. Efficiency, Haste and other effects get no penalty and no compensation.
- **Attack cooldown:** 50% longer than the troll's melee animation. That is 3 seconds.
- **Damage:** the trollhammer itself adds 4, on top of the player's 1 and the material's damage. Murynstil adds 5, so it deals 10.

### Digging

While the player rides a troll that has a trollhammer in its item slot:

- **Left click** makes the troll dig out a prism of its own size, centred on the point the player aims at, up to 12 blocks away. The prism is [3 × 3 blocks and 7 high](#the-size-of-the-prism), so the rider fits too.
- The player's main hand does nothing on left click, so it does not attack or mine.
- **Right click** works as normal, for example to shoot arrows from the troll's back.
- Items from the destroyed blocks go into the player's [troll storage](troll-storage.md).

### Animations

| Action | Animation |
| --- | --- |
| Every attack: crush, trollhammer and colossal sword | The troll's existing melee animation, `CAVE_TROLL_1_MELEE_1` |
| Digging | The troll's existing mining animation, `CAVE_TROLL_1_MINE`, [with the right arm aimed](#the-digging-animation) |

- No separate attack animations are needed for the sword, the trollhammer or the empty hand.
- The rider's seat does not move with any of these animations.

**Moving during the attack animation**

| Item slot | The troll |
| --- | --- |
| Colossal sword | Can move, at 50% of its normal speed |
| Trollhammer or empty | Stands still, as today |

**While digging**

- The mining animation repeats for as long as the troll digs.
- At its 0:00:10 keyframe, where the blow lands, the right arm is tilted so that the trollhammer points in the direction of the player's cursor.
- The player can keep turning the troll with the cursor.
- The troll can walk at full speed. Digging does not slow it down.

This replaces the earlier plan to copy the way a player's arm swings a pickaxe.

### Blocks that stay in place

**Unbreakable blocks**, such as bedrock.

**Blocks that need a better tier.** They are treated like bedrock, also when the player aims straight at them:

| Trollhammer | Leaves in place |
| --- | --- |
| Wood, gold | Iron, copper and lapis ore, and everything below |
| Stone | Gold, redstone, diamond and emerald ore, and everything below |
| Iron | Obsidian, crying obsidian, ancient debris, netherite blocks and respawn anchors |
| Diamond, netherite, Murynstil | None of these |

Blocks made from these ores, such as a block of iron, need the same tier as the ore.

**Blocks with contents**, such as chests. The one exception is the exact block the player aims at, which is broken. Other blocks of
that kind in the same prism still stay.

### Digging time

1. For every block that will be broken, take the time a player needs to break it with the correct tool of the trollhammer's tier and Efficiency level.
2. The average of those times is the time the troll needs for the whole prism.

Blocks that stay in place do not count towards the average.

### Colossal sword

- It only comes in Murynstil and higher tiers. Murynstil is the highest tier today.
- When the rider swings it, it damages enemies inside the same prism that the trollhammer would dig, up to 12 blocks away. It never damages blocks.
- Drops from the enemies it kills go into the player's [troll storage](troll-storage.md).

### Damage

| Tier | Trollhammer | Colossal sword |
| --- | --- | --- |
| Wood, gold | 15 | (16) |
| Stone | 16 | (18) |
| Iron | 17 | (20) |
| Diamond | 18 | (22) |
| Netherite | 19 | (24) |
| Murynstil | 20 | **26** |

- The trollhammer goes up by 1 per tier, and the colossal sword by 2.
- The values in brackets only show how the sword's 26 is reached, because it does not come in those tiers.
- Every hit deals the same amount, unlike the crush attack without an item, which is random.

## What the digging time means

The whole prism takes only as long as one average block. In ticks, rounded up (20 ticks are 1 second):

| Trollhammer | Stone | Deepslate | Stone, Efficiency V | Deepslate, Efficiency V | Lasts |
| --- | --- | --- | --- | --- | --- |
| Wood | 23 | 45 | 2 | 4 | 59 digs |
| Stone | 12 | 23 | 2 | 3 | 131 |
| Iron | 8 | 15 | 2 | 3 | 250 |
| Gold | 4 | 8 | 2 | 3 | 32 |
| Diamond | 6 | 12 | 2 | 3 | 1561 |
| Netherite | 5 | 10 | 2 | 3 | 2031 |
| Murynstil | 5 | 9 | 1 (Efficiency VI) | 2 (Efficiency VI) | 2560 |

- The last column assumes the same durability as an ordinary tool of that tier, without Unbreaking.
- With Efficiency V the tiers are almost equal in speed, so the tier then matters mostly for which blocks can be mined, and for durability.
- A few hard blocks slow the whole dig down. With a diamond trollhammer, one obsidian among 62 stone raises the time from 6 ticks to 9.

## The size of the prism

The prism is **3 × 3 blocks and 7 high**, which is 63 blocks. That is the smallest tunnel that a troll and its rider both fit through.

- **Why 7.** The troll is 2.4 blocks wide and 5.5 tall, so on its own it fits in a tunnel 6 high. The rider's head reaches about 6.9 blocks above the ground, and would be inside the ceiling there.
- **Aiming.** The prism is centred on the aimed point, so for a level tunnel the player has to aim at the fourth block above the ground, well below eye height.
- **Reach.** With 12 blocks, a rider can aim at the ground below and up to about 10 blocks around the troll.

## Notes for building it

- The notes on digging and its animation were written before the trollhammer was built. [The developer page](../dev/trollhammer.md) says how it works now.
- **Time.** Vanilla's time for one block with the correct tool is `30 × hardness / speed` ticks. Speed is 2 for wood, 4 stone, 6 iron, 12 gold, 8 diamond, 9 netherite and 10 Murynstil. Efficiency adds its level squared, plus 1. (Checked in 1.20.1.)
- **Tiers.** Vanilla lists the blocks that need a better tier in the tags `needs_stone_tool`, `needs_iron_tool` and `needs_diamond_tool`. Using those also covers blocks from other mods.
- **Range.** Vanilla has separate limits for the crosshair on the client (3 blocks for mobs, 4.5 for blocks) and for what the server accepts (about 6). Both have to change, and only while riding.
- **Contents.** Vanilla drops a chest's contents into the world when it breaks. To reach troll storage, they have to be collected there.
- Vanilla stops mining while the player is using an item, such as drawing a bow. The dig should not copy that, if the player is meant to shoot while the troll digs.
- The server has to do the digging and check each block, so that spawn protection and similar rules still apply.
- The troll's brain runs the same way with or without a rider, so nothing in the code stops it from attacking while ridden today. Not checked in the game.
- `CaveTroll1Entity` is over the 300 line limit already, so this belongs in new classes.

### The attack animation

- It lasts 2 seconds (40 ticks). The troll raises both arms over its head and slams them down. The hit lands at 1.2 seconds (tick 24), as it does for the crush attack today.
- With the sword on the same animation, the rider's swing can therefore start once every 2 seconds, and deals its damage 1.2 seconds after the click.
- The torso bends forward by up to about 75 degrees. The rider stays at a fixed height in the middle of the troll, as today, so nothing has to change for that.
- Today the troll stands still and holds its direction for the whole attack. Both have to be lifted when a colossal sword is in the slot, or a rider could not steer during a swing.

### The digging animation

`CAVE_TROLL_1_MINE` exists, but nothing ever starts it. It lasts 0.4 seconds (8 ticks) and moves the whole body. At 0.1 seconds the
torso leans about 60 degrees forward and the trollhammer points almost straight ahead, close to the ground.

**Aiming the arm works.** This was calculated from the model's joints and the keyframes, not seen in the game:

- **Left and right need no work.** A ridden troll already faces the way its rider looks, so only the tilt up and down has to change.
- **Turning `shoulder_right` is enough.** The forearm, hand and trollhammer are attached to it and follow. The trollhammer can be lined up exactly with every view direction:

| The player looks | Extra turn of the arm |
| --- | --- |
| Straight ahead | 16 degrees |
| 30 degrees up or down | 33 to 35 |
| 60 degrees up or down | 60 to 63 |
| Straight up or down | About 90 |

- **Use the view direction, not the exact point.** The troll leans so far forward that a point closer than about 5 blocks can lie behind the trollhammer. Pointing at it would twist the arm backwards.
- **How to add it.** After all animations are applied, turn the arm towards the aimed pose: not at all at 0 seconds, fully at 0.1, and back to nothing at 0.4. Keyframe animations only add fixed angles, so this has to be done in code.
- **Whose view.** Use the rider's own pitch. Vanilla gives the troll only half of it. Other players' games know the rider's pitch too, but have to be told that the troll is digging.

**What is still missing**

- It is not set to repeat yet.
- **It moves the legs too.** While the troll walks, those movements are added to the walking animation, which may look wrong. Proposal: leave the legs out of the mining animation while it walks.
- **It would jump at every repeat.** It starts with the arm raised and ends in the neutral pose. Proposal: let it end in the same pose it starts with, so that the troll winds up for the next blow.
- **The trollhammer has to be drawn too.** The troll's renderer does not draw any held item yet. The model has an `item_right` part in the hand to attach it to.

## Open questions

The Murynstil trollhammer follows the proposals below where they apply to it. They can still be changed.

**Prism**

- Does it always stay lined up with the block grid, with the aimed block in the middle? Proposal: yes.

**Which blocks**

- Which blocks count as having contents? Proposal: everything that can hold items, such as chests, barrels, furnaces, hoppers and shulker boxes, also when empty.
- When the player aims at a chest, are the ordinary blocks around it dug out as well, and do its contents go into troll storage? Proposal: yes to both.
- What about blocks none of the four tools is made for, such as glass and wool? Proposal: mine them at vanilla's normal hand speed.
- Do air, water and blocks that break instantly, such as grass and torches, count towards the average? They would make every dig faster. Proposal: no, but plants and torches are still destroyed.

**Items and wear**

- What happens when troll storage is full? Without shulker boxes it holds 3456 cobblestone, which is about 55 digs of 63 stone. A diamond trollhammer could do that in about 30 seconds. Proposal: the rest drops at the troll's feet.
- Where does the experience from ores and killed mobs go? Proposal: straight to the player.
- Do Silk Touch, Unbreaking and Mending work, and does a Murynstil trollhammer get the [raised maximum levels](../dev/murynstil.md#raised-enchantment-caps)? Proposal: yes to all.
- Does fighting wear out the trollhammer and the colossal sword? Proposal: 1 durability per attack, however many mobs it hits.

**Using it**

- Does holding left click keep digging, with vanilla's pause of 5 ticks between blocks? Proposal: yes.
- Does the troll reach into the wall? The mining animation brings its shoulders almost 5 blocks forward, so in a narrow tunnel its upper body may disappear into the stone. This has to be judged in the game.
- Digging at a flat wall removes 42 blocks, not 63: the prism is centred on the wall's outer layer, so a third of it is in the open. Should it be moved one block into the wall?
- Blows and digs do not line up. The animation strikes every 8 ticks, while a dig can take from 1 to 45. Proposal: just keep repeating it.
- Do effects such as Haste, or being under water, change the time? As written, only the tier and Efficiency do.
- With an empty item slot and a rider, does the troll still attack on its own? As written it does, because only an item in the slot stops that.
- In a player's hand, a hoe and a shovel both work on grass and dirt with right click. Which goes first? Proposal: the hoe, or the shovel while sneaking. Built this way for now.
- How does [circumference strike](circumference-strike.md#starting-it) work while riding? Swinging only launches it at a mob between normal reach and 10 blocks. With a range of 12, that gap is gone. Proposal: while riding, only the skill key launches it.

**Damage**

- Do Sharpness, Smite, Looting, Fire Aspect and Knockback on a trollhammer count when the troll fights with it? An anvil allows them on the Murynstil one, but they do nothing for now.
- Does the colossal sword also come in lower tiers? The first plan was Murynstil and higher only, but its damage was given from wood upwards. This page keeps Murynstil only for now.
- Does difficulty change the damage? Today the crush attack is halved on Easy and multiplied by 1.5 on Hard. Proposal: no, a player's weapon should always deal its listed damage.
- Who counts as an enemy? Proposal: every mob except the rider's own pets and trolls, and players only where fighting players is allowed.
- Without a rider, which area does the sword hit? Proposal: the same prism, centred on the troll's target.
- Without a rider, do drops also go into the owner's troll storage? Proposal: no, they fall on the ground, because the owner may be far away.
- Can the sword be enchanted, for example with Sharpness, Smite and Looting? Proposal: yes, like a Murynstil sword.

**Crafting**

- What are the recipes? A trollhammer could cost far more material than an ordinary tool, to match its size.

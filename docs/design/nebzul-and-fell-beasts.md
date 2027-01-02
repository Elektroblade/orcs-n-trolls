# Nebzul and fell beasts

Riders and their flying mounts, found at the [blackstone tower](blackstone-tower.md).

**State:** planned. Nothing here is built.

## Requirements

### Nebzul

- A land mob. Without a mount it moves on foot.
- The name is "nebzul", for one or several.
- Two of them are at the blackstone tower, each riding a fell beast.
- The [witch-king of Marband](minas-muryn.md#the-witch-king-of-marband) is a boss variant of the nebzul.
- Nebzul, fell beasts, orcs, uruks, wild cave trolls and Gorthir [leave one another alone](mob-relations.md).

### Weapons

- The ordinary nebzul that players usually meet are armed with daggers.
- The dagger is the [Nebzul Blade](nebzul-blade.md). It deals 3 [true damage](true-damage.md), which armour does not reduce.
- A nebzul attacks with it once every 0.7 seconds (14 ticks).

### Health

A nebzul has 50 health for now, and a fell beast 60.

### Armour

Weak hits should do almost nothing to a nebzul, and strong ones should break through. It has **armour 50 and toughness -6**,
together with the mod's [new armour rules](armour.md):

| Hit | Damage it takes |
| --- | --- |
| 5 | 0.1 |
| 10 | 0.6 |
| 15 | 3.0 |
| 18 | 7.9 |
| 20 | 12.0 |
| 25 | 19.4 |
| 30 | 26.2 |
| 40 | 38.4 |

- The armour gives way between hits of 15 and 20. It blocks 80% at 15 and 40% at 20.
- Above 20, it [fades towards 0](armour.md#very-strong-hits), so the strongest hits deal almost full damage.
- The negative toughness is what lets strong hits through.
- These values replace two earlier ones: armour 98 with toughness -6.94, then armour 70 with toughness -6.

Fully charged hits with [Murynstil weapons](../dev/murynstil.md), as the damage a nebzul takes:

| Attack | No enchantment | Sharpness VI | Smite VI |
| --- | --- | --- | --- |
| Sword | 0.45 | 1.4 | 17.9 |
| Axe | 0.88 | 2.6 | 20.8 |
| Sword, critical | 1.9 | 6.1 | 24.2 |
| Axe, critical | 5.3 | 12.0 | 28.2 |
| Sword, [imbued](skill-tree.md#lightning-strike) | 7.9 | 19.4 | 47.2 |
| Axe, imbued | 15.0 | 24.9 | 51.5 |
| Sword, imbued and critical | 22.2 | 31.3 | 56.7 |
| Axe, imbued and critical | 30.0 | 38.4 | 62.8 |

### Fire

Armour does not protect a nebzul from fire. Fire Aspect, flint and steel, Flame arrows and lava all deal
[true damage](true-damage.md) to it. In vanilla, burning deals 1 damage per second and touching lava 4 per hit.

### Potions

Potions of Harming and Healing work on a nebzul as they do on the undead: Harming heals it, and Healing hurts it.

### Smite

Smite works on both nebzul and fell beasts. As in vanilla, it adds 2.5 damage per level, so 15 at level VI, the highest
level on [Murynstil weapons](../dev/murynstil.md). Armour reduces that extra damage like the rest of the hit.
On the [Nebzul Blade](nebzul-blade.md) it adds half as much.

### Sunlight

A nebzul does not burn in sunlight. Instead, it notices targets from only half as far away.

### Fell beasts

- They are best pictured as black wyverns: two bat-like wings and no separate front legs.
- They fly, but cannot walk around. Only the [King's Fell Beast](minas-muryn.md#kings-fell-beast) can.
- They have 8 armour and -2 toughness, which is light protection:

| Hit | Damage a fell beast takes |
| --- | --- |
| 5 | 4.1 |
| 9 | 8.3 |
| 11 | 10.5 |
| 15 | 14.7 |
| 20 | 19.9 |

From a hit of 9.6 upwards, their armour [fades towards 0](armour.md#very-strong-hits).

### Finding a rider

1. A fell beast without a rider looks for a nebzul without a mount, within 20 blocks.
2. If it detects one, the fell beast approaches the nebzul.
3. When the two touch, the nebzul mounts and controls the fell beast's movement from then on.

The pair does not have to be the one that started together. If a rider is killed, its fell beast can pick up another nebzul.

## Open questions

**Behaviour**

- How does a nebzul use its daggers, on foot and in the air? How does a fell beast attack?
- What does a fell beast do when it has no rider and finds no nebzul? Does it still attack players?
- What does a fell beast do on the ground, since it cannot walk? It could stay airborne, or perch.
- Can a nebzul choose to dismount, or does it ride until one of the two dies?

**Armour**

- Does the witch-king have the same armour, and the same weaknesses?
- Healing potions ignore armour in vanilla, so one Splash Potion of Healing II deals up to 12 damage to a nebzul, while a sword hit of 10 deals 0.6. Is that a wanted weakness, or should it be weaker?
- Do the other undead rules apply to nebzul too? In vanilla, the undead are immune to Poison and Regeneration, and do not drown.
- Do fell beasts count as undead in every way, or does only Smite work on them? In vanilla, Smite works on anything in the undead group, and that group also brings the potion, Poison, Regeneration and drowning rules.

**Sunlight**

- When does it count as being in sunlight? Proposal: when a vanilla zombie would burn, so by day, under open sky and not wet. Vanilla's own check includes chance, so this needs a steady version.
- How far does it notice targets normally? Vanilla's default is 16 blocks, which would become 8.

**At the tower**

- Where do the two start: circling the tower, or perched on it?
- Do they come back after being killed, or is it two per tower, once?

**Numbers**

- Speed, size and drops for both, and the damage of a fell beast.

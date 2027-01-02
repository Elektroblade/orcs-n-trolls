# Circumference strike

The second ability in the [skill tree](skill-tree.md). It sends a flaming copy of the held weapon around a circle, through
the target and back to the player. A swing at a mob out of reach starts it, and so does its skill key.

**State:** planned. Nothing here is built.

## Requirements

### Starting it

It is a melee skill only, for any [melee weapon](skill-tree.md#using-skills). Throwing a trident or shooting a bow or crossbow never launches a flame weapon.

The player must have it in one of their three [skill slots](skill-tree.md#using-skills). There are then two ways to start it:

| | Swing | Skill key |
| --- | --- | --- |
| How | Attack as usual with the main hand | Press the key of its slot |
| Needs a mob in the crosshair | Yes, within 10 blocks | No |
| Works on a mob within normal reach | No, that is an ordinary hit | Yes, so smaller circles are possible |
| Who it can damage | Depends on the mob aimed at | Hostile mobs only, unless aiming at a passive mob or player within 10 blocks |
| Comes from | The main hand | The main hand |

The slot and the skill key are the current preference, not a final decision.

The real weapon stays in the player's hand and can be used as usual during the flight.

### Look

- The flame weapon has the shape of the weapon it came from.
- Its texture is fiery, in the [red dwarf colours](gorthir-spark1.md#palette) already used for Gorthir's laser.

### Path

Two positions are recorded at the moment it starts. They stay the same for the whole flight, however far the player or
the target moves afterwards:

- **Source position:** where the hand holding the weapon was. For a right-handed player's main hand, that is the right hand.
- **Target position:** the point on the target's hitbox that the player was aiming at. With the skill key and no mob in the crosshair, it is the first block the crosshair hits, or the point 10 blocks away if there is none.

The line between them is the diameter of a circle. The circle is level when both are at the same height. Otherwise it tilts up
or down, pivoting at the source position, until it points at the target position.

These steps are for the right hand. The [left hand](#left-and-right-hands) mirrors them.

1. The flame weapon leaves the player's right hand and curves outward to the right, counter-clockwise as seen from above.
2. It follows the circle to the target position, which is halfway around, and tries to strike there.
3. It continues until it has covered 75% of the circle.
4. It then flies straight at the player, correcting every tick for where the player is now.

**Speed and limits**

- It travels 1 block per tick (1/20 of a second) for the whole flight, so mobs further away are harder to hit.
- It cannot be more than 10 blocks from the source position. This limits where it can be, not how far it travels in total.
- The flight ends when it reaches the player or after 10 seconds (200 ticks), whichever comes first.
- It also disappears if no player is within 128 blocks of it.

### Left and right hands

The hand decides the source position and the direction, whether the player is right-handed or left-handed.

| Hand | Direction, seen from above | Right-handed player | Left-handed player |
| --- | --- | --- | --- |
| Right | Counter-clockwise | Main hand | Offhand |
| Left | Clockwise | Offhand | Main hand |

The offhand can only be used once [dual wielding](skill-tree.md#dual-wielding) is added. The player will then start it by right
clicking with a weapon in the offhand, under the same conditions as a swing with the main hand.
A trident, bow or crossbow in the offhand cannot start it, because right click [throws or shoots it](skill-tree.md#dual-wielding).

### Using it again

- The next circumference strike is possible once enough time has passed for a full trip around the circle, whatever the flame weapon is doing by then. A player who moves away from the circle can therefore launch a second one before the first returns.
- The cooldown is never shorter than 0.4 seconds (8 ticks), however small the circle.
- Each hand has its own cooldown, so one hand can launch a flame weapon while the other hand's is still flying.

### Who it damages

It damages everything in its path that is at least as hostile as the target, once each per flight.

| Player aimed at | Hostile mobs | Passive mobs | Other players |
| --- | --- | --- | --- |
| A hostile mob | Hit | Immune | Immune |
| A passive mob | Hit | Hit | Immune |
| A player | Hit | Hit | Hit |
| No mob or player (skill key only) | Hit | Immune | Immune |

- The player who launched it is never hurt by it.
- Angry zombified piglins, and wolves that are angry at that player, are never immune.
- Peaceful difficulty has no hostile mobs, so the first row does not apply there.
- Vanilla's protection after a hit stays in place: a mob ignores equal damage for 10 ticks. At the shortest cooldown of 8 ticks, every second strike on the same mob therefore does nothing. This is intended, to keep close range use from being too strong.

### Damage

- It deals the damage of the weapon it came from, after vanilla weapon enchantments such as Sharpness.
- Looting on that weapon works on mobs it kills.
- Fire Aspect and Knockback on that weapon work too. Without Fire Aspect it does not set mobs on fire, although it looks like flame.
- If the hand that launches it holds a weapon imbued by [lightning strike](skill-tree.md#lightning-strike), the launch uses up the imbuement. The flame weapon then deals double damage to every mob it hits in that flight, not only the first. This is the rule for now.

### Hitting blocks

It never damages blocks. It bounces off, then flies straight towards:

| When it bounces | Heads for |
| --- | --- |
| Before reaching the target position | The target position |
| After the target position, before 75% of the circle | The source position |
| After 75% of the circle | The player's current position |

When the target position is on a block, hitting that block counts as reaching the target position. The flame weapon then heads
for the source position.

## Timing

Calculated from the rules above, for a player who stands still and a flight without bounces. One tick is 0.05 s.

| Source to target | Reaches target | Leaves the circle | Returns to player | Can use again |
| --- | --- | --- | --- | --- |
| 2 blocks (skill key only) | 3.1 ticks | 4.7 | 6.1 | 8 (the minimum) |
| 4 blocks | 6.3 | 9.4 | 12.3 | 12.6 |
| 6 blocks | 9.4 | 14.1 | 18.4 | 18.8 |
| 10 blocks | 15.7 | 23.6 | 30.6 | 31.4 |

- The flame weapon gets back just before the next strike is ready. Moving away by about a block is enough to have two in the air.
- At 10 blocks the target has about 0.8 seconds to move.
- The minimum cooldown only matters for targets closer than about 2.5 blocks.

## Notes for building it

- **Finding the target.** In survival, vanilla only looks for entities within 3 blocks of the player's eyes. The ability needs its own check out to 10 blocks, and the server has to confirm the result.
- **The 10 block limit.** No point on the circle is further from the source than the target is. The limit therefore only matters on the way back to a player who has moved.
- **Measuring the 10 blocks.** The player aims from the eyes, but the source position is the hand. Check the distance to the target from the source position too, or a target near the edge could lie just outside the limit.
- **Damage enchantments.** Smite, Bane of Arthropods and Impaling depend on the mob, so work out the damage for each mob it hits.
- **Looting.** Vanilla reads Looting from the killer's main hand at the moment of the kill. The player may have switched items by then, or launched it from the offhand. The flame weapon has to remember the weapon it came from.

## Open questions

**Flight**

- What does it do at the 10 block limit, when the player is further away than that? Proposal: it waits at the edge, at the point nearest the player, and continues if they come back before its 10 seconds are up.
- After a bounce, where does it go once it gets there? Proposal: from the target to the source, and from the source to the player.
- Does it pass through the mobs it hits? These pages assume so, since it can hit several per flight.

**Damage**

- Does the weapon lose durability?
- In vanilla, swinging again too soon weakens a hit. Does that weaken the flame weapon? Proposal: no, because it has its own cooldown.
- Do walls between the player and the mob prevent it from starting?

**Who it damages**

- Where do other neutral mobs belong, such as endermen, iron golems, calm wolves and calm zombified piglins? Proposal: hostile while angry at the player, otherwise passive.
- Do zombified piglins have to be angry at this player, like wolves, or at anyone?
- Should the player's own pets, tamed cave trolls and mount be safe? As written, they can be hit when a passive mob or a player is the target.
- Should it respect servers where players cannot hurt each other?

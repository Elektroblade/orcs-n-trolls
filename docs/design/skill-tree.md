# Skill tree

Players earn skill points by killing the mod's bosses, and use skills while holding high-tier weapons.

**State:** planned. Nothing here is built. Two abilities are described so far.

## Requirements

### Using skills

- Skills are available while holding a weapon of Murynstil or a higher tier. Murynstil is the highest tier the mod has today.
- The [Nebzul Blade](nebzul-blade.md) allows skills too. It counts as a melee weapon.
- The mod adds three key bindings for them, set to **U**, **I** and **O** by default.
- Each key belongs to a slot. Players choose which skill goes in each slot, in the skill tree menu.

**What counts as a weapon**

| Type | Items |
| --- | --- |
| Melee | Swords, daggers, axes, pickaxes, shovels, hoes, and tridents when not thrown |
| Ranged | Bows, crossbows, and thrown tridents |

The Murynstil trident is not recognised as Murynstil gear yet, which has to be fixed first. See
[known issues](../dev/known-issues.md#murynstil-gear).

### Skill points

| Kill | Points |
| --- | --- |
| A player's first kill of each boss in a world | 2 |
| Every later kill of that boss | 1 |

- Only bosses from this mod count: [Gorthir](gorthir.md) now, and the [witch-king of Marband](minas-muryn.md) and the [balrog](balrog.md) later.
- First kills are tracked separately for each boss, each player and each world.

### Unlocking skills

- Each skill costs 2 skill points for now. This may be rebalanced after playtesting.
- Certain bosses unlock the ability to spend points on certain skills. Until then, a player cannot buy those skills, however many points they have.

### Abilities

A skill is melee, ranged or both. This decides which attacks it works with.

| | Name | Type | How it is used | In short |
| --- | --- | --- | --- | --- |
| 1 | [Lightning strike](#lightning-strike) | Melee and ranged | With a key | Imbues the held weapon, so its next strike deals double damage |
| 2 | [Circumference strike](circumference-strike.md) | Melee | With a key, or by swinging at a mob out of reach. Must be in a slot. | Sends a flaming copy of the weapon around a circle, through the target and back |

More skills will be planned later.

## Lightning strike

1. Lightning appears to strike the items in the player's hands.
2. When the animation ends, each of those items that is Murynstil or a higher tier becomes imbued. See [which item is imbued](#which-item-is-imbued).
3. The next strike with an imbued weapon deals double damage.
4. The imbuement is removed when the player strikes a mob with that weapon. Bows and crossbows differ, as shown below.

**While imbuing**

- The animation takes 22 ticks (1.1 seconds). That is longer than a Murynstil sword (12.5 ticks) or axe (20 ticks) needs between two full-strength swings, so imbuing always costs some attack speed.
- Until it ends, the player's horizontal movement is 40% slower.
- Until it ends, the main hand cannot be used for anything. That includes another lightning strike, and a circumference strike from the main hand.
- There is no other cooldown.

### Which item is imbued

The skill remembers two slots when it is activated, with the type of item in each: the selected hotbar slot and the offhand
slot. When the animation ends, each slot is checked on its own:

| In that slot at the end | Result |
| --- | --- |
| An item of the same type | It is imbued, even if the player has since selected another hotbar slot |
| Another type of item, or nothing | Nothing in that slot is imbued |

Only the type has to match. If a Murynstil sword is replaced by another Murynstil sword in the same slot, the new one is imbued.

### How the imbuement is used

It is both a melee and a ranged skill:

| Imbued weapon | Melee hit | Thrown or shot |
| --- | --- | --- |
| Melee weapon | Double damage, imbuement removed | |
| Trident | Double damage, imbuement removed | Double damage, imbuement removed. A throw that misses keeps it until the trident hits something alive. |
| Bow or crossbow | No effect, imbuement stays | The shot carries the imbuement away from the weapon, and deals the double damage. It is lost if the shot misses. |

An imbued weapon that launches a [circumference strike](circumference-strike.md#damage) passes its imbuement to the flame weapon.

**When the damage is doubled**

1. The weapon's damage is worked out as in vanilla, including all offensive enchantments such as Sharpness.
2. The result is doubled.
3. The target's defences then apply as usual: armour, armour toughness and Protection enchantments.

Vanilla adds critical hits before step 2 (checked in 1.20.1), so they are doubled as well.

**Look of an imbued weapon**

- A whitish blue 3D outline surrounds the weapon, following its shape and slightly larger than it.
- Its texture is animated. The effect is comparable to the wither's armour.
- It uses the colours of vanilla lightning.

**What vanilla does, for reference** (checked in 1.20.1)

- Lightning is a single colour, `#737380` at 30% opacity. It is added to whatever is behind it, and its layers overlap, which is what makes the middle look whitish blue. The outline needs the same additive drawing to match.
- The wither's armour is its own model drawn slightly larger, with a texture that scrolls across it.

## Dual wielding

A later addition to the skill tree, not designed yet. What is known so far:

- Players will be able to attack with a weapon in the offhand by right clicking.
- A trident, bow or crossbow in the offhand is thrown or shot instead, as in vanilla. A trident with Riptide follows vanilla too: it launches the player, and only works in water or rain.
- With [circumference strike](circumference-strike.md#left-and-right-hands) in a slot, a melee attack with the offhand can also launch a flame weapon.

**How vanilla handles right click** (checked in 1.20.1)

1. The main hand goes first: the mob or block in the crosshair, then the item itself.
2. The offhand only gets a turn if the main hand did nothing.

With a trident in the main hand and a block in the offhand, right click readies the trident and the block is not placed. The
block is placed only when the trident cannot be thrown: it has Riptide and the player is not in water or rain, or it is about
to break. Right clicking something usable, such as a chest, opens it before either item is used.

## Open questions

**Skill tree**

- Which boss unlocks which skills? Are lightning strike and circumference strike available from the start?
- Does a player unlock them by killing the boss, and separately for each player and world, like the first kill bonus?
- How is the skill tree menu laid out, and how do players open it?
- When several players fight a boss, who gets points: the one who lands the last hit, or everyone who took part?

**Lightning strike**

- Does the imbuement run out over time, and does it stay if the weapon is dropped, stored or given to someone else?
- Is the lightning only for show? The wording "appears to strike" suggests it should not hurt anyone, start fires or charge creepers.
- Does hitting a player use up the imbuement, as hitting a mob does?
- One shot can hit several mobs, with Multishot (three arrows) or Piercing. Is the damage doubled for all of them, or only the first one hit? Proposal: all of them, to match the flame weapon.

**Balance, for playtesting**

- A player who imbues between all their swings deals double damage with every hit, but swings only once every 22 ticks. Over time that is about 1.1 times the normal damage with a sword, and about 1.8 times with an axe. Is that difference acceptable?

**Dual wielding**

- Which comes first when the main hand item also uses right click? Proposal: keep vanilla's order, described [above](#dual-wielding). The offhand weapon then attacks only when the main hand item does nothing. A sword never gets in the way, but a trident, bow or crossbow in the main hand usually would.

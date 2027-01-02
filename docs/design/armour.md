# Armour

Vanilla has three hard limits on armour. The mod will change all of them:

- Armour never blocks more than 80% of a hit. This becomes a curve that keeps rising towards 100% without reaching it.
- However strong a hit is, a fifth of the armour always counts. This becomes a curve that fades towards 0 without reaching it.
- Armour never counts more than 30 points. This limit is removed.

**State:** planned. Nothing here is built. Today the mod uses vanilla's armour rules unchanged.

## Requirements

### Above 80%

- Up to 80%, armour works as in vanilla.
- Above 80%, every further 2.5 armour points bring the reduction 25% closer to 100%.
- A hit first cuts through some of the armour, as in vanilla. The curve only applies if what is left is still above 80%, which is 20 armour points.

| Armour left after the hit cuts through | Vanilla | New |
| --- | --- | --- |
| 20 | 80% | 80% |
| 22.5 | 80% | 85% |
| 25 | 80% | 88.75% |
| 27.5 | 80% | 91.6% |
| 30 | 80% | 93.7% |
| 35 | not possible | 96.4% |
| 40 | not possible | 98.0% |

### Armour points and toughness

- Vanilla's limit of 30 armour points is removed in all circumstances: for players, mobs, items and commands.
- Armour toughness may be negative, which vanilla does not allow. [Nebzul and fell beasts](nebzul-and-fell-beasts.md#armour) need it. The lower the toughness, the more armour a hit cuts through.

### Very strong hits

- Until a hit has cut through 80% of the armour, everything works as in vanilla.
- From there, the armour that is left fades towards 0 instead of stopping at a fifth.
- Each time a hit cuts through another tenth of the full armour, a quarter of what is left goes. This mirrors the curve above 80%.

| Hit cuts through, compared with the full armour | Armour left, vanilla | Armour left, new |
| --- | --- | --- |
| 80% | 20% | 20% |
| 90% | 20% | 15% |
| 100% | 20% | 11.3% |
| 120% | 20% | 6.3% |
| 150% | 20% | 2.7% |
| 200% | 20% | 0.6% |

## Formula

```
cut  = damage / (2 + toughness / 4)                as in vanilla
if cut is 0.8 * armour or less:   left = armour - cut
if cut is above 0.8 * armour:     left = 0.2 * armour * 0.75 ^ ((cut - 0.8 * armour) / (0.1 * armour))

if left is 20 or less:   reduction = left / 25     as in vanilla
if left is above 20:     reduction = 1 - 0.2 * 0.75 ^ ((left - 20) / 2.5)
```

Both curves work for any value, not only whole steps. The parts meet exactly where they change over, so there is no jump.

Vanilla has no name for a hit cutting through armour. Armour toughness is the stat that works against it.

## What changes

- **Full Murynstil** (24 armour, 16 toughness) gets better against hits below 24 damage. Stronger hits already bring it down to 80% or less.
- **Full netherite and diamond change only against very strong hits.** They give 20 armour, and any hit takes that below 80%.
- **Everyone takes more from very strong hits.** The fade starts at a hit of `0.8 * armour * (2 + toughness / 4)`, as in the table below. Light armour reaches it soonest.
- **Mobs** follow the same rule as players, which matters for the [balrog](balrog.md) and the [nebzul](nebzul-and-fell-beasts.md#armour).
- **Protection enchantments and the Resistance effect** still come afterwards, as in vanilla.

| Hit on full Murynstil | Damage taken, vanilla | Damage taken, new |
| --- | --- | --- |
| 5 | 1.0 | 0.7 |
| 10 | 2.0 | 1.5 |
| 15 | 3.0 | 2.5 |
| 20 | 4.0 | 3.7 |
| 24 to 115 | 4.8 or more | Same as vanilla |

| Armour | The fade starts at a hit of | Example hit | Damage taken, vanilla | Damage taken, new |
| --- | --- | --- | --- | --- |
| Full leather (7 armour) | 11.2 | 20 | 18.9 | 19.8 |
| Full iron (15) | 24 | 40 | 35.2 | 39.0 |
| Full diamond (20, toughness 8) | 64 | 80 | 67.2 | 72.8 |
| Full netherite (20, toughness 12) | 80 | 100 | 84.0 | 91.0 |
| Full Murynstil (24, toughness 16) | 115.2 | 150 | 121.2 | 135.6 |

## Notes for building it

- Vanilla's 80% limit and its fifth of the armour are both in `DamageUtil.getDamageLeft`, so one mixin there covers players and mobs.
- With 0 armour, the fade would divide by zero. Skip the whole formula then and leave the damage as it is.
- The limit of 30 is the maximum of the `generic.armor` attribute, stored in `ClampedEntityAttribute`. Raising that maximum covers everything that uses the attribute. Armour is still rounded down to a whole number.
- Armour toughness has its own limits in vanilla, 0 to 20. The lower one has to be reduced, but must stay above -8, where the formula divides by zero. Proposal: -7.9.

# True damage

Damage that armour cannot reduce. It makes light weapons, such as daggers, useful against heavily armoured enemies like the
[nebzul](nebzul-and-fell-beasts.md#armour) and the [balrog](balrog.md).

**State:** planned for later. Nothing here is built, and the mod has no daggers yet.

## Requirements

- True damage ignores armour and armour toughness.
- It also gets through Protection enchantments. A separate "true protection" enchantment may be added later to reduce it.
- Shields block it like any other attack.
- Certain weapons deal it, daggers in particular. A weapon can deal some or all of its damage as true damage.
- Vanilla enchantments such as Sharpness only ever add regular damage, also on a weapon that deals true damage.
- The first weapon with it is the [Nebzul Blade](nebzul-blade.md), the dagger that ordinary nebzul carry. It deals 3 true damage.
- Fire hurts nebzul with true damage: Fire Aspect, flint and steel, Flame arrows and lava.

For example, with a dagger that deals 4 true damage and has Sharpness adding 3, armour reduces the 3 and leaves the 4 alone.

## What vanilla offers (checked in 1.20.1)

- Damage types can be listed in the tags `bypasses_armor` and `bypasses_enchantments`. The warden's sonic boom is in both, so it already works like true damage, except that it goes through shields too.
- Protection enchantments still reduce burning. Armour does not reduce burning, but it does reduce the other kinds of fire damage:

| Fire damage | Vanilla type | Reduced by armour in vanilla |
| --- | --- | --- |
| Burning, from any source | `on_fire` | No |
| Standing in a fire, such as one lit with flint and steel | `in_fire` | Yes |
| Touching lava | `lava` | Yes |

- Everything in `bypasses_armor` also goes through shields, because that tag is listed inside `bypasses_shield`.

## Notes for building it

- True damage cannot simply use `bypasses_armor`, or it would go through shields. It needs a tag of its own, for example `orcsntrolls:true_damage`, that the armour and Protection calculations check. The [new armour rule](armour.md) changes the armour calculation anyway.
- For nebzul, `in_fire` and `lava` have to skip armour as well. Burning already does.
- A hit with both kinds of damage has to be dealt as two parts. Vanilla ignores the smaller part, because a mob is protected for 10 ticks after being hurt. Gorthir's laser already [solves this](gorthir-spark1.md#damage-and-invulnerability) with the `bypasses_cooldown` tag.
- The same protection swallows burn damage in the 10 ticks after a hit, so a mob that is hit quickly loses some of its burning. If Fire Aspect should always count against nebzul, it needs the same solution.

## Open questions

- Does the Resistance effect reduce it?
- Do critical hits, the Strength effect and [lightning strike](skill-tree.md#lightning-strike) increase the true part? Proposal: yes, each part grows and keeps its kind.
- Does a [flame weapon](circumference-strike.md) launched from a dagger deal true damage too? Proposal: yes.

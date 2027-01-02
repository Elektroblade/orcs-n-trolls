# Balrog

A future boss that shrugs off ordinary hits but is weak to very powerful ones.

**State:** planned. Nothing here is built.

## Requirements

- It is one of the mod's bosses, so killing it awards [skill points](skill-tree.md#skill-points).
- It has very high armour and no armour toughness.
- It is weak to particularly powerful hits. The aim, if possible:

| Hit | Damage it takes |
| --- | --- |
| 10 | 1 |
| 20 | 5 |

- It uses **armour 29 and toughness 0**, together with the mod's [new armour rules](armour.md). That comes close to the aim:

| Hit | Damage it takes |
| --- | --- |
| 5 | 0.5 |
| 10 | 1.3 |
| 15 | 2.5 |
| 20 | 4.8 |
| 30 | 13.2 |
| 40 | 25.6 |

From a hit of 46.4 upwards, its armour [fades towards 0](armour.md#very-strong-hits), so a hit of 60 deals 52.9.

## Why these values

- Under vanilla's own rule, armour never blocks more than 80%, so a hit of 10 would always deal at least 2.
- Low toughness is what lets strong hits cut through armour.
- Armour 33 with toughness -2.4 would meet both numbers. It was not chosen, because it seemed to need special code for this boss. That no longer applies, since the nebzul need negative toughness anyway.

## With lightning strike

[Lightning strike](skill-tree.md#lightning-strike) doubles damage before armour, so it is worth far more than double here:

| Full-strength hit, no enchantments | Damage | Damage it takes |
| --- | --- | --- |
| Murynstil sword | 9 | 1.1 |
| Murynstil sword, imbued | 18 | 3.6 |
| Murynstil axe | 11 | 1.5 |
| Murynstil axe, imbued | 22 | 6.2 |

## Open questions

- How much health does it have? With so little damage getting through, this decides how long the fight lasts.
- Some damage ignores armour completely, such as potions of Harming. Should the balrog resist that too, so it is not an easy way around the armour?
- Where is it found, how does it attack, and what does it drop?
- Which skills does it unlock?
- Is it an [ally](mob-relations.md) of the other mobs?
- Is "balrog" the final name? The mod's other names are altered, such as nebzul and Marband.

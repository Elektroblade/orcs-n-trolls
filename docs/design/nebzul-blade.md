# Nebzul Blade

The mod's first dagger: a very fast weapon whose damage armour cannot reduce.

**State:** planned. Nothing here is built.

## Requirements

- It is a dagger that deals **3 [true damage](true-damage.md)**.
- It recharges in **4 ticks** (0.2 s), so up to 5 full-strength hits per second. A Murynstil sword needs 12.5 ticks.
- That speed is for players. A nebzul attacks with it once every **0.7 seconds** (14 ticks).
- Every hit counts. It ignores vanilla's protection after a hit, which otherwise makes a mob ignore equal or smaller damage for 10 ticks.
- Players can use [skills](skill-tree.md#using-skills) while holding it, as with Murynstil weapons.
- It gets the same enchantment benefits as a Murynstil sword, so the same [raised maximum levels](../dev/murynstil.md#raised-enchantment-caps), such as Sharpness VI, Smite VI and Looting IV.
- Enchantments add regular damage, which armour does reduce.
- Sharpness and Smite add **half** their normal damage to each hit, because the blade hits so often. It still gains more from them over time than a sword does.

| Enchantment | Added per hit, sword | Added per hit, blade |
| --- | --- | --- |
| Sharpness VI | 3.5 | 1.75 |
| Smite VI | 15 | 7.5 |

## What that means in a fight

Calculated for a player who lands every hit at full strength, without critical hits. Nebzul have 50 health, and fell beasts 60.

| Weapon | Kills a nebzul in | Kills a fell beast in |
| --- | --- | --- |
| Nebzul Blade | 17 hits, 3.2 s | 20 hits, 3.8 s |
| Nebzul Blade, Sharpness VI | 17 hits, 3.2 s | 15 hits, 2.8 s |
| Nebzul Blade, Smite VI | 16 hits, 3.0 s | 7 hits, 1.2 s |
| Murynstil sword | 111 hits, 69 s | 8 hits, 4.4 s |
| Murynstil sword, Sharpness VI | 36 hits, 22 s | 5 hits, 2.5 s |
| Murynstil sword, Smite VI | 3 hits, 1.3 s | 3 hits, 1.3 s |

- Against a target without armour, Sharpness VI brings the blade to about 24 damage per second, compared with 20 for a Murynstil sword. With Smite VI against the undead, it is about 53 compared with 38.
- Against nebzul, Sharpness and Smite add almost nothing to the blade, because their armour stops the small regular part of each hit.
- The table assumes that armour reduces the regular part on its own, separately from the true part.
- A nebzul needs 7 hits to kill a player with 20 health, whatever armour they wear. That takes 4.2 seconds, if the player blocks none and does not heal.
- Real fights take longer. The player has to click 5 times per second, and vanilla blocks attacking for 10 ticks after a swing that hits nothing.

## Notes for building it

- In vanilla terms, 4 ticks is an attack speed of 5.
- Both the true and the regular part have to skip the protection after a hit, for example with the `bypasses_cooldown` tag. See [true damage](true-damage.md#notes-for-building-it).
- The raised maximum levels only apply to items the mod recognises as Murynstil tools, so the blade has to be added to that check.

## Open questions

- **Bane of Arthropods.** Does it add half as well? Proposal: yes, to match Sharpness and Smite.
- **Lightning strike.** Imbuing takes 22 ticks, in which the blade could have hit 5 times. Without enchantments it adds only 3 damage, so it is never worth it. Is that fine?
- **Circumference strike.** Does a flame weapon launched from the blade ignore the protection after a hit too? That protection was [kept on purpose](circumference-strike.md#who-it-damages) to limit close range use. Proposal: the flame weapon follows the normal rule, and only direct hits ignore it.
- **Getting one.** Do nebzul drop it, can it be crafted, or both? What repairs it, and how long does it last?

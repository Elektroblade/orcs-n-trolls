# Mobs

The orc soldier and uruk use the pattern in [architecture.md](architecture.md#timed-attacks). The cave troll has
[its own page](cave-troll.md), and so does [Gorthir](gorthir.md).

| | Orc soldier | Uruk | Cave troll | Porcupine |
| --- | --- | --- | --- | --- |
| Id | `orc_soldier_1` | `uruk_isen_1` | `cave_troll_1` | `porcupine` |
| Class | `OrcSoldier1Entity` | `UrukIsen1Entity` | `CaveTroll1Entity` | `PorcupineEntity` |
| Extends | `HostileEntity` | `OrcSoldier1Entity` | `AbstractHorseEntity` | `AnimalEntity` |
| Size (blocks) | 0.9 × 1.7 | 0.9 × 1.9 | 2.4 × 5.5 | 1 × 1 |
| Health | 18 | 22 | 70 | 15 |
| Attack damage | 3 | 6 | 14 | 2 |
| Speed | 0.3 | 0.2 | 0.3 (0.5 tamed) | 0.2 |
| Knockback / resistance | 0.3 / 0.1 | 0.4 / 0.3 | 1.05 / 0.8 | none |
| Attack ticks (hit / total) | 9 / 20 | 17 / 28 | 24 / 40 | vanilla, every 20 |
| Burns in daylight | Yes | No | Yes, unless wearing horse armour | No |
| Experience | 6 | 10 | 15 | 1 to 3 |

None of them has a loot table, so they drop no items of their own.

## Orc soldier and uruk

**AI**

- A vanilla `Brain` with core, idle and fight activities, built from vanilla tasks. `UpdateAttackTargetTask` picks a target and `MeleeAttackTask` calls `tryAttack`.
- `initGoals` also adds `SwimGoal`, `RevengeGoal` and `LookAtEntityGoal`, which run next to the brain. `RevengeGoal` sets the vanilla target, which the brain does not read. Fighting back works through `damage`, which stores the attacker as the brain's target for 200 ticks.
- They attack every living thing they can see within 16 blocks, except orcs, uruks, cave trolls and creepers. That includes animals, villagers, other monsters and Gorthir.

**Attack**

- It starts within about 2 blocks. The hit lands if the target is still within 1.5 × the attacker's width plus the target's width.
- Damage and knockback come from vanilla `Hoglin.tryAttack`: half the attack damage plus a random whole number below it.

**Uruk**

`UrukIsen1Entity` only changes timings, sounds, stats, experience and daylight burning. Its attribute method is also
called `createOrcSoldier1Attributes`, and hides the one in the parent class. It has its own model and renderer.

**Sounds** are vanilla: piglin and zoglin for the orc, zoglin for the uruk. `OrcSoldier1AttackGoal` is unused.

## Porcupine

- A vanilla-style animal. Beetroot tempts and breeds it, babies follow their parents, and `PorcupineRenderer` draws babies at half size.
- `RevengeGoal` makes it fight back when hurt, through `PorcupineAttackGoal`.
- `ATTACKING` is tracked data that replaces the vanilla attacking flag. While it is set, clients restart the attack animation every 40 ticks.
- Sounds are vanilla: fox, cat (hurt) and dolphin (death).

`PorcupineAttackGoal` extends vanilla `MeleeAttackGoal` and was meant to delay the hit until the animation strikes. That
code never runs. In 1.20.1 the vanilla method is `attack(LivingEntity, double)`, and the goal defines
`attack(LivingEntity)`, which is a different method. The porcupine therefore bites like a vanilla mob, at once and every
20 ticks, and its attack animation plays during the whole chase.

## Natural spawning

Only the [tower](world-and-items.md#blackstone-tower) spawns mobs naturally: orc soldiers and cave trolls. Uruks come from
its spawners. Porcupines do not spawn yet.

No mob registers a vanilla `SpawnRestriction`, so there is no rule about solid ground or darkness. The only light check
left is `PathAwareEntity.canSpawn`, which needs `getPathfindingFavor` to be 0 or more:

| Mob | `getPathfindingFavor` from | Can spawn at |
| --- | --- | --- |
| Orc soldier | `HostileEntity` | Light 11 or lower |
| Cave troll | `CaveTroll1Entity`, same as `HostileEntity` | Light 11 or lower |

The troll needs its own version because `AnimalEntity` wants light 12 or higher, or a grass block.

**Mid-air spawns:** on a test server, about 9 in 10 natural spawns in a generated tower had no solid block right below them,
for trolls and orc soldiers alike. Mob limits were not part of that test. A `SpawnRestriction` with `ON_GROUND` would stop
it. The user decided on 2026-12-31 to leave it as it is for cave trolls.

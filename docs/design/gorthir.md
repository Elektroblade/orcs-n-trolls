# Chief Lieutenant Gorthir

The boss at the top of the [blackstone tower](blackstone-tower.md). The tower's other mobs are to be his allies, and he will not
fear wolves: see [who fights whom](mob-relations.md).

## Attack combos

He has three combos. The names below are the ones used in the code.

| Name | Animation | Length | Type | State |
| --- | --- | --- | --- | --- |
| `melee1` | `GORTHIR_MELEE_1` | 2.95 s (59 ticks) | Three-hit melee | Working |
| `melee2` | `GORTHIR_MELEE_2` | 2.5 s (50 ticks) | Two-hit melee | Working |
| `spark1` | `GORTHIR_SPARK_1` | 1.65 s (33 ticks) | Laser from the left hand | Working |

- `melee1` hits at ticks 12, 26 and 43. `melee2` hits at ticks 19 and 32.
- He alternates the two melee combos, starting with `melee1`.
- `spark1` is used when the target is out of melee reach, with an 8 second cooldown.
- `spark1` has its own page: [gorthir-spark1.md](gorthir-spark1.md).

For how the working combos are built, see [the dev page](../dev/gorthir.md).

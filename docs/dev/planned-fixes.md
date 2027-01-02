# Planned fixes

**Nothing on this page is implemented.** It records what the user wants done about some of the
[known issues](known-issues.md), and how that could be built. Vanilla facts were checked against 1.20.1, but nothing was
tested in the game. When a fix is made, remove it here and in the known issues, and note it in the changelog.

| Fix | State |
| --- | --- |
| [Gorthir and his allies](#gorthir-and-his-allies) | Decided, solution proposed |

## Gorthir and his allies

**Decided:** see [who fights whom](../design/mob-relations.md).

### Allies leave one another alone

**Finding:** `OrcSoldier1Entity.shouldAttack` skips orcs, uruks and cave trolls when it looks for a target, but not Gorthir.
It is also not used when the orc is hurt: `damage` only asks `canTarget`, so an orc hit by another one fights back.

Wild trolls behave the same way in `CaveTroll1Entity`.

**Proposed solution:** make `canTarget(LivingEntity)` refuse allies in `OrcSoldier1Entity`, which `UrukIsen1Entity` inherits,
in `GorthirEntity`, and in `CaveTroll1Entity` while the troll is wild. The troll already overrides it to protect its owner.
Every route goes through it: looking for targets, `damage`, and the vanilla `RevengeGoal` and `ActiveTargetGoal`, whose
`TargetPredicate.test` calls it.

Keep the allies in one entity type tag, for example `orcsntrolls:tower_allies`, instead of a list in each class. The nebzul
and fell beasts can then be added to the tag.

A tag cannot tell wild trolls from tamed ones, so the check must also ask `isTamedCustom()`. Otherwise orcs would not fight
back against a player's troll. `shouldAttack` keeps orcs from attacking a tamed troll on sight, and can stay as it is.

### Gorthir ignores wolves

**Finding:** he inherits a `FleeEntityGoal` for wolves from `AbstractSkeletonEntity`.

**Proposed solution:** in `GorthirEntity.initGoals`, after `super.initGoals()`, remove it with
`goalSelector.clear(goal -> goal instanceof FleeEntityGoal)`. It is his only goal of that type.

### Wild wolves ignore Gorthir

**Finding:** vanilla `WolfEntity` has an `ActiveTargetGoal` for every `AbstractSkeletonEntity`, which includes Gorthir. It
applies to wild and tamed wolves.

**Proposed solution:** a mixin on `WolfEntity.initGoals` that replaces this goal with one whose predicate skips
`GorthirEntity` while the wolf is wild. Wolves still fight back when he hurts them, and tamed wolves still attack him.

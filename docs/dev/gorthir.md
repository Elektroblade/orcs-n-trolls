# Gorthir

| Class | Role |
| --- | --- |
| `entity.custom.GorthirEntity` | The boss: entrance, combos, boss bar, drops |
| `entity.ai.MeleeCombo` | Timing and hit box of one combo |
| `entity.custom.FlameWheelEntity` | The flaming eye that spawns him |
| `entity.client.GorthirModel`, `GorthirRenderer` | Blockbench model and its renderer |
| `entity.client.FlameWheelRenderer` | The eye and Gorthir's silhouette, drawn as animated flat quads |

Ids: `orcsntrolls:gorthir` and `orcsntrolls:flame_wheel`.

`GorthirEntity` extends vanilla `WitherSkeletonEntity`, which provides targeting and the melee goal that calls
`tryAttack`. The boss bar, entrance timer and no-despawn rule are modelled on vanilla `WitherEntity`.

## Stats

Health 250, attack damage 13, speed 0.3, knockback 1.5, knockback resistance 0.8, experience 500.
Size 1.2 × 4.0 blocks. Fire immune.

## Entrance

1. `FlameWheelEntity` waits in `IDLE` until a player is within 6 blocks, then switches to `FORMING` and locks its angle to that player.
2. After 8 ticks it creates Gorthir 2.5 blocks behind itself and calls `requestEntrance`.
3. `onSummoned` sets his health to a third and starts a 16-tick timer (`INVUL_TIMER`).
4. He walks through the eye at a fixed velocity, in `BossState.ENTRANCE`, to 1.5 blocks in front of it.
5. While the timer runs, `mobTick` heals him 62.5 every 4 ticks and fills the boss bar. When it ends it creates an explosion of power `5.0F` with fire, and plays the wither spawn sound (world event 1023).
6. On arrival, `finishEntrance` switches to `BossState.COMBAT`, adds his goals and removes the eye.

`initGoals` does nothing until the state is `COMBAT`. If he has no entrance target (spawn egg, `/summon`, or a
reloaded world), `tick` calls `finishEntrance` straight away, with full health and no explosion.

## AI

All his goals are inherited. Vanilla adds the melee goal itself, in the constructor of `AbstractSkeletonEntity`.

| Priority | Goal | Effect on him |
| --- | --- | --- |
| 2 | `AvoidSunlightGoal` | Avoids paths through sunlight during the day |
| 3 | `EscapeSunlightGoal` | None, because he is fire immune |
| 3 | `FleeEntityGoal` | Runs from wolves within 6 blocks. It ranks above attacking. |
| 4 | `MeleeAttackGoal`, speed 1.2 | Chases, and calls `tryAttack` within about 2.5 blocks of a player |
| 5, 6 | Wander and look around | |

He targets whoever hurt him, then players, then piglins, iron golems and baby turtles on land.
His follow range is the vanilla default of 16 blocks.

## Combos

| | `melee1` | `melee2` | `spark1` |
| --- | --- | --- | --- |
| Combo id | 0 | 1 | none |
| Status byte | 4 | 5 | none |
| Animation | `GORTHIR_MELEE_1` | `GORTHIR_MELEE_2` | `GORTHIR_SPARK_1` |
| Total ticks | 59 | 50 | 33 (animation only) |
| Damage ticks | 12, 26, 43 | 19, 32 | none |

`spark1` has an animation and an `AnimationState`, but nothing starts it. Its plan is in
[the design page](../design/gorthir-spark1.md).

`tryAttack` alternates between the two melee combos. `lastComboId` starts at 1, so `melee1` comes first. Then `tick` runs:

- **Before the commit tick (2):** he keeps looking at the target.
- **At the commit tick:** his body snaps to face the target once.
- **After it:** rotation is held and horizontal movement is zeroed until the combo ends.
- **On each damage tick:** his bounding box, expanded and moved forward by the combo's values, is tested against the target.

Only the stored target can be hit. Others standing nearby are not.

`applyAttack` deals half his attack damage plus a random whole number below it, after multiplying by 0.5 on Easy
or 1.5 on Hard. On Normal that is 6.5 to 18.5. Vanilla then applies its own difficulty scaling for players.
`applyAttack` and `knockback` are nearly identical to the ones in `CaveTroll1Entity`, and the maths follows vanilla `Hoglin`.
His hits do not apply the wither effect, because `tryAttack` does not call the wither skeleton version.

## Other behaviour

- **Spawning:** `initialize` skips `super`, because the wither skeleton version lowers his attack to 4 and gives him a stone sword.
- **Despawning:** `checkDespawn` only removes him on Peaceful, like the Wither.
- **Falling:** the first 9 blocks of extra fall distance are ignored.
- **Drops:** always one `murynstil_upgrade_smithing_template`, added in `dropEquipment`. A charged creeper kill also drops a wither skeleton skull, from vanilla. The `doMobLoot` game rule turns both off.
- **Sounds:** vanilla wither sounds, and piglin brute steps.
- **Tracked data:** two fields are registered against his own class (ids 16 and 17) and four against `WitherEntity` (ids 20 to 23). Read [known-issues.md](known-issues.md#possible-crashes) before adding one.
- **Unused leftovers from `WitherEntity`:** `HAND_TARGET_PREDICATE`, `shouldRenderOverlay` and the tracked entity ids. `ACTIVE_COMBO` is sent to clients, but nothing reads it.

## Rendering

`GorthirModel.setAngles` resets every bone, then adds the head, walk, idle, combo and death animations on top of
each other. Bones useful for effects: `shoulder_left` → `elbow_left` → `item_left`, all under `torso`.
`item_left` has no cube of its own. The sword is part of the model, on `item_right`.

`FlameWheelRenderer` draws 8 × 8 block quads, showing each frame of a horizontal sprite sheet for 2 ticks:

| Sheet | Frames | Shown | Lighting |
| --- | --- | --- | --- |
| `flaming_eye_idle` | 8 | Always, looping | Full-bright, `RenderLayer.getEntityTranslucentEmissive` |
| `gorthir_silhouette_idle` | 8 | In `IDLE`. Plays once, then holds the last frame. | Normal, `RenderLayer.getEntityTranslucent` |
| `gorthir_silhouette_forming` | 16 | In `FORMING` | Normal, `RenderLayer.getEntityTranslucent` |

In `IDLE` the quads turn to face the camera. In `FORMING` they use the locked angle, rounded to 5°.

# Gorthir

| Class | Role |
| --- | --- |
| `entity.custom.GorthirEntity` | The boss: entrance, combos, boss bar, drops |
| `entity.ai.MeleeCombo` | Timing and hit box of one melee combo |
| `entity.ai.Spark1Attack`, `GorthirSpark1Goal` | Timing, aiming and firing of `spark1`, and the goal that starts it |
| `entity.custom.GorthirLaserEntity` | The laser |
| `entity.custom.GorthirAnimations` | Chooses which animation plays on clients |
| `entity.custom.FlameWheelEntity` | The flaming eye that spawns him |
| `entity.client.GorthirModel`, `GorthirRenderer` | Blockbench model and its renderer |
| `entity.client.FlameWheelRenderer` | The eye and Gorthir's silhouette, drawn as animated flat quads |
| `entity.client.GorthirSpark1Feature`, `GorthirLaserRenderer` | Effects of `spark1`. Listed under [Rendering spark1](#rendering-spark1). |

Ids: `orcsntrolls:gorthir`, `orcsntrolls:flame_wheel` and `orcsntrolls:gorthir_laser`.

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

All his goals but one are inherited. Vanilla adds the melee goal itself, in the constructor of `AbstractSkeletonEntity`.

| Priority | Goal | Effect on him |
| --- | --- | --- |
| 2 | `GorthirSpark1Goal` | Starts `spark1`, see [below](#spark1) |
| 2 | `AvoidSunlightGoal` | Avoids paths through sunlight during the day |
| 3 | `EscapeSunlightGoal` | None, because he is fire immune |
| 3 | `FleeEntityGoal` | Runs from wolves within 6 blocks. It ranks above attacking. |
| 4 | `MeleeAttackGoal`, speed 1.2 | Chases, and calls `tryAttack` within about 2.5 blocks of a player |
| 5, 6 | Wander and look around | |

He targets whoever hurt him, then players, then piglins, iron golems and baby turtles on land.
His follow range is the vanilla default of 16 blocks.

Vanilla wolves target every `AbstractSkeletonEntity`, so they attack him on sight. A change is [planned](planned-fixes.md#gorthir-and-his-allies).

## Combos

| | `melee1` | `melee2` | `spark1` |
| --- | --- | --- | --- |
| Combo id | 0 | 1 | none |
| Status byte | 4 | 5 | 6 |
| Animation | `GORTHIR_MELEE_1` | `GORTHIR_MELEE_2` | `GORTHIR_SPARK_1` |
| Total ticks | 59 | 50 | 33 |
| Damage ticks | 12, 26, 43 | 19, 32 | Fires at 18 |

`tryAttack` alternates between the two melee combos. `lastComboId` starts at 1, so `melee1` comes first. Then `tick` runs:

- **Before the commit tick (2):** he keeps looking at the target.
- **At the commit tick:** his body snaps to face the target once.
- **After it:** rotation is held and horizontal movement is zeroed until the combo ends.
- **On each damage tick:** his bounding box, expanded and moved forward by the combo's values, is tested against the target.

Only the stored target can be hit. Others standing nearby are not.

`rollAttackDamage` gives half his attack damage plus a random whole number below it, after multiplying by 0.5 on Easy
or 1.5 on Hard. On Normal that is 6.5 to 18.5. Vanilla then applies its own difficulty scaling for players.
`applyAttack` and `knockback` are nearly identical to the ones in `CaveTroll1Entity`, and the maths follows vanilla `Hoglin`.
His hits do not apply the wither effect, because `tryAttack` does not call the wither skeleton version.

### Animations on clients

Vanilla adds running animations together, so only one of his may run at a time. `handleStatus` passes each attack to
`GorthirAnimations`, which stops the others, plays it for its full length, and then starts the idle again. It counts the
ticks itself, because clients never know when `isAttacking` is set. It needs no tracked data.

## spark1

The requirements and palette are in [the design page](../design/gorthir-spark1.md).

**Starting.** `GorthirSpark1Goal` starts it when the target is visible and out of melee reach, no combo is running and the
cooldown is over. Out of reach means `isInAttackRange` is false, the same test `MeleeAttackGoal` uses. The goal holds the
movement controls and cannot be interrupted, so he does not chase or flee meanwhile. `startSpark1` leaves
`pendingAttackTarget` empty, which keeps the melee part of `tick` idle.

**Timing.** `Spark1Attack.tick` runs on the server. Its tick 0 is the tick the animation starts on.

| Tick | What happens |
| --- | --- |
| 0 to 6 | His body follows the target, up to 15° per tick |
| 7 | The middle of the target's hit box is stored |
| 7 to 14 | He turns the rest of the way. This ends before tick 18 because clients smooth rotation. |
| 18 | The laser is fired from his left hand |
| 33 | The attack ends, and the 160-tick cooldown starts |

**Aiming.** `HAND_FORWARD`, `HAND_LEFT`, `HAND_UP` and `FOREARM_YAW` describe the pose of `GORTHIR_SPARK_1` from 0:00:80 to
0:01:20. **If that animation or the arm's model changes, recalculate them.** On clients, `tick` also copies his yaw to his
body, because vanilla lets the body lag behind the head.

### The laser

`GorthirLaserEntity` extends `ThrownEntity` for its owner handling, but replaces `tick`, so vanilla gravity, drag and
collision do not apply. `ProjectileEntity` itself cannot be extended, because its constructor is not public.

- **Collision:** `sweepEntities` remembers where nearby mobs were a tick ago and tests movement relative to each one. A mob that runs past the laser between two ticks is still hit. Blocks are tested first, and limit how far mobs can be hit.
- **Point blank:** `Spark1Attack.fire` also tests the line from his body to his hand.
- **Damage:** `rollAttackDamage` plus 2 for a direct hit, then an explosion of power `2.0F` with fire. Gorthir is passed as the explosion's entity, so he is not hurt.
- **Damage types:** `ModDamageTypes` holds the keys, and the types are in `data/orcsntrolls/damage_type`. Both are in the `minecraft:bypasses_cooldown` tag. Without that, vanilla's 10 ticks of protection after a hit would cancel the weaker of the two.
- **End of flight:** it removes itself after 128 blocks, or before entering a chunk the server is not simulating. It is never saved.
- **Clients** move it themselves and stop it at blocks. Only the server decides what it hits.

### Rendering spark1

| Class | Role |
| --- | --- |
| `GorthirSpark1Feature` | A `FeatureRenderer` that draws the sparks, hand fire and halo |
| `Spark1Sparks` | When each spark starts and arrives, and its colour |
| `Spark1Paths` | Creates the routes, as spirals around his limbs and torso. Points are relative to bones. **Keep these in step with `GorthirModel`.** |
| `Spark1Route` | One finished route, and where a spark is on it |
| `Spark1Palette` | Colours from the reference image |
| `GlowQuads` | Draws full-bright quads and boxes. Use it for other glowing effects. |
| `GorthirSparkParticle` | One spark of the burst when the laser appears. The type is in `particle.ModParticles`. |
| `GorthirLaserRenderer` | The beam, a softer shell around it, and a glow at its tip |

- The burst is 13 vanilla particles, spawned by `GorthirLaserEntity.onSpawnPacket`. They are particles because they fly through the world on their own and must not follow his arm. `BURST_SPEED` is half the laser's `SPEED`. Their colour and opacity change every frame, because a flight only lasts 3 to 7 ticks. The packet also arrives when a laser in flight comes into range, so it only bursts near its owner.
- The halo at his hand and the flare at the front of the laser share `gorthir_laser_halo_50pc` (16 × 16). The flare is drawn larger, so its pixels look bigger. `gorthir_laser_halo` is the 32 × 32 original and is no longer used.
- Everything is timed by `spark1AnimationState`, so it cannot drift from the animation.
- The sparks are random, but seeded per attack by `GorthirAnimations.getAttackSeed`, so they stay the same from frame to frame.
- A route has two lengths. The one along his body, without curls, decides where a wave starts. The one including curls decides how fast a spark moves.
- Sparks only move onto and off his torso at the front or back, and pass his sides below the arms, because his arms and head are in the way elsewhere. 30,000 random routes were traced against the resting model, and none went inside him.
- All of it uses `RenderLayer.getEntityTranslucentEmissive`. That layer still shades by direction, so `GlowQuads` always passes a normal that points up.
- Textures: `spark`, `gorthir_hand_fire` (16 frames), `gorthir_laser` (16 frames) and `gorthir_laser_halo_50pc`. They were generated from the palette, not copied from the reference image.

## Other behaviour

- **Spawning:** `initialize` skips `super`, because the wither skeleton version lowers his attack to 4 and gives him a stone sword.
- **Despawning:** `checkDespawn` only removes him on Peaceful, like the Wither.
- **Falling:** the first 9 blocks of extra fall distance are ignored.
- **Drops:** always one `murynstil_upgrade_smithing_template`, added in `dropEquipment`. A charged creeper kill also drops a wither skeleton skull, from vanilla. The `doMobLoot` game rule turns both off.
- **Sounds:** vanilla wither sounds, and piglin brute steps. Firing the laser plays the wither's shooting sound.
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

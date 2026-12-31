# spark1: Gorthir's laser

Sparks run along Gorthir's body into his left hand, gather into a red fire, and fire as a laser that explodes on impact.

**State:** built, and tested in a development copy of the game. Not yet played in a normal game, so the look and
balance may still need adjusting. How it works is described in [the dev page](../dev/gorthir.md#spark1).

Times are in Blockbench format, `m:ss:cc`, so `0:00:35` is 0.35 s. One tick is 0.05 s.

## Timeline

| Time | Tick | What happens |
| --- | --- | --- |
| 0:00:35 | 7 | Gorthir locks the target's location. The first 3 sparks leave his left shoulder. |
| every 0:00:05 after | every tick | More sparks appear, each time starting further from his left hand. |
| 0:00:60 | 12 | The last sparks appear, at the very tips. |
| 0:00:70 | 14 | The first sparks reach his left hand. |
| 0:00:80 | 16 | Every spark has arrived. |
| 0:00:90 | 18 | The laser fires. The halo appears in front of his left hand, and 13 sparks fly out of it. |
| 0:01:00 | 20 | The hand fire has been shrinking into his palm since 0:00:90. |
| 0:01:05 | 21 | The hand fire is gone. |
| 0:01:20 | 24 | The halo is gone. |
| 0:01:65 | 33 | The animation ends. |
| about 0:01:05 to 0:01:25 | 21 to 25 | The 13 sparks finish fading away, one by one. |

## Requirements

### When he uses it

- He uses `spark1` when his target is out of melee reach, with an 8 second cooldown (160 ticks) between uses.

### Aiming

- The target's location is frozen at 0:00:35, which gives the target a chance to dodge.
- His whole body turns on the Y axis to face it, the way vanilla mobs turn. This is not a limb animation.
- By 0:00:90 his left forearm points along the laser's direction, as seen from above.
- The forearm's up and down angle stays as animated. The laser itself tilts up or down as needed, on a straight line from the tip of his left hand to the frozen target location.

### Sparks

- Each spark is a single pixel travelling along the surface of his body to his left hand.
- Sparks spiral around his body for a 3D feel. Each one curls by a random amount and direction, up to about one full turn.
- The first wave is 3 white sparks, from the left shoulder.
- Origins move outward with each wave, towards the tips of both legs, the right hand and the top points of his crown. The last sparks start at the very tips, at 0:00:60.
- Origins move outward at a uniform rate, set by whichever tip is furthest away. Some noise keeps the sparks from travelling in clumps.
- Sparks travel fast enough that all of them arrive by 0:00:80.

### Spark colour

- Sparks start at the brightest colour of the solar flare, with random noise down to 5% darker red.
- The first sparks have darkened to one of the star's darker reds by the time they reach the hand.
- Later sparks are more powerful and stay closer to the star's brighter points.

### Hand fire

- Arriving sparks gather into a red fire in and around the left hand, wrapping around the wrist.
- As more arrive it gets larger and brighter, and its movement gets faster and more ecstatic until 0:00:90.
- From 0:00:90 it keeps animating while it shrinks into his palm.

### Halo

- A separate mesh in front of the left hand, from 0:00:90 to 0:01:20.
- It is a bloom around the blast, so the laser appears to come out of his body.
- It has slightly erratic flares sticking out near its centre.
- Its image is `gorthir_laser_halo_50pc`, half the width and height of the first version. At his hand it is also drawn half as large, so the pixels keep their size.

### Burst

- 13 single-pixel sparks fly out of his left hand in all directions when the laser appears.
- Each one flies 3 to 6 blocks, at about 1 block per tick. That is half the speed of the laser.
- Their colours start from various bright colours of the star, and end 50% darker.
- They start solid and fade away completely by the end. Colour and opacity change evenly over the whole flight.

### Laser

- A separate projectile, `gorthir_laser`, spawned at 0:00:90 and travelling towards the frozen target location.
- It travels at 2 blocks per tick.
- It disappears after 128 blocks (64 ticks) if it hits nothing.
- It must not pass through a mob without hitting it, even one running towards it.
- It uses the brighter half of the star's colours, both as its palette and as the noise its texture follows.
- Its texture is animated like coals at the bottom of a real fire: the brightest parts fade and revive over time.
- Its front has a flare with the same image as the halo, drawn at the size the first version had.
- It stops at the first block or entity it hits and explodes. The explosion is like the one when Gorthir spawns, but weaker. His is power `5.0F` with fire, and the laser's is `2.0F` with fire.
- A direct hit also deals its own damage: whatever his melee deals, plus 2.
- The direct hit must not protect the target from the explosion, or the explosion from the direct hit.

## Palette

All colours come from the red dwarf in this image.

![Red dwarf star with a solar flare](reference/spark1-red-dwarf.png)

These were sampled from the image, with the star's pixels ranked by brightness:

| Use | Colours |
| --- | --- |
| Flare, brightest | `#FFFFFF` `#FEFFFA` `#FEFEEE` |
| Flare, outer | `#FEFECE` `#FDF9AE` `#FCE4A2` |
| Star, brighter half (laser) | `#76281E` `#883124` `#95422F` `#B35D3A` `#DF905C` `#FBC37D` `#FEF7B2` |
| Star, darker half (faded sparks) | `#5D1E18` `#4D1C16` `#411813` `#2D1410` |

The image's source and licence are not recorded. It is a reference only and is not packaged with the mod.

## Can the sparks be drawn without changing Gorthir's texture?

Yes. His character texture stays untouched, and the sparks need no Blockbench mesh either.

The proposal is a vanilla `FeatureRenderer`, the mechanism behind armour and glowing eyes. It runs after
Gorthir's model is posed and draws each spark as a tiny glowing square, positioned from the bones, so the
sparks follow his limbs as they move.

The alternative was an animated overlay texture on his existing model. That would not work here: his six
crown points share one patch of the texture, so a spark on one would show on all six. Sparks would also
have to jump between unconnected patches of the texture.

The hand fire can be drawn by the same renderer. The halo is a flat glowing quad in front of the hand,
the same technique `FlameWheelRenderer` already uses.

## Implementation notes

Written before it was built, and kept for the reasoning. [What was built differently](#what-was-built-differently) comes at the end. Each piece is its own class, to stay under 300 lines.

| Piece | Approach |
| --- | --- |
| Choosing the attack | A new goal, placed above the melee goal so he stops chasing while he fires |
| Attack timing | A new ranged combo class. `MeleeCombo` does not fit, because it requires damage ticks and a hit box. |
| Starting it on clients | Entity status byte 6, following the existing 4 (`melee1`) and 5 (`melee2`) |
| Spark, fire and halo timing | Read from `spark1AnimationState`, so the effects cannot drift from the animation |
| Sparks, hand fire, halo | A `FeatureRenderer` on `GorthirRenderer`, with the spark paths in a separate class |
| `gorthir_laser` | Extends vanilla `ProjectileEntity`, with its own movement and collision |
| Laser texture | Animated frames drawn full-bright, as in `FlameWheelRenderer` |

`ExplosiveProjectileEntity`, the base of fireballs, looks like the obvious parent but does not suit a constant speed.
It adds acceleration every tick, and clients set that acceleration themselves when the projectile appears. With plain
`ProjectileEntity`, copy how `LlamaSpitEntity.onSpawnPacket` gives clients the starting velocity.

### Choosing the attack

- Vanilla `MeleeAttackGoal` only calls `tryAttack` within about 2.5 blocks of a player, so `spark1` cannot be added there.
- He should need a clear line of sight to start.
- His follow range is the vanilla default of 16 blocks, so he will rarely fire at anything further away unless that is raised.

### Spark waves

One wave per tick, from tick 7 to tick 12. Distances are in model pixels (16 per block), along his body to the left hand.

| Wave | Appears | Tick | Furthest origin | Arrives by tick | Speed needed |
| --- | --- | --- | --- | --- | --- |
| 1 | 0:00:35 | 7 | 17 | 14 | 2.4 px per tick |
| 2 | 0:00:40 | 8 | 25 | 16 | 3.1 |
| 3 | 0:00:45 | 9 | 33 | 16 | 4.7 |
| 4 | 0:00:50 | 10 | 40 | 16 | 6.7 |
| 5 | 0:00:55 | 11 | 48 | 16 | 9.6 |
| 6 | 0:00:60 | 12 | 56 | 16 | 14.0 |

Distances to each tip:

| Start | Distance |
| --- | --- |
| Left shoulder | 17 |
| Crown, left side | 38 |
| Crown, right side | 44 |
| Right hand | 48 |
| Left foot | 54 |
| Right foot | 56 |

The right foot is the furthest, so it sets how far origins move with each wave. A nearer tip, such as the crown, is
reached earlier, and later waves keep starting from it. Random noise is added to each spark's start and speed.

### Aiming

Calculated from the model and the animation's keyframes. Confirm in the game. The arm holds still from 0:00:80 to
0:01:20, so the server can use fixed numbers:

- **Left hand tip:** 1.20 blocks forward, 0.34 left and 1.90 up from his feet.
- **Forearm:** 5.3° clockwise of his body, seen from above, and 15.1° below horizontal.

Steps:

1. At tick 7, store the target's location. Use the middle of its body, not its feet.
2. Turn his body smoothly between ticks 7 and 18 to the angle below, then hold it.
3. At tick 18, spawn the laser at the hand tip. Its direction is from the hand tip to the stored location, in all three dimensions.

Because the hand is off to one side, facing the target directly would make the forearm miss it. The body angle that lines
up both is, with `D` the horizontal distance from Gorthir to the stored location:

```
bodyYaw = yawToTarget + asin(0.451 / D) - 5.3°
```

This makes the forearm and the laser match exactly when seen from above. Ignoring the hand's offset would be 9° out at 4 blocks.

**Other animations must be stopped first.** Vanilla adds running animations together instead of replacing them. Gorthir's
idle, `melee1` and `melee2` all end with his left arm bent, and today they can still be running on clients when a new
attack starts (see [known issues](../dev/known-issues.md#all-mobs)). With one of them added, his forearm would point
about 88° to the right and 44° upward, while the laser still leaves from the correct spot.

- When status byte 6 arrives, stop the idle and both melee animations before starting `spark1AnimationState`.
- Keep the idle from restarting until `spark1` has ended. This needs clients to know that he is attacking.

### Hitting fast or approaching mobs

Vanilla projectiles check the whole line they travel each tick, so speed alone does not make them skip a mob that is
standing still. The gap is the mob's own movement. A mob just beyond the end of this tick's line can move behind it before
the next check, and neither check sees it. It takes a fast mob, such as a player with an elytra or a riptide trident.

The laser should check movement relative to each mob:

1. Each tick, remember the position of every mob near the laser's path.
2. On the next tick, subtract how far the mob moved from the laser's own movement.
3. Test that adjusted line against the mob's box at its remembered position, with the 0.3 block margin vanilla uses.
4. Test blocks first, and ignore mobs beyond the first block hit. Of the mobs hit, take the nearest.

This leaves no gap at any speed, and does not hit mobs that only passed through the path earlier. The laser should
remember the positions itself. A player's velocity and previous position are not reliable on the server.

It also needs one extra check when it is fired: from Gorthir's body to his hand tip, so a mob standing inside his reach
is hit instead of being skipped.

### Travelling 128 blocks

This works in vanilla, but three limits need handling:

- **Seeing it.** Clients stop drawing small entities at short range: about 32 blocks for one half a block wide. Override `shouldRender` so the laser stays visible for the whole flight.
- **Sending it to players.** Register it with a tracking range of 160 blocks. That covers the 128 blocks plus the distance between Gorthir and the player. The server's view distance can still lower this.
- **Simulating it.** Entities only move within the server's simulation distance. The default of 10 chunks (about 160 blocks) is enough. On servers with a lower setting, the laser would freeze in mid-air at the edge, so it should remove itself before entering a chunk that is not being simulated. It then travels less than 128 blocks there.

### Damage and invulnerability

**The vanilla problem.** After taking damage, a living entity is protected for 10 ticks. During that time weaker damage is
ignored, and stronger damage only deals the difference. The laser's two hits land on the same tick, so without a
workaround only the larger one would count.

**The workaround.** Vanilla skips this protection for any damage type in the `minecraft:bypasses_cooldown` tag. The tag is
supported in 1.20.1, but vanilla puts nothing in it. The laser needs:

- Two damage types of its own in `data/orcsntrolls/damage_type/`, for example `gorthir_laser` and `gorthir_laser_explosion`.
- Both listed in `data/minecraft/tags/damage_type/bypasses_cooldown.json`, so the order does not matter.
- `gorthir_laser` in the `is_projectile` tag and `gorthir_laser_explosion` in `is_explosion`, so the matching Protection enchantments work.
- The `World.createExplosion` version that takes a `DamageSource`, because the normal one uses vanilla's explosion type.

It also means a hit from an orc just before cannot block the laser. Afterwards the target has the usual 10 ticks of
protection from everything else.

The simpler alternative is setting `timeUntilRegen` to 0 between the two hits. The tag is better: it needs no special
order, and gives the laser its own death messages.

**Direct hit.** Uses the same roll as `GorthirEntity.applyAttack`, plus 2. On Normal that is 8.5 to 20.5. Share that
calculation, so later changes to melee damage carry over.

**Explosion.** Pass Gorthir as the explosion's entity, as his entrance does, so that he is not hurt by it.

**Expected damage.** Estimates for the explosion alone on Normal, with nothing in the way. A player has 20 health.

| Explosion | No armour | Full netherite | Netherite with Protection IV |
| --- | --- | --- | --- |
| At the target's body | 19 | 6.7 | 2.4 |
| 2 blocks away | 11 | 3.2 | 1.1 |
| 3 blocks away | 5 | 1.2 | 0.4 |
| 4 blocks away | 0 | 0 | 0 |

Explosion and direct hit together, from the lowest to the highest direct hit roll:

| Difficulty | No armour | Full netherite | Netherite with Protection IV |
| --- | --- | --- | --- |
| Easy | 14.1 to 16.6 | 3.8 to 4.5 | 1.4 to 1.6 |
| Normal | 27.5 to 39.5 | 9.0 to 14.1 | 3.2 to 5.1 |
| Hard | 46.1 to 73.1 | 18.2 to 37.1 | 6.6 to 13.3 |

### What was built differently

- The laser extends `ThrownEntity`, because `ProjectileEntity` has no public constructor. It still uses its own movement.
- His body finishes turning at tick 14, not 18, so that clients have caught up when the laser fires.
- The distances in the spark waves table say where sparks start, not how far they travel. Curling makes a route up to about 80 pixels long, so sparks move faster than the table says.
- The wither's shooting sound was added when the laser fires. The requirements do not mention sound.

## Decisions

| Question | Decision |
| --- | --- |
| When does he use it? | When the target is out of melee reach, with an 8 second cooldown |
| When do the last sparks appear? | 0:00:60 |
| How fast is the laser? | 2 blocks per tick, without skipping past mobs |
| How far does the laser go? | 128 blocks, then it disappears without exploding |
| Does a direct hit do its own damage? | Yes: melee damage plus 2, in full alongside the explosion |
| How strong is the explosion? | Power 2 (first planned as 4) |
| How do sparks travel? | In mixed spirals around his body, not in straight lines |
| Does the forearm tilt? | No. Only the laser does. |

# Architecture

Minecraft 1.20.1, Fabric Loader, Yarn `1.20.1+build.10`, Java 17. Versions are set in `gradle.properties`, which also
points Gradle itself at a local JDK 21.

## Entry points

| Class | Role |
| --- | --- |
| `OrcsNTrolls` | Common startup: registers content, mob attributes, fuel, and the two server packet receivers |
| `OrcsNTrollsClient` | Client startup: renderers, model layers, the troll key binding, the troll screen, the armour renderer |
| `OrcsNTrollsDataGenerator` | Data generation |

`ModScreenHandlers.register()` is called from `OrcsNTrolls`, because both sides need it: a dedicated server uses the screen
type's id to tell the client which screen to open. `ScreenRegistry.register` stays in `OrcsNTrollsClient`, because it
connects the client-only `CaveTroll1Screen`.

## Packages

| Package | Contents |
| --- | --- |
| `block`, `item`, `sound`, `particle`, `villager`, `recipe` | `Mod*` registry classes, with implementations in `custom` |
| `block.entity` | `ImplementedInventory` and an empty `ModBlockEntities`. Nothing uses either. |
| `entity` | `ModEntities`, `ModMemoryTypes` |
| `entity.custom` | Entity classes |
| `entity.ai` | Goals, brain tasks and `MeleeCombo` |
| `entity.client` | Models, renderers and `ModModelLayers` |
| `entity.animation` | `ModAnimations`, all keyframes exported from Blockbench |
| `entity.dig` | Digging with a [trollhammer](trollhammer.md) |
| `entity.inventory` | Cave troll screens and storage |
| `item.client`, `item.core` | Murynstil armour renderer and glint |
| `mixin`, `mixin.client` | Mixins, listed in two config files |
| `util`, `world`, `datagen` | Loot changes, trades, tags, world generation keys, data providers |

Common mixins are listed in `orcsntrolls.mixins.json` and client ones in `orcsntolls.client.mixins.json`
(that spelling is the real file name). A mixin that is not listed does nothing.

## Conventions

- Content is registered in static fields of a `Mod*` class. Its `register...()` method only loads the class.
  `ModMemoryTypes` has no such method. It is loaded by `CaveTroll1Entity`, during attribute registration.
- Ids are built with `new Identifier(OrcsNTrolls.MOD_ID, "name")`.
- JSON resources must use the `orcsntrolls` namespace. Some still say `tutorialmod`; see [known-issues.md](known-issues.md#missing-content).
- New code files stay at 300 lines or fewer.

## Adding a mob

1. Entity class in `entity.custom`, with a static method that creates its attributes.
2. Entity type in `ModEntities`.
3. Attributes registered in `OrcsNTrolls.onInitialize`.
4. Model, renderer and a `ModModelLayers` entry, registered in `OrcsNTrollsClient`.
5. Animations in `ModAnimations`. Spawn egg in `ModItems`, plus its item model.
6. Name in `en_us.json`.
7. If it spawns naturally, a spawn rule. No mob has one yet; see [mobs.md](mobs.md#natural-spawning).
8. If it drops items, a loot table in `data/orcsntrolls/loot_tables/entities`. No mob has one yet.

## Timed attacks

Gorthir, the troll and the orcs share one pattern. Use it for new attacks.

1. `tryAttack` starts the attack instead of dealing damage: it sets `isAttacking`, stores the target, resets `attackTicks` and sends an entity status byte.
2. `handleStatus` receives that byte on clients and starts the matching `AnimationState`.
3. `tick` counts `attackTicks` on the server and deals damage on set ticks, if the target is still in range.
4. The attack ends after its total ticks, and `attackAnimationCooldown` blocks a new one until then.

`isAttacking` is a plain field that is only set on the server. Client code that checks it always sees `false`. To know on
clients when an attack ends, count its ticks from the status byte, as `GorthirAnimations` does.

`movementCooldownTicks` is counted down but never read, so it does not stop movement. Gorthir stands still because his
`tick` zeroes his velocity. The orcs and the troll only stop their current path, and can move again during an attack.

## Animations

Models are Blockbench exports. Each `setAngles` resets every bone, turns the head, then applies walk, idle and the other
animations in order.

- **Animations add up.** Vanilla adds each running animation to the pose instead of replacing it. Two animations that
  both contain the resting pose apply it twice.
- **Finished animations keep running.** One without `looping()` holds its last keyframe until `stop()` is called on the client.
- An animation of *n* seconds lasts *n* × 20 ticks. Keep the numbers in the entity in step with `ModAnimations`.

| Mob | Used (seconds) | Never played |
| --- | --- | --- |
| Porcupine | Walk 2.5, idle 2.0, attack 2.0 (loops) | Sit 2.0 |
| Orc soldier | Walk 0.6, idle 3.0, melee 1.0 | |
| Uruk | Walk 1.0, idle 1.5, melee 1.4 | |
| Cave troll | Walk 1.6, idle 5.0, melee 2.0, sit 5.0, beg 1.2, mine 0.4 ([changed in code](trollhammer.md#on-clients)) | Jump 4.0, land 0.9 |
| Gorthir | Walk 1.0, idle 1.3, melee 1 2.95, melee 2 2.5, spark 1 1.65 | Death 1.3 |

The strike keyframes match the damage ticks: 0.45 s for the orc, 0.85 s for the uruk and 1.2 s for the troll.

Weapons are part of each model, on the `item_right` and `item_left` bones. Equipping a mob changes nothing visible, because
no renderer draws held items. The one exception is the troll's [trollhammer](trollhammer.md#on-clients), drawn on `item_right`.

## Building

| Command | Result |
| --- | --- |
| `./gradlew build` | The mod jar, in `build/libs` |
| `./gradlew runClient` | A development client |
| `./gradlew runDatagen` | Generated assets and data, in `src/main/generated` |

`src/main/generated` is not in the repository. Run `runDatagen` before building, or several blocks and items
will have no models, loot or tags. See [known-issues.md](known-issues.md#missing-content).

### What the data generator writes

| Provider | Output |
| --- | --- |
| `ModModelProvider` | Models for the sound block, crops, dahlia, simple items and four spawn eggs |
| `ModLootTableProvider` | Drops for both crops, the dahlia and the potted dahlia |
| `ModBlockTagProvider` | Puts the sound block in `fabric:needs_tool_level_5` |
| `ModItemTagProvider` | Puts the Bar Brawl disc in `music_discs` and `creeper_drop_music_discs` |
| `ModPoiTagProvider` | Puts `soundpoi` in `acquirable_job_site`, so villagers can take the job |
| `ModWorldGenerator` | Nothing yet, because no features, biomes or dimensions are registered |

# Known issues

Found by reading the code and comparing it with vanilla 1.20.1. **None have been confirmed in the game**, and none
are fixed yet. Remove an entry when it is fixed, and note the fix in the changelog.

Some have a solution written down in [planned-fixes.md](planned-fixes.md).

## Possible crashes

- **Thrown tridents.** `MurynstilTridentRendererMixin` uses `TridentEntityAccessor`, but that accessor is in neither
  mixin config, so it is never applied. Rendering any thrown trident, vanilla ones included, should crash the client.
- **Tridents in a development client.** `TridentEntityMixin` shadows `field_7650`, the obfuscated name. In a development
  run the field is called `tridentStack`, so the mixin should fail to apply there.
- **Gorthir's tracked data.** `GorthirEntity` registers four fields against `WitherEntity.class` instead of its own
  class. They take ids 20 to 23, and his own two fields take 16 and 17. Only two more fields can be added before the ids
  clash and he crashes on spawn. Register all of them against `GorthirEntity.class` first.

## Tower

- **Side pieces can attach at the wrong height.** `blackstone_mt_level2_side1` has three connectors, for the left, right
  and back of the tower, at heights 1, 3 and 4. Because names and targets are swapped, vanilla cannot tell them apart
  and picks one at random. A side can end up to 3 blocks too high or low. Swapping name and target on every piece fixes this.
- `blackstone_mt_base_center1` points to the pool `mt_base_entrance_pool`, which does not exist. The real one is
  `mt_base_entrance1_pool`.
- `blackstone_mt_base_corner1` targets `entrance1_level2_to_base` instead of `corner1_level2_to_base`. It has no effect
  now, but matters once names and targets are swapped.
- **Monsters can spawn in mid-air.** No mob registers a `SpawnRestriction`, so vanilla does not require ground below the spawn point.

## All mobs

- **Everyone attacks Gorthir.** Orcs, uruks and cave trolls target every living thing except each other and creepers, so
  they would fight him in his own tower. They also attack the tower's spiders.
- **Doubled pose after an attack.** Melee animations are never stopped on clients, because the code that stops them
  checks `isAttacking`, which clients never receive. The last frame is held and added to the idle animation. The orc's and
  Gorthir's last frames are their resting pose, so it is applied twice: the orc leans too far forward, and Gorthir's elbows
  bend too far. Uruks and trolls end on a neutral pose and look right.
- **Idle plays during attacks.** Gorthir's idle animation can restart in the middle of a combo, for the same reason. The orcs' and troll's idle is never stopped at all.

## Gorthir

- `spark1AnimationState` and `deathAnimationState` are never started.
- `INVUL_TIMER` does not make him invulnerable, because `damage` never checks it. Vanilla `WitherEntity.damage` does.
- If the world is saved after the eye spawned him but before it disappeared, the eye can stay behind and never spawn him again.
- He runs away from wolves, and avoids sunlight. Both goals come from vanilla skeletons.
- **The eye's forming animation can be wrong.** `FORMING_START_TICK` holds the server's age for the eye, but the renderer
  compares it with the client's own count. They differ if the player arrived after the eye appeared, or reloaded the world.

## Porcupine

- `PorcupineAttackGoal.attack` never runs, because its parameters do not match the vanilla method. The bite is not timed to the animation. Details are in [mobs.md](mobs.md#porcupine).

## Cave troll

### Taming, riding and AI

- Cooked mutton tames a troll even when it is not begging. The check reads `mutton || porkchop && begging`.
- **A wild troll can be ridden.** Using it with an empty hand mounts it, through vanilla horse code. The inventory key then opens its screen, where a saddle gives full control without taming.
- **Trolls rarely spawn in the tower.** They need light 12 or higher, or grass, because they count as animals.
- **Wild trolls never despawn**, not even on Peaceful. They still count towards the monster limit, so they can stop other monsters from spawning nearby.
- A sitting troll stands on clients that did not see it sit down, for example after reloading the world. `updateAnimations` tries to fix this by sending a status from the client, which vanilla ignores.
- One hit in three makes the troll rear and stop all AI for a second. It can also stop to eat grass. Both come from vanilla horses.
- The heavy landing sound in `fall` never plays. It expects a positive fall height, but vanilla passes this tick's movement, which is negative when falling.
- The experience value of 15 is ignored. `AnimalEntity` always gives 1 to 3.

### Inventory and screens

- **Screens do not open on a dedicated server.** `ModScreenHandlers.register()` is only called on the client, and Fabric API refuses to open an unregistered screen. Call it from `OrcsNTrolls` instead.
- **Changing horse armour by hand destroys the old one.** `interactMob` replaces it without giving it back.
- **Troll storage is separate in each dimension.** Items stored in the Overworld do not show in the Nether. Read the state from the Overworld to share it.
- After a reload the tool is also held in the main hand. On death it can then lose durability and be dropped twice.
- The tool cannot be shift-clicked into its slot.
- `CaveTroll1Inventory.removeStack(slot)` clears the tool slot before returning it, so it returns nothing. The current screens do not call it.
- `CaveTroll1ScreenHandler.canUse` always returns true, so the screen stays open if the troll dies or moves away.

## Murynstil gear

- **One armour piece stops normal knockback completely.** Each piece gives 1.5 knockback resistance, and the maximum is 1.0. Netherite gives 0.1, so 0.15 may have been intended.
- **Chestplate:** it protects 7, less than netherite's 8, while the leggings protect 9. The two values in
  `MurynstilArmorMaterial` are probably swapped. The array is ordered boots, leggings, chestplate, helmet.
- **Most raised enchantment caps only work in anvils.** `EnchantmentMaxLevelMixin` changes methods that every affected enchantment overrides. See [murynstil.md](murynstil.md#what-enchantmentmaxlevelmixin-really-does).
- **The trident is not marked as Murynstil.** `MurynstilTridentItem` lacks `MurynstilToolItem`, so it gets no raised caps in the first anvil slot, no orange name or glint, and keeps the vanilla enchantability of 1.
- **Free level IV offers.** `EnchantmentHelperMixin` adds Looting, Fortune and Unbreaking IV without checking the enchanting level, so even the cheapest option can give them. Looting IV is offered on every Murynstil tool, bows included.
- The anvil screen can still show "Too Expensive!" above 39 levels, although the item can be taken. That text is in the vanilla client screen, which is not changed.

## Murynstil weapons

- **Bow:** the mixin adds 1 to pull progress, which normally runs from 0 to 1. A full draw fires at twice the normal
  speed, for about double damage, and is never critical. A barely drawn bow fires at full strength.
- **Crossbow:** the mixin adds 1 to arrow speed, which is then multiplied by the arrow's damage. That is about +2, not +1.
- **Trident:** the mixin matches two assignments, so a hit on a living target gets +2.

## Missing content

### Wrong namespace

These files still point to `tutorialmod`, which does not exist:

- **`sounds.json`:** all 7 sounds are silent, including the music disc. Its subtitle keys are not in `en_us.json` either.
- **`blockstates/dice_block.json` and `models/block/dice_*.json`:** a landed dice shows the missing texture.

### Missing files and entries

- `src/main/generated` is not in the repository, and the last built jar was made without it. `runDatagen` creates it. Without it:
  - the sound block, crops, dahlia, most simple items and four spawn eggs have no models
  - crops and the dahlia drop nothing
  - villagers cannot become Soundmasters
  - a jukebox destroys the music disc: it does not accept it, but vanilla still takes it from the player
- The Murynstil bow, crossbow and trident have models but no textures. The bow and crossbow also have no drawing animation.
- The sound block has no loot table, even in the data generator, so breaking it drops nothing. It is also in no `mineable` tag, so no tool counts as the right one.
- The dice block has no loot table, item or name. A thrown dice cannot be picked up again.
- Gorthir's spawn egg has no model in `ModModelProvider`.
- No mob has a loot table. Only Gorthir and the troll drop items, from code.
- No item is in a creative tab, so they are only available through `/give`.
- The `metal_detector_detectable_blocks` tag is never defined, so the metal detector never finds anything.
- `en_us.json` has no entry for the porcupine, the flaming eye, the thrown dice, or the troll key and its category.
- The metal detector's tooltip uses the key `tooltip.tutorialmod.metal_detector.tooltip`. The file has it under `tooltip.orcsntrolls`.

## Leftovers

- `diamond_from_gem_polishing.json` and `ruby_from_gem_polishing.json` use the recipe type `tutorialmod:gem_polishing`, which does not exist.
- `ModelLoaderMixin` loads `ruby_staff_3d`, a model that does not exist.
- `OPEN_TROLL_TOOL_STORAGE_PACKET` uses the namespace `yourmodid`.
- `untitled.json` in the project root is a copy of `blackstone_rare1.json`. Compiled `.class` files are under `mixin/rainbow` and `item/core`.
- Several classes print debug messages with `System.out.println`.
- `MurynstilItemTooltipMixin` imports `@Nullable` from inside Cloth Config. It should use the JetBrains one, like the other classes.
- Unused classes: `OrcSoldier1AttackGoal`, `CaveTroll1BegTask`, `TrollToolInventoryComponent`, `ImplementedInventory`, `ItemRendererAccessor`, `ModOrePlacement`, `ModMaterialRules`.
- Unused textures: ruby, chestnut, gem polishing station, `netherite_scrap`, `enchanted_glint_entity`, and `murynstil_layer_1` and `_2` without a frame number.
- `CaveTroll1Entity.BEGGING` is an unregistered duplicate of `ModMemoryTypes.BEGGING`.
- `fabric.mod.json` still has the template's homepage, source link and `another-mod` suggestion.

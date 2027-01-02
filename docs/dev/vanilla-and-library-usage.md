# Vanilla and library usage

What the mod uses from outside its own code. Check here before adding something new, so the same job is done
the same way everywhere, and add a row when you use something not listed.

## Vanilla classes extended

| Vanilla class | Used by |
| --- | --- |
| `WitherSkeletonEntity` | `GorthirEntity` |
| `HostileEntity` | `OrcSoldier1Entity`, and `UrukIsen1Entity` through it |
| `AbstractHorseEntity` | `CaveTroll1Entity` |
| `AnimalEntity` | `PorcupineEntity` |
| `ThrownItemEntity` | `DiceProjectileEntity` |
| `ThrownEntity` | `GorthirLaserEntity` |
| `Entity` | `FlameWheelEntity` |
| `SinglePartEntityModel`, `MobEntityRenderer` | All mob models and renderers |
| `EntityRenderer` | `FlameWheelRenderer`, `GorthirLaserRenderer` |
| `FeatureRenderer` | `GorthirSpark1Feature`, `TrollToolFeature` |
| `MiningToolItem` | `TrollhammerItem` |
| `SpriteBillboardParticle` | `GorthirSparkParticle` |
| `MeleeAttackGoal` | `PorcupineAttackGoal`, `OrcSoldier1AttackGoal` (unused) |
| `Goal` | `CaveTroll1BegGoal`, `GorthirSpark1Goal` |
| `MultiTickTask` | `CaveTroll1BegTask` (unused) |
| `ScreenHandler`, `Slot`, `Inventory` | `CaveTroll1ScreenHandler`, `SaddleSlot`, `TrollArmorSlot`, `TrollToolSlot`, `CaveTroll1Inventory` |
| `GenericContainerScreenHandler` | `TrollToolStorageScreenHandler` |
| `HandledScreen` | `CaveTroll1Screen` |
| `PersistentState` | `TrollToolStorageState` |
| `CropBlock` | `TomatoCropBlock`, `CornCropBlock` |
| `Block` | `SoundBlock`, `DiceBlock` |
| `ToolMaterial`, `ArmorMaterial`, tool, sword, bow, crossbow, trident and armour items | Murynstil gear |

Used directly, without a subclass: `FlowerBlock`, `FlowerPotBlock`, `AliasedBlockItem`, `MusicDiscItem`, `SpawnEggItem`,
`SmithingTemplateItem`, `FoodComponent`, `BlockSoundGroup`, `VillagerProfession` and `FlyingItemEntityRenderer` (the thrown dice).

## Vanilla behaviour called or copied

### Mobs

| Job | Vanilla source | Used by |
| --- | --- | --- |
| Start an animation on clients | `World.sendEntityStatus`, `Entity.handleStatus` | Gorthir, orcs, troll |
| Start an animation from synced data | `DataTracker` | Porcupine, flaming eye |
| Play Blockbench keyframes | `AnimationState`, `SinglePartEntityModel.updateAnimation`, `animateMovement` | All mobs |
| Boss bar and dark sky | `ServerBossBar`, as in `WitherEntity` | Gorthir |
| Entrance timer and no-despawn rule | Copied from `WitherEntity` | Gorthir |
| Explosion | `World.createExplosion` with `ExplosionSourceType.MOB`, which respects the `mobGriefing` rule | Gorthir's entrance, his laser |
| Custom damage | `DamageType` files in JSON, looked up through `ModDamageTypes` | Gorthir's laser |
| Two hits that both count | The `minecraft:bypasses_cooldown` damage type tag, empty in vanilla | Gorthir's laser |
| Projectile hits | `World.raycast` for blocks, `Box.raycast` for mobs with vanilla's 0.3 block margin | Gorthir's laser |
| Melee reach | `MobEntity.isInAttackRange` | `GorthirSpark1Goal` |
| Starting velocity on clients | `onSpawnPacket`, as in `LlamaSpitEntity` | Gorthir's laser |
| Melee damage and knockback | `Hoglin.tryAttack` called directly | Orcs |
| Melee damage and knockback | `Hoglin` maths copied, with difficulty scaling added | Gorthir, troll |
| Melee damage and knockback | `MobEntity.tryAttack` | Porcupine |
| Targeting and fighting AI | `Brain`, sensors and tasks such as `MeleeAttackTask` and `UpdateAttackTargetTask` | Orcs, troll |
| Targeting and fighting AI | Goals inherited from `WitherSkeletonEntity` | Gorthir |
| Burning in daylight | Copied from `AbstractSkeletonEntity.tickMovement` | Orcs, troll |
| Animal goals | `AnimalMateGoal`, `TemptGoal`, `FollowParentGoal`, `WanderAroundFarGoal`, `RevengeGoal` and others | Porcupine |
| Riding, saddle and jumping | Inherited from `AbstractHorseEntity`. `putPlayerOnBack` is overridden to refuse wild trolls, and `tickControlled` and `startJumping` to end sitting. | Troll |
| Horse behaviour switched off | `shouldAmbientStand` (rearing) and `eatsGrass`, both overridden | Troll |
| When the screen closes | Rule copied from `HorseScreenHandler.canUse`, with 12 blocks instead of 8 | Troll |
| Putting on horse armour | `AbstractHorseEntity.equipHorseArmor` | Troll |
| Despawning and Peaceful | `MobEntity.checkDespawn`, through overrides of `canImmediatelyDespawn` (as in `HoglinEntity`) and `isDisallowedInPeaceful` (as in `HostileEntity`) | Troll |
| Spawning in the dark | `getPathfindingFavor`, copied from `HostileEntity` | Troll |
| Horse armour bonus | Copied from `HorseEntity`, including its modifier id | Troll |
| Heart particles | Horse status byte 7 (`EntityStatuses`) | Troll taming |
| Sounds | Wither, piglin, zoglin, ravager, horse, fox, cat and dolphin sounds | All mobs |

### Items, blocks and rendering

| Job | Vanilla source | Used by |
| --- | --- | --- |
| Glowing shapes | `RenderLayer.getEntityTranslucentEmissive` | Flaming eye, and `GlowQuads` for `spark1` |
| Loose sparks | `World.addParticle` with a custom particle type | The burst of `spark1` |
| Effects attached to a mob's bones | `ModelPart.rotate` along the bones | `Spark1Paths` |
| Glint | `RenderLayer.of` with the settings of vanilla's glint layers | `MurynstilRenderLayers` |
| Armour on the body | Player armour models, `RenderLayer.getArmorCutoutNoCull` | `MurynstilArmorRenderer` |
| Mob preview in a screen | `EntityRenderDispatcher.render` | `CaveTroll1Screen` |
| Per-player saved inventory, shared by all dimensions | `PersistentStateManager.getOrCreate` on the Overworld's manager, as in `ServerWorld.getMapState` | Troll storage |
| Breaking a block with an item the player does not hold | Steps copied from `ServerPlayerInteractionManager.tryBreakBlock` | `TrollDigBreaker` |
| Time to break a block | Formula of `AbstractBlock.calcBlockBreakingDelta` and `PlayerEntity.getBlockBreakingSpeed`, without effects | `TrollDigPrism` |
| One tool for several block types | The `minecraft:mineable/*` block tags, joined in `orcsntrolls:mineable/trollhammer` | Trollhammer |
| Right click of an axe, hoe and shovel | `useOnBlock` of `Items.NETHERITE_AXE`, `NETHERITE_HOE` and `NETHERITE_SHOVEL`, called directly | `TrollhammerItem` |
| Slower mining for one tool | Override of `MiningToolItem.getMiningSpeedMultiplier`. `PlayerEntity.getBlockBreakingSpeed` adds enchantments and effects afterwards. | `TrollhammerItem` |
| Recognising tools | Vanilla item tags such as `minecraft:pickaxes`, see [murynstil.md](murynstil.md#item-tags) | Murynstil tools, trollhammer |
| Shift-click between main inventory and hotbar | Order copied from `HorseScreenHandler.quickMove` | `CaveTroll1ScreenHandler` |
| Aimed block on the server | `Entity.raycast` | `TrollDigging` |
| Mending | Rate copied from `ExperienceOrbEntity` | `TrollDigBreaker` |
| Held item on a mob | `ItemRenderer.renderItem` with mode `NONE`, on a model bone | `TrollToolFeature` |
| Changing a keyframe animation in code | `AnimationHelper.animate`, `ModelPart` angles | `TrollDigPose` |
| Filling a shulker box item | `BlockItem.getBlockEntityNbt` and `setBlockEntityNbt`, `Inventories`, `SimpleInventory.addStack` | `TrollStorageSorter` |
| Two-block crop | `CropBlock.randomTick` and `applyGrowth`, copied and extended | Corn |
| Throwing an item | Same steps as `SnowballItem` | Dice |
| Gear upgrade | `smithing_transform` recipes, in JSON | Murynstil gear |
| Tower | Jigsaw structure and `random_spread` placement, in JSON | Blackstone tower |

## Fabric API

| API | Used for |
| --- | --- |
| `FabricEntityTypeBuilder`, `FabricDefaultAttributeRegistry` | Entity types and attributes |
| `EntityRendererRegistry`, `EntityModelLayerRegistry`, `ArmorRenderer` | Rendering |
| `FabricParticleTypes`, `ParticleFactoryRegistry` | The spark particle |
| `FabricItemSettings`, `FabricBlockSettings`, `BlockRenderLayerMap` | Items and blocks |
| `ServerPlayNetworking`, `ClientPlayNetworking`, `PacketByteBufs` | Troll screen packets, digging key |
| `ExtendedScreenHandlerFactory`, `ExtendedScreenHandlerType`, `ScreenRegistry` (deprecated) | Troll screen. The type is registered in `OrcsNTrolls` for both sides, the screen in `OrcsNTrollsClient`. |
| `KeyBindingHelper`, `ClientTickEvents` | Troll key |
| `ClientPreAttackCallback` | Left click on a troll with a trollhammer |
| `PlayerBlockBreakEvents` | Lets other mods protect blocks from digging, and tells them what broke |
| `ItemStorage.SIDED` | Recognises containers, also from other mods |
| `LootTableEvents`, `TradeOfferHelper`, `PointOfInterestHelper`, `FuelRegistry` | Loot, trades, villager, fuel |
| Data generation API | `datagen` package |

Two Fabric modules also matter without being called:

- **Transitive access wideners** make the vanilla render layer parts used by `MurynstilRenderLayers` accessible.
- **Item API** applies an armour material's knockback resistance. Vanilla only does that for netherite.

## Other mods

| Mod | Status |
| --- | --- |
| Enchant The Rainbow | The Murynstil glint is based on its approach. Compiled classes from it are in the source folders. |
| Architectury API, Cloth Config | Declared in `build.gradle`, but not in `fabric.mod.json`. The only use is an import in `MurynstilItemTooltipMixin`. |

## Mixins

| Mixin | Vanilla target | Purpose |
| --- | --- | --- |
| `LuckEnchantmentMixin` | `LuckEnchantment` | Level IV for Looting, Fortune and Luck of the Sea |
| `EnchantmentMaxLevelMixin` | `Enchantment` | More enchantments allowed on Murynstil tools. Its caps have no effect. |
| `EnchantmentHelperMixin` | `EnchantmentHelper` | Level 4 offers for Murynstil tools. Its `getLevel` part changes nothing. |
| `AnvilScreenHandlerMixin` | `AnvilScreenHandler` | Caps, no 40 level limit, cheap repairs |
| `EnchantCommandMixin` | `EnchantCommand` | Some caps in `/enchant` |
| `BowItemMixin`, `ProjectileDamageMixin`, `TridentEntityMixin` | `BowItem`, `PersistentProjectileEntity`, `TridentEntity` | Ranged damage |
| `TridentEntityAccessor` | `TridentEntity` | Access to the thrown stack. **Not listed in a config, so not applied.** |
| `ServerWorldMixin` | `ServerWorld` | Hands drops and break effects to `TrollDigDrops` during a dig |
| `MurynstilItemStackMixin` | `ItemStack` | Orange name when enchanted |
| `MurynstilItemTooltipMixin` | `Item` | Tooltip colour. No effect. |
| `MurynstilItemRendererMixin`, `BufferBuilderStorageMixin` | `ItemRenderer`, `BufferBuilderStorage` | Orange glint on items |
| `ElytraFeatureRendererMixin`, `MurynstilTridentRendererMixin` | `ElytraFeatureRenderer`, `TridentEntityRenderer` | Update the stored stack for the glint |
| `ArmorFeatureRendererMixin` | `ArmorFeatureRenderer` | Armour glint. Never reached. |
| `ItemRendererAccessor` | `ItemRenderer` | Access to item models. Unused. |
| `ModelLoaderMixin` | `ModelLoader` | Loads a `ruby_staff_3d` model (leftover) |
| `TrunkPlacerTypeInvoker`, `FoliagePlacerTypeInvoker`, `ExampleMixin` | World generation, server | Leftovers |

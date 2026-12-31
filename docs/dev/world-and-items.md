# World and items

## Blackstone tower

A vanilla jigsaw structure, entirely in data files under `data/orcsntrolls`. No Java code is involved.

| File | Role |
| --- | --- |
| `worldgen/structure/blackstone.json` | The structure: start pool, height, biomes, mob spawns |
| `worldgen/structure_set/blackstone.json` | Placement in the world |
| `worldgen/template_pool/blackstone/*.json` | Which pieces can connect |
| `structures/*.nbt` | The pieces, most of them 16 × 30 × 16 |
| `tags/worldgen/biome/has_structure/blackstone.json` | Allowed biomes |
| `loot_tables/chests/blackstone_common1.json`, `blackstone_rare1.json` | Chest loot |

Generation starts from `blackstone_mt_level2_center1`, the middle floor. The sides and entrance attach to it,
corners attach to those, and each piece then adds a base below and a level 3 above.

- **Spawn override:** inside the pieces, natural monster spawns are orc soldiers (4 to 16) and cave trolls (1 to 4). They follow [different light rules](mobs.md#natural-spawning).
- **Spawners:** one uruk spawner in each base corner and level 2 corner, and six spider spawners in each base side.
- **Rare chests:** base corners, base entrance and level 2 corners.
- **Common chests:** base corners, base sides and level 2 entrance.
- **Level 3** has no chests, spawners or boss yet.
- **Parapets:** three `side_parapet` pieces and a pool exist, but no main piece connects to them.
- **Connections:** a vanilla jigsaw connects when the parent's *target* equals the child's *name*. These pieces have
  the two fields the other way round, so they only connect because both are `minecraft:empty`. See [known-issues.md](known-issues.md#tower).
- **Placement:** `random_spread` with spacing 8 and separation 5. The planned change is in [the design page](../design/blackstone-tower.md).

## Items and blocks

| Id | Class | Notes |
| --- | --- | --- |
| `metal_detector` | `MetalDetectorItem` | 64 uses. Searches down from the clicked block for the `metal_detector_detectable_blocks` tag. |
| `dice` | `DiceItem`, `DiceProjectileEntity` | Thrown like a vanilla snowball. Places a `dice_block` where it lands. |
| `dice_block` | `DiceBlock` | Random face, stored in a direction property named `number`. Has no item of its own. |
| `sound_block` | `SoundBlock` | Plays the vanilla xylophone note. Workstation of the Soundmaster. |
| `tomato_crop`, `corn_crop` | `TomatoCropBlock`, `CornCropBlock` | See [Crops](#crops) |
| `tomato_seeds`, `corn_seeds` | Vanilla `AliasedBlockItem` | Place the crops |
| `tomato` | `Item` | Food: 3 hunger, 0.25 saturation, 25% chance of Luck for 10 seconds |
| `dahlia`, `potted_dahlia` | Vanilla `FlowerBlock`, `FlowerPotBlock` | Suspicious stew effect: Fire Resistance |
| `coal_briquette` | `Item` | Burns for 200 ticks, set through `FuelRegistry` |
| `bar_brawl_music_disc` | Vanilla `MusicDiscItem` | 122 seconds, comparator output 7 |

`FabricBlockSettings.copyOf` gives each block vanilla settings: iron block for the sound block, wheat for the crops,
allium for the dahlia and stone for the dice block.

### Crops

- **Tomato** extends vanilla `CropBlock` with 6 stages (`Properties.AGE_5`). Growth is unchanged vanilla.
- **Corn** extends `CropBlock` with ages 0 to 8, and copies vanilla's `randomTick` and `applyGrowth` to add a second block. At age 7 the next growth places a new block at age 8 on top, if there is air.
- `canPlaceAt` lets the top half stand only on corn of age 7.
- Both halves drop corn when broken, so a full plant gives 2.

### Sounds

`ModSounds` registers 7 sound events: the metal detector, five for the sound block's `BlockSoundGroup`, and the music disc.
The files are in `assets/orcsntrolls/sounds`, but `sounds.json` looks for them in another namespace, so they are silent.
See [known-issues.md](known-issues.md#missing-content).

## Loot, trades and villager

- `ModLootTableModifiers` adds a metal detector to every jungle temple chest and a coal briquette to every creeper drop. Its second listener, for replacing tables, does nothing.
- `ModCustomTrades` adds farmer trades at levels 1 and 2, and a Soundmaster trade at level 1.
- `ModVillagers` registers the `sound_master` profession and its point of interest, `soundpoi`. It uses the shepherd's work sound.
- Generated tags are needed for two of these: `acquirable_job_site` before a villager can become a Soundmaster, and `music_discs` before a jukebox accepts the disc.

## Placeholders

These are mostly empty leftovers from the tutorial the project started from. No ores generate.

| Class | State |
| --- | --- |
| `ModConfiguredFeatures`, `ModPlacedFeatures` | Used by the data generator, but register nothing |
| `ModOrePlacement`, `ModMaterialRules` | Never used. `ModMaterialRules.makeRules` passes `null` to vanilla, so check it before using it. |
| `ModRecipes`, `ModBlockEntities` | Called at startup, but empty |
| `ImplementedInventory` | Never used. A public domain (CC0) helper by Juuz. |

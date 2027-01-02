# Planned fixes

**Nothing on this page is implemented.** It records what the user wants done about some of the
[known issues](known-issues.md), and how that could be built. Vanilla facts were checked against 1.20.1, but nothing was
tested in the game. When a fix is made, remove it here and in the known issues, and note it in the changelog.

| Fix | State |
| --- | --- |
| [Troll storage](#troll-storage) | Vanilla checked, solution proposed |
| [Troll screens on a dedicated server](#troll-screens-on-a-dedicated-server) | Cause explained, solution proposed |
| [Wild trolls](#wild-trolls) | Decided |
| [Gorthir and his allies](#gorthir-and-his-allies) | Decided, solution proposed |

## Troll storage

**Request:** check how the ender chest works across dimensions.

**Finding:** the ender chest needs no handling for dimensions, because its contents belong to the player.

- Each player object has its own `EnderChestInventory`, saved in the player's own file as `EnderItems`.
- Changing dimension keeps the same player object. After a death or leaving the End, `ServerPlayerEntity.copyFrom` passes the inventory on, whatever the `keepInventory` rule says.

Troll storage is saved with a dimension instead. `TrollToolStorageState` comes from `world.getPersistentStateManager()`, and
every dimension has its own manager.

**Proposed solution:** always use the Overworld's manager, `server.getOverworld().getPersistentStateManager()`. Vanilla
does the same for maps, which are also shared between dimensions. Two places need it:

- `OrcsNTrolls.loadTrollToolInventory`
- `TrollToolStorageScreenHandler.onClosed`

Copying the ender chest exactly would also work, but needs mixins to save the inventory with the player and to pass it on
after death. It gains nothing here.

**Side effect:** items already stored from the Nether or the End stay in those dimensions' files and no longer show up.
Take them out before updating a world that matters.

## Troll screens on a dedicated server

**Request:** explain why they do not open.

**Finding:** the server never learns that the screen exists.

1. A screen type has to be registered on both sides. The server uses its id to tell the client which screen to open.
2. `ModScreenHandlers.register()` is only called in `OrcsNTrollsClient`, and a dedicated server never runs client startup code.
3. When a player opens the troll screen, Fabric API finds no id for it. It logs "Trying to open unregistered screen handler" and sends nothing.

Singleplayer works because the client and its built-in server share one program, so the client's registration counts for both.

Troll Storage uses a vanilla screen, which is always registered. It fails too, because its button is on the troll screen.

**Proposed solution:** call `ModScreenHandlers.register()` from `OrcsNTrolls.onInitialize`. Keep `ScreenRegistry.register`
in the client class, because it connects the client-only `CaveTroll1Screen`.

`CaveTroll1ScreenHandler` mentions `MinecraftClient` in its client constructor, which could have crashed a server that
loads the class. A test that loaded it with all client classes blocked passed. The full fix still needs a try on a real server.

## Wild trolls

### Riding

**Decided:** a wild troll cannot be ridden. It has to be tamed first.

**Proposed solution:**

- Override vanilla `putPlayerOnBack` in `CaveTroll1Entity` to do nothing while the troll is wild. All mounting of wild trolls goes through it.
- Make `openInventory` check `isTamedCustom()`, as the G key's packet already does.

Do not make `interactMob` return `PASS` for wild trolls instead. Clients do not know which trolls are tamed, so they would
pass on tamed ones too and then try the player's other hand. Sneaking to make a troll sit could then mount it as well.

### Despawning

**Decided:**

- A wild troll can despawn. A tamed one never does.
- Wild trolls disappear on Peaceful. Tamed ones stay.

**Proposed solution:** override `canImmediatelyDespawn` to return `!isTamedCustom()`. Vanilla `HoglinEntity`, another
hostile mob built on an animal, overrides the same method. `cannotDespawn` already protects tamed trolls.

Wild trolls then follow the normal monster rules: removed beyond 128 blocks from the nearest player, and at random beyond
32 blocks. Trolls that already exist in a world are included. A name tag still protects one.

For Peaceful, override `isDisallowedInPeaceful` to return `!isTamedCustom()`. Vanilla checks it before anything else, so on
Peaceful even a wild troll with a name tag is removed, as with other monsters.

### Light and grass

**Request:** verify that they need bright light or grass.

**Decided:** wild trolls spawn in the dark, by the same light rule as the orcs.

**Finding:** confirmed in the code. It applies to natural spawning and spawners, not to spawn eggs or `/summon`.

1. Before a mob spawns naturally, `SpawnHelper.isValidSpawn` asks it `canSpawn`.
2. The troll inherits that from `PathAwareEntity`, which requires `getPathfindingFavor` to be 0 or more.
3. It inherits `getPathfindingFavor` from `AnimalEntity`: 10 on a grass block, otherwise brightness minus 0.5. That reaches 0 at light level 12.
4. Neither `AbstractHorseEntity` nor `CaveTroll1Entity` changes any of this.

Monsters such as the orcs use the opposite value from `HostileEntity`, so they need light 11 or lower.

The tower pieces were also measured, counting only the light from their own blocks:

| | Result |
| --- | --- |
| Floor spots with room for a troll (3 × 3 blocks, 6 high) | 638 |
| Of those, bright enough or on grass | 2, both in the base entrance |

Daylight through openings was not counted, so trolls may also appear in open parts during the day. There they burn.

**Proposed solution:** override `getPathfindingFavor` in `CaveTroll1Entity` to return `-world.getPhototaxisFavor(pos)`, the
same as `HostileEntity`. Trolls then spawn at light 11 or lower, and grass no longer matters. Vanilla also uses this value
when a mob picks a place to wander to, so they will prefer darker spots.

A `SpawnRestriction` with `ON_GROUND` would also stop them from spawning in mid-air. This is a suggestion, not decided.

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

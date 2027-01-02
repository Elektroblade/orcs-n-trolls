# Cave troll

| Class | Role |
| --- | --- |
| `entity.custom.CaveTroll1Entity` | The troll: AI, attack, taming, riding. Contains `CaveTroll1Inventory`. |
| `entity.ai.CaveTroll1BegGoal` | Begging |
| `entity.ModMemoryTypes` | The `BEGGING` brain memory |
| `entity.client.CaveTroll1Model`, `CaveTroll1Renderer` | Blockbench model and its renderer |
| `entity.inventory.*` | Screens, slots and storage |

Id: `orcsntrolls:cave_troll_1`. Stats are in [mobs.md](mobs.md).

It extends vanilla `AbstractHorseEntity` for riding, jumping, the saddle and armour slots, and runs a hostile `Brain`
like the orcs.

## Attack

- The brain works as it does for [the orcs](mobs.md#orc-soldier-and-uruk), with the same targets. A tamed troll attacks everything it can see except players and creepers, including villagers, pets and other trolls.
- An attack starts within about 4.9 blocks.
- Tick 2 snaps the body towards the target, and rotation is then held. Tick 24 tests the troll's bounding box, expanded and moved 2.5 blocks forward, against the target.
- With a [trollhammer](trollhammer.md#attacking) the damage is fixed, and a ridden troll does not attack.
- `applyAttack` and `knockback` are the vanilla `Hoglin` maths with difficulty scaling added. `GorthirEntity` has nearly identical copies.

## Frozen states

`isImmobile` returns true while the troll begs or sits. Vanilla then skips all AI: brain, goals, navigation and looking.
Three things follow:

- `tick` has to check itself whether begging should end, because the goal is not being run.
- The 100-tick limit on the `BEGGING` memory does not count down.
- A sitting troll never attacks.

`AbstractHorseEntity` has two more frozen states, rearing and eating grass. Both are switched off for trolls, through
`shouldAmbientStand` and `eatsGrass`.

## Begging and taming

- **Start:** the closest player within 25 blocks is visible and holds cooked mutton or a cooked porkchop, and nothing attacked the troll in the last 5 seconds.
- **End:** the player leaves, puts the food away or is out of sight for 20 ticks, or the troll is hurt.
- **Taming:** `interactMob` stores the owner in `customOwnerUuid`, sets `isTamedCustom`, raises the base speed to 0.5 and makes the troll sit. Vanilla taming (`isTame`, `getOwnerUuid`) stays unset.
- **Food:** only cooked mutton and cooked porkchops do anything, and `canBeFed` decides whether one is used up:

| Troll | Cooked mutton | Cooked porkchop |
| --- | --- | --- |
| Wild, begging | Tames | Tames |
| Wild, not begging | Nothing | Nothing |
| Tamed, hurt | Heals 20 | Heals 20, only while it begs |
| Tamed, full health | Nothing | Nothing |

- Food that does nothing is kept, and does not mount the player. Sneaking with it still makes a tamed troll sit or stand.
- Clients answer `CONSUME` for both foods, because they know neither who is tamed nor who begs. Otherwise the player would start eating the food as well.
- **The owner is safe:** `canTarget` refuses them, and `tryAttack` asks it first. That matters right after taming, because a troll that was hunting its new owner still has them as `ATTACK_TARGET` when it stands up.
- `isTamedCustom` is saved as `IsTamedCustom` but not sent to clients, where it is always `false`.
- `CaveTroll1BegTask` is an unused earlier version of begging that used golden apples.

Two things are intended, decided by the user on 2027-01-01: every player can use a tamed troll, not only its owner, and any
damage makes a sitting troll stand up, even if it is blocked.

## Status bytes

| Byte | Meaning |
| --- | --- |
| 4 | Attack |
| 5, 6 | Begging starts, stops |
| 7, 8 | Sitting starts, stops |

Vanilla horses use 6 and 7 for smoke and heart particles. Taming sends 7 twice. The first starts the sitting animation,
and the second falls through to vanilla and shows the hearts.

The sitting pose also follows the tracked data `SITTING`, which `updateAnimations` checks every tick. A status byte only reaches
players who are nearby at that moment, so it is not enough for a state that lasts.

## Riding and other behaviour

- On a tamed troll, any use that nothing else handles mounts the player, through `startRiding` or vanilla `putPlayerOnBack`. Steering and jumping need a saddle.
- A sitting troll stays seated when it is mounted, and stands up when its rider steers or jumps: `tickControlled` and `startJumping` call `standUp`. Mounting clears the player's stored input first, because the server keeps the last input of an earlier ride.
- Horse armour goes on through vanilla's `equipHorseArmor`, only if the troll wears none. Otherwise the click mounts the player and both pieces stay where they are, as on a vanilla horse. A wild troll refuses armour with an angry sound, also as on a horse.
- A wild troll cannot be mounted. `putPlayerOnBack` is overridden to do nothing until it is tamed. `interactMob` does not return `PASS` for wild trolls, because clients see every troll as wild and would then try the other hand on tamed ones too.
- `updatePassengerPosition` places the rider at 90% of the troll's height. Step height is 3.
- `travel` adds thrust and buoyancy when it is ridden in water.
- Fall damage starts after 15 blocks, and riders take the same amount.
- `fall` plays an iron golem's step, loud and low, when it lands after falling more than 6 blocks, except in water. Vanilla's first parameter is the movement of one tick, not the height, so the height comes from `fallDistance`.
- It gives 15 experience when a player kills it. `AnimalEntity` would give 1 to 3, so `getXpToDrop` is overridden.
- It heals about 1 health every 45 seconds, like a horse.
- Its sounds are the vanilla ravager's, and the zoglin's when angry.
- Tamed trolls never despawn, through `cannotDespawn`, and stay on Peaceful.
- Wild trolls despawn like other monsters, through `canImmediatelyDespawn`: beyond 128 blocks from the nearest player, and at random beyond 32. A name tag protects one, but sitting in a boat or minecart does not, unlike in vanilla. `isDisallowedInPeaceful` removes them on Peaceful, name tag or not.
- They spawn in the dark. `getPathfindingFavor` is the same as in `HostileEntity`, so trolls also prefer darker spots when they wander. See [mobs.md](mobs.md#natural-spawning).

## Inventory

`CaveTroll1Inventory` wraps the horse inventory and adds one slot:

| Slot | Contents | Stored in | Saved as |
| --- | --- | --- | --- |
| 0 | Saddle | Horse `items` | `SaddleItem`, by vanilla |
| 1 | Horse armour | Horse `items` | `ArmorItem` |
| 2 | Tool: a [trollhammer](trollhammer.md) | `toolStack` | `ToolItem` |

- Armour is also put in the chest equipment slot. Its bonus is an attribute modifier, copied from vanilla `HorseEntity`.
- The slot only accepts trollhammers. Another item put there by an older version stays until it is taken out, and has no effect.
- `TOOL` tells clients what is in the slot. The tracked data `SADDLE` and `ARMOR` are registered but never written.
- On death, vanilla drops the saddle and armour, and `dropInventory` drops the tool. Troll storage belongs to the player and is not affected.

## Screens

1. While riding, the player presses the troll key (G by default). The client sends `OPEN_TROLL_GUI_PACKET_ID`.
2. The server checks the troll is alive, tamed and close, then opens `CaveTroll1ScreenHandler`. `writeScreenOpeningData` sends the troll's entity id, and the client looks the troll up by it.
3. The "Troll Storage" button sends `OPEN_TROLL_TOOL_STORAGE_PACKET`. The server only accepts it while the troll screen is open, then opens the 54-slot storage.

The normal inventory key opens the same screen. Vanilla sends `OPEN_INVENTORY` for any rideable inventory, and that calls
`openInventory`, which checks that the player is riding and the troll is tamed.

| Class | Notes |
| --- | --- |
| `CaveTroll1ScreenHandler` | 3 troll slots and the player's inventory. Closes when the troll dies or is 12 blocks away. Horses use 8, but trolls are much larger. Shift-click moves saddles, horse armour and trollhammers into their slot if it is free. Everything else moves between the main inventory and the hotbar, as in vanilla. |
| `SaddleSlot`, `TrollArmorSlot` | Accept one saddle or one horse armour |
| `TrollToolSlot` | Accepts one trollhammer |
| `CaveTroll1Screen` | Draws the background, a rotating preview of the troll, and the storage button |
| `ModScreenHandlers` | The `ExtendedScreenHandlerType`. Registered on both sides, from `OrcsNTrolls`. |

**Closing a screen with shift held makes the rider get off,** exactly as on a vanilla horse. The user wants it this way. Vanilla
ignores the sneak key while a screen is open, so quick moving itself never dismounts, but it reads all held keys again when the
screen closes (`KeyBinding.updatePressedStates`). Compared with a horse in a development client, with simulated keys.

### Troll storage

- `TrollToolStorageScreenHandler` extends vanilla `GenericContainerScreenHandler` and uses the vanilla 9 × 6 chest screen.
- The storage belongs to the player, not the troll. `TrollToolStorageState`, a vanilla `PersistentState`, saves it by player UUID under `troll_tool_storage`.
- All dimensions share one copy. Each has its own `PersistentStateManager`, so always get the state through `TrollToolStorageState.get(server)`, which uses the Overworld's.
- The ender chest needs no such step. Its inventory is part of the player, and `ServerPlayerEntity.copyFrom` passes it on after a death.
- Versions before this fix saved a separate copy per dimension. Items stored from the Nether or the End are still in `DIM-1/data` and `DIM1/data`, but nothing reads them. The user decided not to move them over automatically.
- `getInventoryObject` returns the player's real inventory, and the screen and digging both change it directly. Every change marks the state for saving. Never work on a copy, or items dug up while the screen is open would be lost.
#### Sorting

`TrollStorageSorter.insert` puts collected items into the storage and returns what did not fit. Only digging uses it, so items a
player puts in by hand stay where they are. The rules are in [the design page](../design/troll-storage.md#sorting-with-shulker-boxes).

1. Equal items are joined into stacks first, so a dig opens each box only a few times.
2. Each stack tries every box with its own name, in slot order: the item's path or its full id.
3. Then every generic box: no custom name, or one of the 17 English vanilla names. An unnamed box is not compared by its text, because that is translated.
4. Then the ordinary slots, through `SimpleInventory.addStack`.

- Shulker boxes skip steps 2 and 3, because `canBeNested` is false for them.
- A box with a `LootTable` is skipped. Vanilla ignores its contents until the loot is rolled, so items put in would be lost.
- The contents are written back in vanilla's format, so a filled box can be placed as usual. Other data in the box is kept.

#### Leftovers

- `TrollToolInventoryComponent`, `TrollToolStorageState.fromNbt` and the storage map in `OrcsNTrolls` are unused.

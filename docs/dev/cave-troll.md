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
- `applyAttack` and `knockback` are the vanilla `Hoglin` maths with difficulty scaling added. `GorthirEntity` has nearly identical copies.

## Frozen states

`isImmobile` returns true while the troll begs or sits. Vanilla then skips all AI: brain, goals, navigation and looking.
Three things follow:

- `tick` has to check itself whether begging should end, because the goal is not being run.
- The 100-tick limit on the `BEGGING` memory does not count down.
- A sitting troll never attacks.

`AbstractHorseEntity` adds two more frozen states that a troll inherits: rearing for 1 second, which happens on one hit in
three, and eating grass for 2.5 seconds, at random while standing on a grass block.

## Begging and taming

- **Start:** the closest player within 25 blocks is visible and holds cooked mutton or a cooked porkchop, and nothing attacked the troll in the last 5 seconds.
- **End:** the player leaves, puts the food away or is out of sight for 20 ticks, or the troll is hurt.
- **Taming:** `interactMob` stores the owner in `customOwnerUuid`, sets `isTamedCustom`, raises the base speed to 0.5 and makes the troll sit. Vanilla taming (`isTame`, `getOwnerUuid`) stays unset.
- `isTamedCustom` is saved as `IsTamedCustom` but not sent to clients, where it is always `false`.
- `CaveTroll1BegTask` is an unused earlier version of begging that used golden apples.

## Status bytes

| Byte | Meaning |
| --- | --- |
| 4 | Attack |
| 5, 6 | Begging starts, stops |
| 7, 8 | Sitting starts, stops |

Vanilla horses use 6 and 7 for smoke and heart particles. Taming sends 7 twice. The first starts the sitting animation,
and the second falls through to vanilla and shows the hearts.

## Riding and other behaviour

- Any use that nothing else handles mounts the player, through `startRiding` or vanilla `putPlayerOnBack`. Steering and jumping need a saddle.
- `updatePassengerPosition` places the rider at 90% of the troll's height. Step height is 3.
- `travel` adds thrust and buoyancy when it is ridden in water.
- Fall damage starts after 15 blocks, and riders take the same amount.
- It heals about 1 health every 45 seconds, like a horse.
- Its sounds are the vanilla ravager's, and the zoglin's when angry.
- Tamed trolls never despawn, through `cannotDespawn`. Wild ones do not either, because `AnimalEntity` forbids it.

## Inventory

`CaveTroll1Inventory` wraps the horse inventory and adds one slot:

| Slot | Contents | Stored in | Saved as |
| --- | --- | --- | --- |
| 0 | Saddle | Horse `items` | `SaddleItem`, by vanilla |
| 1 | Horse armour | Horse `items` | `ArmorItem` |
| 2 | Tool, any item | `toolStack` | `ToolItem` |

- Armour is also put in the chest equipment slot. Its bonus is an attribute modifier, copied from vanilla `HorseEntity`.
- The tool has no gameplay use yet. It is only put in the main hand when the troll is loaded from disk.
- The tracked data `SADDLE`, `ARMOR` and `TOOL` are registered but never written.
- On death, vanilla drops the saddle and armour, and `dropEquipment` drops the tool.

## Screens

1. While riding, the player presses the troll key (G by default). The client sends `OPEN_TROLL_GUI_PACKET_ID`.
2. The server checks the troll is alive, tamed and close, then opens `CaveTroll1ScreenHandler`. `writeScreenOpeningData` sends the troll's entity id, and the client looks the troll up by it.
3. The "Troll Storage" button sends `OPEN_TROLL_TOOL_STORAGE_PACKET`. The server only accepts it while the troll screen is open, then opens the 54-slot storage.

The normal inventory key opens the same screen. Vanilla sends `OPEN_INVENTORY` for any rideable inventory, and that calls
`openInventory`, which only checks that the player is riding.

| Class | Notes |
| --- | --- |
| `CaveTroll1ScreenHandler` | 3 troll slots and the player's inventory. Shift-click moves saddles and horse armour in, but not tools. |
| `SaddleSlot`, `TrollArmorSlot` | Accept one saddle or one horse armour. The tool slot is a plain `Slot`. |
| `CaveTroll1Screen` | Draws the background, a rotating preview of the troll, and the storage button |
| `ModScreenHandlers` | The `ExtendedScreenHandlerType`. Registered on the client only. |

### Troll storage

- `TrollToolStorageScreenHandler` extends vanilla `GenericContainerScreenHandler` and uses the vanilla 9 × 6 chest screen.
- The storage belongs to the player, not the troll. `TrollToolStorageState`, a vanilla `PersistentState`, saves it by player UUID under `troll_tool_storage`.
- Each dimension has its own copy, because the state is read from the world the player is in.
- Changes are written back when the screen closes.
- `TrollToolInventoryComponent`, `TrollToolStorageState.fromNbt` and the storage map in `OrcsNTrolls` are unused.

# Troll storage

How a player's troll storage collects items, and how shulker boxes sort them.

**State:** partly built. The 54 slots exist today, but items can only be put in by hand. Collecting and sorting are planned.
See [how it works today](../dev/cave-troll.md#troll-storage).

## Requirements

### What goes in

- Items from blocks dug out with a [trollhammer](cave-troll-gear.md#digging).
- Drops from enemies killed with a [colossal sword](cave-troll-gear.md#colossal-sword) that the rider swings.

### Sorting with shulker boxes

Shulker boxes inside troll storage collect items according to their name. Each item goes to the first of these that exists:

| Order | Where | Example |
| --- | --- | --- |
| 1 | A shulker box named after the item's internal name | Cobblestone goes into a box named `cobblestone` |
| 2 | A shulker box with the generic name `Shulker Box`, with exactly those capitals and that space | Everything without a box of its own |
| 3 | The ordinary slots of troll storage | |

Boxes with any other name are left alone.

## What vanilla does, for reference

Checked in 1.20.1:

- **An uncoloured shulker box is already called "Shulker Box"** without being renamed, at least in English. Coloured ones are called "White Shulker Box" and so on.
- An anvil cannot give an uncoloured box the name "Shulker Box", because it treats that as not renaming it. Coloured boxes can get the name.
- Anvil names can be up to 50 characters long and may contain `:` and `_`, so internal names fit.
- A shulker box cannot be put inside another one.

One box holds 27 stacks. With all 54 slots filled with boxes, troll storage would hold 1458 stacks instead of 54.

## Notes for building it

- **The open screen overwrites new items.** The storage screen works on a copy, and writes all of it back when it closes. Anything collected while it is open would be lost, so both have to use the same inventory. `TrollToolStorageState.getInventoryObject` already gives access to it, but must then also mark the state as changed.
- **Unnamed boxes.** The default name is translated into the player's language. Check for an uncoloured box without a custom name, instead of comparing its text.
- The contents of a shulker box item are stored in its NBT data, under `BlockEntityTag`.
- Storage should be [shared between dimensions](../dev/planned-fixes.md#troll-storage) first.

## Open questions

- Does an uncoloured box without a custom name count as a generic one? Proposal: yes, since its name is "Shulker Box".
- Which internal names work: `cobblestone`, `minecraft:cobblestone`, or both? Proposal: both. Items from other mods can then be told apart by their full name, such as `orcsntrolls:murynstil_ingot`.
- What happens when an item's own box is full? Proposal: it tries the next box of that name, then a generic box, then the ordinary slots.
- What happens when everything is full? Proposal: the rest drops at the troll's feet.
- Does sorting also apply to items a player puts in by hand? Proposal: no, only to collected items, so players can arrange the slots themselves.

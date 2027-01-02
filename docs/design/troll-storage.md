# Troll storage

How a player's troll storage collects items, and how shulker boxes sort them.

**State:** partly built. The 54 slots collect blocks dug with a trollhammer and sort them into shulker boxes. Drops from the colossal sword are planned.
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
| 2 | A shulker box with a [generic name](#generic-names) | Everything without a box of its own |
| 3 | The ordinary slots of troll storage | |

Boxes with any other name are left alone.

#### Generic names

The display names of all vanilla shulker boxes count, with exactly these capitals and spaces: `Shulker Box`, and the same with a
dye colour in front.

`White`, `Orange`, `Magenta`, `Light Blue`, `Yellow`, `Lime`, `Pink`, `Gray`, `Light Gray`, `Cyan`, `Purple`, `Blue`, `Brown`,
`Green`, `Red`, `Black`, each followed by ` Shulker Box`.

A box that was never renamed is therefore always generic, whatever its colour. To keep one out of the sorting, give it any other name.

## What vanilla does, for reference

Checked in 1.20.1:

- **An uncoloured shulker box is already called "Shulker Box"** without being renamed, at least in English. Coloured ones are called "White Shulker Box" and so on, as [listed above](#generic-names).
- An anvil cannot give an uncoloured box the name "Shulker Box", because it treats that as not renaming it. Coloured boxes can get the name.
- Anvil names can be up to 50 characters long and may contain `:` and `_`, so internal names fit.
- A shulker box cannot be put inside another one.

One box holds 27 stacks. With all 54 slots filled with boxes, troll storage would hold 1458 stacks instead of 54.

## Notes for building it

- How sorting works is on [the developer page](../dev/cave-troll.md#sorting). Drops from the colossal sword should go through `TrollStorageSorter.insert` too.

## Open questions

Sorting follows the proposals below. They can still be changed.

- Which internal names work: `cobblestone`, `minecraft:cobblestone`, or both? Proposal: both. Items from other mods can then be told apart by their full name, such as `orcsntrolls:murynstil_ingot`.
- What happens when an item's own box is full? Proposal: it tries the next box of that name, then a generic box, then the ordinary slots.
- What happens when everything is full? Proposal: the rest drops at the troll's feet.
- Does sorting also apply to items a player puts in by hand? Proposal: no, only to collected items, so players can arrange the slots themselves.

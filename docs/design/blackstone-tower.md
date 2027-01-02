# Blackstone tower

## Plan

- Chief Lieutenant Gorthir is the boss at the top of the tower.
- Two [nebzul riding fell beasts](nebzul-and-fell-beasts.md) are among its mobs.
- The tower will spawn in rings around the world origin, similar to vanilla strongholds.
- The switch to rings happens shortly before the mod is ready for use, not now.

## Current state

- The tower generates, but with dense random placement (`spacing` 8, `separation` 5), which makes it easy to find while testing.
- Neither Gorthir nor his flaming eye is in any tower piece, so he has to be summoned.
- Nebzul and fell beasts do not exist yet.

## Switching to rings

Vanilla strongholds use the `minecraft:concentric_rings` placement type, so this only needs a change to
`data/orcsntrolls/worldgen/structure_set/blackstone.json`. For reference, the vanilla 1.20.1 stronghold values are:

```json
"placement": {
  "type": "minecraft:concentric_rings",
  "distance": 32,
  "spread": 3,
  "count": 128,
  "preferred_biomes": "#minecraft:stronghold_biased_to",
  "salt": 0
}
```

`distance` and `spread` control how far apart the rings are and how many towers the first ring gets.
`count` is the total number in the world.

## Open questions

- How far out should the first ring be, and how many towers should there be?
- Which biomes should be preferred? The existing `#orcsntrolls:has_structure/blackstone` tag is the natural candidate.

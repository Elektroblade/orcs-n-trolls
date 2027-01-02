# Murynstil gear

A tier above netherite, made by smithing.

`MurynstilToolItem` is an empty marker interface on the five tools, sword, bow, crossbow and [trollhammer](trollhammer.md). **The trident does not have it.**
Armour is recognised by its class, `MurynstilArmorItem`. The enchantment, name and glint code checks for these two, so it
all skips the trident.

## Item classes

| Items | Classes | Extends |
| --- | --- | --- |
| Pickaxe, axe, shovel, hoe, sword | `MurynstilPickaxe`, `MurynstilAxe`, `MurynstilShovel`, `MurynstilHoe`, `MurynstilSword` | The matching vanilla item. They only add the marker. |
| Bow, crossbow | `MurynstilBowItem`, `MurynstilCrossbowItem` | Vanilla items, with enchantability 18 |
| Trollhammer | `MurynstilTrollhammer` | `TrollhammerItem`, see [its page](trollhammer.md) |
| Trident | `MurynstilTridentItem` | Vanilla item, with 9 melee damage instead of 8 |
| Armour | `MurynstilArmorItem` | Vanilla `ArmorItem` |

All of them are fireproof. The ingot is a plain `Item`, and the upgrade template is a vanilla `SmithingTemplateItem`.

### Item tags

Written by hand in `data/minecraft/tags/items`, because `src/main/generated` is not in the repository.

| Vanilla tag | Items |
| --- | --- |
| `pickaxes`, `axes`, `shovels`, `hoes` | The matching tool, and the trollhammer in all four |
| `swords` | Sword |
| `tools` | Trident, as in vanilla. The tags above are part of it already. |
| `cluster_max_harvestables` | Pickaxe and trollhammer: 4 shards from an amethyst cluster instead of 2 |

- `breaks_decorated_pots` contains `tools`, so without Silk Touch all of these shatter decorated pots.
- Vanilla 1.20.1 has no tag for bows and crossbows.
- **A new tool or trollhammer tier** has to be added here too.

## Materials

| | Murynstil tools | Netherite tools |
| --- | --- | --- |
| Class | `MurynstilToolMaterial` | |
| Durability | 2560 | 2031 |
| Mining level | 5 | 4 |
| Speed | 10 | 9 |
| Attack bonus | 5 | 4 |
| Enchantability | 18 | 15 |

| | Murynstil armour | Netherite armour |
| --- | --- | --- |
| Class | `MurynstilArmorMaterial` | |
| Durability | Slot base × 45 | Slot base × 37 |
| Protection (helmet, chestplate, leggings, boots) | 4 / 7 / 9 / 4 | 3 / 8 / 6 / 3 |
| Toughness | 4 | 3 |
| Knockback resistance, per piece | 1.5 | 0.1 |
| Enchantability | 18 | 15 |

- Tools and armour are repaired with Murynstil ingots. The bow, crossbow and trident last 2560 uses but cannot be repaired with ingots, because vanilla gives those items no repair material.
- Vanilla applies knockback resistance to netherite only. **Fabric API adds it for every other material**, so the value here does count. See [known-issues.md](known-issues.md#murynstil-gear).

Recipes are vanilla `smithing_transform` JSON files in `data/orcsntrolls/recipes`.

## Ranged weapons

Each gets extra damage from a mixin that adds 1 to a value inside a vanilla method:

| Mixin | Target | Value changed |
| --- | --- | --- |
| `BowItemMixin` | `BowItem.onStoppedUsing` | Pull progress |
| `ProjectileDamageMixin` | `PersistentProjectileEntity.onEntityHit` | Arrow speed, if the owner's main hand holds the Murynstil crossbow |
| `TridentEntityMixin` | `TridentEntity.onEntityHit` | Damage of a thrown Murynstil trident |

None of these is a plain +1 damage. See [known-issues.md](known-issues.md#murynstil-weapons).

## Raised enchantment caps

| Cap | Enchantments |
| --- | --- |
| 6 | Sharpness, Smite, Bane of Arthropods, Power, Impaling, Efficiency |
| 5 | Protection, Fire, Blast and Projectile Protection, Feather Falling, Piercing |
| 4 | Looting, Fortune, Unbreaking, Respiration, Depth Strider, Soul Speed, Swift Sneak, Frost Walker, Loyalty, Luck of the Sea, Lure, Quick Charge, Riptide, Sweeping Edge, Thorns |
| 3 | Fire Aspect, Knockback, Punch |

Where each cap applies:

| Where | Which caps | Which items | Mixin |
| --- | --- | --- | --- |
| Anvil | All of the table | First slot: a Murynstil tool, or a book. Murynstil armour too, if the second slot is a book. | `AnvilScreenHandlerMixin` |
| Everywhere | Looting, Fortune and Luck of the Sea IV | All items | `LuckEnchantmentMixin` |
| Enchanting table | Looting, Fortune and Unbreaking IV, at any enchanting level | Murynstil tools | `EnchantmentHelperMixin` |
| `/enchant`, one target | Looting, Fortune and Unbreaking IV. Sharpness, Smite and Bane of Arthropods VI. | Murynstil tools | `EnchantCommandMixin` |

In every other case the vanilla limit applies. A Sharpness VI book on a diamond sword gives Sharpness V.

`LuckEnchantmentMixin` also reaches librarian trades and the enchanting table, because both ask the enchantment for its maximum.

### What `EnchantmentMaxLevelMixin` really does

It targets `Enchantment.getMaxLevel`, `getMinPower` and `getMaxPower`, but every enchantment in the table overrides all
three in its own class. Java then never calls the version the mixin changes, so its caps have no effect.

Its `isAcceptableItem` change does work. It lets Looting, Unbreaking, Fire Aspect, Sharpness, Smite, Bane of
Arthropods, Power, Impaling and Knockback go on any Murynstil tool or weapon, in an anvil or with `/enchant`. For
example, a pickaxe can have Looting. The enchanting table offers a bow Looting IV for the same reason.

To raise a cap everywhere, inject into the class that declares it, as `LuckEnchantmentMixin` does.

### Anvils

`AnvilScreenHandlerMixin` also changes two rules, for all items:

- Repairs with a material always cost 2 levels and add no penalty.
- Results that cost 40 levels or more are allowed. The full cost is still charged.

The cap list is repeated in `AnvilScreenHandlerMixin` and `EnchantmentMaxLevelMixin`.

## Name colour

`MurynstilItemStackMixin` makes the name of an enchanted Murynstil item orange (`#F5A84F`). `MurynstilItemTooltipMixin`
was meant to recolour an "Enchanted" tooltip line, but vanilla has no such line, so it does nothing.

## Orange glint

`MurynstilRenderLayers` defines two render layers, copied from vanilla's glint layers but with orange textures.

| Drawn thing | How the orange glint gets there |
| --- | --- |
| Items | `MurynstilItemRendererMixin` stores the stack through `OrcsNTrollsItemCore.setTargetStack`, then swaps the vanilla glint if it is Murynstil |
| Armour | `MurynstilArmorRenderer` draws both the armour and the glint |
| Elytra, thrown trident | Their mixins only update the stored stack. Neither can be Murynstil, so they keep the vanilla glint. |

- `BufferBuilderStorageMixin` gives the item layer its own buffer, as vanilla does for its glints. The armour layer has none.
- `ArmorFeatureRendererMixin` never does anything. Fabric's `ArmorRenderer` replaces vanilla drawing for Murynstil armour before that code is reached.

### Armour renderer

`MurynstilArmorRenderer` implements Fabric's `ArmorRenderer`, with the vanilla player armour models. It cycles through 4
textures per layer, 2 ticks each: `murynstil_layer_1_0` to `_3` for the helmet, chestplate and boots, and
`murynstil_layer_2_0` to `_3` for the leggings. Dyes and armour trims are not drawn.

The approach is based on the Enchant The Rainbow mod. Compiled `.class` files from it are still in the source
folders; see [known-issues.md](known-issues.md#leftovers).

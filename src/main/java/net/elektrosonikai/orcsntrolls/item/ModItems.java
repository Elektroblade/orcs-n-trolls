package net.elektrosonikai.orcsntrolls.item;

import com.google.common.collect.ImmutableMultimap;
import net.elektrosonikai.orcsntrolls.item.custom.*;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.elektrosonikai.orcsntrolls.block.ModBlocks;
import net.elektrosonikai.orcsntrolls.entity.ModEntities;
import net.elektrosonikai.orcsntrolls.sound.ModSounds;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.UUID;

public class ModItems {
    public static final Item METAL_DETECTOR = registerItem("metal_detector",
            new MetalDetectorItem(new FabricItemSettings().maxDamage(64)));

    public static final Item TOMATO = registerItem("tomato", new Item(new FabricItemSettings().food(ModFoodComponents.TOMATO)));
    public static final Item COAL_BRIQUETTE = registerItem("coal_briquette",
            new Item(new FabricItemSettings()));

    public static final Item TOMATO_SEEDS = registerItem("tomato_seeds",
            new AliasedBlockItem(ModBlocks.TOMATO_CROP, new FabricItemSettings()));

    public static final Item CORN_SEEDS = registerItem("corn_seeds",
            new AliasedBlockItem(ModBlocks.CORN_CROP, new FabricItemSettings()));
    public static final Item CORN = registerItem("corn",
            new Item(new FabricItemSettings()));

    public static final Item BAR_BRAWL_MUSIC_DISC = registerItem("bar_brawl_music_disc",
            new MusicDiscItem(7, ModSounds.BAR_BRAWL, new FabricItemSettings().maxCount(1), 122));

    public static final Item MURYNSTIL_INGOT = registerItem(
            "murynstil_ingot",
                    new Item(new FabricItemSettings().fireproof())
            );

    public static final Item MURYNSTIL_PICKAXE = registerItem(
            "murynstil_pickaxe",
            new MurynstilPickaxe(
                    new MurynstilToolMaterial(),
                    1,        // attack damage (Netherite = 1)
                    -2.8F,    // attack speed (Netherite = -2.8)
                    new FabricItemSettings().fireproof()
            )
    );

    public static final Item MURYNSTIL_AXE = registerItem(
            "murynstil_axe",
            new MurynstilAxe(
                    new MurynstilToolMaterial(),
                    5,     // base damage (Netherite = 5)
                    -3.0F,    // attack speed (Netherite = -3.0)
                    new FabricItemSettings().fireproof()
            )
    );

    public static final Item MURYNSTIL_SHOVEL = registerItem(
            "murynstil_shovel",
            new MurynstilShovel(
                    new MurynstilToolMaterial(),
                    1.5F,     // attack damage (Netherite = 1.5)
                    -3.0F,    // attack speed (Netherite = -3.0)
                    new FabricItemSettings().fireproof()
            )
    );

    public static final Item MURYNSTIL_HOE = registerItem(
            "murynstil_hoe",
            new MurynstilHoe(
                    new MurynstilToolMaterial(),
                    -4,       // attack damage (Netherite = -4)
                    0.0F,     // attack speed (Netherite = 0.0)
                    new FabricItemSettings().fireproof()
            )
    );

    public static final Item MURYNSTIL_SWORD = registerItem(
            "murynstil_sword",
            new MurynstilSword(
                    new MurynstilToolMaterial(),
                    3,     // base damage (adds to material attack)
                    -2.4F, // attack speed
                    new FabricItemSettings().fireproof()
            )
    );

    public static final Item MURYNSTIL_TROLLHAMMER = registerItem(
            "murynstil_trollhammer",
            new MurynstilTrollhammer(
                    new MurynstilToolMaterial(),
                    20.0F,    // damage when a troll attacks with it
                    1.0F,     // attack damage in a player's hand, same as the pickaxe
                    -2.8F,    // attack speed in a player's hand, same as the pickaxe
                    new FabricItemSettings().fireproof()
            )
    );

    public static final Item MURYNSTIL_BOW = registerItem(
            "murynstil_bow",
            new MurynstilBowItem(
                    new Item.Settings()
                            .maxDamage(2560)
                            .fireproof()
            )
    );

    public static final Item MURYNSTIL_CROSSBOW = registerItem(
            "murynstil_crossbow",
            new MurynstilCrossbowItem(
                    new Item.Settings()
                            .maxDamage(2560)
                            .fireproof()
            )
    );


    public static final Item MURYNSTIL_TRIDENT = registerItem(
            "murynstil_trident",
            new MurynstilTridentItem(
                    new Item.Settings()
                            .maxDamage(2560)
                            .fireproof()
            )
    );

    public static final Item MURYNSTIL_HELMET = registerItem(
            "murynstil_helmet",
            new MurynstilArmorItem(
                    new MurynstilArmorMaterial(),
                    ArmorItem.Type.HELMET,
                    new FabricItemSettings().fireproof()
            )
    );

    public static final Item MURYNSTIL_CHESTPLATE = registerItem(
            "murynstil_chestplate",
            new MurynstilArmorItem(
                    new MurynstilArmorMaterial(),
                    ArmorItem.Type.CHESTPLATE,
                    new FabricItemSettings().fireproof()
            )
    );

    public static final Item MURYNSTIL_LEGGINGS = registerItem(
            "murynstil_leggings",
            new MurynstilArmorItem(
                    new MurynstilArmorMaterial(),
                    ArmorItem.Type.LEGGINGS,
                    new FabricItemSettings().fireproof()
            )
    );

    public static final Item MURYNSTIL_BOOTS = registerItem(
            "murynstil_boots",
            new MurynstilArmorItem(
                    new MurynstilArmorMaterial(),
                    ArmorItem.Type.BOOTS,
                    new FabricItemSettings().fireproof()
            )
    );

    public static final Item MURYNSTIL_UPGRADE_SMITHING_TEMPLATE =
            registerItem(
                    "murynstil_upgrade_smithing_template",
                    new SmithingTemplateItem(
                            Text.translatable("item.orcsntrolls.murynstil_upgrade.applies_to"),
                            Text.translatable("item.orcsntrolls.murynstil_upgrade.ingredients"),
                            Text.translatable("upgrade.orcsntrolls.murynstil_upgrade"),
                            Text.translatable("item.orcsntrolls.murynstil_upgrade.base_slot_description"),
                            Text.translatable("item.orcsntrolls.murynstil_upgrade.additions_slot_description"),
                            getMurynstilBaseSlotTextures(),
                            getMurynstilAdditionsSlotTextures()
                    )
            );


    public static final Item PORCUPINE_SPAWN_EGG = registerItem("porcupine_spawn_egg",
            new SpawnEggItem(ModEntities.PORCUPINE, 0xa86518, 0x3b260f, new FabricItemSettings()));
    public static final Item ORC_SOLDIER_1_SPAWN_EGG = registerItem("orc_soldier_1_spawn_egg",
            new SpawnEggItem(ModEntities.ORC_SOLDIER_1, 0xa86518, 0x3b260f, new FabricItemSettings()));
    public static final Item URUK_ISEN_1_SPAWN_EGG = registerItem("uruk_isen_1_spawn_egg",
            new SpawnEggItem(ModEntities.URUK_ISEN_1, 0xa86518, 0x3b260f, new FabricItemSettings()));
    public static final Item CAVE_TROLL_1_SPAWN_EGG = registerItem("cave_troll_1_spawn_egg",
            new SpawnEggItem(ModEntities.CAVE_TROLL_1, 0xa86518, 0x3b260f, new FabricItemSettings()));
    public static final Item GORTHIR_SPAWN_EGG = registerItem("gorthir_spawn_egg",
            new SpawnEggItem(ModEntities.GORTHIR, 0xa86518, 0x3b260f, new FabricItemSettings()));

    public static final Item DICE = registerItem("dice", new DiceItem(new FabricItemSettings()));


    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(OrcsNTrolls.MOD_ID, name), item);
    }

    public static void registerModItems() {
        OrcsNTrolls.LOGGER.info("Registering Mod Items for " + OrcsNTrolls.MOD_ID);
    }

    private static List<Identifier> getMurynstilBaseSlotTextures() {
        return List.of(
                new Identifier("item/empty_armor_slot_helmet"),
                new Identifier("item/empty_armor_slot_chestplate"),
                new Identifier("item/empty_armor_slot_leggings"),
                new Identifier("item/empty_armor_slot_boots"),
                new Identifier("item/empty_slot_sword"),
                new Identifier("item/empty_slot_pickaxe"),
                new Identifier("item/empty_slot_axe"),
                new Identifier("item/empty_slot_shovel"),
                new Identifier("item/empty_slot_hoe")
        );
    }

    private static List<Identifier> getMurynstilAdditionsSlotTextures() {
        return List.of(
                new Identifier("item/empty_slot_ingot")
        );
    }

}

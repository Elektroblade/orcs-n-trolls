package net.elektrosonikai.orcsntrolls.util;

import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public class ModTags {
    public static class Blocks {
        public static final TagKey<Block> METAL_DETECTOR_DETECTABLE_BLOCKS =
                createTag("metal_detector_detectable_blocks");
        /** Everything a pickaxe, axe, shovel or hoe is made for. */
        public static final TagKey<Block> TROLLHAMMER_MINEABLE = createTag("mineable/trollhammer");

        private static TagKey<Block> createTag(String name) {
            return TagKey.of(RegistryKeys.BLOCK, new Identifier(OrcsNTrolls.MOD_ID, name));
        }
    }

    public static class Items {


        private static TagKey<Item> createTag(String name) {
            return TagKey.of(RegistryKeys.ITEM, new Identifier(OrcsNTrolls.MOD_ID, name));
        }
    }
}

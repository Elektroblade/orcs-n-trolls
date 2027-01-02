package net.elektrosonikai.orcsntrolls.entity.inventory;

import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import org.apache.commons.lang3.text.WordUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Puts collected items into troll storage. An item goes to a shulker box named after it, then to a generic shulker box,
 * then to the ordinary slots. Items a player puts in by hand are not sorted.
 */
public final class TrollStorageSorter {
    /** The English names of all vanilla shulker boxes: "Shulker Box", "White Shulker Box", "Light Blue Shulker Box"... */
    private static final Set<String> GENERIC_NAMES = genericNames();

    private TrollStorageSorter() {}

    /** @return what did not fit anywhere */
    public static List<ItemStack> insert(SimpleInventory storage, List<ItemStack> collected) {
        List<ItemStack> rest = new ArrayList<>();
        for (ItemStack stack : combine(collected)) {
            ItemStack left = stack;
            if (stack.getItem().canBeNested()) { // a shulker box cannot go inside another one
                Identifier id = Registries.ITEM.getId(stack.getItem());
                left = insertIntoBoxes(storage, left, box -> isNamedAfter(box, id));
                left = insertIntoBoxes(storage, left, TrollStorageSorter::isGeneric);
            }
            left = storage.addStack(left);
            if (!left.isEmpty()) {
                rest.add(left);
            }
        }
        return rest;
    }

    /** Joins equal items into full stacks, so that a dig opens each box only a few times. */
    private static List<ItemStack> combine(List<ItemStack> collected) {
        List<ItemStack> combined = new ArrayList<>();
        for (ItemStack stack : collected) {
            ItemStack left = stack.copy();
            for (ItemStack target : combined) {
                if (left.isEmpty()) break;
                if (ItemStack.canCombine(target, left)) {
                    int moved = Math.min(left.getCount(), target.getMaxCount() - target.getCount());
                    target.increment(moved);
                    left.decrement(moved);
                }
            }
            if (!left.isEmpty()) {
                combined.add(left);
            }
        }
        return combined;
    }

    /** Tries every matching box, in the order of the slots. */
    private static ItemStack insertIntoBoxes(SimpleInventory storage, ItemStack stack, Predicate<ItemStack> matches) {
        for (int slot = 0; slot < storage.size() && !stack.isEmpty(); slot++) {
            ItemStack box = storage.getStack(slot);
            if (canCollect(box) && matches.test(box)) {
                int before = stack.getCount();
                stack = insertIntoBox(box, stack);
                if (stack.getCount() != before) {
                    storage.markDirty();
                }
            }
        }
        return stack;
    }

    private static boolean canCollect(ItemStack box) {
        if (!(Block.getBlockFromItem(box.getItem()) instanceof ShulkerBoxBlock) || box.getCount() != 1) return false;

        // A box whose loot has not been rolled yet ignores its contents, so items put in would be lost
        NbtCompound nbt = BlockItem.getBlockEntityNbt(box);
        return nbt == null || !nbt.contains(LootableContainerBlockEntity.LOOT_TABLE_KEY);
    }

    /** With or without the namespace: cobblestone or minecraft:cobblestone. */
    private static boolean isNamedAfter(ItemStack box, Identifier id) {
        if (!box.hasCustomName()) return false;

        String name = box.getName().getString();
        return name.equals(id.getPath()) || name.equals(id.toString());
    }

    /** A box without a custom name has one of these names too, but translated into the player's language. */
    private static boolean isGeneric(ItemStack box) {
        return !box.hasCustomName() || GENERIC_NAMES.contains(box.getName().getString());
    }

    private static Set<String> genericNames() {
        Set<String> names = new HashSet<>();
        names.add("Shulker Box");
        for (DyeColor color : DyeColor.values()) {
            names.add(WordUtils.capitalize(color.getName().replace('_', ' ')) + " Shulker Box");
        }
        return names;
    }

    private static ItemStack insertIntoBox(ItemStack box, ItemStack stack) {
        NbtCompound saved = BlockItem.getBlockEntityNbt(box);
        NbtCompound nbt = saved == null ? new NbtCompound() : saved.copy();
        DefaultedList<ItemStack> stacks = DefaultedList.ofSize(ShulkerBoxBlockEntity.INVENTORY_SIZE, ItemStack.EMPTY);
        Inventories.readNbt(nbt, stacks);

        SimpleInventory contents = new SimpleInventory(stacks.toArray(ItemStack[]::new));
        ItemStack left = contents.addStack(stack);
        if (left.getCount() == stack.getCount()) return stack; // full

        for (int i = 0; i < stacks.size(); i++) {
            stacks.set(i, contents.getStack(i));
        }
        Inventories.writeNbt(nbt, stacks);
        BlockItem.setBlockEntityNbt(box, BlockEntityType.SHULKER_BOX, nbt);
        return left;
    }
}

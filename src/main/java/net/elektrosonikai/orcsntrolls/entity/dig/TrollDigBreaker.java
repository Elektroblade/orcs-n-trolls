package net.elektrosonikai.orcsntrolls.entity.dig;

import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.elektrosonikai.orcsntrolls.entity.inventory.TrollStorageSorter;
import net.elektrosonikai.orcsntrolls.entity.inventory.TrollToolStorageState;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;

/** Carries out one dig: breaks the blocks, wears out the hammer and hands over what was found. */
final class TrollDigBreaker {
    private TrollDigBreaker() {}

    static void dig(TrollDigPrism prism, CaveTroll1Entity troll, ServerWorld world, ServerPlayerEntity rider) {
        ItemStack hammer = troll.getToolStack();
        ItemStack usedHammer = hammer.copy(); // the drops must not depend on whether it breaks
        float exhaustion = rider.getHungerManager().getExhaustion();

        TrollDigDrops drops = TrollDigDrops.start(world);
        try (drops) {
            for (BlockPos pos : prism.blocks()) {
                breakBlock(pos, prism.centre(), world, rider, usedHammer);
            }
        }
        // Breaking a block makes a player hungry, but here the troll does the work
        rider.getHungerManager().setExhaustion(exhaustion);

        rider.incrementStat(Stats.USED.getOrCreateStat(hammer.getItem()));
        hammer.damage(1, rider, r -> troll.playToolBreakSound());

        storeItems(drops, troll, rider);
        giveExperience(drops.experience, hammer, world, rider);
    }

    /** The same steps as vanilla's ServerPlayerInteractionManager.tryBreakBlock, with the hammer as the tool. */
    private static void breakBlock(BlockPos pos, BlockPos centre, ServerWorld world, ServerPlayerEntity rider, ItemStack hammer) {
        BlockState state = world.getBlockState(pos); // an earlier block may have changed it
        if (!TrollDigPrism.canBreak(pos, state, centre, world, rider, hammer)) return;

        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (!PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(world, rider, pos, state, blockEntity)) {
            PlayerBlockBreakEvents.CANCELED.invoker().onBlockBreakCanceled(world, rider, pos, state, blockEntity);
            return;
        }

        Block block = state.getBlock();
        block.onBreak(world, pos, state, rider);
        if (!world.removeBlock(pos, false)) return;

        block.onBroken(world, pos, state);
        PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(world, rider, pos, state, blockEntity);
        if (!rider.isCreative() && TrollDigPrism.dropsItems(state, hammer)) {
            block.afterBreak(world, rider, pos, state, blockEntity, hammer);
        }
    }

    private static void storeItems(TrollDigDrops drops, CaveTroll1Entity troll, ServerPlayerEntity rider) {
        SimpleInventory storage = TrollToolStorageState.get(rider.getServer()).getInventoryObject(rider.getUuid());
        for (ItemStack rest : TrollStorageSorter.insert(storage, drops.items)) {
            troll.dropStack(rest);
        }
    }

    /** Mending repairs the hammer first, at vanilla's rate of 2 durability per point. */
    private static void giveExperience(int experience, ItemStack hammer, ServerWorld world, ServerPlayerEntity rider) {
        if (hammer.isDamaged() && EnchantmentHelper.getLevel(Enchantments.MENDING, hammer) > 0) {
            int repaired = Math.min(experience * 2, hammer.getDamage());
            hammer.setDamage(hammer.getDamage() - repaired);
            experience -= repaired / 2;
        }
        if (experience > 0) {
            ExperienceOrbEntity.spawn(world, rider.getPos(), experience);
        }
    }
}

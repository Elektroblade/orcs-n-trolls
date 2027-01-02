package net.elektrosonikai.orcsntrolls.entity.dig;

import net.elektrosonikai.orcsntrolls.item.custom.TrollhammerItem;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.BubbleColumnBlock;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

import static net.elektrosonikai.orcsntrolls.util.ModTags.Blocks.TROLLHAMMER_MINEABLE;

/**
 * The blocks one dig breaks, and how long it takes.
 *
 * @param blocks from top to bottom, so that plants go before the ground they stand on
 * @param ticks the average time of one block
 */
record TrollDigPrism(BlockPos centre, List<BlockPos> blocks, int ticks) {
    /** 3 x 3 blocks and 7 high: the smallest tunnel that fits a troll with its rider. */
    private static final int RADIUS = 1;
    private static final int HALF_HEIGHT = 3;

    static TrollDigPrism around(BlockPos centre, ServerWorld world, ServerPlayerEntity rider, ItemStack hammer) {
        List<BlockPos> blocks = new ArrayList<>();
        double totalTicks = 0;
        int timedBlocks = 0;

        for (int y = HALF_HEIGHT; y >= -HALF_HEIGHT; y--) {
            for (int x = -RADIUS; x <= RADIUS; x++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    BlockPos pos = centre.add(x, y, z);
                    BlockState state = world.getBlockState(pos);
                    if (!canBreak(pos, state, centre, world, rider, hammer)) continue;

                    blocks.add(pos);
                    float hardness = state.getHardness(world, pos);
                    if (hardness > 0) { // plants and torches break along, but would make every dig faster
                        totalTicks += ticksToBreak(state, hardness, hammer);
                        timedBlocks++;
                    }
                }
            }
        }

        // The small subtraction keeps a rounding error from adding a whole tick
        int ticks = timedBlocks == 0 ? 1 : Math.max(1, MathHelper.ceil(totalTicks / timedBlocks - 1.0E-4));
        return new TrollDigPrism(centre, blocks, ticks);
    }

    static boolean canBreak(BlockPos pos, BlockState state, BlockPos centre, ServerWorld world,
                            ServerPlayerEntity rider, ItemStack hammer) {
        if (state.isAir() || state.getBlock() instanceof FluidBlock || state.getBlock() instanceof BubbleColumnBlock) return false;
        if (state.getHardness(world, pos) < 0) return false;
        if (needsBetterTier(state, hammer)) return false;
        if (!pos.equals(centre) && canHoldItems(world, pos, state)) return false;

        return rider.canModifyAt(world, pos) // spawn protection and the world border
                && !rider.isBlockBreakingRestricted(world, pos, rider.interactionManager.getGameMode());
    }

    private static boolean needsBetterTier(BlockState state, ItemStack hammer) {
        return state.isToolRequired() && state.isIn(TROLLHAMMER_MINEABLE) && !hammer.isSuitableFor(state);
    }

    /** Also true for empty containers. The storage lookup covers other mods' containers. */
    private static boolean canHoldItems(ServerWorld world, BlockPos pos, BlockState state) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        return blockEntity != null && (blockEntity instanceof Inventory
                || ItemStorage.SIDED.find(world, pos, state, blockEntity, null) != null);
    }

    static boolean dropsItems(BlockState state, ItemStack hammer) {
        return !state.isToolRequired() || hammer.isSuitableFor(state);
    }

    /** Vanilla's time for a player without effects (AbstractBlock.calcBlockBreakingDelta), before rounding. */
    private static double ticksToBreak(BlockState state, float hardness, ItemStack hammer) {
        float speed = hammer.getItem() instanceof TrollhammerItem item
                ? item.getTrollMiningSpeed(hammer, state)
                : hammer.getMiningSpeedMultiplier(state);
        int efficiency = EnchantmentHelper.getLevel(Enchantments.EFFICIENCY, hammer);
        if (speed > 1.0F && efficiency > 0) {
            speed += efficiency * efficiency + 1;
        }
        return (dropsItems(state, hammer) ? 30.0 : 100.0) * hardness / speed;
    }
}

package net.elektrosonikai.orcsntrolls.entity.dig;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldEvents;

import java.util.ArrayList;
import java.util.List;

/**
 * Catches everything that blocks drop while a troll digs, before it enters the world. That includes a chest's
 * contents and torches that fall off a wall. {@code ServerWorldMixin} passes it on to here.
 */
public final class TrollDigDrops implements AutoCloseable {
    /** One in this many blocks is seen and heard breaking. All 63 at once would be very loud. */
    private static final int EFFECT_INTERVAL = 4;

    private static TrollDigDrops active; // only used on the server thread

    final List<ItemStack> items = new ArrayList<>();
    int experience;
    private final ServerWorld world;
    private final List<BreakEffect> effects = new ArrayList<>();

    private record BreakEffect(BlockPos pos, int data) {}

    private TrollDigDrops(ServerWorld world) {
        this.world = world;
    }

    /** Close it as soon as the blocks are broken, or unrelated items would be caught too. */
    static TrollDigDrops start(ServerWorld world) {
        active = new TrollDigDrops(world);
        return active;
    }

    @Override
    public void close() {
        active = null;
        for (int i = 0; i < this.effects.size(); i += EFFECT_INTERVAL) {
            BreakEffect effect = this.effects.get(i);
            this.world.syncWorldEvent(WorldEvents.BLOCK_BROKEN, effect.pos, effect.data);
        }
    }

    /** @return true if the entity was caught and must not enter the world */
    public static boolean catchEntity(ServerWorld world, Entity entity) {
        if (active == null || active.world != world) return false;

        if (entity instanceof ItemEntity item) {
            active.items.add(item.getStack());
            return true;
        }
        if (entity instanceof ExperienceOrbEntity orb) {
            active.experience += orb.getExperienceAmount();
            return true;
        }
        return false;
    }

    /** @return true if the effect was held back */
    public static boolean catchEffect(ServerWorld world, int eventId, BlockPos pos, int data) {
        if (active == null || active.world != world || eventId != WorldEvents.BLOCK_BROKEN) return false;

        active.effects.add(new BreakEffect(pos.toImmutable(), data));
        return true;
    }
}

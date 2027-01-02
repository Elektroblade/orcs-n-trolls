package net.elektrosonikai.orcsntrolls.entity.dig;

import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.elektrosonikai.orcsntrolls.item.custom.TrollhammerItem;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Digging with a trollhammer, one instance per troll. The rider's game only reports whether the attack key is held.
 * The server looks for the aimed block itself, and decides what breaks and when.
 */
public final class TrollDigging {
    /** Carries one boolean: whether the rider holds the attack key. */
    public static final Identifier DIG_PACKET = new Identifier(OrcsNTrolls.MOD_ID, "troll_dig");

    /** Length of CAVE_TROLL_1_MINE. */
    private static final int ANIMATION_TICKS = 8;
    private static final double REACH = 12.0;
    /** Vanilla's pause between two blocks while the attack key is held. */
    private static final int PAUSE_TICKS = 5;

    private final CaveTroll1Entity troll;
    private boolean keyHeld;
    private double progress; // 1 is a finished dig
    private int pause;
    private int animationStart; // client only

    public TrollDigging(CaveTroll1Entity troll) {
        this.troll = troll;
    }

    public static void registerPacket() {
        ServerPlayNetworking.registerGlobalReceiver(DIG_PACKET, (server, player, handler, buf, responseSender) -> {
            boolean held = buf.readBoolean();
            server.execute(() -> {
                if (player.getVehicle() instanceof CaveTroll1Entity troll) {
                    troll.getDigging().keyHeld = held;
                }
            });
        });
    }

    public void tick() {
        if (this.troll.getWorld().isClient) {
            this.tickAnimation();
        } else {
            this.troll.setDigging(this.tickDig());
        }
    }

    /** @return whether the troll is digging */
    private boolean tickDig() {
        if (this.pause > 0) this.pause--;

        if (!(this.troll.getFirstPassenger() instanceof ServerPlayerEntity rider) || !this.troll.isAlive()
                || !(this.troll.getToolStack().getItem() instanceof TrollhammerItem)) {
            this.keyHeld = false;
        } else if (this.keyHeld) {
            return this.digTowardsAim(rider);
        }
        this.progress = 0;
        return false;
    }

    private boolean digTowardsAim(ServerPlayerEntity rider) {
        if (this.pause > 0) return true;

        ServerWorld world = rider.getServerWorld();
        HitResult aim = rider.raycast(REACH, 1.0F, false);
        TrollDigPrism prism = aim.getType() == HitResult.Type.BLOCK
                ? TrollDigPrism.around(((BlockHitResult) aim).getBlockPos(), world, rider, this.troll.getToolStack())
                : null;
        if (prism == null || prism.blocks().isEmpty()) {
            this.progress = 0;
            return false;
        }

        // Progress is kept when the aimed block changes, unlike in vanilla. A walking troll would never finish otherwise.
        this.progress += 1.0 / prism.ticks();
        if (this.progress > 1.0 - 1.0E-6) {
            TrollDigBreaker.dig(prism, this.troll, world, rider);
            this.progress = 0;
            this.pause = PAUSE_TICKS;
        }
        return true;
    }

    /** Repeats the swing while the troll digs, and lets the last one finish. */
    private void tickAnimation() {
        if (!this.troll.mineAnimationState.isRunning()) {
            if (this.troll.isDigging()) {
                this.animationStart = this.troll.age;
                this.troll.mineAnimationState.start(this.troll.age);
            }
        } else if (!this.troll.isDigging() && (this.troll.age - this.animationStart) % ANIMATION_TICKS == 0) {
            this.troll.mineAnimationState.stop();
        }
    }
}

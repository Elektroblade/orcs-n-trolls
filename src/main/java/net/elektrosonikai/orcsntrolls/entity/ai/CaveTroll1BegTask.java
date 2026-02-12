package net.elektrosonikai.orcsntrolls.entity.ai;

import net.elektrosonikai.orcsntrolls.entity.ModMemoryTypes;
import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.task.MultiTickTask;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;

import java.util.Map;

public class CaveTroll1BegTask extends MultiTickTask<CaveTroll1Entity> {

    private PlayerEntity targetPlayer;
    private int lostSightTicks = 0;

    public CaveTroll1BegTask() {
        super(
                Map.of(), 200 // hard safety cap
        );
    }

    // === CAN START ===
    @Override
    protected boolean shouldRun(ServerWorld world, CaveTroll1Entity troll) {
        System.out.println("shouldRun beg?");
        if (!troll.isAlive()) return false;

        if (troll.getIsAttacking()) return false;
        if (troll.getAttacker() != null) return false;
        System.out.println("troll is chill");

        PlayerEntity player = world.getClosestPlayer(troll, 25.0D);
        if (player == null) return false;

        if (!troll.canSee(player)) return false;
        if (!isHoldingGoldenApple(player)) return false;

        this.targetPlayer = player;
        this.lostSightTicks = 0;
        return true;
    }

    // === START ===
    @Override
    protected void run(ServerWorld world, CaveTroll1Entity troll, long time) {
        System.out.println("RUN BEG");
        troll.getBrain().remember(ModMemoryTypes.BEGGING, true);
        troll.getNavigation().stop();
        troll.startBegging();
        troll.getBrain().forget(MemoryModuleType.ATTACK_TARGET);
    }

    // === SHOULD CONTINUE ===
    @Override
    protected boolean shouldKeepRunning(ServerWorld world, CaveTroll1Entity troll, long time) {
        if (troll.isAttacking()) return false;
        if (troll.getAttacker() != null) return false;
        System.out.println("shouldKeepRunning");
        if (targetPlayer == null || !targetPlayer.isAlive()) return false;
        if (troll.isAttacking()) return false;
        if (troll.getAttacker() != null) return false;

        if (targetPlayer.squaredDistanceTo(troll) > 25.0D * 25.0D)
            return false;

        if (!isHoldingGoldenApple(targetPlayer))
            return false;

        // line-of-sight grace period (20 ticks)
        if (!troll.canSee(targetPlayer)) {
            lostSightTicks++;
            if (lostSightTicks >= 20)
                return false;
        } else {
            lostSightTicks = 0;
        }

        return true;
    }

    // === TICK ===
    @Override
    protected void keepRunning(ServerWorld world, CaveTroll1Entity troll, long time) {
        System.out.println("keepRunning beg");
        troll.getNavigation().stop();
        troll.getLookControl().lookAt(targetPlayer, 30.0F, 30.0F);
    }

    // === STOP ===
    @Override
    protected void finishRunning(ServerWorld world, CaveTroll1Entity troll, long time) {
        System.out.println("FINISH RUNNING BEG");
        targetPlayer = null;
        lostSightTicks = 0;

        troll.getBrain().forget(ModMemoryTypes.BEGGING);
        troll.stopBegging();
    }

    // === UTIL ===
    private boolean isHoldingGoldenApple(PlayerEntity player) {
        return player.getMainHandStack().isOf(Items.GOLDEN_APPLE)
                || player.getOffHandStack().isOf(Items.GOLDEN_APPLE);
    }
}

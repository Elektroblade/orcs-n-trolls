package net.elektrosonikai.orcsntrolls.entity.ai;

import net.elektrosonikai.orcsntrolls.entity.ModMemoryTypes;
import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;

import java.util.EnumSet;

public class CaveTroll1BegGoal extends Goal {
    private final CaveTroll1Entity troll;
    private int lostSightTicks = 0;
    private PlayerEntity targetPlayer;

    public CaveTroll1BegGoal(CaveTroll1Entity troll) {
        this.troll = troll;
        this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
    }

    @Override
    public boolean canStart() {
        if (troll.isAttacking()) return false;
        if (troll.getAttacker() != null) return false; // revenge
        if (!troll.isAlive()) return false;

        PlayerEntity player = troll.getWorld().getClosestPlayer(troll, 25.0D);
        if (player == null) return false;

        if (!troll.canSee(player)) return false;

        if (!isHoldingTamingItem(player)) return false;

        this.targetPlayer = player;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        boolean hasSightPatience = true;
        if (targetPlayer != null && !troll.canSee(targetPlayer)) {
            lostSightTicks++;

            if (lostSightTicks > 20)
                lostSightTicks = 20;

            hasSightPatience = lostSightTicks < 20; // 1 second grace period
        }
        else
            lostSightTicks = 0;

        boolean isValidPlayer = targetPlayer != null
                && targetPlayer.isAlive()
                && targetPlayer.squaredDistanceTo(troll) <= 25.0D * 25.0D
                && isHoldingTamingItem(targetPlayer)
                && !troll.isAttacking()
                && troll.getAttacker() == null;

        if (!isValidPlayer)
            lostSightTicks = 0;

        return isValidPlayer
                && hasSightPatience;
    }

    @Override
    public void start() {
        troll.getBrain().remember(ModMemoryTypes.BEGGING, true, 100L);
        troll.getNavigation().stop();
        troll.startBegging();
        troll.setTargetPlayer(targetPlayer);
    }

    @Override
    public void stop() {
        targetPlayer = null;
        troll.getBrain().forget(ModMemoryTypes.BEGGING);
        troll.stopBegging();
    }

    @Override
    public void tick() {
        troll.getLookControl().lookAt(targetPlayer, 30.0F, 30.0F);
        if (!shouldContinue())
            stop();
    }

    private boolean isHoldingTamingItem(PlayerEntity player) {
        return player.getMainHandStack().isOf(Items.COOKED_MUTTON)
                || player.getMainHandStack().isOf(Items.COOKED_PORKCHOP)
                || player.getOffHandStack().isOf(Items.COOKED_MUTTON)
                || player.getOffHandStack().isOf(Items.COOKED_PORKCHOP);
    }
}
package net.elektrosonikai.orcsntrolls.entity.ai;

import net.elektrosonikai.orcsntrolls.entity.custom.GorthirEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Starts spark1 when the target is out of melee reach. While it runs it holds the movement controls,
 * so vanilla's MeleeAttackGoal stops chasing.
 */
public class GorthirSpark1Goal extends Goal {
    private final GorthirEntity gorthir;

    public GorthirSpark1Goal(GorthirEntity gorthir) {
        this.gorthir = gorthir;
        this.setControls(EnumSet.of(Control.MOVE, Control.LOOK, Control.JUMP));
    }

    @Override
    public boolean canStart() {
        LivingEntity target = this.gorthir.getTarget();
        return target != null
                && target.isAlive()
                && this.gorthir.canStartSpark1()
                && !this.gorthir.isInAttackRange(target)
                && this.gorthir.getVisibilityCache().canSee(target);
    }

    @Override
    public void start() {
        this.gorthir.startSpark1(this.gorthir.getTarget());
    }

    @Override
    public boolean shouldContinue() {
        return this.gorthir.isUsingSpark1();
    }

    @Override
    public boolean canStop() {
        return false;
    }
}

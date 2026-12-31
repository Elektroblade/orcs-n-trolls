package net.elektrosonikai.orcsntrolls.entity.custom;

import net.minecraft.entity.AnimationState;

/**
 * Chooses which of Gorthir's animations play on clients. Vanilla adds running animations together, so only one of
 * these may run at a time. Clients do not know when he is attacking, so each attack's length is counted down here.
 */
public class GorthirAnimations {
    private final GorthirEntity gorthir;
    private AnimationState attack;
    private int attackTicksLeft;
    private int attackStartAge;

    GorthirAnimations(GorthirEntity gorthir) {
        this.gorthir = gorthir;
    }

    void startAttack(AnimationState animation, int totalTicks) {
        this.stopAll();
        this.attack = animation;
        this.attackTicksLeft = totalTicks;
        this.attackStartAge = this.gorthir.age;
        animation.start(this.gorthir.age);
    }

    void tick() {
        if (this.attackTicksLeft > 0 && --this.attackTicksLeft > 0) {
            return;
        }
        if (this.attack != null) {
            this.attack.stop();
            this.attack = null;
        }
        this.gorthir.idleAnimationState.startIfNotRunning(this.gorthir.age);
    }

    /** Differs between attacks, but stays the same during one. Used to vary the sparks. */
    public long getAttackSeed() {
        return this.gorthir.getId() * 31L + this.attackStartAge;
    }

    private void stopAll() {
        this.gorthir.idleAnimationState.stop();
        this.gorthir.melee1AnimationState.stop();
        this.gorthir.melee2AnimationState.stop();
        this.gorthir.spark1AnimationState.stop();
    }
}

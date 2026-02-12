package net.elektrosonikai.orcsntrolls.entity.ai;

import net.minecraft.util.math.Vec3d;

public class MeleeCombo {
    private final int id;
    private final int totalTicks;        // full animation length
    private final int commitTick;        // last tick to rotate toward target
    private final int[] damageTicks;     // ticks when damage applies
    private final double offsetX, offsetY, offsetZ; // bounding box offset
    private final double scaleX, scaleY, scaleZ; // bounding box expand

    public MeleeCombo(int id, int totalTicks, int commitTick, int[] damageTicks,
                      double offsetX, double offsetY, double offsetZ,
                      double scaleX, double scaleY, double scaleZ) {
        if (damageTicks.length == 0) throw new IllegalArgumentException("damageTicks cannot be empty");
        this.id = id;
        this.totalTicks = totalTicks;
        this.commitTick = commitTick;
        this.damageTicks = damageTicks;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
        this.scaleX = scaleX;
        this.scaleY = scaleY;
        this.scaleZ = scaleZ;
    }

    public int getId() {
        return id;
    }

    public int getTotalTicks() {
        return totalTicks;
    }

    public int getCommitTick() {
        return commitTick;
    }

    public int[] getDamageTicks() {
        return damageTicks;
    }

    public double getOffsetX() {
        return offsetX;
    }

    public double getOffsetY() {
        return offsetY;
    }

    public double getOffsetZ() {
        return offsetZ;
    }

    public double getScaleX() {
        return scaleX;
    }

    public double getScaleY() {
        return scaleY;
    }

    public double getScaleZ() {
        return scaleZ;
    }

    public boolean isDamageTick(int tick) {
        for (int t : damageTicks) {
            if (t == tick) return true;
        }
        return false;
    }
}

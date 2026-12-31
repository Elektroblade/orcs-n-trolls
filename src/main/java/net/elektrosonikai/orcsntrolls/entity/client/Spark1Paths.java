package net.elektrosonikai.orcsntrolls.entity.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * Creates the routes sparks take to Gorthir's left hand, spiralling along the surface of his body. Points are in model
 * pixels, relative to a bone of GorthirModel, so the routes follow his limbs. Keep them in step with the model.
 */
final class Spark1Paths {
    enum Bone {
        // The offsets are each bone's position in the resting model, relative to the torso
        TORSO(0, 0, "torso"),
        NECK(0, -18, "torso", "neck"),
        SHOULDER_LEFT(7, -14, "torso", "shoulder_left"),
        ELBOW_LEFT(7, -7, "torso", "shoulder_left", "elbow_left"),
        SHOULDER_RIGHT(-7, -14, "torso", "shoulder_right"),
        ELBOW_RIGHT(-7, -7, "torso", "shoulder_right", "elbow_right"),
        HIP_LEFT(2.5F, 0, "torso", "hip_left"),
        KNEE_LEFT(2.5F, 11, "torso", "hip_left", "knee_left"),
        HIP_RIGHT(-2.5F, 0, "torso", "hip_right"),
        KNEE_RIGHT(-2.5F, 11, "torso", "hip_right", "knee_right");

        final Vector3f restPosition;
        private final String[] parts;

        Bone(float x, float y, String... parts) {
            this.restPosition = new Vector3f(x, y, 0);
            this.parts = parts;
        }
    }

    enum Origin { SHOULDER_LEFT, HAND_RIGHT, FOOT_LEFT, FOOT_RIGHT, CROWN }

    // The angle around his head, and the height of the tip, of each crown point. Angles are the same as in Curl.
    private static final float[][] CROWN = {
            {-37, -11.5F}, {0, -13.5F}, {37, -11.5F}, {90, -15.5F}, {180, -13.5F}, {270, -15.5F}
    };
    static final int CROWN_POINTS = CROWN.length;

    private static final float SURFACE = 0.15F;     // how far the middle of a spark is above the surface
    private static final float STEP_DEGREES = 12;
    private static final float TORSO_X = 5 + SURFACE;
    private static final float TORSO_Z = 3 + SURFACE;
    private static final float UNDER_ARM = -5.5F;   // below his upper arms, where a spark can pass his sides

    private Spark1Paths() {
    }

    /**
     * How one spark curls around his body: up to about one turn in total, in a random direction.
     * Angles go around a limb seen from above: 0 is his front, 90 his left, 180 his back and 270 his right.
     *
     * @param changesSides whether it goes around his torso, so that it leaves on the other side than it came
     * @param limb         degrees it turns around the limb it starts on
     * @param arm          degrees it turns around his left arm
     */
    private record Curl(boolean changesSides, float limb, float arm) {
        static Curl random(Random random, boolean crossesTorso) {
            boolean changesSides = crossesTorso && random.nextFloat() < 0.4F;
            float turns = 0.35F + random.nextFloat() * 0.7F - (changesSides ? 0.3F : 0);
            float degrees = turns * 360 * (random.nextBoolean() ? 1 : -1);
            float share = crossesTorso ? 0.35F + random.nextFloat() * 0.3F : 0;
            return new Curl(changesSides, degrees * share, degrees * (1 - share));
        }
    }

    /** @param crownPoint which crown point to start from, for CROWN only */
    static Spark1Route create(Origin origin, int crownPoint, Random random) {
        Spark1Route route = new Spark1Route();
        Curl curl = Curl.random(random, origin != Origin.SHOULDER_LEFT);
        float lane = random.nextFloat() * 2 - 1;
        // Sparks move onto and off the torso at its front or back, where nothing is in the way
        boolean back = origin != Origin.SHOULDER_LEFT && random.nextBoolean();
        float exit = (back ? 180 : 0) + lane * 25;

        switch (origin) {
            case FOOT_LEFT, FOOT_RIGHT -> {
                boolean left = origin == Origin.FOOT_LEFT;
                float knee = exit - curl.limb / 2;
                coil(route, left ? Bone.KNEE_LEFT : Bone.KNEE_RIGHT, 2.5F, 11, 0, exit - curl.limb, knee);
                coil(route, left ? Bone.HIP_LEFT : Bone.HIP_RIGHT, 2.5F, 11, 0.5F, knee, exit);
                crossTorso(route, (left ? 2.5F : -2.5F) + lane, -0.5F, back, curl, random.nextBoolean());
            }
            case HAND_RIGHT -> {
                float elbow = exit - curl.limb * 0.35F;
                coil(route, Bone.ELBOW_RIGHT, 2, 10, 0, exit - curl.limb, elbow);
                coil(route, Bone.SHOULDER_RIGHT, 2, 7, 1.6F, elbow, exit);
                route.add(Bone.SHOULDER_RIGHT, lane * 1.6F, 0.5F, (back ? 1 : -1) * 3.7F);
                crossTorso(route, -4.7F, -13.5F + lane, back, curl, true);
            }
            case CROWN -> {
                float angle = CROWN[crownPoint][0];
                coil(route, Bone.NECK, 4.5F, CROWN[crownPoint][1], -8, angle, angle);
                // The shorter way to the front or back of his head, so it can step down onto the torso
                float turn = MathHelper.wrapDegrees(exit - angle);
                coil(route, Bone.NECK, 4, -7.5F, 1.5F, angle, angle + turn);
                // His head hangs down in front of his chest, so it has to be followed to its lower edge
                coil(route, Bone.NECK, 4, 1.5F, 4.2F, angle + turn, angle + turn);
                crossTorso(route, lane * 3, -13.2F, back, curl, true);
            }
            case SHOULDER_LEFT -> {
            }
        }

        // Down his left arm. The shoulder plate is thicker than the arm, so the route steps down off it.
        boolean armBack = back != curl.changesSides;
        float side = armBack ? 1 : -1;
        float start = (armBack ? 180 : 0) + lane * 25;
        route.add(Bone.SHOULDER_LEFT, lane * 1.6F, -1, side * 3.7F);
        route.add(Bone.SHOULDER_LEFT, lane * 1.6F, 1.2F, side * 3.7F);
        float elbow = start + curl.arm * 0.35F;
        coil(route, Bone.SHOULDER_LEFT, 2, 1.6F, 7, start, elbow);
        coil(route, Bone.ELBOW_LEFT, 2, 0, 10, elbow, start + curl.arm);
        return route;
    }

    /** A spiral along a square limb, from one height and angle to another. */
    private static void coil(Spark1Route route, Bone bone, float halfWidth, float fromY, float toY, float fromAngle, float toAngle) {
        int steps = Math.max(1, (int) Math.ceil(Math.abs(toAngle - fromAngle) / STEP_DEGREES));
        for (int i = 0; i <= steps; i++) {
            float part = i / (float) steps;
            double angle = Math.toRadians(fromAngle + (toAngle - fromAngle) * part);
            double x = Math.sin(angle);
            double z = -Math.cos(angle);
            // Moves the point out from a circle to the edge of the square
            double scale = (halfWidth + SURFACE) / Math.max(Math.abs(x), Math.abs(z));
            float y = fromY + (toY - fromY) * part;
            if (i == 0) {
                route.add(bone, (float) (x * scale), y, (float) (z * scale));
            } else {
                route.add(bone, (float) (x * scale), y, (float) (z * scale), Math.abs(toY - fromY) / steps);
            }
        }
    }

    /** From a point on the front or back of the torso to his left shoulder, straight or around one of his sides. */
    private static void crossTorso(Spark1Route route, float x, float y, boolean back, Curl curl, boolean aroundLeft) {
        float side = back ? TORSO_Z : -TORSO_Z;
        float shoulderY = -13.5F;
        route.add(Bone.TORSO, x, y, side);
        if (!curl.changesSides) {
            route.add(Bone.TORSO, 4.7F, shoulderY, side);
            return;
        }
        // The points are the corners of the torso, so the route follows its faces instead of cutting through
        float edge = aroundLeft ? TORSO_X : -TORSO_X;
        float middle = aroundLeft ? UNDER_ARM : UNDER_ARM + 2;
        float direct = new Vector3f(x, y, 0).distance(4.7F, shoulderY, 0) / 3;
        route.add(Bone.TORSO, edge, Math.max(y - 3, middle), side, direct);
        route.add(Bone.TORSO, edge, middle, -side, direct);
        route.add(Bone.TORSO, 4.7F, shoulderY, -side, direct);
    }

    /** The current position and rotation of every bone, in the space the model is drawn in. */
    static Map<Bone, Matrix4f> getPose(ModelPart root, MatrixStack matrices) {
        Map<Bone, Matrix4f> pose = new EnumMap<>(Bone.class);
        for (Bone bone : Bone.values()) {
            matrices.push();
            ModelPart part = root;
            part.rotate(matrices);
            for (String name : bone.parts) {
                part = part.getChild(name);
                part.rotate(matrices);
            }
            pose.put(bone, new Matrix4f(matrices.peek().getPositionMatrix()));
            matrices.pop();
        }
        return pose;
    }

    static Vector3f transform(Matrix4f bone, float x, float y, float z) {
        return bone.transformPosition(x / 16, y / 16, z / 16, new Vector3f());
    }
}

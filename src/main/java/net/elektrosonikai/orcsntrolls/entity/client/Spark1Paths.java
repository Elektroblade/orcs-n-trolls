package net.elektrosonikai.orcsntrolls.entity.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The routes sparks take along the surface of Gorthir's body to his left hand. Points are in model pixels,
 * relative to a bone of GorthirModel, so the routes follow his limbs. Keep them in step with the model.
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

        private final Vector3f restPosition;
        private final String[] parts;

        Bone(float x, float y, String... parts) {
            this.restPosition = new Vector3f(x, y, 0);
            this.parts = parts;
        }
    }

    enum Origin { SHOULDER_LEFT, HAND_RIGHT, FOOT_LEFT, FOOT_RIGHT, CROWN }

    // x, top and z of the outer face of each crown point
    private static final float[][] CROWN = {
            {0, -13.5F, -4.6F}, {0, -13.5F, 4.6F}, {-3, -11.5F, -4.6F}, {3, -11.5F, -4.6F}, {-4.6F, -15.5F, -0.5F}, {4.6F, -15.5F, -0.5F}
    };
    static final int CROWN_POINTS = CROWN.length;

    private Spark1Paths() {
    }

    /**
     * @param crownPoint which crown point to start from, for CROWN only
     * @param lane       where across the limb the spark travels, from -1 to 1
     * @param back       whether it travels along his back instead of his front
     */
    static Path create(Origin origin, int crownPoint, float lane, boolean back) {
        Path path = new Path();
        float side = back ? 1 : -1;
        float chest = side * 3.1F;
        switch (origin) {
            case FOOT_LEFT -> addLeg(path, Bone.KNEE_LEFT, Bone.HIP_LEFT, 2.5F, lane, side);
            case FOOT_RIGHT -> addLeg(path, Bone.KNEE_RIGHT, Bone.HIP_RIGHT, -2.5F, lane, side);
            case HAND_RIGHT -> {
                path.add(Bone.ELBOW_RIGHT, lane * 1.6F, 10, side * 2.1F);
                path.add(Bone.ELBOW_RIGHT, lane * 1.6F, 0, side * 2.1F);
                path.add(Bone.SHOULDER_RIGHT, lane * 1.6F, 7, side * 2.1F);
                path.add(Bone.SHOULDER_RIGHT, lane * 1.6F, 1.6F, side * 2.2F);
                path.add(Bone.SHOULDER_RIGHT, lane * 1.6F, -1, side * 3.7F);
                path.add(Bone.TORSO, -4.7F, -13.5F + lane, chest);
            }
            case CROWN -> {
                float[] point = CROWN[crownPoint];
                path.add(Bone.NECK, point[0], point[1], point[2]);
                path.add(Bone.NECK, point[0], 3.5F, point[2]);
                chest = point[2] > 0 ? 3.1F : -3.1F;
                side = Math.signum(chest);
            }
            case SHOULDER_LEFT -> {
            }
        }
        if (origin != Origin.SHOULDER_LEFT) {
            path.add(Bone.TORSO, 4.7F, -13.5F + lane, chest);
        }
        // The shoulder plate is thicker than the arm, so the route steps down off it
        path.add(Bone.SHOULDER_LEFT, lane * 1.6F, -1, side * 3.7F);
        path.add(Bone.SHOULDER_LEFT, lane * 1.6F, 1.6F, side * 2.2F);
        path.add(Bone.SHOULDER_LEFT, lane * 1.6F, 7, side * 2.1F);
        path.add(Bone.ELBOW_LEFT, lane * 1.6F, 0, side * 2.1F);
        path.add(Bone.ELBOW_LEFT, lane * 1.6F, 10, side * 2.1F);
        return path;
    }

    private static void addLeg(Path path, Bone knee, Bone hip, float hipX, float lane, float side) {
        path.add(knee, lane * 2, 11, side * 2.6F);
        path.add(knee, lane * 2, 0, side * 2.6F);
        path.add(hip, lane * 2, 11, side * 2.6F);
        path.add(hip, lane * 2, 0.5F, side * 2.6F);
        path.add(Bone.TORSO, hipX + lane * 2, -0.5F, side * 3.1F);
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

    static final class Path {
        private record Point(Bone bone, Vector3f local, Vector3f rest) {
        }

        /** @param bone the bone the spark is currently on, which gives its rotation */
        record Position(Bone bone, Vector3f point) {
        }

        private final List<Point> points = new ArrayList<>();
        private float length;

        private void add(Bone bone, float x, float y, float z) {
            Vector3f local = new Vector3f(x, y, z);
            Vector3f rest = new Vector3f(local).add(bone.restPosition);
            if (!this.points.isEmpty()) {
                this.length += this.points.get(this.points.size() - 1).rest.distance(rest);
            }
            this.points.add(new Point(bone, local, rest));
        }

        /** Measured in pixels along the resting model. */
        float getLength() {
            return this.length;
        }

        /** @param distance how far from the hand, in pixels along the route */
        Position getPosition(float distance, Map<Bone, Matrix4f> pose) {
            float left = Math.max(0, Math.min(this.length, distance));
            for (int i = this.points.size() - 1; i > 0; i--) {
                Point near = this.points.get(i);
                Point far = this.points.get(i - 1);
                float step = near.rest.distance(far.rest);
                if (left <= step || i == 1) {
                    Vector3f from = transform(pose.get(near.bone), near.local.x, near.local.y, near.local.z);
                    Vector3f to = transform(pose.get(far.bone), far.local.x, far.local.y, far.local.z);
                    return new Position(near.bone, from.lerp(to, step == 0 ? 0 : Math.min(1, left / step)));
                }
                left -= step;
            }
            throw new IllegalStateException("A path needs at least two points");
        }
    }
}

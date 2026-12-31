package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.entity.client.Spark1Paths.Bone;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** One spark's route to Gorthir's left hand: a line of points on the surface of his body, each fixed to a bone. */
final class Spark1Route {
    /**
     * @param length how long the route is up to here, in pixels along the resting model
     * @param body   the same without the curls, so it says how far along his body the point is
     */
    private record Point(Bone bone, Vector3f local, Vector3f rest, float length, float body) {
    }

    /** @param bone the bone the spark is currently on, which gives its rotation */
    record Position(Bone bone, Vector3f point) {
    }

    private final List<Point> points = new ArrayList<>();

    /** @param bodyStep how much closer to the hand this point is than the last one, ignoring curls */
    void add(Bone bone, float x, float y, float z, float bodyStep) {
        Vector3f local = new Vector3f(x, y, z);
        Vector3f rest = new Vector3f(local).add(bone.restPosition);
        if (this.points.isEmpty()) {
            this.points.add(new Point(bone, local, rest, 0, 0));
            return;
        }
        Point last = this.last();
        this.points.add(new Point(bone, local, rest, last.length + last.rest.distance(rest), last.body + bodyStep));
    }

    /** Adds a point whose distance along his body is the straight line from the last one. */
    void add(Bone bone, float x, float y, float z) {
        Vector3f rest = new Vector3f(x, y, z).add(bone.restPosition);
        this.add(bone, x, y, z, this.points.isEmpty() ? 0 : this.last().rest.distance(rest));
    }

    private Point last() {
        return this.points.get(this.points.size() - 1);
    }

    /** From the start of the route to his hand, ignoring curls. */
    float getBodyLength() {
        return this.last().body;
    }

    /** How far a spark travels to reach his hand, if it starts at a distance from it measured along his body. */
    float getTravelLength(float bodyDistance) {
        float body = Math.max(0, this.last().body - bodyDistance);
        for (int i = 1; i < this.points.size(); i++) {
            Point to = this.points.get(i);
            if (body <= to.body) {
                Point from = this.points.get(i - 1);
                float step = to.body - from.body;
                float part = step <= 0 ? 0 : (body - from.body) / step;
                return this.last().length - (from.length + (to.length - from.length) * part);
            }
        }
        return 0;
    }

    /** @param distance how much further the spark has to travel, including curls */
    Position getPosition(float distance, Map<Bone, Matrix4f> pose) {
        float length = Math.max(0, this.last().length - Math.max(0, distance));
        int index = 1;
        while (index < this.points.size() - 1 && this.points.get(index).length < length) {
            index++;
        }
        Point from = this.points.get(index - 1);
        Point to = this.points.get(index);
        float step = to.length - from.length;
        Vector3f position = Spark1Paths.transform(pose.get(from.bone), from.local.x, from.local.y, from.local.z);
        Vector3f target = Spark1Paths.transform(pose.get(to.bone), to.local.x, to.local.y, to.local.z);
        return new Position(to.bone, position.lerp(target, step <= 0 ? 1 : Math.min(1, (length - from.length) / step)));
    }
}

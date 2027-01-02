package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.entity.animation.ModAnimations;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.animation.Animation;
import net.minecraft.client.render.entity.animation.AnimationHelper;
import net.minecraft.client.render.entity.animation.Keyframe;
import net.minecraft.client.render.entity.animation.Transformation;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Plays CAVE_TROLL_1_MINE on repeat, and adds what keyframes cannot do: the trollhammer points where the rider looks
 * when the blow lands, and the legs keep walking.
 */
class TrollDigPose {
    private static final Animation DIG = repeating(ModAnimations.CAVE_TROLL_1_MINE);
    private static final float STRIKE_SECONDS = 0.1F;

    private final CaveTroll1Model<?> model;
    private final ModelPart root;
    private final ModelPart torso;
    private final ModelPart shoulder;
    private final ModelPart elbow;
    private final ModelPart item;
    private final Leg[] legs;
    private final Vector3f temp = new Vector3f();

    private record Leg(ModelPart hip, ModelPart knee) {}

    TrollDigPose(CaveTroll1Model<?> model, ModelPart root) {
        this.model = model;
        this.root = root;
        this.torso = root.getChild("torso");
        this.shoulder = this.torso.getChild("shoulder_right");
        this.elbow = this.shoulder.getChild("elbow_right");
        this.item = this.elbow.getChild("item_right");
        this.legs = new Leg[]{leg("right"), leg("left")};
    }

    private Leg leg(String side) {
        ModelPart hip = this.torso.getChild("hip_" + side);
        return new Leg(hip, hip.getChild("knee_" + side));
    }

    /**
     * Call it after all other animations.
     *
     * @param walking from 0 (standing) to 1
     * @param viewPitch where the rider looks, in degrees, down is positive
     */
    void apply(long milliseconds, float walking, float viewPitch) {
        Quaternionf torsoBefore = rotation(this.torso);
        Quaternionf[] hipsBefore = new Quaternionf[this.legs.length];
        Vector3f[] kneesBefore = new Vector3f[this.legs.length];
        for (int i = 0; i < this.legs.length; i++) {
            hipsBefore[i] = rotation(this.legs[i].hip);
            ModelPart knee = this.legs[i].knee;
            kneesBefore[i] = new Vector3f(knee.pitch, knee.yaw, knee.roll);
        }

        AnimationHelper.animate(this.model, DIG, milliseconds, 1.0F, this.temp);

        // The legs hang on the torso, which leans far forward. Turning them back by that lean keeps them upright.
        Quaternionf leanBack = rotation(this.torso).invert().mul(torsoBefore);
        for (int i = 0; i < this.legs.length; i++) {
            ModelPart hip = this.legs[i].hip;
            Quaternionf walkingHip = new Quaternionf(leanBack).mul(hipsBefore[i]);
            setRotation(hip, rotation(hip).slerp(walkingHip, walking));
            ModelPart knee = this.legs[i].knee;
            Vector3f angles = new Vector3f(knee.pitch, knee.yaw, knee.roll).lerp(kneesBefore[i], walking);
            knee.setAngles(angles.x, angles.y, angles.z);
        }

        this.aimArm(viewPitch, aimStrength(milliseconds));
    }

    /** Nothing at the start of a swing, all of it when the blow lands, and back to nothing at the end. */
    private static float aimStrength(long milliseconds) {
        float seconds = (milliseconds / 1000.0F) % DIG.lengthInSeconds();
        return seconds <= STRIKE_SECONDS
                ? seconds / STRIKE_SECONDS
                : (DIG.lengthInSeconds() - seconds) / (DIG.lengthInSeconds() - STRIKE_SECONDS);
    }

    /** Turns the shoulder so that the trollhammer points along the view. Forearm, hand and hammer follow. */
    private void aimArm(float viewPitch, float strength) {
        Quaternionf body = rotation(this.root).mul(rotation(this.torso));
        Quaternionf arm = new Quaternionf(body).mul(rotation(this.shoulder));
        Quaternionf hand = new Quaternionf(arm).mul(rotation(this.elbow)).mul(rotation(this.item));

        // In a model, forward is -z and down is +y
        Vector3f hammer = hand.transform(new Vector3f(0.0F, 0.0F, -1.0F));
        float pitch = viewPitch * MathHelper.RADIANS_PER_DEGREE;
        Vector3f view = new Vector3f(0.0F, MathHelper.sin(pitch), -MathHelper.cos(pitch));

        Quaternionf turn = new Quaternionf().slerp(new Quaternionf().rotationTo(hammer, view), strength);
        setRotation(this.shoulder, body.invert().mul(turn).mul(arm));
    }

    private static Quaternionf rotation(ModelPart part) {
        return new Quaternionf().rotationZYX(part.roll, part.yaw, part.pitch); // as in ModelPart.rotate
    }

    private static void setRotation(ModelPart part, Quaternionf rotation) {
        Vector3f angles = rotation.getEulerAnglesZYX(new Vector3f());
        part.setAngles(angles.x, angles.y, angles.z);
    }

    /** A looping copy that ends in the pose it starts with, so that it does not jump at every repeat. */
    private static Animation repeating(Animation animation) {
        Map<String, List<Transformation>> bones = animation.boneAnimations().entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                bone -> bone.getValue().stream().map(TrollDigPose::endAtStart).toList()));
        return new Animation(animation.lengthInSeconds(), true, bones);
    }

    private static Transformation endAtStart(Transformation transformation) {
        Keyframe[] keyframes = transformation.keyframes().clone();
        Keyframe last = keyframes[keyframes.length - 1];
        keyframes[keyframes.length - 1] = new Keyframe(last.timestamp(), keyframes[0].target(), last.interpolation());
        return new Transformation(transformation.target(), keyframes);
    }
}

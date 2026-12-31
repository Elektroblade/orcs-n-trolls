package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.entity.client.Spark1Paths.Origin;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** The sparks of one attack: where and when each one starts, when it reaches his hand, and its colours. */
final class Spark1Sparks {
    // Animation ticks, see docs/design/gorthir-spark1.md
    private static final int FIRST_WAVE = 7;            // 0:00:35
    private static final int LAST_WAVE = 12;            // 0:00:60
    private static final float FIRST_ARRIVAL = 14;      // 0:00:70
    static final float LAST_ARRIVAL = 16;               // 0:00:80

    private static final int SPARKS_PER_LIMB = 2;
    private static final float ORIGIN_NOISE = 3;        // pixels
    private static final float HALF_SIZE = 0.5F / 16;   // sparks are one pixel wide

    private record Spark(Spark1Paths.Path path, float distance, float start, float arrival,
                         int startColor, float endBrightness) {
    }

    private final List<Spark> sparks = new ArrayList<>();
    final long seed;

    Spark1Sparks(long seed) {
        this.seed = seed;
        Random random = new Random(seed);
        for (int wave = FIRST_WAVE; wave <= LAST_WAVE; wave++) {
            if (wave == FIRST_WAVE) {
                for (int i = 0; i < 3; i++) {
                    this.add(random, wave, Origin.SHOULDER_LEFT, 0, i - 1);
                }
                continue;
            }
            for (Origin limb : new Origin[]{Origin.HAND_RIGHT, Origin.FOOT_LEFT, Origin.FOOT_RIGHT}) {
                for (int i = 0; i < SPARKS_PER_LIMB; i++) {
                    this.add(random, wave, limb, 0, random.nextFloat() * 2 - 1);
                }
            }
            for (int point = 0; point < Spark1Paths.CROWN_POINTS; point++) {
                this.add(random, wave, Origin.CROWN, point, random.nextFloat() * 2 - 1);
            }
        }
    }

    private void add(Random random, int wave, Origin origin, int crownPoint, float lane) {
        // The first wave crosses the front, where it can be seen. Later ones use both sides of his body.
        boolean back = wave > FIRST_WAVE && random.nextBoolean();
        Spark1Paths.Path path = Spark1Paths.create(origin, crownPoint, lane, back);
        float progress = (wave - FIRST_WAVE) / (float) (LAST_WAVE - FIRST_WAVE);

        // Every wave starts the same distance further out, until the last one starts at the very tips
        float shoulder = Spark1Paths.create(Origin.SHOULDER_LEFT, 0, 0, false).getLength();
        float furthest = Spark1Paths.create(Origin.FOOT_RIGHT, 0, 0, false).getLength();
        float distance = path.getLength();
        if (wave > FIRST_WAVE && wave < LAST_WAVE) {
            float noise = (random.nextFloat() * 2 - 1) * ORIGIN_NOISE;
            distance = Math.min(distance, shoulder + (furthest - shoulder) * progress + noise);
        }

        float start = wave == FIRST_WAVE || wave == LAST_WAVE ? wave : wave + random.nextFloat() * 0.6F;
        float arrival = wave == FIRST_WAVE
                ? FIRST_ARRIVAL - random.nextFloat() * 0.8F
                : LAST_ARRIVAL - random.nextFloat() * 1.4F;

        // From the flare's brightest colour to at most 5% darker red. The first wave is pure white.
        int startColor = wave == FIRST_WAVE
                ? Spark1Palette.WHITE
                : Spark1Palette.mix(Spark1Palette.WHITE, Spark1Palette.get(Spark1Palette.DARK_RED), random.nextFloat() * 0.05F);
        // Later sparks are more powerful, and lose less of their brightness on the way
        float endBrightness = Spark1Palette.DARK_RED
                + (Spark1Palette.BRIGHT_YELLOW - Spark1Palette.DARK_RED) * progress;
        this.sparks.add(new Spark(path, distance, start, arrival, startColor, endBrightness));
    }

    void render(GlowQuads quads, Map<Spark1Paths.Bone, Matrix4f> pose, float time) {
        for (Spark spark : this.sparks) {
            if (time < spark.start || time >= spark.arrival) {
                continue;
            }
            float progress = (time - spark.start) / (spark.arrival - spark.start);
            Spark1Paths.Path.Position position = spark.path.getPosition(spark.distance * (1 - progress), pose);

            float brightness = 1 + (spark.endBrightness - 1) * progress;
            // The random tint fades out as the spark starts to follow the palette
            int color = Spark1Palette.mix(spark.startColor, Spark1Palette.get(brightness), Math.min(1, progress * 4));

            Matrix4f bone = pose.get(position.bone());
            quads.color(color, 1).texture(0, 0, 1, 1).box(
                    position.point(),
                    bone.transformDirection(HALF_SIZE, 0, 0, new Vector3f()),
                    bone.transformDirection(0, HALF_SIZE, 0, new Vector3f()),
                    bone.transformDirection(0, 0, HALF_SIZE, new Vector3f())
            );
        }
    }
}

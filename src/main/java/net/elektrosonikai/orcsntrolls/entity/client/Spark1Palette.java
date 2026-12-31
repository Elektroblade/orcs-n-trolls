package net.elektrosonikai.orcsntrolls.entity.client;

/** Colours sampled from docs/design/reference/spark1-red-dwarf.png, from the star's darkest to the flare's brightest. */
final class Spark1Palette {
    static final int WHITE = 0xFFFFFF;

    private static final int[] RAMP = {
            0x411813, 0x4D1C16, 0x5D1E18, 0x76281E, 0x883124, 0x95422F, 0xB35D3A,
            0xDF905C, 0xFBC37D, 0xFEF7B2, 0xFEFECE, 0xFFFFFF
    };
    static final float DARK_RED = 0.2F;
    static final float BRIGHT_YELLOW = 0.8F;

    private Spark1Palette() {
    }

    /** @param brightness 0 for the darkest red, 1 for white */
    static int get(float brightness) {
        float position = Math.max(0, Math.min(1, brightness)) * (RAMP.length - 1);
        int index = Math.min((int) position, RAMP.length - 2);
        return mix(RAMP[index], RAMP[index + 1], position - index);
    }

    static int mix(int from, int to, float amount) {
        int result = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            int a = from >> shift & 255;
            int b = to >> shift & 255;
            result |= Math.round(a + (b - a) * amount) << shift;
        }
        return result;
    }
}

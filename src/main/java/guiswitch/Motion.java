package guiswitch;

/** Transisi muncul/hilang elemen HUD: fade, slide, scale, dengan durasi dan easing pilihan. */
final class Motion {
    private Motion() {}

    static final String[] STYLES = { "All", "Fade", "Slide", "Scale", "Off" };
    static final String[] EASINGS = { "Smooth", "Linear", "Back", "Bounce" };
    static final int[] TIMES = { 150, 300, 500, 800 };
    static final int ALL = 0, FADE = 1, SLIDE = 2, SCALE = 3, OFF = 4;

    static float ease(int kind, float t) {
        t = Math.max(0, Math.min(1, t));
        switch (kind) {
            case 1: return t;
            case 2: {
                float u = t - 1;
                return 1 + 2.70158f * u * u * u + 1.70158f * u * u;
            }
            case 3: {
                if (t < 1 / 2.75f) return 7.5625f * t * t;
                if (t < 2 / 2.75f) return 7.5625f * (t -= 1.5f / 2.75f) * t + 0.75f;
                if (t < 2.5f / 2.75f) return 7.5625f * (t -= 2.25f / 2.75f) * t + 0.9375f;
                return 7.5625f * (t -= 2.625f / 2.75f) * t + 0.984375f;
            }
            default: return t * t * (3 - 2 * t);
        }
    }

    /** Majukan progres 0..1; nilai negatif adalah jeda supaya elemen muncul bergantian. */
    static float step(float progress, boolean visible, float dtMillis, int duration) {
        float d = dtMillis / Math.max(1, duration);
        return visible ? Math.min(1, progress + d) : Math.max(0, progress - d);
    }
}

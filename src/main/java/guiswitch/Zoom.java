package guiswitch;

/** Zoom selama tombol ditahan, dengan transisi halus. */
public final class Zoom {
    private Zoom() {}

    static boolean held;
    private static float current = 1;
    private static long last = System.nanoTime();

    /** Pengali sudut pandang untuk frame ini: 1 berarti normal. */
    public static float factor() {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        current = Ui.approach(current, held ? 0.25f : 1, dt, 14);
        return current;
    }
}

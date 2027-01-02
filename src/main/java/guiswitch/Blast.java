package guiswitch;

import net.minecraft.*;

import java.util.*;

/**
 * Efek ledakan (TNT, creeper, kristal End, ranjang, dan lain-lain): gelombang kejut, bola api naik membentuk
 * jamur, percikan, asap, kilatan dan guncangan HUD. Partikelnya partikel asli di dunia, jadi tertutup tembok.
 */
public final class Blast {
    private Blast() {}

    static final String[] STYLES = { "Fire", "Soul", "Magic", "Confetti", "Off" };
    private static final int OFF = 4, LIFE = 30, MOST = 6;
    // inti, gelombang kejut, asap, tambahan
    private static final String[][] LOOK = {
        { "flame", "cloud", "large_smoke", "lava" },
        { "soul_fire_flame", "soul_fire_flame", "soul", "soul_fire_flame" },
        { "end_rod", "electric_spark", "witch", "firework" },
        { "totem_of_undying", "firework", "happy_villager", "wax_on" } };
    private static final int[] TINTS = { 0xFF7A1A, 0x2AD4E0, 0xB06BFF, 0xFFD84A };

    private static final class Burst {
        double x, y, z;
        float size;
        int age, style;
    }

    private static final List<Burst> bursts = new ArrayList<>();
    private static final ArrayDeque<Long> recent = new ArrayDeque<>();
    private static final Random random = new Random();
    private static Object world;
    private static long flashAt;
    private static float near;
    private static int tint;

    static int style() {
        GuiSwitch m = GuiSwitch.instance;
        return m == null ? OFF : Math.floorMod(m.number("blast.style", 0), STYLES.length);
    }

    /** Dipanggil mixin saat server mengabarkan ledakan. particle = nama partikel bawaan ledakan itu. */
    public static void explode(double x, double y, double z, float radius, String particle) {
        try {
            class_310 mc = class_310.method_1551();
            class_746 p = mc.field_1724;
            int style = style();
            if (p == null || mc.field_1687 == null || style == OFF || Vfx.power() <= 0) return;
            // ledakan angin (wind charge, mace) bukan ledakan api
            if (particle.startsWith("gust")) return;
            double dx = x - p.method_23317(), dy = y - p.method_23318(), dz = z - p.method_23321();
            double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (far > 96) return;
            // TNT beruntun: paling banyak empat efek tiap setengah detik
            long now = System.currentTimeMillis();
            while (!recent.isEmpty() && now - recent.peekFirst() > 500) recent.pollFirst();
            if (recent.size() >= 4) return;
            recent.add(now);
            Burst b = new Burst();
            b.x = x;
            b.y = y;
            b.z = z;
            b.size = Math.max(0.35f, Math.min(1.8f, radius / 4));
            b.style = style;
            if (world != mc.field_1687) bursts.clear();
            world = mc.field_1687;
            if (bursts.size() >= MOST) bursts.remove(0);
            bursts.add(b);
            float close = (float) Math.max(0, 1 - far / (32 * b.size));
            if (close > 0) {
                near = now - flashAt < 450 ? Math.max(near, close) : close;
                flashAt = now;
                tint = TINTS[style];
            }
        } catch (LinkageError | RuntimeException e) {
            System.err.println("[GuiSwitch] Explosion effect failed: " + e);
        }
    }

    /** Ledakan pura-pura beberapa blok di depan pemain, untuk tombol Test. */
    static void test() {
        class_310 mc = class_310.method_1551();
        class_746 p = mc.field_1724;
        if (p == null) return;
        double yaw = Math.toRadians(p.method_36454());
        recent.clear();
        explode(p.method_23317() - Math.sin(yaw) * 8, p.method_23318() + 1, p.method_23321() + Math.cos(yaw) * 8, 4, "explosion_emitter");
    }

    static int active() {
        return bursts.size();
    }

    static void tick(class_310 mc) {
        if (bursts.isEmpty()) return;
        if (mc.field_1687 == null || mc.field_1687 != world) {
            bursts.clear();
            return;
        }
        if (mc.method_1493()) return; // game dijeda
        try {
            for (Iterator<Burst> it = bursts.iterator(); it.hasNext();) {
                Burst b = it.next();
                emit(mc, b);
                if (++b.age > LIFE) it.remove();
            }
        } catch (LinkageError | RuntimeException e) {
            bursts.clear();
            System.err.println("[GuiSwitch] Explosion effect failed: " + e);
        }
    }

    private static int count(int base) {
        return Math.round(base * Math.min(2, Vfx.power()));
    }

    private static void emit(class_310 mc, Burst b) {
        String[] look = LOOK[b.style];
        double s = b.size;
        if (b.age == 0) {
            int ring = count(40);
            for (int i = 0; i < ring; i++) { // gelombang kejut mendatar
                double a = i * Math.PI * 2 / ring;
                spawn(mc, look[1], b.x, b.y + 0.15, b.z, Math.cos(a) * 0.7 * s, 0.01, Math.sin(a) * 0.7 * s);
            }
            for (int i = count(48); i > 0; i--) { // percikan ke segala arah
                double a = random.nextDouble() * Math.PI * 2, up = random.nextDouble();
                double flat = Math.sqrt(1 - up * up), v = (0.25 + random.nextDouble() * 0.45) * s;
                spawn(mc, look[0], b.x, b.y + 0.4, b.z, Math.cos(a) * flat * v, up * v, Math.sin(a) * flat * v);
            }
            for (int i = count(14); i > 0; i--) {
                spawn(mc, look[3], b.x + spread(1.2 * s), b.y + 0.5, b.z + spread(1.2 * s), spread(0.3), 0.35, spread(0.3));
            }
        }
        if (b.age >= 1 && b.age <= 9) { // tiang api naik
            double h = b.age * 0.38 * s;
            for (int i = count(7); i > 0; i--) {
                spawn(mc, look[0], b.x + spread(0.5 * s), b.y + h + spread(0.3), b.z + spread(0.5 * s), spread(0.04), 0.08, spread(0.04));
            }
        }
        if (b.age >= 7 && b.age <= 12) { // kepala jamur melebar
            double h = 3.4 * s, wide = (b.age - 6) * 0.3 * s;
            for (int i = count(12); i > 0; i--) {
                double a = random.nextDouble() * Math.PI * 2;
                spawn(mc, i % 3 == 0 ? look[0] : look[2], b.x + Math.cos(a) * wide, b.y + h + spread(0.5), b.z + Math.sin(a) * wide,
                        Math.cos(a) * 0.06, 0.02, Math.sin(a) * 0.06);
            }
        }
        if (b.age % 4 == 0) { // asap sisa di tanah
            for (int i = count(6); i > 0; i--) {
                spawn(mc, look[2], b.x + spread(2.5 * s), b.y + 0.2, b.z + spread(2.5 * s), 0, 0.05, 0);
            }
        }
    }

    private static double spread(double wide) {
        return (random.nextDouble() - 0.5) * wide;
    }

    private static void spawn(class_310 mc, String id, double x, double y, double z, double vx, double vy, double vz) {
        class_2394 particle = Compat.particle(id);
        if (particle != null) mc.field_1687.method_8406(particle, x, y, z, vx, vy, vz);
    }

    // ---------- layar ----------

    private static float level(long time) {
        GuiSwitch m = GuiSwitch.instance;
        if (flashAt == 0 || m == null || !m.on("blast.flash")) return 0;
        float t = (time - flashAt) / 450f;
        return t < 0 || t >= 1 ? 0 : (1 - t) * (1 - t) * near * Math.min(1.5f, Vfx.power());
    }

    static float shake(long time) {
        return (float) Math.sin((time - flashAt) / 22.0) * level(time) * 7;
    }

    static void draw(class_332 ctx) {
        float level = level(System.currentTimeMillis());
        if (level <= 0) return;
        int w = ctx.method_51421(), h = ctx.method_51443();
        ctx.method_25294(0, 0, w, h, Ui.alpha(0xFF000000 | tint, Math.min(0.3f, 0.28f * level)));
        int bands = 8, step = Math.max(1, Math.min(w, h) / 5 / bands);
        for (int i = 0; i < bands; i++) {
            float fade = 1 - i / (float) bands;
            int color = Ui.alpha(0xFF000000 | tint, Math.min(1, 0.55f * level * fade * fade)), a = i * step, b = a + step;
            ctx.method_25294(a, a, w - a, b, color);
            ctx.method_25294(a, h - b, w - a, h - a, color);
            ctx.method_25294(a, b, b, h - b, color);
            ctx.method_25294(w - b, b, w - a, h - b, color);
        }
    }
}

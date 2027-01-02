package guiswitch;

import net.minecraft.*;

/** Efek visual tambahan: cahaya dan gradasi di kotak HUD, partikel, denyut crosshair, jejak bar, sapuan profil. */
final class Vfx {
    private Vfx() {}

    static final String[] TOGGLES = { "vfx.glow", "vfx.grad", "vfx.shadow", "vfx.cross", "vfx.spark", "vfx.hit", "vfx.trail", "vfx.sweep" };
    static final String[] PRESETS = { "Off", "Soft", "Neon", "Party" };
    private static final boolean[][] PRESET = {
        { false, false, false, false, false, false, false, false },
        { false, true, true, true, false, false, true, true },
        { true, true, false, true, true, true, true, true },
        { true, true, true, true, true, true, true, true } };
    static final String[] COLOR_NAMES = { "Theme", "Aqua", "Sunset", "Neon", "Gold", "Mint" };
    private static final int[][] COLORS = { null, { 0x22D3EE, 0x6B8CFF }, { 0xFF8A5C, 0xFF4FA3 },
            { 0xF05CFF, 0x35F2C4 }, { 0xFFD700, 0xFF8A2A }, { 0x6EE7B7, 0xB5F23D } };
    static final int[] TIMES = { 300, 500, 800, 1200 };
    static final String[] MENU = { "Zoom", "Slide up", "Slide side", "Fade" };

    /** Elemen HUD yang sedang digambar; null berarti bukan elemen (tidak diberi efek). */
    static String element;

    private static final int MAX = 60;
    private static final float[] px = new float[MAX], py = new float[MAX], vx = new float[MAX], vy = new float[MAX];
    private static final long[] born = new long[MAX];
    private static final int[] tint = new int[MAX];
    private static int next;
    private static long drawnAt, pulseAt, sweepAt;
    private static boolean sweepPending, attacking;
    private static int slot = -1;
    private static final java.util.Random random = new java.util.Random();
    // jejak bar: nilai bayangan dan waktu terakhir berubah untuk health, hunger, xp
    private static final float[] ghost = { -1, -1, -1 }, real = new float[3];
    private static final long[] changed = new long[3], seen = new long[3];
    private static final boolean[] lost = new boolean[3];

    private static GuiSwitch mod() {
        return GuiSwitch.instance;
    }

    static boolean on(String key) {
        GuiSwitch m = mod();
        return m != null && m.on(key);
    }

    static float power() {
        GuiSwitch m = mod();
        return m == null ? 1 : Math.max(0, Math.min(200, m.number("vfx.power", 100))) / 100f;
    }

    static int time() {
        GuiSwitch m = mod();
        return m == null ? 500 : Math.max(100, Math.min(3000, m.number("vfx.time", 500)));
    }

    static int color(int which) {
        GuiSwitch m = mod();
        int n = m == null ? 0 : Math.floorMod(m.number("vfx.colors", 0), COLORS.length);
        if (n == 0) return 0xFF000000 | (which == 0 ? Theme.accent() : Ui.mix(Theme.accent(), 0xFFFFFF, 0.55f)) & 0xFFFFFF;
        return 0xFF000000 | COLORS[n][which];
    }

    static void preset(int n) {
        for (int i = 0; i < TOGGLES.length; i++) mod().put(TOGGLES[i], Boolean.toString(PRESET[n][i]));
        mod().save();
    }

    /** Nama preset yang cocok dengan saklar sekarang, atau "Custom". */
    static int current() {
        outer:
        for (int n = 0; n < PRESETS.length; n++) {
            for (int i = 0; i < TOGGLES.length; i++) if (on(TOGGLES[i]) != PRESET[n][i]) continue outer;
            return n;
        }
        return -1;
    }

    static void saveMine() {
        StringBuilder s = new StringBuilder();
        for (String k : TOGGLES) s.append(on(k) ? '1' : '0');
        GuiSwitch m = mod();
        s.append(',').append(m.number("vfx.colors", 0)).append(',').append(m.number("vfx.power", 100)).append(',').append(time());
        m.put("saved.vfx", s.toString());
        m.save();
    }

    static boolean loadMine() {
        GuiSwitch m = mod();
        String v = m.text("saved.vfx");
        if (v == null) return false;
        String[] part = v.split(",");
        if (part.length != 4 || part[0].length() != TOGGLES.length) return false;
        for (int i = 0; i < TOGGLES.length; i++) m.put(TOGGLES[i], Boolean.toString(part[0].charAt(i) == '1'));
        m.put("vfx.colors", part[1]);
        m.put("vfx.power", part[2]);
        m.put("vfx.time", part[3]);
        m.save();
        return true;
    }

    // ---------- kotak HUD ----------

    private static boolean decorates(int w, int h) {
        return element != null && w >= 10 && h >= 10 && power() > 0 && on(element + ".fx");
    }

    /** Di belakang kotak: bayangan lembut dan cahaya. */
    static void under(class_332 ctx, int x, int y, int w, int h, int r, float a) {
        if (!decorates(w, h)) return;
        float p = Math.min(1.5f, power());
        if (on("vfx.shadow")) {
            Ui.round(ctx, x + 1, y + 2, w, h, r, Ui.alpha(0x50000000, a * p));
        }
        if (on("vfx.glow")) {
            int c = color(0);
            Ui.ring(ctx, x - 1, y - 1, w + 2, h + 2, r + 1, Ui.alpha(c, Math.min(1, 0.45f * a * p)));
            Ui.ring(ctx, x - 2, y - 2, w + 4, h + 4, r + 2, Ui.alpha(c, Math.min(1, 0.18f * a * p)));
        }
    }

    /** Di depan latar: garis gradasi di tepi atas yang bergerak pelan. */
    static void over(class_332 ctx, int x, int y, int w, int h, int r, float a) {
        if (!decorates(w, h) || !on("vfx.grad")) return;
        int from = x + Math.max(1, r), to = x + w - Math.max(1, r);
        if (to <= from) return;
        int parts = Math.min(8, to - from), c0 = color(0), c1 = color(1);
        float shift = (System.currentTimeMillis() % 4000) / 4000f;
        for (int i = 0; i < parts; i++) {
            float t = (i / (float) parts + shift) % 1f;
            int c = Ui.mix(c0, c1, t < 0.5f ? t * 2 : 2 - t * 2);
            int l = from + (to - from) * i / parts, rr = from + (to - from) * (i + 1) / parts;
            ctx.method_25294(l, y, rr, y + 1, Ui.alpha(c, Math.min(1, a * power())));
        }
    }

    // ---------- jejak bar ----------

    /** Bar tipis di dasar kotak nilai; bagian yang baru hilang menyusut pelan. id: 0 health, 1 hunger, 2 xp. */
    static void trail(class_332 ctx, int id, float value, int x, int y, int w, int color) {
        if (!on("vfx.trail") || !on(element + ".fx")) return;
        long now = System.currentTimeMillis();
        value = Ui.clamp(value);
        long gap = now - seen[id];
        float dt = Math.min(0.1f, gap / 1000f);
        seen[id] = now;
        // hanya diulang kalau elemen lama tidak digambar; frame yang tersendat tidak menghapus jejak
        if (ghost[id] < 0 || gap > 2000) ghost[id] = real[id] = value;
        if (Math.abs(value - real[id]) > 0.001f) {
            lost[id] = value < real[id];
            if (!lost[id]) ghost[id] = real[id];
            real[id] = value;
            changed[id] = now;
        }
        if (now - changed[id] > 250) ghost[id] = Ui.approach(ghost[id], value, dt, 3000f / time());
        int inner = w - 4, full = Math.round(inner * value), shade = Math.round(inner * Ui.clamp(ghost[id]));
        ctx.method_25294(x + 2, y, x + 2 + inner, y + 2, 0x60000000);
        if (shade > full) {
            ctx.method_25294(x + 2, y, x + 2 + shade, y + 2, lost[id] ? 0xE0FFFFFF : Ui.alpha(color, 0.45f));
            if (!lost[id]) full = shade;
        }
        ctx.method_25294(x + 2, y, x + 2 + full, y + 2, color);
        float flash = 1 - (now - changed[id]) / (float) time();
        if (flash > 0 && flash <= 1) {
            ctx.method_25294(x + 2, y - 11, x + 2 + inner, y, Ui.alpha(lost[id] ? 0xFFFF5555 : 0xFFFFFFFF, Math.min(1, 0.3f * flash * power())));
        }
    }

    // ---------- partikel, crosshair, sapuan ----------

    private static void burst(float x, float y, int count, float speed, boolean upward) {
        long now = System.currentTimeMillis();
        count = Math.round(count * power());
        for (int n = 0; n < count; n++) {
            double angle = random.nextDouble() * Math.PI * 2;
            float v = speed * (0.4f + 0.6f * random.nextFloat());
            int i = next;
            next = (next + 1) % MAX;
            px[i] = x;
            py[i] = y;
            vx[i] = (float) Math.cos(angle) * v;
            vy[i] = (float) Math.sin(angle) * v - (upward ? speed : 0);
            born[i] = now;
            tint[i] = color(n & 1);
        }
    }

    static void sweep() {
        if (on("vfx.sweep")) sweepPending = true;
    }

    /** Membaca ganti slot dan serangan; posisi layar dihitung dari ukuran GUI. */
    static void tick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) {
            slot = -1;
            attacking = false;
            return;
        }
        int sw = mc.method_22683().method_4486(), sh = mc.method_22683().method_4502();
        int now = Compat.slot(p.method_31548());
        if (slot >= 0 && now != slot && on("vfx.spark") && mc.field_1755 == null) {
            int gap = Hotbar.gap();
            burst(sw / 2f - (182 + 8 * gap) / 2f + 11 + now * (20 + gap), sh - 22, 9, 55, true);
        }
        slot = now;
        boolean down = mc.field_1690.field_1886.method_1434() && mc.field_1755 == null;
        if (down && !attacking && mc.field_1692 instanceof class_1309) hit(sw / 2f, sh / 2f);
        attacking = down;
    }

    static void hit(float x, float y) {
        if (on("vfx.cross")) pulseAt = System.currentTimeMillis();
        if (on("vfx.hit")) burst(x, y, 10, 70, false);
    }

    /** Digambar di atas HUD. */
    static void draw(class_332 ctx) {
        long now = System.currentTimeMillis();
        float dt = Math.min(0.05f, (now - drawnAt) / 1000f);
        drawnAt = now;
        int life = time(), sw = ctx.method_51421(), sh = ctx.method_51443();
        for (int i = 0; i < MAX; i++) {
            if (born[i] == 0) continue;
            float age = (now - born[i]) / (float) life;
            if (age >= 1) {
                born[i] = 0;
                continue;
            }
            px[i] += vx[i] * dt;
            py[i] += vy[i] * dt;
            vy[i] += 90 * dt;
            int x = Math.round(px[i]), y = Math.round(py[i]), s = age < 0.5f ? 2 : 1;
            ctx.method_25294(x, y, x + s, y + s, Ui.alpha(tint[i], 1 - age));
        }
        float t = (now - pulseAt) / (float) Math.min(life, 500);
        if (pulseAt != 0 && t >= 0 && t < 1) {
            int r = 5 + Math.round(9 * Ui.easeOut(t)), cx = sw / 2, cy = sh / 2;
            float a = Math.min(1, (1 - t) * power());
            Ui.ring(ctx, cx - r, cy - r, r * 2 + 1, r * 2 + 1, r, Ui.alpha(color(0), a));
            int d = 3 + Math.round(2 * t);
            for (int sx = -1; sx <= 1; sx += 2)
                for (int sy = -1; sy <= 1; sy += 2)
                    for (int k = 0; k < 3; k++) {
                        int hx = cx + sx * (d + k), hy = cy + sy * (d + k);
                        ctx.method_25294(hx, hy, hx + 1, hy + 1, Ui.alpha(0xFFFFFFFF, a));
                    }
        }
        if (sweepPending) {
            sweepPending = false;
            sweepAt = now;
        }
        float s = (now - sweepAt) / (float) life;
        if (sweepAt != 0 && s >= 0 && s < 1) {
            int center = Math.round(-40 + (sw + 80) * Ui.easeOut(s));
            float a = Math.min(1, (1 - s) * power());
            for (int i = -4; i <= 4; i++) {
                int x = center + i * 5;
                ctx.method_25294(x, 0, x + 5, sh, Ui.alpha(color(i < 0 ? 0 : 1), a * 0.22f * (1 - Math.abs(i) / 5f)));
            }
        }
    }
}

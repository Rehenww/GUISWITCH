package guiswitch;

import net.minecraft.*;

import java.util.*;

/** Tema langit dan awan cirrus. Hanya mengubah tampilan di dunia Overworld. */
public final class World {
    private World() {}

    static final String[] SKIES = { "Off", "Sunset", "Golden Hour", "Sakura", "Ocean", "Emerald", "Aurora", "Galaxy", "Blood Moon" };
    static final String[] CLOUDS = { "Default", "Cirrus", "Off", "Puffy", "Hearts" };
    static final String[] DROPS = { "Default", "Lying 3D", "Floating 3D" };
    // langit atas, cakrawala, warna awan
    static final int[][] COLORS = { null,
        { 0x4A5CA8, 0xFF9A5A, 0xFFC0A0 }, { 0x6F9FD8, 0xFFD27A, 0xFFE9B8 }, { 0xF39BCB, 0xFFD9EA, 0xFFE3F1 },
        { 0x1672C4, 0x8FE8F0, 0xE0FCFF }, { 0x178A68, 0xA8F0C8, 0xE2FFEF }, { 0x1B2A6B, 0x2FD89C, 0x8CFFD2 },
        { 0x1A1040, 0x7A4FD0, 0xC9B0FF }, { 0x4A0A12, 0xD0352A, 0xFF8A80 } };
    // seberapa terang warna tema saat malam
    private static final float[] NIGHT = { 0, 0.22f, 0.2f, 0.25f, 0.18f, 0.2f, 0.6f, 0.65f, 0.55f };

    // disalin tiap tick: warna kabut ditanyakan ratusan kali per frame
    private static int sky, clouds;
    private static boolean overworld;

    static void refresh(GuiSwitch mod, class_310 mc) {
        sky = Math.floorMod(mod.number("sky", 0), SKIES.length);
        clouds = Math.floorMod(mod.number("clouds", 0), CLOUDS.length);
        overworld = mc.field_1687 != null && mc.field_1687.method_27983() != null
                && "minecraft:overworld".equals(mc.field_1687.method_27983().method_29177().toString());
    }

    private static class_243 shade(int color, double light) {
        return new class_243((color >> 16 & 255) / 255.0 * light, (color >> 8 & 255) / 255.0 * light, (color & 255) / 255.0 * light);
    }

    public static boolean inOverworld() {
        return overworld;
    }

    /** Dipakai mixin: warna langit. */
    public static class_243 sky(class_243 original) {
        if (sky == 0 || !overworld || original == null) return original;
        double day = Math.max(0, Math.min(1, original.field_1350));
        return shade(COLORS[sky][0], Math.max(NIGHT[sky] * 0.8, day));
    }

    /** Dipakai mixin: warna cakrawala (kabut). sun = 1 siang, 0 malam. */
    public static class_243 fog(class_243 original, float sun) {
        if (sky == 0) return original;
        return shade(COLORS[sky][1], Math.max(NIGHT[sky] * 0.7, sun));
    }

    /** Dipakai mixin: warna awan mengikuti tema langit. */
    public static class_243 cloudColor(class_243 original) {
        if (sky == 0 || !overworld || original == null) return original;
        int tint = COLORS[sky][2];
        double light = Math.max(NIGHT[sky] * 0.6, Math.min(1, original.field_1350));
        class_243 t = shade(tint, light);
        return new class_243((original.field_1352 + t.field_1352 * 2) / 3, (original.field_1351 + t.field_1351 * 2) / 3,
                (original.field_1350 + t.field_1350 * 2) / 3);
    }

    /** Dipakai mixin: awan bawaan disembunyikan saat memakai cirrus atau dimatikan. */
    public static boolean hidesClouds() {
        return clouds != 0;
    }

    // ---------- cirrus ----------

    private static final int PERIOD = 960, NODES = 10;
    private static final float REACH = 360, HEIGHT = 125;
    /** Tiap serat: pusat rumpun x, z, lalu NODES titik (x, z, setengah lebar, pekat). */
    private static final float[][] STREAKS = streaks();
    private static boolean broken;

    private static float[][] streaks() {
        Random r = new Random(20261226L);
        float[][] out = new float[34 * 4][2 + NODES * 4];
        int n = 0;
        for (int c = 0; c < 34; c++) {
            // rumpun disebar di kisi 6x6 agar tidak menumpuk
            float cx = (c % 6) * 160 + r.nextFloat() * 110, cz = (c / 6) * 160 + r.nextFloat() * 110;
            float lean = r.nextFloat() * 0.3f - 0.15f;
            for (int f = 0; f < 4; f++) {
                float[] s = out[n++];
                s[0] = cx;
                s[1] = cz;
                float length = 90 + r.nextFloat() * 110, start = -length / 2 + r.nextFloat() * 30 - 15;
                float side = (f - 1.5f) * 11 + r.nextFloat() * 8 - 4, width = 2.5f + r.nextFloat() * 5;
                float hook = 6 + r.nextFloat() * 22, strength = 0.3f + r.nextFloat() * 0.4f, wave = r.nextFloat() * 6;
                for (int i = 0; i < NODES; i++) {
                    float t = i / (NODES - 1f);
                    float curl = Math.max(0, t - 0.65f) / 0.35f; // ujung melengkung seperti ekor kuda
                    s[2 + i * 4] = start + t * length;
                    s[3 + i * 4] = side + lean * (start + t * length) + hook * curl * curl + (float) Math.sin(wave + t * 5) * 2.5f;
                    s[4 + i * 4] = width * (0.35f + 0.65f * (float) Math.sin(Math.PI * t));
                    s[5 + i * 4] = strength * (float) Math.sin(Math.PI * Math.min(0.97f, t * 0.94f + 0.03f));
                }
            }
        }
        return out;
    }

    static void drawClouds(class_4597 consumers, class_4587.class_4665 entry, class_243 camera, class_243 color) {
        if (broken || clouds == 0 || clouds == 2 || !overworld) return;
        try {
            if (consumers == null) return;
            int rgb = channel(color.field_1352) << 16 | channel(color.field_1351) << 8 | channel(color.field_1350);
            // jarak pandang kecil: seluruh lapisan diperkecil supaya tidak terpotong
            int chunks = class_310.method_1551().field_1690.method_38521();
            float scale = Math.max(0.2f, Math.min(1, chunks * 64f / 420f));
            float height = (float) Math.max(70, 230 - camera.field_1351);
            height = Math.min(height, HEIGHT) * scale;
            double drift = (System.currentTimeMillis() % 640_000_000L) * 0.0015;
            class_4588 out = Compat.buffer(consumers, Compat.quads());
            if (clouds != 1) {
                shapes(out, entry, camera, rgb, scale, height, drift, clouds == 3 ? PUFF : HEART);
                return;
            }
            for (float[] s : STREAKS) {
                float ox = wrap(s[0] + drift - camera.field_1352), oz = wrap(s[1] - camera.field_1350);
                if (ox * ox + oz * oz > (REACH + 130) * (REACH + 130)) continue;
                for (int i = 0; i + 1 < NODES; i++) {
                    float x0 = ox + s[2 + i * 4], z0 = oz + s[3 + i * 4], w0 = s[4 + i * 4];
                    float x1 = ox + s[6 + i * 4], z1 = oz + s[7 + i * 4], w1 = s[8 + i * 4];
                    int a0 = argb(s[5 + i * 4] * fade(x0, z0), rgb), a1 = argb(s[9 + i * 4] * fade(x1, z1), rgb);
                    if ((a0 >>> 24) == 0 && (a1 >>> 24) == 0) continue;
                    // dua pita: pekat di tengah, memudar ke kedua tepi
                    for (int side = -1; side <= 1; side += 2) {
                        put(out, entry, x0 * scale, height, z0 * scale, a0);
                        put(out, entry, x1 * scale, height, z1 * scale, a1);
                        put(out, entry, x1 * scale, height, (z1 + side * w1) * scale, rgb);
                        put(out, entry, x0 * scale, height, (z0 + side * w0) * scale, rgb);
                    }
                }
            }
        } catch (Throwable t) {
            broken = true;
            System.err.println("[GuiSwitch] Custom clouds disabled after an error:");
            t.printStackTrace();
        }
    }

    // ---------- awan balok ----------

    /** Balok satu gumpalan: x0, y0, z0, x1, y1, z1. */
    private static final float[][] PUFF = {
        { -22, 0, -10, 22, 7, 10 }, { -14, 7, -8, 2, 14, 8 }, { 4, 7, -6, 16, 11, 6 },
        { -32, 0, -6, -22, 5, 6 }, { 22, 0, -7, 30, 5, 7 } };
    private static final float[][] HEART = hearts();

    /** Hati piksel yang rebah, terlihat dari bawah. */
    private static float[][] hearts() {
        String[] rows = { ".##.##.", "#######", "#######", ".#####.", "..###..", "...#..." };
        List<float[]> out = new ArrayList<>();
        for (int z = 0; z < rows.length; z++) {
            for (int from = 0, to; from < 7; from = to + 1) {
                to = from;
                while (to < 7 && rows[z].charAt(to) == '#') to++;
                if (to > from) out.add(new float[] { from * 7 - 24.5f, 0, 21 - z * 7 - 7, to * 7 - 24.5f, 5, 21 - z * 7 });
            }
        }
        return out.toArray(new float[0][]);
    }

    private static void shapes(class_4588 out, class_4587.class_4665 entry, class_243 camera, int rgb, float scale,
            float height, double drift, float[][] shape) {
        Random r = new Random(1504L);
        List<Pet.Face> faces = new ArrayList<>();
        for (int c = 0; c < 36; c++) {
            float px = (c % 6) * 160 + r.nextFloat() * 90, pz = (c / 6) * 160 + r.nextFloat() * 90;
            float size = 0.7f + r.nextFloat() * 0.6f, lift = r.nextFloat() * 12;
            float ox = wrap(px + drift - camera.field_1352), oz = wrap(pz - camera.field_1350);
            float visible = fade(ox, oz);
            if (visible <= 0) continue;
            int first = faces.size();
            for (float[] b : shape) {
                double[][] v = new double[8][3];
                for (int i = 0; i < 8; i++) {
                    v[i][0] = (ox + b[(i & 1) == 0 ? 0 : 3] * size) * scale;
                    v[i][1] = height + (lift + b[(i & 2) == 0 ? 1 : 4] * size) * scale;
                    v[i][2] = (oz + b[(i & 4) == 0 ? 2 : 5] * size) * scale;
                }
                Pet.faces(faces, v, rgb);
            }
            int a = Math.round(230 * Math.min(1, visible)) << 24;
            for (int i = first; i < faces.size(); i++) { // bayangan dibuat tipis supaya awan tidak kusam
                Pet.Face f = faces.get(i);
                f.color = Ui.mix(f.color & 0xFFFFFF, rgb, 0.7f) & 0xFFFFFF | a;
            }
        }
        faces.sort((a, b) -> Double.compare(b.far, a.far));
        Pet.emit(out, entry, faces);
    }

    private static void put(class_4588 out, class_4587.class_4665 entry, float x, float y, float z, int color) {
        out.method_56824(entry, x, y, z).method_39415(color);
    }

    private static float wrap(double v) {
        double m = v % PERIOD;
        if (m < -PERIOD / 2) m += PERIOD;
        if (m >= PERIOD / 2) m -= PERIOD;
        return (float) m;
    }

    private static float fade(float x, float z) {
        return Math.max(0, Math.min(1, (REACH - (float) Math.sqrt(x * x + z * z)) / 130f));
    }

    private static int argb(float alpha, int rgb) {
        return Math.round(Math.max(0, Math.min(1, alpha)) * 255) << 24 | rgb;
    }

    private static int channel(double v) {
        return (int) Math.round(Math.max(0, Math.min(1, v)) * 255);
    }
}

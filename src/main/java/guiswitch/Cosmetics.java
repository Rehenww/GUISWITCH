package guiswitch;

import java.util.*;
import net.minecraft.*;

/** Topi dan sayap 3D pada pemain sendiri (orang ketiga). Hanya terlihat di layar sendiri. */
final class Cosmetics {
    private Cosmetics() {}

    static final String[] HATS = { "Off", "Headphones", "Top hat", "Crown", "Straw hat",
            "Wizard", "Santa", "Cap", "Halo", "Horns", "Bunny ears", "Cat ears", "Cowboy" };
    static final String[] WINGS = { "Off", "Angel", "Demon", "Butterfly",
            "Dragon", "Phoenix", "Fairy", "Ice", "Rainbow", "Shadow" };

    /** Balok dalam satuan piksel pemain: x samping, y atas, z depan; asalnya di leher. */
    private static float[] b(int color, float x0, float y0, float z0, float x1, float y1, float z1) {
        return new float[] { x0, y0, z0, x1, y1, z1, color };
    }

    private static final float[][][] HAT = { {},
        { // headphone
            b(0x2F6BE0, -5.6f, 1.5f, -2, -4, 6, 2), b(0x2F6BE0, 4, 1.5f, -2, 5.6f, 6, 2),
            b(0x9CC1FF, -6, 2.5f, -1, -5.6f, 5, 1), b(0x9CC1FF, 5.6f, 2.5f, -1, 6, 5, 1),
            b(0x23262E, -5.2f, 6, -0.8f, -4.2f, 9.4f, 0.8f), b(0x23262E, 4.2f, 6, -0.8f, 5.2f, 9.4f, 0.8f),
            b(0x23262E, -5.2f, 8.8f, -0.8f, 5.2f, 9.8f, 0.8f) },
        { // topi tinggi
            b(0x1B1C22, -5.5f, 7.9f, -5.5f, 5.5f, 8.7f, 5.5f), b(0x1B1C22, -3.5f, 8.7f, -3.5f, 3.5f, 14.5f, 3.5f),
            b(0xC23B4A, -3.6f, 8.7f, -3.6f, 3.6f, 10.2f, 3.6f) },
        { // mahkota
            b(0xF2C230, -4.4f, 7.6f, 3.6f, 4.4f, 9.4f, 4.4f), b(0xF2C230, -4.4f, 7.6f, -4.4f, 4.4f, 9.4f, -3.6f),
            b(0xF2C230, -4.4f, 7.6f, -3.6f, -3.6f, 9.4f, 3.6f), b(0xF2C230, 3.6f, 7.6f, -3.6f, 4.4f, 9.4f, 3.6f),
            b(0xFFD95A, -4.4f, 9.4f, 3.6f, -3, 11.2f, 4.4f), b(0xFFD95A, -0.7f, 9.4f, 3.6f, 0.7f, 11.8f, 4.4f),
            b(0xFFD95A, 3, 9.4f, 3.6f, 4.4f, 11.2f, 4.4f), b(0xFFD95A, -4.4f, 9.4f, -4.4f, -3, 11.2f, -3.6f),
            b(0xFFD95A, 3, 9.4f, -4.4f, 4.4f, 11.2f, -3.6f), b(0xE0475A, -0.6f, 8, 4.4f, 0.6f, 9, 4.7f) },
        { // topi jerami
            b(0xE2BE6A, -7, 7.8f, -7, 7, 8.5f, 7), b(0xEDCD7D, -4.3f, 8.5f, -4.3f, 4.3f, 11, 4.3f),
            b(0xC2453C, -4.4f, 8.5f, -4.4f, 4.4f, 9.6f, 4.4f) },
        { // penyihir
            b(0x4B2E83, -6.5f, 7.9f, -6.5f, 6.5f, 8.7f, 6.5f), b(0x5C3A9E, -4, 8.7f, -4, 4, 11.5f, 4),
            b(0x5C3A9E, -2.8f, 11.5f, -3.2f, 2.8f, 14, 2.4f), b(0x6B47B5, -1.6f, 14, -3.4f, 1.6f, 16.5f, -0.2f),
            b(0x6B47B5, -0.7f, 16.5f, -4.4f, 0.7f, 18, -2.4f), b(0xF2C230, -4.1f, 8.7f, -4.1f, 4.1f, 9.8f, 4.1f),
            b(0xFFE06A, -0.8f, 11.8f, 2.4f, 0.8f, 13.4f, 2.8f) },
        { // santa
            b(0xFFFFFF, -4.8f, 7.4f, -4.8f, 4.8f, 9.2f, 4.8f), b(0xD8313F, -4, 9.2f, -4, 4, 11.4f, 4),
            b(0xD8313F, -1.5f, 11.4f, -3, 3.5f, 13.2f, 2), b(0xD8313F, 2, 10.5f, -2, 6, 12.4f, 1),
            b(0xFFFFFF, 5, 8.6f, -1.8f, 7.6f, 11.2f, 0.8f) },
        { // topi bisbol
            b(0x2F6BE0, -4.4f, 7.2f, -4.4f, 4.4f, 9.6f, 4.4f), b(0x3D7DF0, -3, 9.6f, -3, 3, 10.4f, 3),
            b(0x1D4FB8, -4, 7.2f, 4.4f, 4, 8, 8), b(0xFFFFFF, -1.2f, 8, 4.4f, 1.2f, 9.4f, 4.7f) },
        { // lingkaran cahaya
            b(0xFFE46B, -4, 11, 3, 4, 11.8f, 4), b(0xFFE46B, -4, 11, -4, 4, 11.8f, -3),
            b(0xFFD93D, -4, 11, -3, -3, 11.8f, 3), b(0xFFD93D, 3, 11, -3, 4, 11.8f, 3) },
        { // tanduk
            b(0xA8202E, -4.6f, 7, -1, -2.8f, 9.4f, 1), b(0xC22B3A, -5.4f, 9, -0.8f, -4, 11, 0.8f),
            b(0xE0475A, -5.6f, 11, -0.5f, -4.8f, 12.6f, 0.5f), b(0xA8202E, 2.8f, 7, -1, 4.6f, 9.4f, 1),
            b(0xC22B3A, 4, 9, -0.8f, 5.4f, 11, 0.8f), b(0xE0475A, 4.8f, 11, -0.5f, 5.6f, 12.6f, 0.5f) },
        { // telinga kelinci
            b(0xF4F4F8, -3.4f, 8, -0.8f, -1.2f, 15, 0.8f), b(0xF29AB0, -2.8f, 9, 0.8f, -1.8f, 14, 1.1f),
            b(0xF4F4F8, 1.2f, 8, -0.8f, 3.4f, 15, 0.8f), b(0xF29AB0, 1.8f, 9, 0.8f, 2.8f, 14, 1.1f) },
        { // telinga kucing
            b(0x2B2D36, -4.4f, 8, -1, -1.4f, 10, 1), b(0x2B2D36, -4.2f, 10, -0.8f, -2.6f, 11.4f, 0.8f),
            b(0xF29AB0, -3.6f, 8.4f, 1, -2.2f, 10, 1.3f), b(0x2B2D36, 1.4f, 8, -1, 4.4f, 10, 1),
            b(0x2B2D36, 2.6f, 10, -0.8f, 4.2f, 11.4f, 0.8f), b(0xF29AB0, 2.2f, 8.4f, 1, 3.6f, 10, 1.3f) },
        { // koboi
            b(0x7A4A26, -7, 7.8f, -6, 7, 8.6f, 6), b(0x7A4A26, -7.6f, 8.6f, -5, -6, 9.8f, 5),
            b(0x7A4A26, 6, 8.6f, -5, 7.6f, 9.8f, 5), b(0x8C5830, -3.8f, 8.6f, -4, 3.8f, 12, 4),
            b(0x3A2414, -3.9f, 8.6f, -4.1f, 3.9f, 9.8f, 4.1f) } };

    /** Sayap kiri (x positif); kanan adalah cerminnya. Engselnya di x = 1, z = -2.4. */
    private static final float[][][] WING = { {}, angel(), demon(), butterfly(), dragon(), phoenix(), fairy(), ice(), rainbow(), shadow() };

    /** Satu bilah tegak selebar 2 piksel; bilah berderet membentuk siluet sayap. */
    private static void strip(List<float[]> out, int color, int i, float low, float high) {
        out.add(b(color, 1 + i * 2, low, -3, 3 + i * 2, high, -2.4f));
    }

    private static float[][] angel() {
        float[] top = { -1, 1, 2.5f, 3.5f, 4.5f, 5, 5, 4 }, bottom = { -6, -8.5f, -9.5f, -9, -7.5f, -5.5f, -3, 0 };
        List<float[]> out = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            float middle = (top[i] + bottom[i]) / 2;
            strip(out, 0xFFFFFF, i, middle, top[i]);
            strip(out, i % 2 == 0 ? 0xE6ECF8 : 0xD6DEF0, i, bottom[i], middle);
        }
        return out.toArray(new float[0][]);
    }

    private static float[][] demon() {
        float[] top = { -1, 1, 3, 4, 5, 4, 3, 2 }, bottom = { -6, -9, -6, -10, -6, -9, -4, -6 };
        List<float[]> out = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            strip(out, 0x3A1B22, i, top[i] - 1.4f, top[i]);
            strip(out, i % 2 == 0 ? 0x8E2233 : 0xA82A3D, i, bottom[i], top[i] - 1.4f);
        }
        return out.toArray(new float[0][]);
    }

    private static float[][] butterfly() {
        float[] top = { 0, 3, 5, 6.5f, 7, 6.5f, 4 }, upper = { -3, -3, -3, -3, -2.5f, -1.5f, 0 },
                bottom = { -6, -9, -10.5f, -10.5f, -9, -7, -5 };
        List<float[]> out = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            strip(out, 0x2B2140, i, top[i] - 1, top[i]);
            strip(out, i == 4 ? 0xFFE6B0 : i % 2 == 0 ? 0xFF8A3D : 0xFFA247, i, upper[i], top[i] - 1);
            if (i < 6) {
                strip(out, i % 2 == 0 ? 0x8E5BE8 : 0xA374F5, i, bottom[i] + 1, upper[i]);
                strip(out, 0x2B2140, i, bottom[i], bottom[i] + 1);
            }
        }
        return out.toArray(new float[0][]);
    }

    /** Sayap dari profil: tepi atas, tepi bawah, lalu warna lapisan dari atas ke bawah. */
    private static float[][] layered(float[] top, float[] bottom, int[] odd, int[] even) {
        List<float[]> out = new ArrayList<>();
        for (int i = 0; i < top.length; i++) {
            int[] colors = i % 2 == 0 ? even : odd;
            float part = (top[i] - bottom[i]) / colors.length;
            for (int c = 0; c < colors.length; c++) strip(out, colors[c], i, top[i] - (c + 1) * part, top[i] - c * part);
        }
        return out.toArray(new float[0][]);
    }

    private static float[][] dragon() {
        return layered(new float[] { 0, 3, 5.5f, 7.5f, 6, 5, 4, 2.5f, 1 }, new float[] { -7, -8, -5, -11, -5, -9, -3, -7, -4 },
                new int[] { 0x1F4D2B, 0x2F8A48, 0x2F8A48 }, new int[] { 0x1F4D2B, 0x3BA25A, 0x2F8A48 });
    }

    private static float[][] phoenix() {
        return layered(new float[] { -1, 1.5f, 3.5f, 5, 6, 7, 7.5f, 8, 6 }, new float[] { -8, -11, -9, -11, -7, -8, -4, -3, 1 },
                new int[] { 0xFFE45C, 0xFF9A2E, 0xE8432A }, new int[] { 0xFFF08A, 0xFFAE3D, 0xC92E22 });
    }

    private static float[][] fairy() {
        return layered(new float[] { 0, 4, 6, 7, 6, 3 }, new float[] { -5, -8, -9, -7, -4, -1 },
                new int[] { 0xFFD6F2, 0xF7A8E0 }, new int[] { 0xE9FBFF, 0xA9E8F5 });
    }

    private static float[][] ice() {
        return layered(new float[] { -1, 3, 1, 6, 3, 8, 5, 9 }, new float[] { -6, -9, -5, -8, -3, -5, 0, 3 },
                new int[] { 0xFFFFFF, 0x9FDCFF }, new int[] { 0xD5F3FF, 0x5FB4F0 });
    }

    private static float[][] rainbow() {
        int[] colors = { 0xFF5A5A, 0xFFA23C, 0xFFE24A, 0x55D86A, 0x4AA8FF, 0x9B6BF0 };
        return layered(new float[] { -1, 1, 2.5f, 3.5f, 4.5f, 5, 5, 4 },
                new float[] { -7, -9.5f, -10.5f, -10, -8.5f, -6.5f, -4, -1 }, colors, colors);
    }

    private static float[][] shadow() {
        return layered(new float[] { -1, 2, 4.5f, 6, 7, 6.5f, 5, 3, 1 }, new float[] { -9, -12, -10, -13, -9, -10, -6, -7, -3 },
                new int[] { 0x15151C, 0x23232E, 0x4A2A6B }, new int[] { 0x15151C, 0x1B1B24, 0x6A3A9A });
    }

    private static boolean broken;
    private static Object world;
    private static long stamp;
    // posisi dan arah dua tick terakhir, supaya gerakan halus di antara tick
    private static final double[] was = new double[3], is = new double[3];
    private static float bodyWas, body, headWas, head, pitchWas, pitch;

    static void tick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) {
            world = null;
            return;
        }
        System.arraycopy(is, 0, was, 0, 3);
        bodyWas = body;
        headWas = head;
        pitchWas = pitch;
        is[0] = p.method_23317();
        is[1] = p.method_23318();
        is[2] = p.method_23321();
        body = p.field_6283;
        head = p.field_6241;
        pitch = p.method_36455();
        double dx = is[0] - was[0], dy = is[1] - was[1], dz = is[2] - was[2];
        if (mc.field_1687 != world || dx * dx + dy * dy + dz * dz > 64) { // dunia baru atau teleport
            System.arraycopy(is, 0, was, 0, 3);
            bodyWas = body;
            headWas = head;
            pitchWas = pitch;
            world = mc.field_1687;
        }
        stamp = System.nanoTime();
    }

    private static float turn(float from, float to, float k) {
        return from + (((to - from) % 360 + 540) % 360 - 180) * k;
    }

    static void draw(class_4597 consumers, class_4587.class_4665 entry, class_243 camera) {
        GuiSwitch mod = GuiSwitch.instance;
        if (broken || mod == null || consumers == null || world == null) return;
        class_310 mc = class_310.method_1551();
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 != world) return;
        int hat = Math.floorMod(mod.number("hat", 1), HATS.length);
        int wing = Math.floorMod(mod.number("wings", 1), WINGS.length);
        if (hat == 0 && wing == 0) return;
        try {
            if (p.method_5767()) return; // tembus pandang
            double eye = p.method_23320() - p.method_23318();
            if (eye < 1.0) return; // berenang, meluncur, merangkak atau tidur
            float k = Math.min(1, (System.nanoTime() - stamp) / 50_000_000f);
            double x = was[0] + (is[0] - was[0]) * k, y = was[1] + (is[1] - was[1]) * k, z = was[2] + (is[2] - was[2]) * k;
            double cx = camera.field_1352 - x, cy = camera.field_1351 - (y + eye), cz = camera.field_1350 - z;
            if (cx * cx + cy * cy + cz * cz < 1.0) return; // orang pertama
            double neck = y + eye - 0.215;
            double ox = x - camera.field_1352, oy = neck - camera.field_1351, oz = z - camera.field_1350;

            List<Pet.Face> faces = new ArrayList<>();
            double headTurn = Math.toRadians(turn(headWas, head, k)), nod = Math.toRadians(pitchWas + (pitch - pitchWas) * k);
            for (float[] box : HAT[hat]) add(faces, box, 0, 0, nod, headTurn, ox, oy, oz);

            if (wing != 0 && p.method_31548().method_5438(38).method_7909() != class_1802.field_8833) {
                double bodyTurn = Math.toRadians(turn(bodyWas, body, k)), bend = eye < 1.45 ? 0.5 : 0;
                double pace = Math.hypot(is[0] - was[0], is[2] - was[2]) > 0.05 ? 7 : 2.4;
                double flap = 0.35 + 0.25 * Math.sin(System.currentTimeMillis() % 1_000_000L / 1000.0 * pace);
                for (float[] box : WING[wing]) {
                    add(faces, box, 1, flap, bend, bodyTurn, ox, oy, oz);
                    add(faces, box, -1, flap, bend, bodyTurn, ox, oy, oz);
                }
            }
            faces.sort((a, b) -> Double.compare(b.far, a.far));
            Pet.emit(Compat.buffer(consumers, Compat.quads()), entry, faces);
        } catch (Throwable t) {
            broken = true;
            System.err.println("[GuiSwitch] Cosmetics disabled after an error: " + t);
        }
    }

    /** side 0 = topi; 1 / -1 = sayap kiri / kanan yang mengepak ke belakang. */
    private static void add(List<Pet.Face> faces, float[] box, int side, double flap, double tilt, double yaw,
            double ox, double oy, double oz) {
        double unit = 0.9375 / 16, sin = Math.sin(yaw), cos = Math.cos(yaw);
        double[][] c = new double[8][3];
        for (int i = 0; i < 8; i++) {
            double x = box[(i & 1) == 0 ? 0 : 3], y = box[(i & 2) == 0 ? 1 : 4], z = box[(i & 4) == 0 ? 2 : 5];
            if (side != 0) {
                double dx = x - 1, dz = z + 2.4;
                x = side * (1 + dx * Math.cos(flap) + dz * Math.sin(flap));
                z = -2.4 - dx * Math.sin(flap) + dz * Math.cos(flap);
            }
            double ty = y * Math.cos(tilt) - z * Math.sin(tilt), tz = y * Math.sin(tilt) + z * Math.cos(tilt);
            c[i][0] = ox + (x * cos - tz * sin) * unit;
            c[i][1] = oy + ty * unit;
            c[i][2] = oz + (x * sin + tz * cos) * unit;
        }
        Pet.faces(faces, c, (int) box[6]);
    }
}

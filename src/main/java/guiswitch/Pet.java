package guiswitch;

import java.util.*;
import net.minecraft.*;

/** Peliharaan kecil yang melayang di samping pemain. Hanya tampilan di layar sendiri. */
final class Pet {
    private Pet() {}

    static final String[] KINDS = { "Off", "Cat", "Dog", "Bird" };

    /** Satu balok: batas dalam satuan 1/16 blok (+z depan), warna, dan bagian yang bergerak. */
    private static final class Box {
        final float[] b;
        final int color, part;

        Box(int part, int color, float x0, float y0, float z0, float x1, float y1, float z1) {
            this.part = part;
            this.color = color;
            this.b = new float[] { x0, y0, z0, x1, y1, z1 };
        }
    }

    private static final int STILL = 0, WING_L = 1, WING_R = 2, TAIL = 3;

    private static Box box(int color, float x0, float y0, float z0, float x1, float y1, float z1) {
        return new Box(STILL, color, x0, y0, z0, x1, y1, z1);
    }

    private static final Box[][] MODELS = { null, cat(), dog(), bird() };

    private static Box[] cat() {
        int fur = 0xF29A3E, dark = 0xD97B22, white = 0xFFF4E6, eye = 0x1E5B45, pink = 0xF28C9B, scarf = 0x2F7DE1;
        return new Box[] {
            box(fur, -2.5f, -3, -4, 2.5f, 1.5f, 2), box(white, -1.5f, -3.2f, -2, 1.5f, -2, 2.2f),
            box(dark, -2.6f, 1.2f, -2.5f, 2.6f, 1.7f, -1), box(scarf, -2.8f, 0, 1.4f, 2.8f, 1.2f, 2.6f),
            box(fur, -3.5f, 0.8f, 1.5f, 3.5f, 6.5f, 6.5f), box(white, -1.8f, 1, 6.5f, 1.8f, 2.8f, 7),
            box(eye, -2.6f, 3.1f, 6.5f, -1.2f, 4.7f, 6.7f), box(eye, 1.2f, 3.1f, 6.5f, 2.6f, 4.7f, 6.7f),
            box(white, -2.4f, 4.1f, 6.7f, -1.8f, 4.6f, 6.8f), box(white, 1.4f, 4.1f, 6.7f, 2, 4.6f, 6.8f),
            box(pink, -0.5f, 2.3f, 7, 0.5f, 2.9f, 7.2f),
            box(fur, -3.4f, 6.5f, 3, -1.4f, 8.5f, 4.5f), box(pink, -2.9f, 6.5f, 4.5f, -1.9f, 7.7f, 4.7f),
            box(fur, 1.4f, 6.5f, 3, 3.4f, 8.5f, 4.5f), box(pink, 1.9f, 6.5f, 4.5f, 2.9f, 7.7f, 4.7f),
            box(white, -2.4f, -4.4f, 0, -0.8f, -3, 1.8f), box(white, 0.8f, -4.4f, 0, 2.4f, -3, 1.8f),
            box(white, -2.4f, -4.4f, -3.8f, -0.8f, -3, -2), box(white, 0.8f, -4.4f, -3.8f, 2.4f, -3, -2),
            new Box(TAIL, fur, -0.8f, -0.5f, -8, 0.8f, 1, -4), new Box(TAIL, white, -0.8f, 1, -8.4f, 0.8f, 3, -6.8f),
            new Box(WING_L, white, 2.5f, 0.6f, -2.5f, 7, 1.2f, 0.5f), new Box(WING_R, white, -7, 0.6f, -2.5f, -2.5f, 1.2f, 0.5f) };
    }

    private static Box[] dog() {
        int fur = 0xD9A066, dark = 0x8A5A33, white = 0xFFF1DC, eye = 0x22170F, nose = 0x2A1C16, tongue = 0xEF6F7E, collar = 0xD94141;
        return new Box[] {
            box(fur, -2.8f, -3, -4.5f, 2.8f, 1.5f, 2), box(white, -1.6f, -3.2f, -2, 1.6f, -1.8f, 2.2f),
            box(collar, -3, 0, 1.4f, 3, 1.1f, 2.5f), box(0xFFD45E, -0.6f, -0.9f, 2.4f, 0.6f, 0.2f, 2.8f),
            box(fur, -3.2f, 0.8f, 1.5f, 3.2f, 6.5f, 6), box(white, -1.7f, 1, 6, 1.7f, 3.2f, 8),
            box(nose, -0.7f, 2.5f, 8, 0.7f, 3.4f, 8.3f), box(tongue, -0.6f, 0.2f, 7, 0.6f, 1, 8.2f),
            box(eye, -2.3f, 3.6f, 6, -1.2f, 4.9f, 6.2f), box(eye, 1.2f, 3.6f, 6, 2.3f, 4.9f, 6.2f),
            box(white, -2.1f, 4.4f, 6.2f, -1.6f, 4.8f, 6.3f), box(white, 1.4f, 4.4f, 6.2f, 1.9f, 4.8f, 6.3f),
            box(dark, -4.6f, 1.8f, 2.6f, -3.2f, 6.2f, 4.6f), box(dark, 3.2f, 1.8f, 2.6f, 4.6f, 6.2f, 4.6f),
            box(white, -2.6f, -4.6f, 0, -0.9f, -3, 1.9f), box(white, 0.9f, -4.6f, 0, 2.6f, -3, 1.9f),
            box(white, -2.6f, -4.6f, -4.2f, -0.9f, -3, -2.3f), box(white, 0.9f, -4.6f, -4.2f, 2.6f, -3, -2.3f),
            new Box(TAIL, dark, -0.8f, 0.5f, -7, 0.8f, 2, -4.5f), new Box(TAIL, white, -0.8f, 1.6f, -8, 0.8f, 3, -6.6f),
            new Box(WING_L, white, 2.8f, 0.6f, -2.5f, 7.4f, 1.2f, 0.5f), new Box(WING_R, white, -7.4f, 0.6f, -2.5f, -2.8f, 1.2f, 0.5f) };
    }

    private static Box[] bird() {
        int blue = 0x3BA7F0, deep = 0x1F6FC4, belly = 0xF7F3E8, beak = 0xFFB020, eye = 0x101820;
        return new Box[] {
            box(blue, -2.5f, -2.5f, -3, 2.5f, 2.5f, 2.5f), box(belly, -1.8f, -2.7f, -1.5f, 1.8f, 0, 2.8f),
            box(blue, -2.2f, 1.5f, 1, 2.2f, 5.2f, 5), box(beak, -0.9f, 2.2f, 5, 0.9f, 3.4f, 6.8f),
            box(eye, -1.9f, 3.2f, 5, -0.9f, 4.3f, 5.2f), box(eye, 0.9f, 3.2f, 5, 1.9f, 4.3f, 5.2f),
            box(deep, -0.6f, 5.2f, 1.8f, 0.6f, 7, 3.4f),
            box(beak, -1.5f, -4, -0.5f, -0.7f, -2.5f, 0.5f), box(beak, 0.7f, -4, -0.5f, 1.5f, -2.5f, 0.5f),
            new Box(TAIL, deep, -1.5f, -0.5f, -7, 1.5f, 0.5f, -3),
            new Box(WING_L, deep, 2.5f, 0.2f, -2, 8, 1, 1.5f), new Box(WING_R, deep, -8, 0.2f, -2, -2.5f, 1, 1.5f) };
    }

    static final class Face {
        final float[] v = new float[12];
        int color;
        double far;
    }

    private static boolean broken;
    private static Object world;
    private static double px, py, pz, ax, ay, az;
    private static float yaw, moving;
    private static long last;

    static void draw(class_4597 consumers, class_4587.class_4665 entry, class_243 camera) {
        GuiSwitch mod = GuiSwitch.instance;
        if (broken || mod == null || consumers == null) return;
        int kind = Math.floorMod(mod.number("pet", 1), KINDS.length);
        class_310 mc = class_310.method_1551();
        class_746 p = mc.field_1724;
        if (kind == 0 || p == null || mc.field_1687 == null) return;
        try {
            long nano = System.nanoTime();
            float dt = Math.min(0.1f, (nano - last) / 1e9f);
            last = nano;
            boolean fresh = mc.field_1687 != world;
            world = mc.field_1687;

            // orang pertama: jangkar = kamera (mulus); orang ketiga: jangkar mengejar kepala pemain
            double ex = p.method_23317(), ey = p.method_23320(), ez = p.method_23321();
            double away = square(camera.field_1352 - ex) + square(camera.field_1351 - ey) + square(camera.field_1350 - ez);
            boolean first = away < 1.2;
            if (first) {
                ax = camera.field_1352;
                ay = camera.field_1351;
                az = camera.field_1350;
            } else if (fresh || square(ex - ax) + square(ez - az) > 64) {
                ax = ex;
                ay = ey;
                az = ez;
            } else {
                float k = Ui.approach(0, 1, dt, 14);
                ax += (ex - ax) * k;
                ay += (ey - ay) * k;
                az += (ez - az) * k;
            }

            double look = Math.toRadians(p.method_36454());
            double side = mod.number("pet.side", 0) == 1 ? -1 : 1; // 1 = kanan pemain
            double fx = -Math.sin(look), fz = Math.cos(look), rx = -Math.cos(look), rz = -Math.sin(look);
            double forward = first ? 1.55 : 0.5, right = (first ? 0.95 : 0.9) * side, down = first ? 0.42 : 0.15;
            double tx = fx * forward + rx * right, ty = -down, tz = fz * forward + rz * right;
            double lag = square(tx - px) + square(tz - pz);
            if (fresh) {
                px = tx;
                py = ty;
                pz = tz;
            } else {
                float k = Ui.approach(0, 1, dt, 5);
                px += (tx - px) * k;
                py += (ty - py) * k;
                pz += (tz - pz) * k;
            }
            double speed = mod.island.speed;
            moving = Ui.approach(moving, speed > 1 || lag > 0.4 ? 1 : 0, dt, 6);
            // diam: menoleh ke pemain; bergerak: menghadap ke depan
            float wanted = p.method_36454() + (float) ((1 - moving) * 150 * side);
            float turn = ((wanted - yaw) % 360 + 540) % 360 - 180;
            yaw = fresh ? wanted : yaw + turn * Ui.approach(0, 1, dt, 7);

            double time = System.currentTimeMillis() % 1_000_000L / 1000.0;
            double bob = Math.sin(time * 2.6) * 0.05;
            float flap = (float) Math.sin(time * (kind == 3 ? 15 : 9) * (1 + moving * 0.5)) * (kind == 3 ? 0.75f : 0.55f);
            float wag = (float) Math.sin(time * (kind == 2 ? 11 : 3.5)) * 0.4f;
            float unit = Math.max(50, Math.min(200, mod.number("pet.size", 100))) / 100f * (first ? 0.022f : 0.03f);

            List<Face> faces = new ArrayList<>();
            double ox = ax + px - camera.field_1352, oy = ay + py + bob - camera.field_1351, oz = az + pz - camera.field_1350;
            double turnBy = Math.toRadians(yaw), sin = Math.sin(turnBy), cos = Math.cos(turnBy);
            for (Box b : MODELS[kind]) cube(faces, b, flap, wag, unit, ox, oy, oz, sin, cos);
            faces.sort((a, b) -> Double.compare(b.far, a.far));
            class_4588 out = Compat.buffer(consumers, Compat.quads());
            emit(out, entry, faces);
        } catch (Throwable t) {
            broken = true;
            System.err.println("[GuiSwitch] Pet disabled after an error: " + t);
        }
    }

    static void emit(class_4588 out, class_4587.class_4665 entry, List<Face> faces) {
        for (Face f : faces) {
            for (int i = 0; i < 4; i++) {
                out.method_56824(entry, f.v[i * 3], f.v[i * 3 + 1], f.v[i * 3 + 2]).method_39415(f.color);
            }
        }
    }

    private static double square(double v) {
        return v * v;
    }

    // sudut: bit 0 = x, bit 1 = y, bit 2 = z
    private static final int[][] SIDES = { { 0, 1, 5, 4 }, { 2, 6, 7, 3 }, { 0, 2, 3, 1 }, { 4, 5, 7, 6 }, { 0, 4, 6, 2 }, { 1, 3, 7, 5 } };
    // bawah, atas, belakang, depan, dua samping
    private static final float[] SHADE = { 0.62f, 1f, 0.8f, 0.92f, 0.74f, 0.74f };

    private static void cube(List<Face> faces, Box box, float flap, float wag, float unit,
            double ox, double oy, double oz, double sin, double cos) {
        double[][] c = new double[8][3];
        for (int i = 0; i < 8; i++) {
            double x = box.b[(i & 1) == 0 ? 0 : 3], y = box.b[(i & 2) == 0 ? 1 : 4], z = box.b[(i & 4) == 0 ? 2 : 5];
            if (box.part == WING_L || box.part == WING_R) { // berputar di pangkal sayap
                double hinge = box.part == WING_L ? box.b[0] : box.b[3];
                double a = box.part == WING_L ? flap : -flap, dx = x - hinge, dy = y - box.b[1];
                x = hinge + dx * Math.cos(a) - dy * Math.sin(a);
                y = box.b[1] + dx * Math.sin(a) + dy * Math.cos(a);
            } else if (box.part == TAIL) { // ekor mengibas ke samping
                double dz = z + 4;
                x += -dz * Math.sin(wag);
            }
            x *= unit;
            y *= unit;
            z *= unit;
            // yaw Minecraft: 0 = +z
            c[i][0] = ox + x * cos - z * sin;
            c[i][1] = oy + y;
            c[i][2] = oz + x * sin + z * cos;
        }
        faces(faces, c, box.color);
    }

    /** Sisi balok dari delapan sudut relatif kamera (bit 0 = x, 1 = y, 2 = z). */
    static void faces(List<Face> faces, double[][] c, int color) {
        double mx = 0, my = 0, mz = 0;
        for (double[] p : c) {
            mx += p[0] / 8;
            my += p[1] / 8;
            mz += p[2] / 8;
        }
        for (int s = 0; s < 6; s++) {
            int[] q = SIDES[s];
            double cx = 0, cy = 0, cz = 0;
            for (int i : q) {
                cx += c[i][0] / 4;
                cy += c[i][1] / 4;
                cz += c[i][2] / 4;
            }
            // sisi yang membelakangi kamera (di titik asal) tidak digambar
            if ((cx - mx) * cx + (cy - my) * cy + (cz - mz) * cz >= 0) continue;
            Face f = new Face();
            for (int i = 0; i < 4; i++) {
                f.v[i * 3] = (float) c[q[i]][0];
                f.v[i * 3 + 1] = (float) c[q[i]][1];
                f.v[i * 3 + 2] = (float) c[q[i]][2];
            }
            float k = SHADE[s];
            f.color = 0xFF000000 | Math.round((color >> 16 & 255) * k) << 16 | Math.round((color >> 8 & 255) * k) << 8
                    | Math.round((color & 255) * k);
            f.far = cx * cx + cy * cy + cz * cz;
            faces.add(f);
        }
    }
}

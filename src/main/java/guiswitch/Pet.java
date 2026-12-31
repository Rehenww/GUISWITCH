package guiswitch;

import java.util.*;
import net.minecraft.*;

/** Peliharaan kecil yang melayang di samping pemain. Hanya tampilan di layar sendiri. */
final class Pet {
    private Pet() {}

    static final String[] KINDS = { "Off", "Cat", "Dog", "Bird" };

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
            double forward = first ? 1.7 : 0.5, right = (first ? 1.05 : 0.9) * side, down = first ? 0.48 : 0.15;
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
            // orang pertama: selalu menyerong ke pemain supaya wajahnya kelihatan
            float wanted = p.method_36454() + (float) ((first ? 155 - 35 * moving : 150 * (1 - moving)) * side);
            float turn = ((wanted - yaw) % 360 + 540) % 360 - 180;
            yaw = fresh ? wanted : yaw + turn * Ui.approach(0, 1, dt, 7);

            double time = System.currentTimeMillis() % 1_000_000L / 1000.0;
            double bob = Math.sin(time * 2.6) * 0.05;
            double flap = 0.15 + Math.sin(time * (kind == 3 ? 15 : 9) * (1 + moving * 0.5)) * (kind == 3 ? 0.75 : 0.55);
            double wag = Math.sin(time * (kind == 2 ? 4.5 : 2.4));
            double unit = Math.max(50, Math.min(200, mod.number("pet.size", 100))) / 100.0 * (first ? 0.022 : 0.03);

            double ox = ax + px - camera.field_1352, oy = ay + py + bob - camera.field_1351, oz = az + pz - camera.field_1350;
            List<Mesh.Done> done = new ArrayList<>();
            Models.pet(kind, flap, wag, time % 3.7 < 0.14, time).bake(done, unit, Math.toRadians(yaw), ox, oy, oz);
            paint(Compat.buffer(consumers, Compat.quads()), entry, done);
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

    /** Dari yang terjauh, dengan warna per sudut. */
    static void paint(class_4588 out, class_4587.class_4665 entry, List<Mesh.Done> faces) {
        faces.sort((a, b) -> Double.compare(b.far, a.far));
        for (Mesh.Done f : faces) {
            for (int i = 0; i < 4; i++) {
                out.method_56824(entry, f.v[i * 3], f.v[i * 3 + 1], f.v[i * 3 + 2]).method_39415(f.color[i]);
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

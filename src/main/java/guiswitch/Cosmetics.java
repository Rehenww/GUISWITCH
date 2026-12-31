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

            double headTurn = Math.toRadians(turn(headWas, head, k)), nod = Math.toRadians(pitchWas + (pitch - pitchWas) * k);
            double time = System.currentTimeMillis() % 1_000_000L / 1000.0, unit = 0.9375 / 16;
            List<Mesh.Done> done = new ArrayList<>();
            if (hat != 0) {
                Mesh top = new Mesh().push(0, 0, 0, nod, 0, 0);
                Models.hat(top, hat, time);
                top.bake(done, unit, headTurn, ox, oy, oz);
            }
            if (wing != 0 && p.method_31548().method_5438(38).method_7909() != class_1802.field_8833) {
                double bodyTurn = Math.toRadians(turn(bodyWas, body, k)), bend = eye < 1.45 ? 0.5 : 0;
                double pace = Math.hypot(is[0] - was[0], is[2] - was[2]) > 0.05 ? 7 : 2.4;
                double flap = 0.45 + 0.28 * Math.sin(time * pace);
                Mesh back = new Mesh().push(0, 0, 0, bend, 0, 0);
                Models.wings(back, wing, flap);
                back.bake(done, unit, bodyTurn, ox, oy, oz);
            }
            Pet.paint(Compat.buffer(consumers, Compat.quads()), entry, done);
        } catch (Throwable t) {
            broken = true;
            System.err.println("[GuiSwitch] Cosmetics disabled after an error: " + t);
        }
    }
}

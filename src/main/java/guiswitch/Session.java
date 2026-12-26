package guiswitch;

import net.minecraft.*;

/** Hitungan sesi ini: blok dihancurkan, musuh dikalahkan, kematian, jarak. Perkiraan dari sisi klien. */
final class Session {
    private Session() {}

    static long startedAt = System.currentTimeMillis();
    static int blocks, kills, deaths;
    static double distance;

    private static Object world;
    private static class_2338 aimed;
    private static class_1309 struck;
    private static int struckAge;
    private static boolean dead;
    private static double x, y, z;

    static void tick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) return;
        if (mc.field_1687 != world) {
            // pindah dimensi tidak mengulang hitungan; keluar ke menu lalu masuk lagi juga tidak
            world = mc.field_1687;
            aimed = null;
            struck = null;
            x = p.method_23317();
            y = p.method_23318();
            z = p.method_23321();
        }
        double dx = p.method_23317() - x, dy = p.method_23318() - y, dz = p.method_23321() - z;
        x = p.method_23317();
        y = p.method_23318();
        z = p.method_23321();
        double step = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (step < 10) distance += step; // teleport tidak dihitung

        boolean down = p.method_6032() <= 0;
        if (down && !dead) deaths++;
        dead = down;

        boolean attacking = mc.field_1690.field_1886.method_1434() && mc.field_1755 == null;
        if (aimed != null && mc.field_1687.method_8320(aimed).method_26215()) {
            blocks++;
            aimed = null;
        }
        if (attacking && mc.field_1765 instanceof class_3965 && mc.field_1765.method_17783() == class_239.class_240.field_1332) {
            aimed = ((class_3965) mc.field_1765).method_17777();
        } else if (!attacking) {
            aimed = null;
        }

        if (attacking && mc.field_1692 instanceof class_1309) {
            struck = (class_1309) mc.field_1692;
            struckAge = 0;
        }
        if (struck != null) {
            if (struck.method_29504()) {
                kills++;
                struck = null;
            } else if (++struckAge > 60) {
                struck = null;
            }
        }
    }
}

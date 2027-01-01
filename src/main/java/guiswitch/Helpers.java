package guiswitch;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.*;

/** Bantuan kecil: lari otomatis dan tanda tempat mob bisa muncul. */
final class Helpers {
    private Helpers() {}

    private static final int REACH = 10, MOST = 250;
    private static List<int[]> dark = List.of();
    private static boolean held, broken;
    private static int ticks;

    static void tick(GuiSwitch mod, class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) {
            dark = List.of();
            return;
        }
        sprint(mod, mc);
        if (!mod.on("spawns") || broken) {
            dark = List.of();
            return;
        }
        if (++ticks % 10 != 0) return;
        try {
            dark = scan(mc, p);
        } catch (LinkageError | RuntimeException e) {
            broken = true;
            System.err.println("[GuiSwitch] Spawn overlay disabled: " + e);
        }
    }

    /**
     * Lari otomatis. Opsi game "Sprint: Toggle" membalik keadaan tiap kali ditekan, jadi tombol hanya
     * ditekan kalau belum aktif, dan saat berhenti ditekan sekali lagi kalau dilepas saja tidak cukup.
     */
    private static void sprint(GuiSwitch mod, class_310 mc) {
        class_304 key = mc.field_1690.field_1867;
        boolean run = mod.on("sprint.auto") && mc.field_1755 == null && mc.field_1690.field_1894.method_1434();
        if (run) {
            if (!key.method_1434()) {
                key.method_23481(true);
                held = true;
            }
        } else if (held && mc.field_1755 == null) {
            key.method_23481(false);
            if (key.method_1434()) key.method_23481(true);
            held = false;
        }
    }

    /** Lantai padat dengan dua ruang kosong di atasnya, cahaya blok 0, dan cukup gelap dari langit. */
    private static List<int[]> scan(class_310 mc, class_746 p) {
        class_638 world = mc.field_1687;
        class_2338 feet = p.method_24515();
        class_2338.class_2339 at = new class_2338.class_2339();
        List<int[]> out = new ArrayList<>();
        long time = Math.floorMod(world.method_8532(), 24000L);
        boolean night = time >= 13188 && time < 22812;
        for (int dx = -REACH; dx <= REACH; dx++) {
            for (int dz = -REACH; dz <= REACH; dz++) {
                for (int dy = -4; dy <= 3; dy++) {
                    int x = feet.method_10263() + dx, y = feet.method_10264() + dy, z = feet.method_10260() + dz;
                    at.method_10103(x, y, z);
                    if (!world.method_8320(at).method_26215() || world.method_8314(class_1944.field_9282, at) != 0) continue;
                    // siang hari di bawah langit terbuka mob tidak muncul
                    if (!night && world.method_8314(class_1944.field_9284, at) > 7) continue;
                    at.method_10103(x, y - 1, z);
                    class_2680 floor = world.method_8320(at);
                    if (floor.method_26215() || !floor.method_26227().method_15769() || !floor.method_26206(world, at, class_2350.field_11036)) continue;
                    at.method_10103(x, y + 1, z);
                    if (!world.method_8320(at).method_26215()) continue;
                    out.add(new int[] { x, y, z });
                }
            }
        }
        // kalau terlalu banyak, simpan yang terdekat supaya tidak cuma satu sisi
        if (out.size() > MOST) {
            out.sort(java.util.Comparator.comparingInt(b -> (b[0] - feet.method_10263()) * (b[0] - feet.method_10263())
                    + (b[2] - feet.method_10260()) * (b[2] - feet.method_10260())));
            return new ArrayList<>(out.subList(0, MOST));
        }
        return out;
    }

    /** Tanda silang merah di atas lantai. */
    static void draw(class_4597 consumers, class_4587.class_4665 entry, class_243 camera) {
        if (dark.isEmpty() || Cinema.active()) return;
        class_4588 out = Compat.buffer(consumers, Compat.lines());
        for (int[] b : dark) {
            float x = (float) (b[0] - camera.field_1352), y = (float) (b[1] + 0.02 - camera.field_1351),
                    z = (float) (b[2] - camera.field_1350);
            line(out, entry, x + 0.2f, y, z + 0.2f, x + 0.8f, z + 0.8f);
            line(out, entry, x + 0.8f, y, z + 0.2f, x + 0.2f, z + 0.8f);
        }
    }

    private static void line(class_4588 out, class_4587.class_4665 entry, float x, float y, float z, float x2, float z2) {
        float dx = x2 - x, dz = z2 - z, length = (float) Math.sqrt(dx * dx + dz * dz);
        for (int end = 0; end < 2; end++) {
            class_4588 v = out.method_56824(entry, end == 0 ? x : x2, y, end == 0 ? z : z2).method_39415(0xFFFF4444)
                    .method_60831(entry, dx / length, 0, dz / length);
            Compat.lineWidth(v);
        }
    }
}

package guiswitch;

import java.util.Arrays;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.*;

/** Minimap dan peta dunia: memindai chunk yang sudah dimuat klien, lalu menggambarnya sebagai tekstur. */
final class Maps {
    static final int[] SIZES = { 64, 84, 108 };
    static final String[] SIZE_NAMES = { "Small", "Medium", "Large" };
    static final double[] ZOOMS = { 0.5, 1, 2 };
    static final String[] ZOOM_NAMES = { "Far", "Normal", "Near" };
    static final int EMPTY = 0xD0101216;

    private static final int RADIUS = 7, PER_TICK = 3;
    private static final int[][] RING = ring();

    private static Atlas atlas;
    private static String where = "";
    private static int next, ticks;
    private static boolean broken;
    private static final Surface mini = new Surface("map_mini");

    private Maps() {}

    /** Urutan chunk dari yang terdekat. */
    private static int[][] ring() {
        int[][] out = new int[(RADIUS * 2 + 1) * (RADIUS * 2 + 1)][];
        int n = 0;
        for (int x = -RADIUS; x <= RADIUS; x++) for (int z = -RADIUS; z <= RADIUS; z++) out[n++] = new int[] { x, z };
        Arrays.sort(out, java.util.Comparator.comparingInt(c -> c[0] * c[0] + c[1] * c[1]));
        return out;
    }

    static void register() {
        try {
            ClientLifecycleEvents.CLIENT_STOPPING.register(client -> save());
        } catch (Throwable t) {
            System.err.println("[GuiSwitch] Map will only save while playing: " + t);
        }
    }

    static Atlas atlas() {
        return atlas;
    }

    static void save() {
        if (atlas != null) atlas.save();
    }

    static void tick(GuiSwitch mod, class_310 mc) {
        if (broken) return;
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) {
            save();
            atlas = null;
            where = "";
            return;
        }
        if (!mod.on("minimap") && !(mc.field_1755 instanceof MapScreen)) return;
        try {
            String dim = Waypoints.dimension(mc);
            String now = mod.waypoints.world(mc) + "/" + dim.replaceAll("[^\\p{L}\\p{N}]", "_");
            if (!now.equals(where)) {
                save();
                where = now;
                atlas = new Atlas(FabricLoader.getInstance().getConfigDir().resolve("guiswitch-map").resolve(now));
                next = 0;
            }
            int cx = (int) Math.floor(p.method_23317()) >> 4, cz = (int) Math.floor(p.method_23321()) >> 4;
            boolean cave = dim.equals("minecraft:the_nether");
            // chunk di sekitar kaki selalu segar, sisanya bergiliran
            scan(mc, p, cx, cz, cave);
            for (int n = 0; n < PER_TICK; n++) {
                int[] c = RING[next];
                next = (next + 1) % RING.length;
                scan(mc, p, cx + c[0], cz + c[1], cave);
            }
            if (++ticks % 600 == 0) save();
        } catch (LinkageError | RuntimeException e) {
            broken = true;
            System.err.println("[GuiSwitch] Map disabled: " + e);
        }
    }

    private static void scan(class_310 mc, class_746 p, int cx, int cz, boolean cave) {
        class_1937 world = mc.field_1687;
        if (!world.method_8393(cx, cz)) return;
        int[] colors = new int[256], north = new int[16];
        class_2338.class_2339 at = new class_2338.class_2339();
        int feet = (int) Math.floor(p.method_23318());
        boolean above = world.method_8393(cx, cz - 1);
        for (int x = 0; x < 16; x++) {
            north[x] = !cave && above ? world.method_8624(class_2902.class_2903.field_13202, cx * 16 + x, cz * 16 - 1) : Integer.MIN_VALUE;
        }
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                int bx = cx * 16 + x, bz = cz * 16 + z;
                int top = cave ? floor(world, at, bx, feet, bz) : world.method_8624(class_2902.class_2903.field_13202, bx, bz);
                int color = 0, y = top - 1;
                // blok tanpa warna peta (kaca, obor) dilewati ke bawahnya
                for (int down = 0; down < 6 && color == 0; down++, y--) {
                    at.method_10103(bx, y, bz);
                    color = world.method_8320(at).method_26205(world, at).field_16011;
                }
                if (color != 0) colors[z * 16 + x] = shade(color, north[x] == Integer.MIN_VALUE ? top : north[x], top);
                north[x] = cave ? Integer.MIN_VALUE : top;
            }
        }
        atlas.put(cx, cz, colors);
    }

    /** Di dimensi beratap (Nether): lantai pertama di bawah pemain, bukan atap bedrock. */
    private static int floor(class_1937 world, class_2338.class_2339 at, int x, int feet, int z) {
        boolean air = false;
        for (int y = feet + 3; y > feet - 40; y--) {
            at.method_10103(x, y, z);
            boolean empty = world.method_8320(at).method_26215();
            if (empty) air = true;
            else if (air) return y + 1;
        }
        return air ? feet - 40 : feet + 4; // tertutup batu: tampilkan batunya
    }

    /** Lebih tinggi dari tetangga utara lebih terang, lebih rendah lebih gelap. */
    static int shade(int rgb, int north, int here) {
        int k = here > north ? 255 : here == north ? 222 : 182;
        return 0xFF000000 | (rgb >> 16 & 255) * k / 255 << 16 | (rgb >> 8 & 255) * k / 255 << 8 | (rgb & 255) * k / 255;
    }

    // ---------- gambar ----------

    static int size(GuiSwitch mod) {
        return SIZES[Math.floorMod(mod.number("map.size", 1), SIZES.length)];
    }

    static double zoom(GuiSwitch mod) {
        return ZOOMS[Math.floorMod(mod.number("map.zoom", 1), ZOOMS.length)];
    }

    /** Elemen HUD "minimap". */
    static int[] draw(class_332 ctx, class_327 font, class_310 mc, GuiSwitch mod, int x, int y) {
        class_746 p = mc.field_1724;
        if (p == null || broken) return null;
        int size = size(mod);
        boolean round = !mod.on("map.square"), turn = mod.on("map.rotate"), coords = mod.on("map.coords");
        double scale = zoom(mod), px = p.method_23317(), pz = p.method_23321();
        double angle = turn ? Math.toRadians(p.method_36454() + 180) : 0;
        int cx = x + size / 2, cy = y + size / 2;
        frame(ctx, x, y, size, round);
        if (atlas != null) {
            mini.show(ctx, mc, x, y, size, size, atlas, px, pz, scale, angle, round);
        }
        float limit = size / 2f - 3;
        if (mod.on("map.entities")) entities(ctx, mc, p, cx, cy, scale, angle, limit, round);
        waypoints(ctx, mc, mod, p, cx, cy, scale, angle, limit, limit, round);
        arrow(ctx, cx, cy, turn ? 180 : p.method_36454());
        double[] n = Atlas.project(0, -1, limit - 3, angle); // huruf N selalu menunjuk utara
        double k = round ? 1 : 1 / Math.max(Math.abs(n[0]), Math.abs(n[1])) * (limit - 3);
        GuiSwitch.draw(ctx, font, "N", cx + (int) Math.round(n[0] * k) - 2, cy + (int) Math.round(n[1] * k) - 4, GuiSwitch.WHITE);
        if (!coords) return new int[] { size, size };
        String text = (int) Math.floor(px) + ", " + (int) Math.floor(p.method_23318()) + ", " + (int) Math.floor(pz);
        int w = font.method_1727(text) + 8;
        GuiSwitch.box(ctx, cx - w / 2, y + size + 3, w, 13, 6, 1);
        GuiSwitch.draw(ctx, font, text, cx - w / 2 + 4, y + size + 5, GuiSwitch.WHITE);
        return new int[] { size, size + 16 };
    }

    private static void frame(class_332 ctx, int x, int y, int size, boolean round) {
        int edge = Ui.alpha(Theme.accent(), GuiSwitch.fade());
        if (round) {
            Ui.round(ctx, x - 2, y - 2, size + 4, size + 4, size / 2 + 2, edge);
            Ui.round(ctx, x, y, size, size, size / 2, EMPTY);
        } else {
            ctx.method_25294(x - 2, y - 2, x + size + 2, y + size + 2, edge);
            ctx.method_25294(x, y, x + size, y + size, 0xFF101216);
        }
    }

    private static void entities(class_332 ctx, class_310 mc, class_746 p, int cx, int cy, double scale, double angle,
            float limit, boolean round) {
        int shown = 0;
        for (class_1297 e : mc.field_1687.method_18112()) {
            if ((Object) e == p || !e.method_5805() || Math.abs(e.method_23318() - p.method_23318()) > 24) continue;
            int color;
            if (e instanceof class_1569) color = 0xFFFF4D4D;
            else if (e instanceof class_1657) color = 0xFFFFFFFF;
            else if (e instanceof class_1429) color = 0xFF6EE787;
            else continue;
            double[] at = Atlas.project(e.method_23317() - p.method_23317(), e.method_23321() - p.method_23321(), scale, angle);
            if (round ? Math.hypot(at[0], at[1]) > limit : Math.max(Math.abs(at[0]), Math.abs(at[1])) > limit) continue;
            dot(ctx, cx + (int) Math.round(at[0]), cy + (int) Math.round(at[1]), color);
            if (++shown >= 40) break;
        }
    }

    static void dot(class_332 ctx, int x, int y, int color) {
        ctx.method_25294(x - 2, y - 2, x + 2, y + 2, 0xC0000000);
        ctx.method_25294(x - 1, y - 1, x + 1, y + 1, color);
    }

    /** Waypoint di peta; yang di luar tepi ditempel ke tepi supaya arahnya kelihatan. */
    static void waypoints(class_332 ctx, class_310 mc, GuiSwitch mod, class_746 p, int cx, int cy, double scale,
            double angle, double halfW, double halfH, boolean round) {
        if (!mod.on("map.waypoints")) return;
        waypoints(ctx, mc, mod, p.method_23317(), p.method_23321(), cx, cy, scale, angle, halfW, halfH, round);
    }

    static void waypoints(class_332 ctx, class_310 mc, GuiSwitch mod, double fromX, double fromZ, int cx, int cy,
            double scale, double angle, double halfW, double halfH, boolean round) {
        String dim = Waypoints.dimension(mc);
        for (Waypoints.Point w : mod.waypoints.all()) {
            if (!w.dim.equals(dim)) continue;
            double[] at = Atlas.project(w.x + 0.5 - fromX, w.z + 0.5 - fromZ, scale, angle);
            double over = round ? Math.hypot(at[0], at[1]) / halfW
                    : Math.max(Math.abs(at[0]) / halfW, Math.abs(at[1]) / halfH);
            if (over > 1) {
                at[0] /= over;
                at[1] /= over;
            }
            int x = cx + (int) Math.round(at[0]), y = cy + (int) Math.round(at[1]);
            for (int i = -3; i <= 3; i++) {
                int half = 3 - Math.abs(i);
                ctx.method_25294(x - half, y + i, x + half + 1, y + i + 1, Waypoints.tint(w));
            }
        }
    }

    /** Panah pemain; yaw 180 menunjuk ke atas (utara). */
    static void arrow(class_332 ctx, int cx, int cy, float yaw) {
        double a = Math.toRadians(yaw), fx = -Math.sin(a), fz = Math.cos(a);
        for (int pass = 0; pass < 2; pass++) {
            for (int y = -7; y <= 7; y++) {
                for (int x = -7; x <= 7; x++) {
                    double along = x * fx + y * fz, side = Math.abs(x * fz - y * fx);
                    double grow = pass == 0 ? 1 : 0;
                    if (along <= 5 + grow && along >= -4 - grow && side <= (5 - along) * 0.45 + grow
                            && (along > -2 - grow || side >= -2 - along - grow)) {
                        ctx.method_25294(cx + x, cy + y, cx + x + 1, cy + y + 1, pass == 0 ? 0xE0000000 : 0xFFFFFFFF);
                    }
                }
            }
        }
    }

    /** Satu tekstur dinamis; digambar ulang hanya kalau pandangannya berubah. */
    static final class Surface {
        private final String name;
        private class_1043 texture;
        private class_2960 id;
        private int[] pixels;
        private int width, height;
        private long key, at;

        Surface(String name) {
            this.name = name;
        }

        void show(class_332 ctx, class_310 mc, int x, int y, int w, int h, Atlas source, double cx, double cz, double scale,
                double angle, boolean round) {
            boolean fresh = texture == null || width != w || height != h;
            if (fresh) {
                close(mc);
                width = w;
                height = h;
                pixels = new int[w * h];
                id = class_2960.method_60655("guiswitch", name);
                texture = Compat.texture(name, w, h);
                mc.method_1531().method_4616(id, texture);
            }
            long view = Arrays.hashCode(new double[] { Math.floor(cx * scale), Math.floor(cz * scale), scale,
                    Math.round(angle * 40), round ? 1 : 0, System.identityHashCode(source) });
            long ms = System.currentTimeMillis();
            // bergerak: paling cepat tiap 50 ms; diam: segarkan tiap setengah detik
            if (fresh || view != key && ms - at >= 50 || ms - at >= 500) {
                key = view;
                at = ms;
                source.render(pixels, w, h, cx, cz, scale, angle, round, 0xFF101216);
                Compat.upload(texture, pixels, w, h);
            }
            Compat.image(ctx, id, x, y, w, h);
        }

        void close(class_310 mc) {
            if (texture != null) mc.method_1531().method_4615(id);
            texture = null;
        }
    }
}

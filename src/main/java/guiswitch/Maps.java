package guiswitch;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.*;

/** Minimap dan peta dunia: memindai chunk yang sudah dimuat klien, lalu menggambarnya sebagai tekstur. */
final class Maps {
    static final int[] SIZES = { 64, 84, 108, 140 };
    static final String[] SIZE_NAMES = { "Small", "Medium", "Large", "Huge" };
    static final double[] ZOOMS = { 0.5, 1, 2, 0.25 };
    static final String[] ZOOM_NAMES = { "Far", "Normal", "Near", "Wide" };
    static final int EMPTY = 0xFF14171F;

    private static final int RADIUS = 12, PER_TICK = 4, MARGIN = 4;
    private static final int[][] RING = ring();

    private static Atlas atlas;
    private static String where = "";
    private static int next, ticks;
    private static boolean broken;
    static final String[] CAVE_NAMES = { "Auto", "Off", "Always" };
    private static final int SOLID = 0xFF2B2D35, PIT = 0xFF08090C;
    private static boolean under;
    private static int doubt, band = Integer.MIN_VALUE;

    /** true kalau peta yang sedang direkam adalah peta goa. */
    static boolean caving() {
        return under;
    }

    /** Di bawah tanah: kepala tanpa cahaya langit dan jauh di bawah permukaan; ditahan sebentar supaya tidak kedip. */
    private static void detect(GuiSwitch mod, class_310 mc, class_746 p, String dim) {
        int mode = Math.floorMod(mod.number("map.cave", 0), CAVE_NAMES.length);
        boolean roofless = !dim.equals("minecraft:the_nether") && !dim.equals("minecraft:the_end");
        int x = (int) Math.floor(p.method_23317()), feet = (int) Math.floor(p.method_23318()), z = (int) Math.floor(p.method_23321());
        if (mode != 0 || !roofless) {
            under = mode == 2 && roofless;
            doubt = 0;
        } else {
            boolean deep = mc.field_1687.method_8314(class_1944.field_9284, new class_2338(x, feet + 1, z)) == 0
                    && feet < mc.field_1687.method_8624(class_2902.class_2903.field_13202, x, z) - 4;
            doubt = deep == under ? 0 : doubt + 1;
            if (doubt > 30) {
                under = deep;
                doubt = 0;
            }
        }
        // lapisan setinggi 16 blok; baru pindah setelah jelas keluar dari lapisan lama
        if (!under) band = Integer.MIN_VALUE;
        else if (band == Integer.MIN_VALUE || feet < band * 16 - 4 || feet > band * 16 + 19) band = Math.floorDiv(feet, 16);
    }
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

    /** Folder peta satu dimensi di dunia ini. */
    static java.nio.file.Path folder(GuiSwitch mod, class_310 mc, String dim) {
        return FabricLoader.getInstance().getConfigDir().resolve("guiswitch-map")
                .resolve(mod.waypoints.world(mc) + "/" + dim.replaceAll("[^\\p{L}\\p{N}]", "_"));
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
            detect(mod, mc, p, dim);
            String now = mod.waypoints.world(mc) + "/" + dim.replaceAll("[^\\p{L}\\p{N}]", "_") + (under ? "_cave" + band : "");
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
                // sejauh jarak pandang saja; lebih jauh belum dikirim ke klien
                int far = Math.max(4, Math.min(RADIUS, mc.field_1690.method_38521()));
                next = c[0] * c[0] + c[1] * c[1] > far * far ? 0 : (next + 1) % RING.length;
                scan(mc, p, cx + c[0], cz + c[1], cave);
            }
            if (++ticks % 600 == 0) save();
        } catch (LinkageError | RuntimeException e) {
            broken = true;
            System.err.println("[GuiSwitch] Map disabled: " + e);
        }
    }

    private static void scan(class_310 mc, class_746 p, int cx, int cz, boolean cave) {
        class_638 world = mc.field_1687;
        if (!world.method_8393(cx, cz)) return;
        if (under) {
            scanCave(world, p, cx, cz);
            return;
        }
        int[] colors = new int[256], north = new int[16];
        class_2338.class_2339 at = new class_2338.class_2339();
        int feet = (int) Math.floor(p.method_23318());
        boolean above = !cave && world.method_8393(cx, cz - 1), left = !cave && world.method_8393(cx - 1, cz);
        for (int x = 0; x < 16; x++) {
            north[x] = above ? world.method_8624(class_2902.class_2903.field_13202, cx * 16 + x, cz * 16 - 1) : Integer.MIN_VALUE;
        }
        for (int z = 0; z < 16; z++) {
            int west = left ? world.method_8624(class_2902.class_2903.field_13202, cx * 16 - 1, cz * 16 + z) : Integer.MIN_VALUE;
            for (int x = 0; x < 16; x++) {
                int bx = cx * 16 + x, bz = cz * 16 + z;
                int top = cave ? floor(world, at, bx, feet, bz) : world.method_8624(class_2902.class_2903.field_13202, bx, bz);
                int color = 0, y = top - 1;
                boolean wet = false;
                // blok tanpa warna peta (kaca, obor) dilewati ke bawahnya
                for (int down = 0; down < 6 && color == 0; down++, y--) {
                    at.method_10103(bx, y, bz);
                    class_2680 state = world.method_8320(at);
                    color = state.method_26205(world, at).field_16011;
                    wet = !state.method_26227().method_15769();
                }
                if (color != 0) {
                    // chunk tetangga yang belum dikirim terbaca sebagai dasar dunia; jangan dianggap tebing
                    int h = top, n = north[x] == Integer.MIN_VALUE || top - north[x] > 48 ? top : north[x],
                            w = west == Integer.MIN_VALUE || top - west > 48 ? top : west;
                    double grain = 0.07;
                    if (wet && color == 0x4040FF) {
                        int tint = class_1163.method_4961(world, at), depth = 0, under = 0x8C7E62;
                        for (int dy = y; dy > y - 14; dy--, depth++) {
                            at.method_10103(bx, dy, bz);
                            class_2680 below = world.method_8320(at);
                            if (below.method_26227().method_15769()) {
                                int bed = below.method_26205(world, at).field_16011;
                                if (bed != 0) under = bed;
                                break;
                            }
                        }
                        colors[z * 16 + x] = MapArt.terrain(MapArt.water(under, tint, depth), 64, 64, 64, bx, bz, 0.03);
                    } else {
                        if (color == 0x7FB238) {
                            color = Mesh.shade(class_1163.method_4962(world, at), 0.86) & 0xFFFFFF;
                        } else if (color == 0x007C00) { // daun dan tanaman, dibuat lebih pekat dan berbintik
                            color = Mesh.shade(class_1163.method_4966(world, at), 0.66) & 0xFFFFFF;
                            grain = 0.3;
                        }
                        colors[z * 16 + x] = MapArt.terrain(color, h, n, w, bx, bz, grain);
                    }
                }
                north[x] = cave ? Integer.MIN_VALUE : top;
                west = cave ? Integer.MIN_VALUE : top;
            }
        }
        atlas.put(cx, cz, colors);
    }

    /** Irisan goa setinggi pemain: lantai berwarna, batu pejal abu gelap, jurang hitam. */
    private static void scanCave(class_638 world, class_746 p, int cx, int cz) {
        int[] colors = new int[256];
        class_2338.class_2339 at = new class_2338.class_2339();
        int feet = (int) Math.floor(p.method_23318());
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                int bx = cx * 16 + x, bz = cz * 16 + z, color = SOLID;
                boolean air = false;
                for (int y = feet + 2; y >= feet - 10; y--) {
                    at.method_10103(bx, y, bz);
                    class_2680 state = world.method_8320(at);
                    boolean wet = !state.method_26227().method_15769();
                    if (state.method_26215()) {
                        air = true;
                        color = PIT;
                        continue;
                    }
                    // lava dan air di dinding atau lantai selalu ditampilkan
                    if (!air && !wet) continue;
                    int map = state.method_26205(world, at).field_16011;
                    if (map == 0) continue;
                    color = MapArt.terrain(map == 0x4040FF ? 0x3B6FD0 : map, 64 + Math.max(-8, y + 1 - feet) * 2, 64, 64, bx, bz, 0.08);
                    break;
                }
                colors[z * 16 + x] = color;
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
        if (atlas != null) {
            int side = (size + MARGIN * 2) * 2, accent = Theme.accent(); // dua kali lebih rapat supaya halus
            Compat.push(ctx);
            Compat.translate(ctx, x - MARGIN, y - MARGIN);
            Compat.scale(ctx, 0.5f, 0.5f);
            mini.show(ctx, mc, 0, 0, side, side, atlas, px, pz, scale * 2, angle, (round ? 1 : 2) * 31L + accent,
                    pixels -> MapArt.frame(pixels, side, MARGIN * 2, round, accent));
            Compat.pop(ctx);
        }
        float limit = size / 2f - 5;
        if (mod.on("map.entities")) entities(ctx, mc, p, cx, cy, scale, angle, limit, round, 8, false);
        waypoints(ctx, mc, mod, p, cx, cy, scale, angle, limit, limit, round);
        arrow(ctx, cx, cy, turn ? 180 : p.method_36454());
        String[] letters = { "N", "E", "S", "W" };
        for (int i = 0; i < 4; i++) {
            double[] d = Atlas.project(i == 1 ? 1 : i == 3 ? -1 : 0, i == 0 ? -1 : i == 2 ? 1 : 0, 1, angle);
            double reach = size / 2.0 + 1, k = round ? reach : reach / Math.max(Math.abs(d[0]), Math.abs(d[1]));
            int lx = cx + (int) Math.round(d[0] * k), ly = cy + (int) Math.round(d[1] * k);
            Ui.smooth(ctx, lx - 5, ly - 5, 11, 11, 5, i == 0 ? 0xFFE0394B : 0xF00C0E14);
            ctx.method_27535(font, class_2561.method_43470(letters[i]), lx - 2, ly - 3, 0xFFFFFFFF);
        }
        if (!coords) return new int[] { size, size };
        String at = (int) Math.floor(px) + "  " + (int) Math.floor(p.method_23318()) + "  " + (int) Math.floor(pz);
        String biome = GuiSwitch.biomeName(mc, p);
        int lines = biome == null ? 1 : 2;
        int w = Math.max(font.method_1727(at), biome == null ? 0 : font.method_1727(biome)) + 12, h = 4 + lines * 10;
        int left = Math.max(1, Math.min(cx - w / 2, ctx.method_51421() - w - 1));
        GuiSwitch.box(ctx, left, y + size + 8, w, h, 6, 1);
        GuiSwitch.draw(ctx, font, at, left + (w - font.method_1727(at)) / 2, y + size + 11, GuiSwitch.WHITE);
        if (biome != null) GuiSwitch.draw(ctx, font, biome, left + (w - font.method_1727(biome)) / 2, y + size + 21, 0xFFA8B3C7);
        return new int[] { size, size + 8 + h };
    }

    /**
     * Mob dan pemain di peta: kepala asli dari game, titik warna untuk yang tidak punya gambar.
     * {@code head} = ukuran kepala, {@code names} = tulis nama di bawahnya.
     */
    static void entities(class_332 ctx, class_310 mc, class_746 p, int cx, int cy, double scale, double angle,
            float limit, boolean round, int head, boolean names) {
        GuiSwitch mod = GuiSwitch.instance;
        boolean faces = mod.on("map.heads");
        List<int[]> taken = new ArrayList<>();
        int shown = 0;
        for (class_1297 e : mc.field_1687.method_18112()) {
            if ((Object) e == p || !e.method_5805() || Math.abs(e.method_23318() - p.method_23318()) > 24) continue;
            int color;
            if (e instanceof class_1569) color = 0xFFFF4D4D;
            else if (e instanceof class_1657) color = 0xFFFFFFFF;
            else if (e instanceof class_1429) color = 0xFF6EE787;
            else if (e instanceof class_1308) color = 0xFF6CC8FF;
            else continue;
            double[] at = Atlas.project(e.method_23317() - p.method_23317(), e.method_23321() - p.method_23321(), scale, angle);
            if (round ? Math.hypot(at[0], at[1]) > limit : Math.max(Math.abs(at[0]), Math.abs(at[1])) > limit) continue;
            int x = cx + (int) Math.round(at[0]), y = cy + (int) Math.round(at[1]);
            if (faces && MobFaces.has(e)) MobFaces.draw(ctx, e, x, y, head, color);
            else dot(ctx, x, y, color);
            if (names) label(ctx, mc, e.method_5477().getString(), x, y + head / 2 + 3, color, taken);
            if (++shown >= 60) break;
        }
    }

    /** Nama kecil di bawah ikon; dilewati kalau menimpa nama lain. */
    private static void label(class_332 ctx, class_310 mc, String name, int cx, int y, int color, List<int[]> taken) {
        int w = (int) Math.ceil(mc.field_1772.method_1727(name) * 0.75f) + 6;
        int[] box = { cx - w / 2, y, cx - w / 2 + w, y + 9 };
        for (int[] other : taken) {
            if (box[0] < other[2] && box[2] > other[0] && box[1] < other[3] && box[3] > other[1]) return;
        }
        taken.add(box);
        Ui.smooth(ctx, box[0], box[1], w, 9, 4, 0xC012141C);
        Ui.text(ctx, mc.field_1772, name, box[0] + 3, box[1] + 1.5f, 0.75f, color);
    }

    /** Titik bulat halus bergaris tepi gelap. */
    static void dot(class_332 ctx, int x, int y, int color) {
        Ui.smooth(ctx, x - 3, y - 3, 6, 6, 3, 0xE00C0E14);
        Ui.smooth(ctx, x - 2, y - 2, 4, 4, 2, color);
    }

    /** Penanda waypoint: kepala bulat dengan ujung runcing di titiknya. */
    static void pin(class_332 ctx, int x, int y, int color) {
        Compat.push(ctx);
        Compat.translate(ctx, x, y);
        Compat.scale(ctx, 0.5f, 0.5f);
        for (int pass = 0; pass < 2; pass++) {
            int c = pass == 0 ? 0xF00C0E14 : color, grow = pass == 0 ? 2 : 0;
            Ui.round(ctx, -7 - grow, -19 - grow, 14 + grow * 2, 14 + grow * 2, 7 + grow, c);
            for (int i = 0; i < 6 + grow; i++) {
                int half = Math.max(0, 5 + grow - i);
                ctx.method_25294(-half, -7 + i, half + 1, -6 + i, c);
            }
        }
        Ui.round(ctx, -3, -15, 6, 6, 3, 0xFFFFFFFF);
        Compat.pop(ctx);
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
            pin(ctx, cx + (int) Math.round(at[0]), cy + (int) Math.round(at[1]), Waypoints.tint(w));
        }
    }

    /** Panah pemain; yaw 180 menunjuk ke atas (utara). Digambar dua kali lebih rapat. */
    static void arrow(class_332 ctx, int cx, int cy, float yaw) {
        double a = Math.toRadians(yaw), fx = -Math.sin(a), fz = Math.cos(a);
        Compat.push(ctx);
        Compat.translate(ctx, cx, cy);
        Compat.scale(ctx, 0.5f, 0.5f);
        for (int pass = 0; pass < 2; pass++) {
            double grow = pass == 0 ? 2.2 : 0;
            int color = pass == 0 ? 0xF00C0E14 : 0xFFFFFFFF;
            for (int y = -14; y <= 14; y++) {
                int from = 99;
                for (int x = -14; x <= 15; x++) {
                    double along = x * fx + y * fz, side = Math.abs(x * fz - y * fx);
                    boolean in = x <= 14 && along <= 10 + grow && along >= -8 - grow && side <= (10 - along) * 0.48 + grow
                            && side >= -3.5 - along - grow;
                    if (in && from == 99) from = x;
                    if (!in && from != 99) {
                        ctx.method_25294(from, y, x, y + 1, color);
                        from = 99;
                    }
                }
            }
        }
        Compat.pop(ctx);
    }

    /** Satu tekstur dinamis; digambar ulang hanya kalau pandangannya berubah. */
    static final class Surface {
        private final String name;
        private class_1043 texture;
        private class_2960 id;
        private int[] pixels;
        private int width, height;
        private long key, at;
        /** Jeda segarkan saat diam; tekstur besar disegarkan lebih jarang. */
        long rest = 500;

        Surface(String name) {
            this.name = name;
        }

        void show(class_332 ctx, class_310 mc, int x, int y, int w, int h, Atlas source, double cx, double cz, double scale,
                double angle, long look, Consumer<int[]> finish) {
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
                    Math.round(angle * 40), look, System.identityHashCode(source) });
            long ms = System.currentTimeMillis();
            // bergerak: paling cepat tiap 50 ms; diam: segarkan tiap setengah detik
            if (fresh || (view != key || source.pending) && ms - at >= 50 || ms - at >= rest) {
                key = view;
                at = ms;
                source.render(pixels, w, h, cx, cz, scale, angle, false, EMPTY);
                if (finish != null) finish.accept(pixels);
                Compat.upload(texture, pixels, w, h);
            }
            Compat.image(ctx, id, x, y, w, h);
        }

        /** Gambar ulang di pemanggilan berikutnya. */
        void stale() {
            key = 0;
            at = 0;
        }

        void close(class_310 mc) {
            if (texture != null) mc.method_1531().method_4615(id);
            texture = null;
        }
    }
}

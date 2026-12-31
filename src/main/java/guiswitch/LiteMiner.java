package guiswitch;

import java.util.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.*;

/**
 * Menambang satu urat blok sejenis sekaligus. Berjalan lewat server bawaan game, jadi hanya
 * untuk dunia singleplayer (atau dunia yang kita host) dan hanya untuk pemain sendiri.
 */
final class LiteMiner {
    private LiteMiner() {}

    static final int[] SIZES = { 32, 64, 128, 256, 512, 1024 };
    static final String[] SHAPES = { "Shapeless", "3x3", "Tunnel 1x2", "Stairs Up", "Stairs Down" };

    static final String[] COLORS = { "Theme", "White", "Red", "Orange", "Yellow", "Green", "Cyan", "Blue", "Purple", "Pink", "Rainbow" };
    private static final int[] RGB = { 0, 0xFFFFFF, 0xFF4D4D, 0xFF9F40, 0xFFE14D, 0x55E06A, 0x3FE0F0, 0x4D8CFF, 0xB070FF, 0xFF70C0, 0 };

    /** Warna garis tepi pilihan ke-n; Theme ikut warna tema, Rainbow berputar terus. */
    static int color(int n, long ms) {
        n = Math.floorMod(n, COLORS.length);
        if (n == 0) return Theme.accent() & 0xFFFFFF;
        if (n == COLORS.length - 1) return rainbow(ms % 3000 / 500f);
        return RGB[n];
    }

    /** h dari 0 sampai 6: putaran warna pelangi. */
    private static int rainbow(float h) {
        float up = h % 1;
        int a = 255, b = 64 + (int) (191 * up), c = 255 - (int) (191 * up), d = 64;
        int[][] wheel = { { a, b, d }, { c, a, d }, { d, a, b }, { d, c, a }, { b, d, a }, { a, d, c } };
        int[] v = wheel[(int) h % 6];
        return v[0] << 16 | v[1] << 8 | v[2];
    }

    /** Blok yang dihancurkan per tick, supaya HP tidak macet. */
    private static final int PER_TICK = 16;

    // ditulis thread klien, dibaca thread server
    private static volatile boolean enabled, hunger;
    private static volatile int limit = 64;
    private static volatile UUID owner;
    private static volatile int kind;
    // untuk tulisan di bawah crosshair
    private static volatile int broken, planned;
    private static volatile long progressAt;

    private static final class Job {
        class_3222 player;
        class_3218 world;
        class_2248 block; // null: bentuk galian, semua jenis blok
        class_1799 tool;
        boolean bare;
        final ArrayDeque<class_2338> queue = new ArrayDeque<>();
    }

    private static Job job; // hanya thread server
    private static boolean breaking;

    // pratinjau garis tepi (thread klien)
    private static List<int[]> outline = List.of();
    private static class_2338 origin;
    private static long computedAt;
    private static int computedFor;
    static int found;

    static int shape() {
        GuiSwitch mod = GuiSwitch.instance;
        return mod == null ? 0 : Math.floorMod(mod.number("mine.shape", 0), SHAPES.length);
    }

    static int size() {
        GuiSwitch mod = GuiSwitch.instance;
        int value = mod == null ? 64 : mod.number("mine.max", 64);
        for (int s : SIZES) if (s == value) return s;
        return 64;
    }

    /** Aktif dan memang bisa bekerja di dunia ini. */
    static boolean active() {
        return enabled && owner != null;
    }

    static void toggle() {
        GuiSwitch mod = GuiSwitch.instance;
        mod.flip("mine.on");
        mod.save();
        boolean on = mod.on("mine.on");
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null) return;
        if (on && !mc.method_1496()) mod.island.notice("LiteMiner unavailable here", "Singleplayer worlds only");
        else mod.island.notice("LiteMiner " + (on ? "ON" : "OFF"), on ? SHAPES[shape()] + ", up to " + size() : "Mining as normal");
    }

    private static boolean wasDown, scrolled;
    private static int lastSlot = -1;

    /** Mode tahan: aktif hanya selama tombol ditekan. */
    static boolean holdMode() {
        GuiSwitch mod = GuiSwitch.instance;
        return mod != null && mod.on("mine.hold");
    }

    /**
     * Tombol LiteMiner tiap tick. Sambil ditahan, scroll hotbar mengganti bentuk (slot tidak ikut pindah).
     * Mode biasa: nyala/mati saat tombol dilepas, kecuali tadi dipakai untuk scroll.
     */
    static void key(GuiSwitch mod, class_310 mc, boolean down, int presses) {
        if (mc.field_1724 == null || mc.field_1755 != null) {
            wasDown = false;
            lastSlot = -1;
            return;
        }
        class_1661 inv = mc.field_1724.method_31548();
        int slot = Compat.slot(inv);
        if (down && lastSlot >= 0 && slot != lastSlot) {
            int step = Math.floorMod(slot - lastSlot, 9);
            if (step == 1 || step == 8) {
                Compat.slot(inv, lastSlot);
                cycle(mod, step == 1 ? 1 : -1);
                scrolled = true;
                slot = lastSlot;
            }
        }
        lastSlot = slot;
        // ketukan yang selesai dalam satu tick tidak pernah terlihat "ditekan"
        boolean tapped = !down && !wasDown && presses > 0;
        if (!holdMode() && (tapped || !down && wasDown && !scrolled)) toggle();
        if (!down) scrolled = false;
        wasDown = down;
    }

    private static void cycle(GuiSwitch mod, int step) {
        mod.set("mine.shape", Math.floorMod(shape() + step, SHAPES.length));
        found = 0;
        origin = null;
    }

    static void register() {
        try {
            PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> start(player, pos, state));
            ServerTickEvents.END_SERVER_TICK.register(server -> run());
            ServerLifecycleEvents.SERVER_STOPPED.register(server -> job = null);
        } catch (Throwable t) {
            System.err.println("[GuiSwitch] LiteMiner is not available: " + t);
        }
    }

    private static void start(class_1657 player, class_2338 pos, class_2680 state) {
        if (breaking || job != null || !enabled || !(player instanceof class_3222 p) || !p.method_5667().equals(owner)) return;
        // tanpa alat yang tepat, blok sisanya akan hancur tanpa menjatuhkan apa pun
        if (!p.method_31549().field_7477 && !p.method_7305(state)) return;
        class_3218 world = p.method_51469();
        if (state.method_26215() || state.method_26214(world, pos) < 0) return;
        class_2248 block = kind == Vein.VEIN ? state.method_26204() : null;
        Job next = new Job();
        for (int[] c : targets(world, p, pos, block, kind, limit)) next.queue.add(new class_2338(c[0], c[1], c[2]));
        if (next.queue.isEmpty()) return;
        next.player = p;
        next.world = world;
        next.block = block;
        next.tool = p.method_6047();
        next.bare = next.tool.method_7960();
        broken = 1;
        planned = next.queue.size() + 1;
        progressAt = System.currentTimeMillis();
        job = next;
    }

    /** Blok yang boleh ikut digali oleh bentuk: bukan cairan, peti, atau blok tak bisa hancur. */
    private static boolean diggable(class_1937 world, class_1657 p, class_2338 at) {
        class_2680 state = world.method_8320(at);
        return !state.method_26215() && !state.method_31709() && state.method_26227().method_15769()
                && state.method_26214(world, at) >= 0 && (p.method_31549().field_7477 || p.method_7305(state));
    }

    /** Daftar blok tambahan; urat memakai jenis blok yang sama, bentuk lain mengikuti arah hadap. */
    private static List<int[]> targets(class_1937 world, class_1657 p, class_2338 pos, class_2248 block, int shape, int max) {
        int x = pos.method_10263(), y = pos.method_10264(), z = pos.method_10260();
        if (shape == Vein.VEIN) {
            return Vein.flood(x, y, z, max - 1, (a, b, c) -> world.method_8320(new class_2338(a, b, c)).method_26204() == block);
        }
        double yaw = Math.toRadians(p.method_36454());
        double lx = -Math.sin(yaw), lz = Math.cos(yaw);
        boolean alongX = Math.abs(lx) > Math.abs(lz);
        int fx = alongX ? lx > 0 ? 1 : -1 : 0, fz = alongX ? 0 : lz > 0 ? 1 : -1;
        return Vein.shape(shape, x, y, z, fx, fz, y - (int) Math.floor(p.method_23318()), Math.abs(p.method_36455()) > 50,
                max - 1, (a, b, c) -> diggable(world, p, new class_2338(a, b, c)));
    }

    private static void run() {
        Job now = job;
        if (now == null) return;
        class_3222 p = now.player;
        if (!enabled || !p.method_5805() || p.method_51469() != now.world) {
            job = null;
            return;
        }
        class_1656 abilities = p.method_31549();
        boolean invulnerable = abilities.field_7480;
        breaking = true;
        try {
            // pemain yang kebal tidak menambah rasa lapar; dikembalikan lagi setelah selesai
            if (!hunger) abilities.field_7480 = true;
            for (int n = 0; n < PER_TICK && !now.queue.isEmpty(); n++) {
                class_1799 held = p.method_6047();
                boolean changed = held != now.tool || held.method_7960() != now.bare;
                boolean worn = held.method_7963() && held.method_7936() - held.method_7919() <= 1; // alat jangan sampai pecah
                if (changed || worn) {
                    now.queue.clear();
                    break;
                }
                class_2338 next = now.queue.poll();
                boolean wanted = now.block == null ? diggable(now.world, p, next) : now.world.method_8320(next).method_26204() == now.block;
                if (wanted && p.field_13974.method_14266(next)) {
                    broken++;
                    progressAt = System.currentTimeMillis();
                }
            }
        } finally {
            abilities.field_7480 = invulnerable;
            breaking = false;
            if (now.queue.isEmpty()) job = null;
        }
    }

    /** Dipanggil thread klien 20 kali per detik. */
    static void tick(GuiSwitch mod, class_310 mc) {
        boolean usable = mc.field_1724 != null && mc.field_1687 != null && mc.method_1496();
        owner = usable ? mc.field_1724.method_5667() : null;
        enabled = holdMode() ? wasDown : mod.on("mine.on");
        hunger = mod.on("mine.hunger");
        limit = size();
        kind = shape();
        if (!usable || !enabled || !(mc.field_1765 instanceof class_3965 hit)
                || hit.method_17783() != class_239.class_240.field_1332) {
            clear();
            return;
        }
        class_2338 pos = hit.method_17777();
        class_2680 state = mc.field_1687.method_8320(pos);
        if (state.method_26215() || state.method_26214(mc.field_1687, pos) < 0
                || !mc.field_1724.method_31549().field_7477 && !mc.field_1724.method_7305(state)) {
            clear();
            return;
        }
        long ms = System.currentTimeMillis();
        int key = limit * 8 + kind;
        if (pos.equals(origin) && computedFor == key && ms - computedAt < 250) return;
        origin = pos;
        computedFor = key;
        computedAt = ms;
        List<int[]> blocks = new ArrayList<>(targets(mc.field_1687, mc.field_1724, pos, state.method_26204(), kind, limit));
        blocks.add(new int[] { pos.method_10263(), pos.method_10264(), pos.method_10260() });
        found = blocks.size();
        outline = mod.on("mine.outline") ? Vein.edges(blocks) : List.of();
    }

    private static void clear() {
        outline = List.of();
        origin = null;
        found = 0;
    }

    /** Tulisan di bawah crosshair: rencana galian, atau kemajuannya saat sedang menggali. */
    static String label(long now) {
        if (!active()) return null;
        if (now - progressAt < 1500) {
            return broken < planned ? "Breaking " + broken + " / " + planned : "Broke " + broken + (broken == 1 ? " block" : " blocks");
        }
        return found > 0 ? found + (found == 1 ? " block" : " blocks") : null;
    }

    /** Panel kecil di bawah crosshair: gambar bentuk, namanya, jumlah blok, dan kemajuan. */
    static void hud(class_332 ctx, class_327 font, long now) {
        String count = label(now);
        if (count == null) return;
        int shape = shape(), color = 0xFF000000 | color(GuiSwitch.instance.number("mine.color", 0), now);
        boolean busy = now - progressAt < 1500;
        int w = Math.max(font.method_1727(SHAPES[shape]), font.method_1727(count)) + 32;
        int x = ctx.method_51421() / 2 - w / 2, y = ctx.method_51443() / 2 + 11;
        Ui.smooth(ctx, x, y, w, 24, 6, 0xC0101218);
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 7; c++) {
                if (ART[shape][r].charAt(c) == '#') ctx.method_25294(x + 5 + c * 2, y + 5 + r * 2, x + 7 + c * 2, y + 7 + r * 2, color);
            }
        }
        ctx.method_27535(font, class_2561.method_43470(SHAPES[shape]), x + 24, y + 3, 0xFFFFFFFF);
        ctx.method_27535(font, class_2561.method_43470(count), x + 24, y + 13, 0xFFB9C0CE);
        if (busy && planned > 0) ctx.method_25294(x + 4, y + 22, x + 4 + (w - 8) * Math.min(broken, planned) / planned, y + 23, color);
    }

    /** Gambar kecil tiap bentuk, 7x7. */
    static final String[][] ART = {
        { ".##....", ".###...", "..##...", "..###..", "...##..", "...###.", "....##." },
        { "##.##.#", "##.##.#", ".......", "##.##.#", "##.##.#", ".......", "##.##.#" },
        { ".......", "..###..", "..###..", "..###..", "..###..", "..###..", "..###.." },
        { ".....##", ".....##", "...##..", "...##..", ".##....", ".##....", "#......" },
        { "##.....", "##.....", "..##...", "..##...", "....##.", "....##.", "......#" } };

    static void draw(class_4597 consumers, class_4587.class_4665 entry, class_243 camera) {
        if (outline.isEmpty() || Cinema.active()) return;
        class_4588 lines = Compat.buffer(consumers, Compat.lines());
        GuiSwitch mod = GuiSwitch.instance;
        int c = color(mod == null ? 0 : mod.number("mine.color", 0), System.currentTimeMillis());
        float[] d = new float[3];
        for (int[] e : outline) {
            float x = (float) (e[0] - camera.field_1352), y = (float) (e[1] - camera.field_1351),
                    z = (float) (e[2] - camera.field_1350);
            d[0] = d[1] = d[2] = 0;
            d[e[3]] = 1;
            for (int end = 0; end < 2; end++) {
                lines.method_56824(entry, x + d[0] * end, y + d[1] * end, z + d[2] * end)
                        .method_1336(c >> 16 & 255, c >> 8 & 255, c & 255, 255)
                        .method_60831(entry, d[0], d[1], d[2]);
                Compat.lineWidth(lines);
            }
        }
    }
}

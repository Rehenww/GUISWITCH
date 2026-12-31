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
    /** Blok yang dihancurkan per tick, supaya HP tidak macet. */
    private static final int PER_TICK = 16;

    // ditulis thread klien, dibaca thread server
    private static volatile boolean enabled, hunger;
    private static volatile int limit = 64;
    private static volatile UUID owner;

    private static final class Job {
        class_3222 player;
        class_3218 world;
        class_2248 block;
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
        else mod.island.notice("LiteMiner " + (on ? "ON" : "OFF"), on ? "Up to " + size() + " blocks" : "Mining as normal");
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
        class_2248 block = state.method_26204();
        Job next = new Job();
        for (int[] c : Vein.flood(pos.method_10263(), pos.method_10264(), pos.method_10260(), limit - 1,
                (x, y, z) -> world.method_8320(new class_2338(x, y, z)).method_26204() == block)) {
            next.queue.add(new class_2338(c[0], c[1], c[2]));
        }
        if (next.queue.isEmpty()) return;
        next.player = p;
        next.world = world;
        next.block = block;
        next.tool = p.method_6047();
        next.bare = next.tool.method_7960();
        job = next;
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
                if (now.world.method_8320(next).method_26204() == now.block) p.field_13974.method_14266(next);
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
        enabled = mod.on("mine.on");
        hunger = mod.on("mine.hunger");
        limit = size();
        if (!usable || !enabled || !mod.on("mine.outline") || !(mc.field_1765 instanceof class_3965 hit)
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
        if (pos.equals(origin) && computedFor == limit && ms - computedAt < 500) return;
        origin = pos;
        computedFor = limit;
        computedAt = ms;
        class_2248 block = state.method_26204();
        List<int[]> blocks = new ArrayList<>(Vein.flood(pos.method_10263(), pos.method_10264(), pos.method_10260(), limit - 1,
                (x, y, z) -> mc.field_1687.method_8320(new class_2338(x, y, z)).method_26204() == block));
        blocks.add(new int[] { pos.method_10263(), pos.method_10264(), pos.method_10260() });
        found = blocks.size();
        outline = Vein.edges(blocks);
    }

    private static void clear() {
        outline = List.of();
        origin = null;
        found = 0;
    }

    static void draw(class_4597 consumers, class_4587.class_4665 entry, class_243 camera) {
        if (outline.isEmpty() || Cinema.active()) return;
        class_4588 lines = Compat.buffer(consumers, Compat.lines());
        int c = Theme.accent();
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

package guiswitch;

import java.util.*;
import net.minecraft.*;

/** Gaya HUD "Neo": semua kartu satu tema, plus kartu info, performa, sesi, dan kartu item. */
final class Neo {
    private Neo() {}

    private static final int LABEL = 0xFFF2F4F8, VALUE = 0xFFC9D3E3, GOOD = 0xFF7DE38D, WARN = 0xFFFFD45E, BAD = 0xFFFF6B6B;

    /** Elemen yang menyala saat gaya Neo dipilih; sisanya dimatikan sementara. */
    private static final Set<String> PRESET = new HashSet<>(Arrays.asList(
            "info", "perf", "stats", "cps", "compass", "target", "itemname", "island", "armor", "effects", "waypoint"));

    /** Ganti gaya HUD; masuk Neo memakai susunannya, keluar Neo mengembalikan susunan sebelumnya. */
    static void choose(GuiSwitch mod, int type) {
        int before = GuiSwitch.type();
        if (type == GuiSwitch.NEO && before != GuiSwitch.NEO) {
            StringBuilder saved = new StringBuilder();
            for (String k : GuiSwitch.KEYS) {
                if (mod.on(k)) saved.append(k).append(',');
                mod.put(k, Boolean.toString(PRESET.contains(k)));
            }
            mod.put("neo.before", saved.toString());
        } else if (type != GuiSwitch.NEO && before == GuiSwitch.NEO && mod.text("neo.before") != null) {
            Set<String> saved = new HashSet<>(Arrays.asList(mod.text("neo.before").split(",")));
            for (String k : GuiSwitch.KEYS) mod.put(k, Boolean.toString(saved.contains(k)));
            mod.remove("neo.before");
        }
        mod.set("style", type);
    }

    // ---------- kartu ----------

    private static int[] card(class_332 ctx, class_327 font, int x, int y, String[] labels, String[] values, int[] colors,
            int minWidth, int extra) {
        int lw = 0, vw = 0;
        for (int i = 0; i < labels.length; i++) {
            lw = Math.max(lw, font.method_1727(labels[i]));
            vw = Math.max(vw, font.method_1727(values[i]));
        }
        int w = Math.max(minWidth, lw + vw + 22), h = labels.length * 10 + 8 + extra;
        x = Math.max(0, Math.min(x, ctx.method_51421() - w));
        y = Math.max(0, Math.min(y, ctx.method_51443() - h));
        GuiSwitch.box(ctx, x, y, w, h, 7, 1);
        for (int i = 0; i < labels.length; i++) {
            GuiSwitch.draw(ctx, font, labels[i], x + 7, y + 5 + i * 10, LABEL);
            GuiSwitch.draw(ctx, font, values[i], x + w - 7 - font.method_1727(values[i]), y + 5 + i * 10, colors[i]);
        }
        return new int[] { w, h };
    }

    static int[] info(class_332 ctx, class_327 font, class_310 mc, class_746 p, int x, int y) {
        String[] names = { "South (+Z)", "West (-X)", "North (-Z)", "East (+X)" };
        int facing = Math.floorMod(Math.round(p.method_36454() / 90f), 4);
        long time = mc.field_1687.method_8532();
        long t = (Math.floorMod(time, 24000L) + 6000) % 24000;
        String biome = GuiSwitch.biomeName(mc, p);
        String[] values = {
            (int) Math.floor(p.method_23317()) + "  " + (int) Math.floor(p.method_23318()) + "  " + (int) Math.floor(p.method_23321()),
            names[facing], biome == null ? "-" : biome,
            String.format(Locale.ROOT, "%02d:%02d  Day %d", t / 1000, (t % 1000) * 60 / 1000, Math.max(1, time / 24000 + 1)) };
        return card(ctx, font, x, y, new String[] { "XYZ", "Facing", "Biome", "Time" }, values,
                new int[] { VALUE, VALUE, VALUE, VALUE }, 92, 0);
    }

    private static final float[] frames = new float[240];
    private static final float[] graph = new float[26];
    private static int filled, next, low;
    private static long lastFrame, statAt;

    static int[] perf(class_332 ctx, class_327 font, class_310 mc, int x, int y) {
        long nano = System.nanoTime();
        float ms = (nano - lastFrame) / 1e6f;
        lastFrame = nano;
        if (ms > 0 && ms < 1000) {
            frames[next] = ms;
            next = (next + 1) % frames.length;
            filled = Math.min(frames.length, filled + 1);
        }
        int fps = mc.method_47599();
        // 1% low dan grafik cukup diperbarui beberapa kali per detik
        if (nano - statAt > 250_000_000L && filled > 0) {
            statAt = nano;
            float[] sorted = Arrays.copyOf(frames, filled);
            Arrays.sort(sorted);
            low = Math.round(1000 / Math.max(0.1f, sorted[Math.max(0, filled - 1 - filled / 100)]));
            System.arraycopy(graph, 1, graph, 0, graph.length - 1);
            graph[graph.length - 1] = fps;
        }
        float frame = fps > 0 ? 1000f / fps : 0;
        Runtime r = Runtime.getRuntime();
        String[] values = { Integer.toString(fps), Integer.toString(low), String.format(Locale.ROOT, "%.1f ms", frame),
            (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB" };
        int[] size = card(ctx, font, x, y, new String[] { "FPS", "1% low", "Frame", "RAM" }, values,
                new int[] { rate(fps), rate(low), VALUE, GOOD }, 100, 14);
        x = Math.max(0, Math.min(x, ctx.method_51421() - size[0]));
        y = Math.max(0, Math.min(y, ctx.method_51443() - size[1]));
        float top = 1;
        for (float v : graph) top = Math.max(top, v);
        int bar = Math.max(2, (size[0] - 14) / graph.length);
        for (int i = 0; i < graph.length; i++) {
            int h = Math.max(1, Math.round(graph[i] / top * 11));
            int left = x + 7 + i * bar;
            ctx.method_25294(left, y + size[1] - 5 - h, left + bar - 1, y + size[1] - 5, Ui.alpha(rate((int) graph[i]), 0.8f));
        }
        return size;
    }

    private static int rate(int fps) {
        return fps >= 50 ? GOOD : fps >= 30 ? WARN : BAD;
    }

    static int[] stats(class_332 ctx, class_327 font, int x, int y) {
        long s = (System.currentTimeMillis() - Session.startedAt) / 1000;
        String time = s >= 3600 ? String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)
                : String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60);
        String[] values = { time, Integer.toString(Session.blocks), Integer.toString(Session.kills),
            Integer.toString(Session.deaths), Math.round(Session.distance) + " m" };
        return card(ctx, font, x, y, new String[] { "Time", "Blocks", "Kills", "Deaths", "Distance" }, values,
                new int[] { VALUE, VALUE, VALUE, VALUE, VALUE }, 92, 0);
    }

    // ---------- kartu item di atas hotbar ----------

    /** Nama, durability, dan enchant item yang dipegang; bagian bawah kartu ada di {@code bottom}. */
    static void item(class_332 ctx, class_327 font, class_1799 stack, String name, int cx, int bottom, float a) {
        List<String> lines = new ArrayList<>();
        boolean enchanted = false;
        try {
            StringBuilder line = new StringBuilder();
            for (var e : stack.method_58657().method_57539()) {
                enchanted = true;
                String part = class_1887.method_8179(e.getKey(), e.getIntValue()).getString();
                if (line.length() > 0 && font.method_1727(line + ", " + part) > 150) {
                    lines.add(line.toString() + ",");
                    line.setLength(0);
                }
                if (line.length() > 0) line.append(", ");
                line.append(part);
            }
            if (line.length() > 0) lines.add(line.toString());
        } catch (LinkageError ignored) {
            // tanpa daftar enchant
        }
        boolean wears = stack.method_7963() && stack.method_7936() > 0;
        int max = wears ? stack.method_7936() : 0, left = wears ? max - stack.method_7919() : 0;
        String amount = wears ? left + " / " + max : "";
        if (!wears && stack.method_7947() > 1) lines.add(0, "x" + stack.method_7947());
        int w = font.method_1727(name);
        for (String l : lines) w = Math.max(w, font.method_1727(l));
        if (wears) w = Math.max(w, font.method_1727(amount) + 66);
        w += 16;
        int h = 16 + (wears ? 11 : 0) + lines.size() * 10;
        int x = Math.max(2, Math.min(cx - w / 2, ctx.method_51421() - w - 2)), y = bottom - h;
        GuiSwitch.box(ctx, x, y, w, h, 6, a);
        int gold = Ui.alpha(0xFFE8C468, a);
        for (int side = 0; side < 4; side++) { // titik emas di keempat sudut
            int px = side % 2 == 0 ? x + 2 : x + w - 4, py = side < 2 ? y + 2 : y + h - 4;
            ctx.method_25294(px, py, px + 2, py + 2, gold);
        }
        Ui.text(ctx, font, name, x + (w - font.method_1727(name)) / 2f, y + 4, 1,
                Ui.alpha(enchanted ? 0xFF6FF3F0 : GuiSwitch.WHITE, a));
        int row = y + 15;
        if (wears) {
            float part = Ui.clamp(left / (float) max);
            int bar = w - 22 - font.method_1727(amount);
            int color = part > 0.5f ? GOOD : part > 0.2f ? WARN : BAD;
            ctx.method_25294(x + 8, row + 2, x + 8 + bar, row + 5, Ui.alpha(0x60000000, a));
            ctx.method_25294(x + 8, row + 2, x + 8 + Math.max(1, Math.round(bar * part)), row + 5, Ui.alpha(color, a));
            Ui.text(ctx, font, amount, x + w - 8 - font.method_1727(amount), row, 1, Ui.alpha(VALUE, a));
            row += 11;
        }
        for (String l : lines) {
            Ui.text(ctx, font, l, x + (w - font.method_1727(l)) / 2f, row, 1, Ui.alpha(0xFFB7C2D6, a));
            row += 10;
        }
    }
}

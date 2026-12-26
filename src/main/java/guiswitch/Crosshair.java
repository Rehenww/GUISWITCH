package guiswitch;

import net.minecraft.*;

/** Crosshair Studio: crosshair buatan sendiri sebagai pengganti bawaan. */
public final class Crosshair {
    private Crosshair() {}

    static final String[] SHAPES = { "Cross", "Dot", "Circle", "T shape", "Square", "X shape" };
    static final String[] PRESETS = { "Classic", "Dot", "Circle", "Tactical" };
    // shape, size, thickness, gap, dot, outline, warna
    private static final int[][] VALUES = {
        { 0, 5, 1, 2, 0, 1, 0xFFFFFF }, { 1, 2, 2, 0, 0, 1, 0x6EF0C0 },
        { 2, 6, 1, 0, 1, 1, 0x7FD4FF }, { 3, 6, 2, 3, 1, 1, 0x7CFF6B } };
    static final String[] KEYS = { "cross.shape", "cross.size", "cross.thick", "cross.gap", "cross.dot", "cross.outline", "cross.color" };

    static int get(int i) {
        return GuiSwitch.instance.number(KEYS[i], VALUES[0][i]);
    }

    static void preset(int n) {
        for (int i = 0; i < KEYS.length; i++) GuiSwitch.instance.put(KEYS[i], VALUES[n][i]);
        GuiSwitch.instance.put("cross.on", "true");
        GuiSwitch.instance.save();
    }

    /** Dipanggil mixin; true berarti crosshair bawaan tidak perlu digambar. */
    public static boolean replace(class_332 ctx, class_2960 texture, int x, int y, int w, int h) {
        GuiSwitch mod = GuiSwitch.instance;
        if (mod == null || !mod.on("cross.on") || w != 15 || h != 15) return false;
        try {
            if (!texture.toString().equals("minecraft:hud/crosshair")) return false;
            draw(ctx, x + 7, y + 7, mod.crossSpread());
            return true;
        } catch (Throwable t) {
            System.err.println("[GuiSwitch] Crosshair failed: " + t);
            mod.put("cross.on", "false");
            return false;
        }
    }

    /** cx, cy adalah titik tengah; spread menambah jarak saat bergerak atau memukul. */
    static void draw(class_332 ctx, int cx, int cy, int spread) {
        int shape = Math.floorMod(get(0), SHAPES.length);
        int size = Math.max(1, Math.min(16, get(1))), t = Math.max(1, Math.min(4, get(2)));
        int gap = Math.max(0, Math.min(10, get(3))) + spread;
        int color = 0xFF000000 | get(6);
        boolean outline = get(5) == 1;
        // dua lintasan: tepi gelap dulu, lalu warna
        for (int pass = outline ? 0 : 1; pass < 2; pass++) {
            int grow = pass == 0 ? 1 : 0, c = pass == 0 ? 0xC0000000 : color;
            int lo = -(t / 2), hi = lo + t;
            switch (shape) {
                case 0:
                case 3:
                    box(ctx, cx + gap, cy + lo, cx + gap + size, cy + hi, grow, c);
                    box(ctx, cx - gap - size + 1, cy + lo, cx - gap + 1, cy + hi, grow, c);
                    box(ctx, cx + lo, cy + gap, cx + hi, cy + gap + size, grow, c);
                    if (shape == 0) box(ctx, cx + lo, cy - gap - size + 1, cx + hi, cy - gap + 1, grow, c);
                    break;
                case 1: {
                    int r = Math.max(1, Math.min(6, size / 2 + t - 1));
                    box(ctx, cx - r / 2, cy - r / 2, cx - r / 2 + r, cy - r / 2 + r, grow, c);
                    break;
                }
                case 2: {
                    int r = size + gap;
                    int steps = Math.max(12, r * 7);
                    for (int i = 0; i < steps; i++) {
                        double a = i * Math.PI * 2 / steps;
                        int px = cx + (int) Math.round(Math.cos(a) * r), py = cy + (int) Math.round(Math.sin(a) * r);
                        box(ctx, px + lo, py + lo, px + hi, py + hi, grow, c);
                    }
                    break;
                }
                case 4: {
                    int r = size + gap;
                    box(ctx, cx - r, cy - r, cx + r + 1, cy - r + t, grow, c);
                    box(ctx, cx - r, cy + r + 1 - t, cx + r + 1, cy + r + 1, grow, c);
                    box(ctx, cx - r, cy - r + t, cx - r + t, cy + r + 1 - t, grow, c);
                    box(ctx, cx + r + 1 - t, cy - r + t, cx + r + 1, cy + r + 1 - t, grow, c);
                    break;
                }
                default:
                    for (int i = 0; i < size; i++) {
                        int d = gap + i;
                        for (int sx = -1; sx <= 1; sx += 2)
                            for (int sy = -1; sy <= 1; sy += 2) box(ctx, cx + sx * d + lo, cy + sy * d + lo, cx + sx * d + hi, cy + sy * d + hi, grow, c);
                    }
            }
            if (get(4) == 1 && shape != 1) box(ctx, cx, cy, cx + 1, cy + 1, grow, c);
        }
    }

    private static void box(class_332 ctx, int x1, int y1, int x2, int y2, int grow, int color) {
        ctx.method_25294(x1 - grow, y1 - grow, x2 + grow, y2 + grow, color);
    }
}

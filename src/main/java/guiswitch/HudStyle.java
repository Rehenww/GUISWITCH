package guiswitch;

import net.minecraft.*;

/** Tema latar HUD (bisa berbeda per elemen) dan garis aksen tipis di tepi atas. */
final class HudStyle {
    private HudStyle() {}

    static final String[] THEMES = { "Classic", "Transparent", "Glass", "Solid", "Minimal", "Gradient", "Neon", "Custom" };
    static final int CLASSIC = 0, CUSTOM = 7;
    static final int LINE_DEFAULT = 0x7FA8FF, FILL_DEFAULT = 0x141A2A, BORDER_DEFAULT = 0xFFFFFF;
    /** Elemen HUD yang sedang digambar; null = bukan elemen HUD (transisi, layar muat). */
    static String key;
    private static long changed;

    static int global() {
        GuiSwitch mod = GuiSwitch.instance;
        return mod == null ? CLASSIC : Math.floorMod(mod.number("hud.theme", CLASSIC), THEMES.length);
    }

    /** Pilihan elemen ini: 0 = ikut semua HUD, selain itu nomor tema + 1. */
    static int own(String element) {
        return Math.floorMod(GuiSwitch.instance.number(element + ".th", 0), THEMES.length + 1);
    }

    static int current() {
        int mine = key == null || GuiSwitch.instance == null ? 0 : own(key);
        return mine == 0 ? global() : mine - 1;
    }

    static void choose(GuiSwitch mod, int theme) {
        mod.set("hud.theme", theme);
        changed = System.currentTimeMillis();
    }

    /** Latar memudar masuk sebentar setelah tema diganti. */
    private static float entrance(float a) {
        long t = System.currentTimeMillis() - changed;
        return t >= 250 ? a : a * (0.25f + 0.75f * Ui.easeOut(t / 250f));
    }

    /** Menggambar latar menurut tema; tidak dipanggil untuk Classic. */
    static void paint(class_332 ctx, int theme, int x, int y, int w, int h, int r, float a) {
        GuiSwitch mod = GuiSwitch.instance;
        float k = entrance(a);
        switch (theme) {
            case 1: // Transparent
                Ui.round(ctx, x, y, w, h, r, Ui.alpha(0x3C000000, k));
                break;
            case 2: // Glass: tiruan kaca buram (tanpa blur asli supaya ringan di HP)
                Ui.round(ctx, x, y, w, h, r, Ui.alpha(0x73182030, k));
                gradient(ctx, x, y, w, h, r, 0x50FFFFFF, 0x0CFFFFFF, k);
                edge(ctx, x, y, w, h, r, Ui.alpha(0x60FFFFFF, k));
                break;
            case 3: // Solid
                Ui.round(ctx, x, y, w, h, r, Ui.alpha(Ui.mix(0x10131A, Theme.background(), 0.3f), k));
                break;
            case 4: // Minimal: hanya bayangan tipis dan garis bawah
                Ui.round(ctx, x, y, w, h, r, Ui.alpha(0x20000000, k));
                if (w > r * 2 + 6) ctx.method_25294(x + r + 3, y + h - 1, x + w - r - 3, y + h, Ui.alpha(0x50FFFFFF, k));
                break;
            case 5: // Gradient
                gradient(ctx, x, y, w, h, r, 0xC8000000 | Ui.mix(Theme.background(), Theme.accent(), 0.55f) & 0xFFFFFF,
                        0xC8000000 | Ui.mix(0x0C0E14, Theme.background(), 0.35f) & 0xFFFFFF, k);
                break;
            case 6: { // Neon
                int c = Theme.accent();
                Ui.ring(ctx, x - 2, y - 2, w + 4, h + 4, r + 2, Ui.alpha(c, 0.18f * k));
                Ui.ring(ctx, x - 1, y - 1, w + 2, h + 2, r + 1, Ui.alpha(c, 0.4f * k));
                Ui.round(ctx, x, y, w, h, r, Ui.alpha(0xD0070910, k));
                edge(ctx, x, y, w, h, r, Ui.alpha(c, k));
                break;
            }
            default: { // Custom
                int fill = mod.number("hudc.fill", FILL_DEFAULT) & 0xFFFFFF;
                int opacity = Math.max(0, Math.min(100, mod.number("hudc.op", 70))) * 255 / 100;
                Ui.round(ctx, x, y, w, h, r, Ui.alpha(opacity << 24 | fill, k));
                if (mod.on("hudc.border")) {
                    edge(ctx, x, y, w, h, r, Ui.alpha(0xFF000000 | mod.number("hudc.bcolor", BORDER_DEFAULT), k));
                }
            }
        }
    }

    /** Garis tepi yang lengkungnya dihaluskan pada resolusi dua kali. */
    static void edge(class_332 ctx, int x, int y, int w, int h, int r, int color) {
        int before = Ui.fine;
        if (r >= 3 && before < 2) Ui.fine = 2;
        Ui.ring(ctx, x, y, w, h, r, color);
        Ui.fine = before;
    }

    /** Seberapa jauh satu baris masuk ke dalam mengikuti lengkungan sudut. */
    private static int inset(int r, int row, int h) {
        int from = Math.min(row, h - 1 - row);
        if (from >= r) return 0;
        double dy = r - from - 0.5;
        return (int) Math.round(r - Math.sqrt(r * r - dy * dy));
    }

    private static void gradient(class_332 ctx, int x, int y, int w, int h, int r, int top, int bottom, float a) {
        for (int row = 0; row < h; row++) {
            float t = h <= 1 ? 0 : row / (h - 1f);
            int alpha = Math.round((top >>> 24) * (1 - t) + (bottom >>> 24) * t);
            int color = alpha << 24 | Ui.mix(top, bottom, t) & 0xFFFFFF;
            int in = inset(r, row, h);
            ctx.method_25294(x + in, y + row, x + w - in, y + row + 1, Ui.alpha(color, a));
        }
    }

    /** Garis aksen di tepi atas satu elemen HUD. */
    static void line(class_332 ctx, int x, int y, int w, int h, int r, float a) {
        GuiSwitch mod = GuiSwitch.instance;
        if (mod == null || key == null || key.equals("island") || !mod.on("accentline")) return;
        int thick = Math.max(1, Math.min(4, mod.number("accentline.h", 2)));
        int color = mod.on("accentline.theme") ? Theme.accent()
                : 0xFF000000 | mod.number("accentline.color", LINE_DEFAULT);
        for (int row = 0; row < Math.min(thick, h); row++) {
            int in = inset(r, row, h);
            ctx.method_25294(x + in, y + row, x + w - in, y + row + 1, Ui.alpha(color, a));
        }
    }
}

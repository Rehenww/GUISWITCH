package guiswitch;

import net.minecraft.*;

/** Latar belakang menu GuiSwitch. Hanya kotak warna biasa supaya tetap ringan. */
final class Backdrop {
    private Backdrop() {}

    static final String[] NAMES = { "Aurora", "Gradient", "Stars", "Grid", "Dim", "Off" };

    static int style() {
        GuiSwitch mod = GuiSwitch.instance;
        return mod == null ? 0 : Math.floorMod(mod.number("menu.bg", 0), NAMES.length);
    }

    /** Lapisan penuh satu layar. */
    static void draw(class_332 ctx, int w, int h, float alpha) {
        int style = style();
        if (style == 5) return;
        if (style == 4) {
            ctx.method_25294(0, 0, w, h, Ui.alpha(0x99000000, alpha));
            return;
        }
        int accent = Theme.accent();
        int top = Ui.mix(0x0B1020, accent, 0.10f), bottom = Ui.mix(0x07080E, accent, 0.28f);
        int bands = style == 1 ? 40 : 12;
        for (int i = 0; i < bands; i++) {
            int c = Ui.mix(top, bottom, i / (float) (bands - 1));
            ctx.method_25294(0, h * i / bands, w, h * (i + 1) / bands, Ui.alpha(0xEE000000 | c & 0xFFFFFF, alpha));
        }
        decor(ctx, 0, 0, w, h, alpha);
    }

    /** Hiasan bergerak; dipakai penuh di belakang jendela dan samar di dalamnya. */
    static void decor(class_332 ctx, int x, int y, int w, int h, float alpha) {
        int style = style();
        if (style >= 4 || style == 1 || w <= 0 || h <= 0) return;
        float t = (System.currentTimeMillis() % 3_600_000L) / 1000f;
        int accent = Theme.accent() & 0xFFFFFF;
        if (style == 0) {
            int[] tones = { accent, 0x5EEAD4, 0xC084FC };
            for (int band = 0; band < 3; band++) {
                for (int i = 0; i < w; i += 14) {
                    float wave = (float) (Math.sin(i / 90.0 + t * 0.5 + band * 2.1) + 0.5 * Math.sin(i / 41.0 - t * 0.8 + band));
                    int mid = y + Math.round(h * (0.28f + band * 0.24f) + wave * h * 0.07f);
                    int right = x + Math.min(w, i + 14);
                    for (int k = 0; k < 3; k++) {
                        int half = 5 + k * 9;
                        ctx.method_25294(x + i, Math.max(y, mid - half), right, Math.min(y + h, mid + half),
                                Ui.alpha(0x14000000 | tones[band], alpha));
                    }
                }
            }
        } else if (style == 2) {
            for (int i = 0; i < 70; i++) {
                int seed = i * 7919 + 13;
                int sx = x + (seed * 31 & 0x7FFF) % w;
                int sy = y + Math.floorMod((seed * 17 & 0x7FFF) - Math.round(t * (4 + i % 3 * 4)), h);
                int size = i % 11 == 0 ? 2 : 1;
                float blink = 0.35f + 0.65f * (float) Math.abs(Math.sin(t * 0.9 + i));
                ctx.method_25294(sx, sy, Math.min(x + w, sx + size), Math.min(y + h, sy + size),
                        Ui.alpha(0xFF000000 | (i % 5 == 0 ? accent : 0xFFFFFF), alpha * blink * 0.8f));
            }
        } else {
            int gap = 24, shift = (int) (t * 8) % gap, line = Ui.alpha(0x30000000 | accent, alpha);
            for (int i = shift; i < w; i += gap) ctx.method_25294(x + i, y, x + i + 1, y + h, line);
            for (int i = shift; i < h; i += gap) ctx.method_25294(x, y + i, x + w, y + i + 1, line);
        }
    }
}

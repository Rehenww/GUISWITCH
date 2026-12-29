package guiswitch;

import net.minecraft.*;

/** Efek di HUD saat menerima damage: tepi merah, kilat, atau getaran. */
final class DamageFx {
    private DamageFx() {}

    static final String[] STYLES = { "Vignette", "Flash", "Shake", "All", "Off" };
    private static final int VIGNETTE = 0, FLASH = 1, SHAKE = 2, ALL = 3;
    private static final long DURATION = 500;

    private static Object owner;
    private static float health, strength;
    private static long hitAt;

    static int style() {
        return Math.floorMod(GuiSwitch.instance.number("dmg.fx", 0), STYLES.length);
    }

    static void tick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null) {
            owner = null;
            strength = 0;
            return;
        }
        update(p, p.method_6032() + p.method_6067(), System.currentTimeMillis());
    }

    /** Pemain baru (masuk dunia, respawn) tidak dihitung sebagai damage. */
    static void update(Object player, float now, long time) {
        if (player != owner) {
            owner = player;
            strength = 0;
        } else if (now < health - 0.01f) {
            hit(Math.min(1, 0.45f + (health - now) / 10), time);
        }
        health = now;
    }

    static void hit(float power, long time) {
        strength = power;
        hitAt = time;
    }

    /** 0..1, memudar setelah kena. */
    static float level(long time) {
        float t = (time - hitAt) / (float) DURATION;
        if (strength <= 0 || t < 0 || t >= 1 || style() > ALL) return 0;
        return Math.min(1, strength * (1 - t) * (1 - t) * GuiSwitch.instance.number("dmg.power", 100) / 100f);
    }

    static float shake(long time) {
        int s = style();
        if (s != SHAKE && s != ALL) return 0;
        return (float) Math.sin((time - hitAt) / 18.0) * level(time) * 5;
    }

    static void draw(class_332 ctx, long time) {
        float level = level(time);
        if (level <= 0) return;
        int s = style(), w = ctx.method_51421(), h = ctx.method_51443();
        if (s == FLASH || s == ALL) ctx.method_25294(0, 0, w, h, Ui.alpha(0x60D01020, level));
        if (s == VIGNETTE || s == ALL) {
            int bands = 12, step = Math.max(1, Math.min(w, h) / 4 / bands);
            for (int i = 0; i < bands; i++) {
                float fade = 1 - i / (float) bands;
                int color = Ui.alpha(0xD0D01020, level * fade * fade), a = i * step, b = a + step;
                ctx.method_25294(a, a, w - a, b, color);
                ctx.method_25294(a, h - b, w - a, h - a, color);
                ctx.method_25294(a, b, b, h - b, color);
                ctx.method_25294(w - b, b, w - a, h - b, color);
            }
        }
    }
}

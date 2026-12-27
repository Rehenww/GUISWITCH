package guiswitch;

import net.minecraft.*;

/** Cinematic Mode: HUD keluar layar dengan halus, muncul bar hitam, lalu bisa dikembalikan. */
public final class Cinema {
    private Cinema() {}

    private static final float SECONDS = 0.6f;
    private static boolean on;
    private static float progress;
    private static long last, changedAt;

    static boolean active() {
        return on;
    }

    static void toggle() {
        advance();
        on = !on;
        changedAt = System.currentTimeMillis();
        Sounds.play(on ? "open" : "close");
    }

    static void reset() {
        on = false;
        progress = 0;
    }

    /** Majukan animasi sesuai waktu nyata; aman dipanggil berkali-kali dalam satu frame. */
    static void advance() {
        long now = System.nanoTime();
        float dt = last == 0 ? 0 : Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        progress = Ui.clamp(progress + (on ? dt : -dt) / SECONDS);
    }

    /** 0 = HUD normal, 1 = sinematik penuh. */
    static float amount() {
        return progress * progress * (3 - 2 * progress);
    }

    /** Dipanggil di awal HUD bawaan. true = HUD disembunyikan seluruhnya pada frame ini. */
    public static boolean hideHud(class_332 ctx) {
        advance();
        if (progress < 1) return false;
        overlay(ctx);
        return true;
    }

    /** Bar hitam dan petunjuk, digambar paling atas. */
    public static void overlay(class_332 ctx) {
        GuiSwitch mod = GuiSwitch.instance;
        if (mod == null || progress <= 0) return;
        float e = amount();
        int sw = ctx.method_51421(), sh = ctx.method_51443();
        if (mod.on("cine.bars")) {
            int bar = Math.round(sh * 0.11f * e);
            ctx.method_25294(0, 0, sw, bar, 0xFF000000);
            ctx.method_25294(0, sh - bar, sw, sh, 0xFF000000);
        }
        long age = System.currentTimeMillis() - changedAt;
        if (on && age < 3000) {
            class_327 font = class_310.method_1551().field_1772;
            String hint = "Cinematic mode  -  press K to exit";
            float a = Ui.clamp((3000 - age) / 500f) * e;
            Ui.text(ctx, font, hint, (sw - font.method_1727(hint)) / 2f, sh - Math.round(sh * 0.11f / 2) - 4, 1,
                    Ui.alpha(0xFFFFFFFF, a));
        }
    }

    public static boolean hidesHand() {
        GuiSwitch mod = GuiSwitch.instance;
        return on && progress > 0.5f && mod != null && mod.on("cine.hand");
    }
}

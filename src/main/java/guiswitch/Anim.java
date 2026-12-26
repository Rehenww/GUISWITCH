package guiswitch;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.*;

/** Animasi yang dipanggil dari mixin. */
public final class Anim {
    private Anim() {}

    private static final long START = System.nanoTime();
    private static Object lastScreen;
    private static long openedAt;
    private static boolean pushed;
    private static final Map<Object, float[]> HOVER = new WeakHashMap<>();

    private static final java.util.ArrayDeque<Boolean> WIDGETS = new java.util.ArrayDeque<>();
    private static boolean container;
    private static int widgetDepth;

    static boolean isA(Object o, String name) {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getName().equals(name)) return true;
        }
        return false;
    }

    private static float progress(float millis, float delay) {
        GuiSwitch mod = GuiSwitch.instance;
        return ((System.currentTimeMillis() - openedAt) * mod.speed() - delay) / millis;
    }

    /** Inventory, chest, dan chat memantul masuk. Layar menu dianimasikan per tombol. */
    public static void screenStart(Object screen, class_332 ctx) {
        GuiSwitch mod = GuiSwitch.instance;
        pushed = false;
        WIDGETS.clear();
        widgetDepth = 0;
        if (screen != lastScreen) {
            lastScreen = screen;
            openedAt = System.currentTimeMillis();
        }
        container = isA(screen, "net.minecraft.class_465");
        boolean chat = isA(screen, "net.minecraft.class_408");
        if (mod == null || !(container || chat) || !mod.on("anim.screen")) return;
        float t = progress(420, 0);
        if (t >= 1) return;
        float e = Ui.spring(t);
        float amp = mod.amp();
        float s = chat ? 1 : 1 - 0.2f * amp * (1 - e);
        float cx = ctx.method_51421() / 2f, cy = ctx.method_51443() / 2f;
        class_4587 m = ctx.method_51448();
        m.method_22903();
        m.method_46416(cx, cy + (1 - e) * amp * (chat ? 24f : 48f), 0);
        m.method_22905(s, s, 1f);
        m.method_46416(-cx, -cy, 0);
        pushed = true;
    }

    public static void screenEnd(Object screen, class_332 ctx) {
        if (pushed) ctx.method_51448().method_22909();
        pushed = false;
        GuiSwitch mod = GuiSwitch.instance;
        if (mod == null || screen instanceof Menu || screen instanceof Editor || screen instanceof Quick) return;
        int sw = ctx.method_51421(), sh = ctx.method_51443();
        if (!mod.on("anim.screen")) return;
        if (isA(screen, "net.minecraft.class_3928") || isA(screen, "net.minecraft.class_434")) loading(mod, ctx, sw, sh);
    }

    /** Kartu dengan titik berputar selama dunia dimuat. */
    private static void loading(GuiSwitch mod, class_332 ctx, int sw, int sh) {
        class_327 font = class_310.method_1551().field_1772;
        String text = "Entering world";
        float e = Ui.spring(progress(500, 0));
        int w = font.method_1727(text) + 44;
        int x = sw / 2 - w / 2, y = sh - 40 + Math.round((1 - e) * 40);
        Ui.batch(ctx, () -> {
            GuiSwitch.panel(ctx, GuiSwitch.type(), x, y, w, 24, 12, 1);
            double spin = System.currentTimeMillis() / 160.0;
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4;
                float lead = (float) (((spin - i) % 8 + 8) % 8) / 8f;
                int dx = x + 16 + (int) Math.round(Math.cos(angle) * 6), dy = y + 12 + (int) Math.round(Math.sin(angle) * 6);
                Ui.round(ctx, dx - 1, dy - 1, 3, 3, 1, Ui.alpha(mod.accent(), 1 - lead));
            }
            Ui.text(ctx, font, text, x + 30, y + 8, 1, 0xFFFFFFFF);
        });
    }

    /**
     * Semua tombol, slider, kolom teks, dan daftar (world, server, mod, pengaturan) masuk bergantian.
     * Tombol juga membesar halus saat disentuh.
     */
    public static void widgetStart(Object widget, class_332 ctx) {
        GuiSwitch mod = GuiSwitch.instance;
        boolean push = false;
        // isi daftar tidak dianimasikan dua kali
        if (widgetDepth++ == 0 && mod != null && mod.on("anim.button") && !container && lastScreen != null) {
            class_339 w = (class_339) widget;
            int sw = ctx.method_51421(), sh = ctx.method_51443();
            int ww = w.method_25368(), h = w.method_25364();
            boolean list = h > 60;
            float cx = w.method_46426() + ww / 2f, cy = w.method_46427() + h / 2f;
            float t = progress(460, list ? 40 : 260f * w.method_46427() / Math.max(1, sh));
            float e = t >= 1 ? 1 : Ui.spring(t);
            float now = (System.nanoTime() - START) / 1e9f;
            float[] s = HOVER.computeIfAbsent(widget, k -> new float[] { 0, now });
            float dt = Math.max(0, Math.min(0.1f, now - s[1]));
            s[1] = now;
            s[0] = Ui.approach(s[0], !list && w.method_49606() ? 1 : 0, dt, 14 * mod.speed());
            float grow = (list ? 1 : 0.7f + 0.3f * e) + 0.06f * s[0];
            float side = list || Math.abs(cx - sw / 2f) < 20 ? 0 : Math.signum(cx - sw / 2f);
            float amp = mod.amp();
            grow = 1 + (grow - 1) * amp;
            float dx = (1 - e) * side * 60 * amp, dy = (1 - e) * (list ? 60 : 30) * amp;
            if (Math.abs(grow - 1) > 0.002f || Math.abs(dy) > 0.05f) {
                class_4587 m = ctx.method_51448();
                m.method_22903();
                m.method_46416(cx + dx, cy + dy, 0);
                m.method_22905(grow, grow, 1f);
                m.method_46416(-cx, -cy, 0);
                push = true;
            }
        }
        WIDGETS.push(push);
    }

    public static void widgetEnd(class_332 ctx) {
        widgetDepth = Math.max(0, widgetDepth - 1);
        if (!WIDGETS.isEmpty() && WIDGETS.pop()) ctx.method_51448().method_22909();
    }

    /** true kalau latar gelap layar di dalam dunia harus disembunyikan. */
    public static boolean hideDark() {
        GuiSwitch mod = GuiSwitch.instance;
        return mod != null && mod.on("nodark") && class_310.method_1551().field_1687 != null;
    }
}

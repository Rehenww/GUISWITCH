package guiswitch;

import net.minecraft.*;

import java.util.*;

/** Island yang diperbesar dan bisa disentuh: status, notifikasi, dan tombol cepat. */
public class IslandScreen extends BaseScreen {
    private static final int V = 360, W = 320, ROWS = 5, GREY = 0xFF8D95A6, WHITE = 0xFFF2F4F8;
    private final GuiSwitch mod;
    private final long openedAt = System.nanoTime();
    private long closingAt;
    private Runnable after;
    private float scale = 1, height = 16;
    private long last = System.nanoTime();
    private final List<int[]> hits = new ArrayList<>();
    private final List<Runnable> actions = new ArrayList<>();
    private String message = "";
    private int panelLeft, panelRight;

    IslandScreen(GuiSwitch mod) {
        super(class_2561.method_43470("GuiSwitch"));
        this.mod = mod;
        Sounds.play("open");
    }

    /** Dipakai mixin chat: menyentuh pulau membuka versi besarnya. */
    public static boolean openFromClick(double x, double y) {
        GuiSwitch mod = GuiSwitch.instance;
        if (mod == null || !mod.on("hud") || !mod.on("island") || !Island.clicked(x, y)) return false;
        class_310.method_1551().method_1507(new IslandScreen(mod));
        return true;
    }

    @Override
    public void method_25394(class_332 ctx, int mouseX, int mouseY, float delta) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null || mc.field_1687 == null) return;
        Ui.lite = true;
        try {
            Ui.batch(ctx, () -> paint(ctx, mc));
        } catch (Throwable t) {
            System.err.println("[GuiSwitch] Island closed after an error: " + t);
            t.printStackTrace();
            mc.method_1507(null);
        } finally {
            Ui.lite = false;
        }
    }

    private float since(long t) {
        return mod.on("anim.screen") ? (System.nanoTime() - t) / 1e9f * mod.speed() : 100;
    }

    private void paint(class_332 ctx, class_310 mc) {
        class_327 font = mc.field_1772;
        class_746 p = mc.field_1724;
        float open = Ui.clamp(since(openedAt) / 0.35f), close = closingAt == 0 ? 0 : since(closingAt) / 0.18f;
        if (close >= 1) {
            mc.method_1507(null);
            if (after != null) after.run();
            return;
        }
        long nano = System.nanoTime();
        float dt = Math.min(0.1f, (nano - last) / 1e9f);
        last = nano;
        scale = ctx.method_51443() / (float) V;
        int vw = Math.round(ctx.method_51421() / scale);
        hits.clear();
        actions.clear();
        Number gui = mc.method_22683().method_4495();
        Ui.fine = Math.max(2, Math.min(8, (int) Math.round(gui.doubleValue() * scale)));
        Compat.push(ctx);
        Compat.scale(ctx, scale, scale);
        ctx.method_25294(0, 0, vw + 1, V + 1, Ui.alpha(0x80000000, open * (1 - close)));

        List<Island.Entry> notes = new ArrayList<>();
        for (Island.Entry e : Island.HISTORY) {
            if (notes.size() >= ROWS) break;
            notes.add(e);
        }
        float full = 22 + 34 + 26 + Math.max(1, notes.size()) * 25 + 30;
        height = mod.on("anim.screen") ? Ui.approach(height, full, dt, 14 * mod.speed()) : full;
        float grow = Ui.spring(open) * (1 - close);
        int w = Math.round(120 + (W - 120) * grow), h = Math.round(16 + (height - 16) * Math.min(1, grow));
        int left = (vw - w) / 2, top = 6;
        panelLeft = left;
        panelRight = left + w;
        Ui.surface(ctx, left, top, w, h, 12, 1);
        float a = Ui.clamp((open - 0.45f) / 0.55f) * (1 - Ui.clamp(close * 2));
        if (a > 0.03f) content(ctx, font, mc, p, notes, (vw - W) / 2, top, top + h, a);
        Compat.pop(ctx);
        Ui.fine = 0;
    }

    private void text(class_332 ctx, class_327 font, String s, float x, float y, int color, float a) {
        Ui.text(ctx, font, s, x, y, 1, Ui.alpha(color, a));
    }

    private String fit(class_327 font, String s, int width) {
        if (font.method_1727(s) <= width) return s;
        while (s.length() > 1 && font.method_1727(s + "..") > width) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    private void bar(class_332 ctx, class_327 font, String label, String value, float part, int color, int x, int y, int w, float a) {
        text(ctx, font, label, x, y, GREY, a);
        text(ctx, font, value, x + w - font.method_1727(value), y, WHITE, a);
        Ui.smooth(ctx, x, y + 10, w, 4, 2, Ui.alpha(0x40FFFFFF, a));
        int fill = Math.round(w * Ui.clamp(part));
        if (fill > 0) Ui.smooth(ctx, x, y + 10, Math.max(4, fill), 4, 2, Ui.alpha(color, a));
    }

    private void content(class_332 ctx, class_327 font, class_310 mc, class_746 p, List<Island.Entry> notes,
            int x, int top, int bottom, float a) {
        long time = mc.field_1687.method_8532();
        long t = (Math.floorMod(time, 24000L) + 6000) % 24000;
        String head = String.format(Locale.ROOT, "%02d:%02d   Day %d", t / 1000, (t % 1000) * 60 / 1000,
                Math.max(1, time / 24000 + 1));
        String fps = mc.method_47599() + " FPS";
        text(ctx, font, head, x + 12, top + 9, WHITE, a);
        text(ctx, font, fps, x + W - 12 - font.method_1727(fps), top + 9, GREY, a);
        int y = top + 24, col = (W - 48) / 3;
        float hp = p.method_6032(), max = Math.max(1, p.method_6063());
        bar(ctx, font, "Health", String.format(Locale.ROOT, "%.0f/%.0f", hp, max), hp / max, 0xFFFF6B6B, x + 12, y, col, a);
        try {
            int food = p.method_7344().method_7586();
            bar(ctx, font, "Hunger", food + "/20", food / 20f, 0xFFFFB454, x + 24 + col, y, col, a);
            bar(ctx, font, "Level " + p.field_7520, Math.round(p.field_7510 * 100) + "%", p.field_7510, 0xFF9CFF57,
                    x + 36 + col * 2, y, col, a);
        } catch (LinkageError ignored) {
            // bar dilewati kalau API tidak cocok
        }
        y += 24;
        String where = String.format(Locale.ROOT, "XYZ %d %d %d", (int) Math.floor(p.method_23317()),
                (int) Math.floor(p.method_23318()), (int) Math.floor(p.method_23321()));
        String biome = GuiSwitch.biomeName(mc, p);
        text(ctx, font, fit(font, biome == null ? where : where + "   " + biome, W - 24), x + 12, y + 4, WHITE, a);
        Waypoints.Point target = mod.waypoints.target();
        String goal = !message.isEmpty() ? message : target == null ? "No waypoint tracked"
                : target.name + "  " + Waypoints.distance(target, p) + " m " + Waypoints.bearing(target, p);
        text(ctx, font, fit(font, goal, W - 24), x + 12, y + 16, target == null ? GREY : Waypoints.tint(target), a);
        y += 30;

        if (notes.isEmpty()) {
            text(ctx, font, "No notifications yet", x + 12, y + 8, GREY, a);
            y += 25;
        }
        long now = System.currentTimeMillis();
        for (Island.Entry e : notes) {
            if (y + 23 > bottom) break;
            Ui.smooth(ctx, x + 8, y, W - 16, 23, 7, Ui.alpha(0x28FFFFFF, a));
            if (a > 0.5f) Island.icon(ctx, e.type, x + 13, y + 3, e.color);
            long age = Math.max(0, (now - e.at) / 1000);
            String when = age < 60 ? age + "s" : age / 60 + "m";
            text(ctx, font, fit(font, e.text, W - 80), x + 35, y + 3, WHITE, a);
            text(ctx, font, fit(font, e.sub, W - 80), x + 35, y + 13, e.color, a);
            text(ctx, font, when, x + W - 30 - font.method_1727(when), y + 8, GREY, a);
            text(ctx, font, "x", x + W - 20, y + 8, GREY, a);
            if (e.frac >= 0) {
                Ui.smooth(ctx, x + 35, y + 22, W - 90, 1, 0, Ui.alpha(0x40FFFFFF, a));
                Ui.smooth(ctx, x + 35, y + 22, Math.max(2, Math.round((W - 90) * e.frac)), 1, 0, Ui.alpha(e.color, a));
            }
            hit(x + 8, y, W - 16, 23, () -> mod.island.dismiss(e));
            y += 25;
        }
        int bw = (W - 16 - 18) / 4, by = bottom - 24;
        button(ctx, font, "Add point", x + 8, by, bw, a, () -> {
            Waypoints.Point added = mod.waypoints.addHere();
            message = added == null ? "Waypoint list is full" : "Saved " + added.name;
        });
        button(ctx, font, "Waypoints", x + 14 + bw, by, bw, a, () -> closeThen(() -> {
            Menu.open(Menu.WAYPOINTS);
            mc.method_1507(new Menu(mod));
        }));
        button(ctx, font, "Clear", x + 20 + bw * 2, by, bw, a, mod.island::clear);
        button(ctx, font, "Close", x + 26 + bw * 3, by, bw, a, this::method_25419);
    }

    private void button(class_332 ctx, class_327 font, String label, int x, int y, int w, float a, Runnable r) {
        Ui.smooth(ctx, x, y, w, 18, 6, Ui.alpha(Ui.mix(0x2B303C, Theme.accent(), 0.25f), a));
        text(ctx, font, label, x + (w - font.method_1727(label)) / 2f, y + 5, WHITE, a);
        hit(x, y, w, 18, r);
    }

    private void hit(int x, int y, int w, int h, Runnable r) {
        hits.add(new int[] { x, y, w, h });
        actions.add(r);
    }

    private void closeThen(Runnable r) {
        after = r;
        method_25419();
    }

    @Override
    protected boolean click(double x, double y, int button) {
        if (closingAt != 0) return true;
        double vx = x / scale, vy = y / scale;
        for (int i = 0; i < hits.size(); i++) {
            int[] h = hits.get(i);
            if (vx >= h[0] && vy >= h[1] && vx < h[0] + h[2] && vy < h[1] + h[3]) {
                Sounds.play("click");
                actions.get(i).run();
                return true;
            }
        }
        // sentuhan di luar panel menutup
        if (vy > 6 + height + 4 || vx < panelLeft - 4 || vx > panelRight + 4) method_25419();
        return true;
    }

    @Override
    public void method_25419() {
        if (closingAt == 0) {
            closingAt = System.nanoTime();
            Sounds.play("close");
        }
    }

    @Override
    public boolean method_25421() {
        return false;
    }
}

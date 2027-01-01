package guiswitch;

import java.util.*;
import net.minecraft.*;

/** Peta dunia layar penuh: geser, zoom halus, daftar waypoint, dan ketuk untuk memilih titik. */
public class MapScreen extends BaseScreen {
    private static final double[] LEVELS = { 0.125, 0.25, 0.5, 1, 2, 4, 8 };
    private static final int PANEL = 0xF012141C, EDGE = 0x30FFFFFF, DIM = 0xFF9AA5BA;
    private static final Maps.Surface surface = new Maps.Surface("map_world");
    private static int level = 3;

    private static final class Spot {
        final int x, y, w, h;
        final Runnable run;

        Spot(int x, int y, int w, int h, Runnable run) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.run = run;
        }

        boolean has(double mx, double my) {
            return mx >= x && my >= y && mx < x + w && my < y + h;
        }
    }

    private final GuiSwitch mod;
    private double viewX, viewZ, moved, scale = LEVELS[level];
    private boolean follow = true, pressed, list;
    private int[] picked; // x, z dunia
    private String message = "";
    private long messageAt, frameAt, askAt;
    private String asking = "";
    private final List<Spot> spots = new ArrayList<>();
    private class_332 ctx;
    private class_327 font;
    private int mx, my;

    MapScreen(GuiSwitch mod) {
        super(class_2561.method_43470("GuiSwitch World Map"));
        this.mod = mod;
    }

    private int screenX(double wx) {
        return ctx.method_51421() / 2 + (int) Math.round((wx - viewX) * scale);
    }

    private int screenY(double wz) {
        return ctx.method_51443() / 2 + (int) Math.round((wz - viewZ) * scale);
    }

    @Override
    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        class_310 mc = class_310.method_1551();
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) return;
        ctx = context;
        font = mc.field_1772;
        mx = mouseX;
        my = mouseY;
        int sw = ctx.method_51421(), sh = ctx.method_51443();
        long ms = System.currentTimeMillis();
        double target = LEVELS[level];
        scale += (target - scale) * Math.min(1, frameAt == 0 ? 1 : (ms - frameAt) / 90.0);
        if (Math.abs(scale - target) < target * 0.02) scale = target;
        frameAt = ms;
        if (follow) {
            viewX = p.method_23317();
            viewZ = p.method_23321();
        }
        spots.clear();
        String dim = Waypoints.dimension(mc);
        Ui.batch(ctx, () -> {
            ctx.method_25294(0, 0, sw, sh, Maps.EMPTY);
            Atlas atlas = Maps.atlas();
            if (atlas != null) surface.show(ctx, mc, 0, 0, sw, sh, atlas, viewX, viewZ, scale, 0, 0, null);
            for (Waypoints.Point w : mod.waypoints.all()) {
                if (!w.dim.equals(dim)) continue;
                int x = screenX(w.x + 0.5), y = screenY(w.z + 0.5);
                if (x < -40 || y < -20 || x > sw + 40 || y > sh + 30) continue;
                Maps.pin(ctx, x, y, Waypoints.tint(w));
                pill(w.name + "  " + Waypoints.distance(w, p) + " m", x, y + 3, Waypoints.tint(w));
            }
            if (mod.on("map.entities") && scale >= 0.5) {
                int hx = screenX(p.method_23317()), hy = screenY(p.method_23321());
                Maps.entities(ctx, mc, p, hx, hy, scale, 0, Math.max(sw, sh), false);
            }
            int px = screenX(p.method_23317()), py = screenY(p.method_23321());
            float pulse = ms % 1600 / 1600f;
            int ring = 7 + Math.round(pulse * 9);
            Ui.ring(ctx, px - ring, py - ring, ring * 2, ring * 2, ring, Ui.alpha(Theme.accent(), 1 - pulse));
            Maps.arrow(ctx, px, py, p.method_36454());
            if (picked != null) {
                int x = screenX(picked[0] + 0.5), y = screenY(picked[1] + 0.5), r = 6 + (int) (ms / 300 % 2);
                Ui.ring(ctx, x - r, y - r, r * 2, r * 2, r, 0xFFFFFFFF);
                ctx.method_25294(x - 1, y - 1, x + 1, y + 1, 0xFFFFFFFF);
            }
            info(mc, p, dim);
            compass(sw - 24, 24);
            sideButtons(sw, sh);
            scaleBar(sh);
            bottomButtons(sw, sh, mc, p);
            if (list) waypointList(p, dim, sh);
            if (ms - messageAt < 2500) pill(message, sw / 2, sh - 46, Theme.accent());
        });
    }

    private void card(int x, int y, int w, int h) {
        Ui.smooth(ctx, x - 1, y - 1, w + 2, h + 2, 9, EDGE);
        Ui.smooth(ctx, x, y, w, h, 8, PANEL);
    }

    private void write(String s, int x, int y, int color) {
        Ui.text(ctx, font, s, x, y, 1, color);
    }

    private void pill(String s, int cx, int y, int color) {
        int w = font.method_1727(s) + 10;
        Ui.smooth(ctx, cx - w / 2, y, w, 13, 6, 0xD012141C);
        write(s, cx - w / 2 + 5, y + 3, color);
    }

    private void info(class_310 mc, class_746 p, String dim) {
        double wx = viewX + (mx - ctx.method_51421() / 2) / scale, wz = viewZ + (my - ctx.method_51443() / 2) / scale;
        String biome = GuiSwitch.biomeName(mc, p);
        String where = Island.pretty(dim) + (biome == null ? "" : "  |  " + biome);
        String at = picked != null ? "Selected  X " + picked[0] + "  Z " + picked[1]
                : "Cursor  X " + (int) Math.floor(wx) + "  Z " + (int) Math.floor(wz);
        int w = Math.max(120, Math.max(font.method_1727(where), font.method_1727(at)) + 18);
        card(6, 6, w, 44);
        ctx.method_25294(12, 11, 14, 21, Theme.accent());
        write("WORLD MAP", 18, 12, 0xFFFFFFFF);
        write(where, 12, 25, DIM);
        write(at, 12, 37, picked != null ? Theme.accent() : 0xFFD6DCE8);
    }

    private void compass(int cx, int cy) {
        card(cx - 17, cy - 18, 35, 37);
        for (int i = 0; i < 11; i++) {
            int half = i / 3;
            ctx.method_25294(cx - half, cy - 8 + i, cx + half + 1, cy - 7 + i, 0xFFE0394B);
            ctx.method_25294(cx - (10 - i) / 3, cy + 3 + i, cx + (10 - i) / 3 + 1, cy + 4 + i, 0xFF8791A6);
        }
        write("N", cx - 2, cy - 16, 0xFFFFFFFF);
    }

    private void button(int x, int y, int w, int h, boolean on, String text, Runnable run) {
        boolean over = mx >= x && my >= y && mx < x + w && my < y + h;
        Ui.smooth(ctx, x - 1, y - 1, w + 2, h + 2, 8, on ? Theme.accent() : EDGE);
        Ui.smooth(ctx, x, y, w, h, 7, over ? Ui.mix(0xFF12141C, Theme.accent(), 0.4f) : on ? Ui.mix(0xFF12141C, Theme.accent(), 0.28f) : PANEL);
        if (text != null) write(text, x + (w - font.method_1727(text)) / 2, y + (h - 7) / 2, 0xFFFFFFFF);
        spots.add(new Spot(x, y, w, h, run));
    }

    private void sideButtons(int sw, int sh) {
        int x = sw - 30, y = sh / 2 - 50;
        button(x, y, 24, 24, false, null, () -> level = Math.min(LEVELS.length - 1, level + 1));
        ctx.method_25294(x + 7, y + 11, x + 17, y + 13, 0xFFFFFFFF);
        ctx.method_25294(x + 11, y + 7, x + 13, y + 17, 0xFFFFFFFF);
        button(x, y + 28, 24, 24, false, null, () -> level = Math.max(0, level - 1));
        ctx.method_25294(x + 7, y + 39, x + 17, y + 41, 0xFFFFFFFF);
        button(x, y + 56, 24, 24, follow, null, () -> {
            follow = true;
            picked = null;
        });
        Ui.ring(ctx, x + 6, y + 62, 12, 12, 6, 0xFFFFFFFF);
        ctx.method_25294(x + 11, y + 67, x + 13, y + 69, 0xFFFFFFFF);
        button(x, y + 84, 24, 24, list, null, () -> list = !list);
        for (int i = 0; i < 3; i++) {
            ctx.method_25294(x + 6, y + 90 + i * 5, x + 8, y + 92 + i * 5, 0xFFFFFFFF);
            ctx.method_25294(x + 10, y + 90 + i * 5, x + 18, y + 92 + i * 5, 0xFFFFFFFF);
        }
    }

    private void scaleBar(int sh) {
        int blocks = 16;
        while (blocks * scale < 48) blocks *= 2;
        int w = (int) Math.round(blocks * scale);
        card(6, sh - 28, w + 16, 22);
        ctx.method_25294(14, sh - 12, 14 + w, sh - 10, 0xFFFFFFFF);
        ctx.method_25294(14, sh - 16, 16, sh - 10, 0xFFFFFFFF);
        ctx.method_25294(12 + w, sh - 16, 14 + w, sh - 10, 0xFFFFFFFF);
        write(blocks + " blocks", 14, sh - 24, DIM);
    }

    private void bottomButtons(int sw, int sh, class_310 mc, class_746 p) {
        button(sw / 2 - 64, sh - 28, 88, 22, picked != null, "Add waypoint", () -> {
            int x = picked != null ? picked[0] : (int) Math.floor(viewX), z = picked != null ? picked[1] : (int) Math.floor(viewZ);
            mod.waypoints.world(mc);
            // tinggi titik yang jauh tidak diketahui, pakai tinggi pemain
            Waypoints.Point made = mod.waypoints.add("", x, (int) Math.floor(p.method_23318()), z, Waypoints.dimension(mc));
            message = made == null ? "Waypoint list is full" : made.name + " added";
            messageAt = System.currentTimeMillis();
            picked = null;
        });
        button(sw / 2 + 30, sh - 28, 46, 22, false, "Close", this::method_25419);
    }

    private void waypointList(class_746 p, String dim, int sh) {
        List<Waypoints.Point> here = new ArrayList<>();
        for (Waypoints.Point w : mod.waypoints.all()) if (w.dim.equals(dim)) here.add(w);
        here.sort(Comparator.comparingInt(w -> Waypoints.distance(w, p)));
        int rows = Math.min(here.size(), Math.max(1, (sh - 110) / 18));
        card(6, 56, 176, 20 + Math.max(1, rows) * 18);
        write("Waypoints (" + here.size() + ")", 12, 62, DIM);
        if (here.isEmpty()) write("None yet. Tap the map.", 12, 78, 0xFFFFFFFF);
        for (int i = 0; i < rows; i++) {
            Waypoints.Point w = here.get(i);
            int y = 73 + i * 18;
            if (mx >= 9 && mx < 153 && my >= y && my < y + 17) Ui.smooth(ctx, 9, y, 144, 17, 5, 0x30FFFFFF);
            Maps.dot(ctx, 16, y + 8, Waypoints.tint(w));
            // hapus: ketuk dua kali supaya tidak terhapus tidak sengaja
            boolean sure = asking.equals(w.name) && System.currentTimeMillis() - askAt < 3000;
            Ui.smooth(ctx, 158, y + 2, 20, 13, 5, sure ? 0xFFE0394B : 0x30FFFFFF);
            write(sure ? "ok?" : "x", sure ? 160 : 166, y + 5, 0xFFFFFFFF);
            spots.add(new Spot(156, y, 24, 17, () -> {
                if (asking.equals(w.name) && System.currentTimeMillis() - askAt < 3000) {
                    mod.waypoints.delete(w.name);
                    message = w.name + " deleted";
                    messageAt = System.currentTimeMillis();
                    asking = "";
                } else {
                    asking = w.name;
                    askAt = System.currentTimeMillis();
                }
            }));
            String far = Waypoints.distance(w, p) + " m", name = w.name;
            while (name.length() > 1 && font.method_1727(name) > 118 - font.method_1727(far)) name = name.substring(0, name.length() - 1);
            write(name, 24, y + 5, 0xFFFFFFFF);
            write(far, 150 - font.method_1727(far), y + 5, DIM);
            spots.add(new Spot(9, y, 144, 17, () -> {
                follow = false;
                viewX = w.x + 0.5;
                viewZ = w.z + 0.5;
                picked = new int[] { w.x, w.z };
            }));
        }
    }

    @Override
    protected boolean click(double x, double y, int button) {
        for (Spot s : spots) {
            if (!s.has(x, y)) continue;
            pressed = false;
            Sounds.play("click");
            s.run.run();
            return true;
        }
        pressed = true;
        moved = 0;
        return true;
    }

    @Override
    protected boolean drag(double x, double y, int button, double dx, double dy) {
        if (!pressed) return true;
        moved += Math.abs(dx) + Math.abs(dy);
        if (moved > 3) {
            follow = false;
            viewX -= dx / scale;
            viewZ -= dy / scale;
        }
        return true;
    }

    @Override
    protected boolean release(double x, double y, int button) {
        if (pressed && moved <= 3) {
            picked = new int[] { (int) Math.floor(viewX + (x - field_22789 / 2) / scale),
                    (int) Math.floor(viewZ + (y - field_22790 / 2) / scale) };
        }
        pressed = false;
        return true;
    }

    @Override
    public boolean method_25401(double x, double y, double horizontal, double vertical) {
        level = Math.max(0, Math.min(LEVELS.length - 1, level + (vertical > 0 ? 1 : vertical < 0 ? -1 : 0)));
        return true;
    }

    @Override
    public void method_25432() {
        surface.close(class_310.method_1551());
        Maps.save();
    }

    @Override
    public boolean method_25421() {
        return false;
    }
}

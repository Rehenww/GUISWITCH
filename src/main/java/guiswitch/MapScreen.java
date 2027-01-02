package guiswitch;

import java.util.*;
import net.minecraft.*;

/** Peta dunia layar penuh: geser, zoom halus, daftar waypoint, dan ketuk untuk memilih titik. */
public class MapScreen extends BaseScreen {
    private static final double[] LEVELS = { 0.125, 0.25, 0.5, 1, 2, 4, 8 };
    private static final int PANEL = 0xF012141C, EDGE = 0x30FFFFFF, DIM = 0xFF9AA5BA;
    private static final Maps.Surface surface = new Maps.Surface("map_world");
    private static final Maps.Surface sharp = new Maps.Surface("map_world_hd");
    static { sharp.rest = 2000; }
    private boolean wasFine;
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
    private boolean follow = true, pressed, list, options, bare;
    private static boolean grid;
    // dimensi lain yang sedang dilihat; null = tempat pemain berada
    private String viewing, pickedName;
    private Atlas other;
    private double tapX, tapY;
    private long tapAt;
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
        String dim = Waypoints.dimension(mc);
        if (dim.equals(viewing)) {
            viewing = null;
            other = null;
        }
        String shown = viewing == null ? dim : viewing;
        if (follow && viewing == null) {
            viewX = p.method_23317();
            viewZ = p.method_23321();
        }
        spots.clear();
        Ui.batch(ctx, () -> {
            ctx.method_25294(0, 0, sw, sh, Maps.EMPTY);
            Atlas atlas = viewing == null ? Maps.atlas() : other;
            if (atlas != null) terrain(mc, atlas, sw, sh);
            if (grid && scale >= 1) chunkGrid(sw, sh);
            if (viewing == null) trail(p, shown);
            for (Waypoints.Point w : mod.waypoints.all()) {
                if (!w.dim.equals(shown)) continue;
                int x = screenX(w.x + 0.5), y = screenY(w.z + 0.5);
                if (x < -40 || y < -20 || x > sw + 40 || y > sh + 30) continue;
                Maps.pin(ctx, x, y, Waypoints.tint(w));
                if (!bare) pill(viewing == null ? w.name + "  " + Waypoints.distance(w, p) + " m" : w.name, x, y + 3, Waypoints.tint(w));
            }
            if (viewing == null && mod.on("map.entities") && scale >= 0.5) {
                int hx = screenX(p.method_23317()), hy = screenY(p.method_23321());
                Maps.entities(ctx, mc, p, hx, hy, scale, 0, Math.max(sw, sh), false,
                        scale >= 2 ? 16 : scale >= 1 ? 13 : 10, scale >= 1 && mod.on("map.names"));
            }
            if (viewing == null) you(p, sw, sh, ms);
            if (picked != null) {
                int x = screenX(picked[0] + 0.5), y = screenY(picked[1] + 0.5), r = 6 + (int) (ms / 300 % 2);
                Ui.ring(ctx, x - r, y - r, r * 2, r * 2, r, 0xFFFFFFFF);
                ctx.method_25294(x - 1, y - 1, x + 1, y + 1, 0xFFFFFFFF);
            }
            if (bare) {
                button(sw / 2 - 30, sh - 28, 60, 22, false, "Show", () -> bare = false);
                return;
            }
            info(mc, p, dim, shown);
            compass(sw - 24, 24);
            sideButtons(sw, sh, dim);
            scaleBar(sh);
            bottomButtons(sw, sh, mc, p, shown);
            if (list) waypointList(p, shown, sh);
            if (options) optionsCard(sw, sh, mc, p, dim, shown);
            if (ms - messageAt < 2500) pill(message, sw / 2, sh - 46, Theme.accent());
        });
    }

    /** Panah pemain; kalau di luar layar, ditempel di tepi beserta jaraknya. */
    private void you(class_746 p, int sw, int sh, long ms) {
        int px = screenX(p.method_23317()), py = screenY(p.method_23321());
        if (px >= 0 && py >= 0 && px < sw && py < sh) {
            float pulse = ms % 1600 / 1600f;
            int ring = 7 + Math.round(pulse * 9);
            Ui.ring(ctx, px - ring, py - ring, ring * 2, ring * 2, ring, Ui.alpha(Theme.accent(), 1 - pulse));
            Maps.arrow(ctx, px, py, p.method_36454());
            return;
        }
        double dx = px - sw / 2.0, dy = py - sh / 2.0;
        double k = Math.min((sw / 2.0 - 44) / Math.max(1, Math.abs(dx)), (sh / 2.0 - 44) / Math.max(1, Math.abs(dy)));
        int x = sw / 2 + (int) (dx * k), y = sh / 2 + (int) (dy * k);
        Maps.dot(ctx, x, y, Theme.accent());
        pill("You  " + (int) Math.round(Math.hypot(p.method_23317() - viewX, p.method_23321() - viewZ)) + " m", x, y + 5, Theme.accent());
    }

    /** Garis titik-titik dari pemain ke waypoint yang dilacak. */
    private void trail(class_746 p, String dim) {
        Waypoints.Point t = mod.waypoints.target();
        if (t == null || !t.dim.equals(dim)) return;
        int x1 = screenX(p.method_23317()), y1 = screenY(p.method_23321()), x2 = screenX(t.x + 0.5), y2 = screenY(t.z + 0.5);
        double length = Math.hypot(x2 - x1, y2 - y1);
        int dots = (int) Math.min(90, length / 9);
        float move = System.currentTimeMillis() % 600 / 600f;
        for (int i = 0; i < dots; i++) {
            double k = (i + move) / dots;
            int x = x1 + (int) Math.round((x2 - x1) * k), y = y1 + (int) Math.round((y2 - y1) * k);
            ctx.method_25294(x - 1, y - 1, x + 2, y + 2, 0xB00C0E14);
            ctx.method_25294(x, y, x + 1, y + 1, Waypoints.tint(t) | 0xFF000000);
        }
    }

    private void chunkGrid(int sw, int sh) {
        int first = (int) Math.floor((viewX - sw / 2.0 / scale) / 16) * 16;
        for (int wx = first; screenX(wx) < sw; wx += 16) ctx.method_25294(screenX(wx), 0, screenX(wx) + 1, sh, 0x30FFFFFF);
        first = (int) Math.floor((viewZ - sh / 2.0 / scale) / 16) * 16;
        for (int wz = first; screenY(wz) < sh; wz += 16) ctx.method_25294(0, screenY(wz), sw, screenY(wz) + 1, 0x30FFFFFF);
    }

    /** Arah mata angin dari pemain ke suatu titik. */
    static String direction(double dx, double dz) {
        String[] names = { "N", "NE", "E", "SE", "S", "SW", "W", "NW" };
        return names[Math.floorMod((int) Math.round(Math.atan2(dx, -dz) / (Math.PI / 4)), 8)];
    }

    /** Faktor koordinat Overworld <-> Nether. */
    static double ratio(String from, String to) {
        boolean a = from.endsWith("the_nether"), b = to.endsWith("the_nether");
        return a == b ? 1 : a ? 8 : 0.125;
    }

    private void view(class_310 mc, class_746 p, String here, String next) {
        double k = ratio(viewing == null ? here : viewing, next);
        viewX *= k;
        viewZ *= k;
        picked = null;
        pickedName = null;
        follow = false;
        if (next.equals(here)) {
            viewing = null;
            other = null;
            follow = true;
        } else {
            viewing = next;
            other = new Atlas(Maps.folder(mod, mc, next));
        }
    }

    /**
     * Diam dan zoom jauh: gambar dua kali lebih rapat supaya detailnya keluar. Selagi digeser, memuat,
     * atau zoom dekat (satu blok sudah besar) dipakai ukuran biasa supaya tetap ringan di HP.
     */
    private void terrain(class_310 mc, Atlas atlas, int sw, int sh) {
        boolean fine = scale >= 0.5 && scale <= 1 && !(pressed && moved > 3) && !atlas.pending;
        if (!fine) {
            surface.show(ctx, mc, 0, 0, sw, sh, atlas, viewX, viewZ, scale, 0, 0, null);
        } else {
            if (!wasFine) sharp.stale();
            Compat.push(ctx);
            Compat.scale(ctx, 0.5f, 0.5f);
            sharp.show(ctx, mc, 0, 0, sw * 2, sh * 2, atlas, viewX, viewZ, scale * 2, 0, 0, null);
            Compat.pop(ctx);
        }
        wasFine = fine;
    }

    private void optionsCard(int sw, int sh, class_310 mc, class_746 p, String here, String shown) {
        int w = 128, x = sw - 40 - w, y = Math.max(30, sh / 2 - 74);
        card(x, y, w, 136);
        button(x + 4, y + 4, w - 8, 18, viewing != null, "Map: " + Island.pretty(shown), () -> {
            List<String> all = new ArrayList<>(Arrays.asList("minecraft:overworld", "minecraft:the_nether", "minecraft:the_end"));
            if (!all.contains(here)) all.add(here);
            view(mc, p, here, all.get((all.indexOf(shown) + 1) % all.size()));
        });
        button(x + 4, y + 26, w - 8, 18, grid, grid ? "Chunk grid: On" : "Chunk grid: Off", () -> grid = !grid);
        int cave = Math.floorMod(mod.number("map.cave", 0), Maps.CAVE_NAMES.length);
        button(x + 4, y + 48, w - 8, 18, cave == 2, "Cave map: " + Maps.CAVE_NAMES[cave],
                () -> mod.set("map.cave", (cave + 1) % Maps.CAVE_NAMES.length));
        boolean heads = mod.on("map.heads"), names = mod.on("map.names");
        button(x + 4, y + 70, w - 8, 18, heads, heads ? "Mob heads: On" : "Mob heads: Off",
                () -> {
                    mod.flip("map.heads");
                    mod.save();
                });
        button(x + 4, y + 92, w - 8, 18, names, names ? "Mob names: On" : "Mob names: Off",
                () -> {
                    mod.flip("map.names");
                    mod.save();
                });
        button(x + 4, y + 114, w - 8, 18, false, "Hide buttons", () -> {
            bare = true;
            options = false;
            list = false;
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

    private void info(class_310 mc, class_746 p, String here, String dim) {
        double wx = viewX + (mx - ctx.method_51421() / 2) / scale, wz = viewZ + (my - ctx.method_51443() / 2) / scale;
        String biome = viewing == null ? GuiSwitch.biomeName(mc, p) : null;
        String where = Island.pretty(dim) + (viewing == null && Maps.caving() ? "  |  Cave" : biome == null ? "" : "  |  " + biome);
        String at = picked != null ? "Selected  X " + picked[0] + "  Z " + picked[1]
                : "Cursor  X " + (int) Math.floor(wx) + "  Z " + (int) Math.floor(wz);
        // titik terpilih: jarak, arah, dan koordinat pasangannya di Nether/Overworld
        String more = "";
        if (picked != null) {
            if (dim.equals(here)) {
                double dx = picked[0] + 0.5 - p.method_23317(), dz = picked[1] + 0.5 - p.method_23321();
                more = (int) Math.round(Math.hypot(dx, dz)) + " m " + direction(dx, dz);
            }
            if (!dim.endsWith("the_end")) {
                String pair = dim.endsWith("the_nether") ? "minecraft:overworld" : "minecraft:the_nether";
                double k = ratio(dim, pair);
                more += (more.isEmpty() ? "" : "  |  ") + Island.pretty(pair) + " "
                        + (int) Math.floor(picked[0] * k) + ", " + (int) Math.floor(picked[1] * k);
            }
            if (pickedName != null) where = pickedName;
        }
        int w = Math.max(120, Math.max(font.method_1727(where), font.method_1727(at)) + 18);
        w = Math.min(Math.max(w, font.method_1727(more) + 18), ctx.method_51421() - 56);
        card(6, 6, w, more.isEmpty() ? 44 : 56);
        if (!more.isEmpty()) write(more, 12, 49, DIM);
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

    private void sideButtons(int sw, int sh, String here) {
        int x = sw - 30, y = Math.max(46, sh / 2 - 64);
        button(x, y, 24, 24, false, null, () -> level = Math.min(LEVELS.length - 1, level + 1));
        ctx.method_25294(x + 7, y + 11, x + 17, y + 13, 0xFFFFFFFF);
        ctx.method_25294(x + 11, y + 7, x + 13, y + 17, 0xFFFFFFFF);
        button(x, y + 28, 24, 24, false, null, () -> level = Math.max(0, level - 1));
        ctx.method_25294(x + 7, y + 39, x + 17, y + 41, 0xFFFFFFFF);
        button(x, y + 56, 24, 24, follow && viewing == null, null, () -> {
            viewing = null;
            other = null;
            follow = true;
            picked = null;
            pickedName = null;
        });
        Ui.ring(ctx, x + 6, y + 62, 12, 12, 6, 0xFFFFFFFF);
        ctx.method_25294(x + 11, y + 67, x + 13, y + 69, 0xFFFFFFFF);
        button(x, y + 84, 24, 24, list, null, () -> list = !list);
        button(x, y + 112, 24, 24, options, null, () -> options = !options);
        for (int i = 0; i < 3; i++) ctx.method_25294(x + 6 + i * 5, y + 123, x + 8 + i * 5, y + 125, 0xFFFFFFFF);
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

    private void bottomButtons(int sw, int sh, class_310 mc, class_746 p, String dim) {
        boolean named = pickedName != null;
        int width = named ? 88 + 6 + 58 + 6 + 46 : 88 + 6 + 46, x0 = sw / 2 - width / 2;
        button(x0, sh - 28, 88, 22, picked != null && !named, "Add waypoint", () -> {
            int x = picked != null ? picked[0] : (int) Math.floor(viewX), z = picked != null ? picked[1] : (int) Math.floor(viewZ);
            mod.waypoints.world(mc);
            // tinggi titik yang jauh tidak diketahui, pakai tinggi pemain
            Waypoints.Point made = mod.waypoints.add("", x, (int) Math.floor(p.method_23318()), z, dim);
            message = made == null ? "Waypoint list is full" : made.name + " added";
            messageAt = System.currentTimeMillis();
            picked = null;
            pickedName = null;
        });
        if (named) {
            Waypoints.Point target = mod.waypoints.target();
            boolean tracked = target != null && target.name.equals(pickedName);
            button(x0 + 94, sh - 28, 58, 22, tracked, tracked ? "Untrack" : "Track",
                    () -> mod.waypoints.track(tracked ? "" : pickedName));
        }
        button(x0 + width - 46, sh - 28, 46, 22, false, "Close", this::method_25419);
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
                pickedName = w.name;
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
        if (pressed && moved <= 3) tap(x, y, System.currentTimeMillis());
        pressed = false;
        return true;
    }

    /** Ketuk penanda untuk memilih waypoint, ketuk dua kali untuk memperbesar di titik itu. */
    private void tap(double x, double y, long now) {
        double wx = viewX + (x - field_22789 / 2) / scale, wz = viewZ + (y - field_22790 / 2) / scale;
        boolean twice = now - tapAt < 350 && Math.hypot(x - tapX, y - tapY) < 12;
        tapAt = twice ? 0 : now;
        tapX = x;
        tapY = y;
        if (twice) {
            if (level < LEVELS.length - 1) level++;
            follow = false;
            viewX = wx;
            viewZ = wz;
            return;
        }
        picked = new int[] { (int) Math.floor(wx), (int) Math.floor(wz) };
        pickedName = null;
        String dim = viewing != null ? viewing : Waypoints.dimension(class_310.method_1551());
        double best = 13;
        for (Waypoints.Point w : mod.waypoints.all()) {
            if (!w.dim.equals(dim)) continue;
            // kepala penanda ada sedikit di atas titiknya
            double dx = (w.x + 0.5 - wx) * scale, dy = (w.z + 0.5 - wz) * scale - 6;
            if (Math.hypot(dx, dy) < best) {
                best = Math.hypot(dx, dy);
                picked = new int[] { w.x, w.z };
                pickedName = w.name;
            }
        }
    }

    @Override
    public boolean method_25401(double x, double y, double horizontal, double vertical) {
        level = Math.max(0, Math.min(LEVELS.length - 1, level + (vertical > 0 ? 1 : vertical < 0 ? -1 : 0)));
        return true;
    }

    @Override
    public void method_25432() {
        surface.close(class_310.method_1551());
        sharp.close(class_310.method_1551());
        Maps.save();
    }

    @Override
    public boolean method_25421() {
        return false;
    }
}

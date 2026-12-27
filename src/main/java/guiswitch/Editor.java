package guiswitch;

import java.util.*;
import net.minecraft.*;

/**
 * Editor layout: geser dengan jari, snap ke grid dan garis bantu, ubah ukuran lewat pegangan sudut,
 * transparansi lewat slider, geser halus per piksel, dan undo.
 */
public class Editor extends BaseScreen {
    private static final int NONE = 0, MOVE = 1, SIZE = 2, ALPHA = 3, UNDO_MAX = 60;
    private static final int[] GRIDS = { 0, 4, 8, 16 };

    private final GuiSwitch mod;
    private final int[][] boxes = new int[GuiSwitch.KEYS.length][]; // x, y, lebar, tinggi (yang terlihat)
    private final int[][] offsets = new int[GuiSwitch.KEYS.length][]; // jarak kotak dari titik posisi
    private final ArrayDeque<Properties> history = new ArrayDeque<>();
    private final List<Button> buttons = new ArrayList<>();
    private int selected = -1, mode = NONE, grabX, grabY, sw, sh, guideX = -1, guideY = -1;
    private int startSize, startScale;
    private boolean flipped, folded, changed;
    private int[] panel, track;
    private float panelScale = 1;
    private Properties before;

    private static final class Button {
        final int x, y, w;
        final String label;
        final Runnable action;
        final boolean on;

        Button(int x, int y, int w, String label, boolean on, Runnable action) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.label = label;
            this.on = on;
            this.action = action;
        }
    }

    Editor(GuiSwitch mod) {
        super(class_2561.method_43470("GuiSwitch"));
        this.mod = mod;
    }

    @Override
    public void method_25394(class_332 ctx, int mouseX, int mouseY, float delta) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null || mc.field_1687 == null) return;
        class_327 font = mc.field_1772;
        sw = ctx.method_51421();
        sh = ctx.method_51443();
        if (mode != NONE) track(mouseX, mouseY);
        Ui.lite = true;
        try {
            Ui.batch(ctx, () -> paint(ctx, mc, font));
        } finally {
            Ui.lite = false;
        }
    }

    private int grid() {
        int g = mod.number("editor.grid", 8);
        for (int v : GRIDS) if (v == g) return v;
        return 8;
    }

    private void paint(class_332 ctx, class_310 mc, class_327 font) {
        ctx.method_25294(0, 0, sw, sh, 0x60000000);
        lines(ctx);
        GuiSwitch.previewName = true;
        try {
            // yang mati digambar dulu supaya berada di bawah gambar HUD yang aktif
            for (int n = 0; n < GuiSwitch.KEYS.length * 2; n++) {
                int i = n % GuiSwitch.KEYS.length;
                String key = GuiSwitch.KEYS[i];
                boolean live = i == selected || mod.on(key);
                if (live != (n >= GuiSwitch.KEYS.length)) continue;
                element(ctx, mc, font, i, key, live);
                if (!mod.on(key)) rect(ctx, boxes[i], 0x60FF0000);
                if (i != selected) outline(ctx, boxes[i], 0x50FFFFFF);
            }
        } finally {
            GuiSwitch.previewName = false;
        }
        if (guideX >= 0) ctx.method_25294(guideX, 0, guideX + 1, sh, 0xFFFF4FD8);
        if (guideY >= 0) ctx.method_25294(0, guideY, sw, guideY + 1, 0xFFFF4FD8);
        if (selected >= 0 && boxes[selected] != null) {
            int[] b = boxes[selected];
            outline(ctx, b, Theme.accent());
            int[] h = handle();
            Ui.round(ctx, h[0], h[1], 9, 9, 4, Theme.accent());
            ctx.method_25294(h[0] + 3, h[1] + 3, h[0] + 6, h[1] + 6, 0xFFFFFFFF);
        }
        buttons.clear();
        // panel disembunyikan selama menggeser supaya layar lega
        if (mode == MOVE || mode == SIZE) {
            panel = null;
            String at = readout();
            int w = font.method_1727(at) + 12;
            label(ctx, font, at, (sw - w) / 2, boxes[selected][1] < 24 ? sh - 18 : 4, w);
        } else {
            panel(ctx, font);
        }
    }

    private void element(class_332 ctx, class_310 mc, class_327 font, int i, String key, boolean live) {
        int[] p = mod.place(key, sw, sh);
        float k = mod.elementScale(key);
        int[] size;
        if (live) { // yang aktif digambar asli
            size = mod.styled(key, ctx, mc, p[0], p[1], 1, i);
            if (size == null) size = sample(ctx, font, key, i, p[0], p[1]);
            else mod.sizes[i] = size;
        } else {
            size = mod.sizes[i];
            if (size == null) size = new int[] { font.method_1727(GuiSwitch.NAMES[i]) + 8, 13 };
        }
        int w = Math.round(size[0] * k), h = Math.round(size[1] * k);
        int x = p[0], y = p[1];
        if (key.equals("island") && live && mod.island.areaFresh()) { // pulau berpusat di x + 100
            int[] a = mod.island.area();
            x = a[0];
            y = a[1];
            w = a[2] - a[0];
            h = a[3] - a[1];
        }
        x = Math.max(0, Math.min(x, sw - w));
        y = Math.max(0, Math.min(y, sh - h));
        boxes[i] = new int[] { x, y, w, h };
        offsets[i] = key.equals("island") ? new int[] { x - p[0], y - p[1] } : new int[2];
        if (!live) placeholder(ctx, font, key, i, x, y, w, h);
    }

    private void lines(class_332 ctx) {
        int g = grid();
        if (g == 0) return;
        if (g < 8) g *= 2;
        for (int x = sw / 2 % g; x < sw; x += g) ctx.method_25294(x, 0, x + 1, sh, 0x14FFFFFF);
        for (int y = sh / 2 % g; y < sh; y += g) ctx.method_25294(0, y, sw, y + 1, 0x14FFFFFF);
        ctx.method_25294(sw / 2, 0, sw / 2 + 1, sh, 0x40FFFFFF);
        ctx.method_25294(0, sh / 2, sw, sh / 2 + 1, 0x40FFFFFF);
    }

    /** Contoh isi untuk elemen yang sedang tidak punya data (tangan kosong, tanpa efek, dan sebagainya). */
    private int[] sample(class_332 ctx, class_327 font, String key, int i, int x, int y) {
        String text;
        switch (key) {
            case "armor": text = "Helmet  407/407"; break;
            case "mainhand": text = "Sword  2031/2031"; break;
            case "offhand": text = "Shield  336/336"; break;
            case "effects": text = "Speed II  1:30"; break;
            case "target": text = "Oak Log  -  Axe"; break;
            case "count": text = "x64"; break;
            case "waypoint": text = "Home  63 m W"; break;
            default: text = GuiSwitch.NAMES[i];
        }
        return GuiSwitch.textPill(ctx, font, text, x, y);
    }

    private int corner(String key) {
        int own = mod.number(key + ".r", -1);
        if (own >= 0) return own;
        int type = GuiSwitch.type();
        return key.equals("island") && type == GuiSwitch.DYNAMIC ? mod.number("hud.round", 11) : GuiSwitch.cornerFor(type);
    }

    private void placeholder(class_332 ctx, class_327 font, String key, int i, int x, int y, int w, int h) {
        Ui.round(ctx, x, y, w, h, Math.min(corner(key), Math.min(w, h) / 2), 0x60000000);
        String name = GuiSwitch.NAMES[i];
        if (font.method_1727(name) <= w - 4 && h >= 9) GuiSwitch.draw(ctx, font, name, x + 4, y + Math.max(1, (h - 8) / 2), GuiSwitch.WHITE);
    }

    private String readout() {
        if (selected < 0) return "Tap a HUD element, or use < >";
        int[] b = boxes[selected];
        String key = GuiSwitch.KEYS[selected];
        return GuiSwitch.NAMES[selected] + (mod.on(key) ? "" : " (hidden)") + (b == null ? "" : "   X " + b[0] + "  Y " + b[1])
                + "   " + scale(key) + "%";
    }

    // ---------- panel alat ----------

    private void panel(class_332 ctx, class_327 font) {
        String key = selected < 0 ? null : GuiSwitch.KEYS[selected];
        boolean bottom = selected >= 0 && boxes[selected] != null && boxes[selected][1] + boxes[selected][3] / 2 < sh / 2;
        if (flipped) bottom = !bottom;
        if (folded) {
            panelScale = 1;
            int y = bottom ? sh - 20 : 4;
            panel = new int[] { sw / 2 - 60, y, 120, 16 };
            add(font, sw / 2 - 58, y, "Tools", () -> folded = false);
            add(font, sw / 2 + 8, y, "Done", this::method_25419);
            draw(ctx, font);
            return;
        }
        String[][] rows = {
            { "<", ">", key != null && !mod.on(key) ? "Show" : "Hide", "Size -", "Size +",
                    key == null ? "Color" : "Color: " + GuiSwitch.COLOR_NAMES[color(key)] },
            { "Corner -", "Corner +", "Left", "Right", "Up", "Down", "Center H", "Center V" },
            { "Grid: " + (grid() == 0 ? "Off" : grid()), "Guides: " + (mod.on("editor.guides") ? "On" : "Off"),
                    "Undo", "Reset", "Reset all", "Flip", "Fold", "Done" } };
        int wide = 0;
        for (String[] row : rows) {
            int w = -2;
            for (String s : row) w += font.method_1727(s) + 10;
            wide = Math.max(wide, w);
        }
        wide = Math.max(wide, font.method_1727(readout()) + 12) + 8;
        int high = 5 * 18 + 4;
        panelScale = Math.min(1, (sw - 4) / (float) wide);
        // koordinat panel sebelum diskalakan; tengah layar tetap di tengah
        int left = Math.round(sw / 2f / panelScale - wide / 2f);
        int top = bottom ? Math.round((sh - 3) / panelScale) - high : Math.round(3 / panelScale);
        panel = new int[] { left, top, wide, high };
        int mid = left + wide / 2;
        for (int r = 0; r < rows.length; r++) {
            int total = -2;
            for (String s : rows[r]) total += font.method_1727(s) + 10;
            int bx = mid - total / 2, by = top + 20 + r * 18 + (r > 0 ? 18 : 0);
            for (String s : rows[r]) bx += add(font, bx, by, s, action(r, s, key)) + 2;
        }
        track = new int[] { mid - 70, top + 38, 140, 16 };
        draw(ctx, font);
    }

    private int add(class_327 font, int x, int y, String label, Runnable r) {
        int w = font.method_1727(label) + 8;
        buttons.add(new Button(x, y, w, label, r != null, r));
        return w;
    }

    private void draw(class_332 ctx, class_327 font) {
        Compat.push(ctx);
        Compat.scale(ctx, panelScale, panelScale);
        Ui.surface(ctx, panel[0], panel[1], panel[2], panel[3], 8, 1);
        if (!folded) {
            String title = readout();
            GuiSwitch.draw(ctx, font, title, panel[0] + (panel[2] - font.method_1727(title)) / 2, panel[1] + 6,
                    Theme.accent());
            int alpha = selected < 0 ? 100 : mod.number(GuiSwitch.KEYS[selected] + ".a", 100);
            int x = track[0], y = track[1] + 6, w = track[2];
            Ui.round(ctx, x, y, w, 4, 2, 0x50FFFFFF);
            int fill = Math.round(w * (alpha - 20) / 80f);
            if (selected >= 0) {
                Ui.round(ctx, x, y, Math.max(4, fill), 4, 2, Theme.accent());
                Ui.round(ctx, x + fill - 4, y - 3, 8, 10, 4, 0xFFFFFFFF);
            }
            String text = "Opacity";
            GuiSwitch.draw(ctx, font, text, x - font.method_1727(text) - 8, y - 2, GuiSwitch.WHITE);
            GuiSwitch.draw(ctx, font, alpha + "%", x + w + 8, y - 2, GuiSwitch.WHITE);
        }
        for (Button b : buttons) label(ctx, font, b.label, b.x, b.y, b.w, b.on);
        Compat.pop(ctx);
    }

    private static void label(class_332 ctx, class_327 font, String s, int x, int y, int w) {
        Ui.round(ctx, x, y, w, 15, 5, 0xE0141821);
        GuiSwitch.draw(ctx, font, s, x + (w - font.method_1727(s)) / 2, y + 4, GuiSwitch.WHITE);
    }

    private static void label(class_332 ctx, class_327 font, String s, int x, int y, int w, boolean on) {
        Ui.round(ctx, x, y, w, 15, 5, on ? 0x40FFFFFF : 0x18FFFFFF);
        GuiSwitch.draw(ctx, font, s, x + (w - font.method_1727(s)) / 2, y + 4, on ? GuiSwitch.WHITE : 0xFF767A88);
    }

    /** Aksi tombol; null berarti tombol sedang tidak bisa dipakai. */
    private Runnable action(int row, String label, String key) {
        switch (label) {
            case "<": return () -> step(-1);
            case ">": return () -> step(1);
            case "Undo": return history.isEmpty() ? null : this::undo;
            case "Reset all": return () -> edit(mod::reset);
            case "Flip": return () -> flipped = !flipped;
            case "Fold": return () -> folded = true;
            case "Done": return this::method_25419;
            default: break;
        }
        if (label.startsWith("Grid")) {
            return () -> {
                int i = 0;
                while (GRIDS[i] != grid()) i++;
                mod.put("editor.grid", GRIDS[(i + 1) % GRIDS.length]);
            };
        }
        if (label.startsWith("Guides")) return () -> mod.flip("editor.guides");
        if (key == null) return null;
        if (label.startsWith("Color")) return () -> edit(() -> mod.put(key + ".c", (color(key) + 1) % GuiSwitch.COLORS.length));
        switch (label) {
            case "Show":
            case "Hide": return () -> edit(() -> mod.flip(key));
            case "Size -": return () -> edit(() -> resize(key, scale(key) - 5));
            case "Size +": return () -> edit(() -> resize(key, scale(key) + 5));
            case "Corner -": return () -> edit(() -> mod.put(key + ".r", Math.max(0, corner(key) - 1)));
            case "Corner +": return () -> edit(() -> mod.put(key + ".r", Math.min(14, corner(key) + 1)));
            case "Left": return () -> nudge(-1, 0);
            case "Right": return () -> nudge(1, 0);
            case "Up": return () -> nudge(0, -1);
            case "Down": return () -> nudge(0, 1);
            case "Center H": return () -> edit(() -> place((sw - boxes[selected][2]) / 2, boxes[selected][1]));
            case "Center V": return () -> edit(() -> place(boxes[selected][0], (sh - boxes[selected][3]) / 2));
            case "Reset": return () -> edit(() -> mod.reset(key));
            default: return null;
        }
    }

    // ---------- perubahan ----------

    private int color(String key) {
        return Math.floorMod(mod.number(key + ".c", 0), GuiSwitch.COLORS.length);
    }

    private int scale(String key) {
        return key.equals("island") ? Math.round(Island.size() * 100) : Math.round(mod.elementScale(key) * 100);
    }

    private void resize(String key, int percent) {
        if (key.equals("island")) mod.put("island.size", Math.max(75, Math.min(150, percent)));
        else mod.put(key + ".s", Math.max(50, Math.min(200, percent)));
    }

    private void remember(Properties state) {
        history.push(state);
        while (history.size() > UNDO_MAX) history.removeLast();
    }

    private void edit(Runnable change) {
        Properties old = mod.snapshot();
        change.run();
        if (!old.equals(mod.snapshot())) remember(old);
    }

    private void undo() {
        if (!history.isEmpty()) mod.restore(history.pop());
    }

    private void place(int x, int y) {
        int[] b = boxes[selected], o = offsets[selected];
        x = Math.max(0, Math.min(x, sw - b[2]));
        y = Math.max(0, Math.min(y, sh - b[3]));
        if (x == b[0] && y == b[1]) return;
        mod.move(GuiSwitch.KEYS[selected], x - o[0], y - o[1], sw, sh);
        b[0] = x;
        b[1] = y;
        changed = true;
    }

    private void nudge(int dx, int dy) {
        if (boxes[selected] != null) edit(() -> place(boxes[selected][0] + dx, boxes[selected][1] + dy));
    }

    private void step(int by) {
        int n = GuiSwitch.KEYS.length;
        selected = selected < 0 ? (by > 0 ? 0 : n - 1) : Math.floorMod(selected + by, n);
    }

    /**
     * Posisi setelah snap: {posisi, garis bantu atau -1}. Garis bantu diambil dari tepi layar, tengah layar,
     * dan tepi/tengah elemen lain; kalau tidak ada yang dekat, menempel ke grid (dipusatkan di tengah layar).
     */
    static int[] snap(int pos, int size, int screen, int grid, List<int[]> others) {
        int best = 5, at = pos, line = -1;
        List<int[]> aims = new ArrayList<>(); // {posisi, garis}
        aims.add(new int[] { 2, 2 });
        aims.add(new int[] { screen - 2 - size, screen - 2 });
        aims.add(new int[] { screen / 2 - size / 2, screen / 2 });
        if (others != null) {
            for (int[] o : others) {
                int start = o[0], end = o[0] + o[1], mid = o[0] + o[1] / 2;
                aims.add(new int[] { start, start });
                aims.add(new int[] { end - size, end });
                aims.add(new int[] { mid - size / 2, mid });
                aims.add(new int[] { end + 2, end });
                aims.add(new int[] { start - size - 2, start });
            }
        }
        if (others != null) {
            for (int[] a : aims) {
                int d = Math.abs(a[0] - pos);
                if (d < best && a[0] >= 0 && a[0] + size <= screen) {
                    best = d;
                    at = a[0];
                    line = a[1];
                }
            }
        }
        if (line < 0 && grid > 0) {
            int base = screen / 2 % grid;
            at = Math.floorDiv(pos - base + grid / 2, grid) * grid + base;
        }
        return new int[] { at, line };
    }

    private List<int[]> others(boolean horizontal) {
        if (!mod.on("editor.guides")) return null;
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < boxes.length; i++) {
            if (i == selected || boxes[i] == null || !mod.on(GuiSwitch.KEYS[i])) continue;
            out.add(horizontal ? new int[] { boxes[i][0], boxes[i][2] } : new int[] { boxes[i][1], boxes[i][3] });
        }
        return out;
    }

    // ---------- sentuhan ----------

    private void track(double mx, double my) {
        if (selected < 0 || boxes[selected] == null) return;
        String key = GuiSwitch.KEYS[selected];
        int[] b = boxes[selected];
        if (mode == MOVE) {
            int x = (int) mx - grabX, y = (int) my - grabY;
            if (!changed && Math.abs(x - b[0]) < 2 && Math.abs(y - b[1]) < 2) return; // ketukan saja
            int[] sx = snap(x, b[2], sw, grid(), others(true)), sy = snap(y, b[3], sh, grid(), others(false));
            guideX = sx[1];
            guideY = sy[1];
            place(sx[0], sy[0]);
        } else if (mode == SIZE) {
            double now = mx - grabX - b[0] + (my - grabY - b[1]);
            int percent = (int) Math.round(startScale * now / Math.max(8, startSize) / 5) * 5;
            if (percent != scale(key)) {
                resize(key, percent);
                changed = true;
            }
        } else if (mode == ALPHA) {
            double t = (mx / panelScale - track[0]) / track[2];
            int value = 20 + (int) Math.round(Math.max(0, Math.min(1, t)) * 16) * 5;
            if (value != mod.number(key + ".a", 100)) {
                mod.put(key + ".a", value);
                changed = true;
            }
        }
    }

    private int[] handle() {
        int[] b = boxes[selected];
        return new int[] { Math.min(sw - 9, b[0] + b[2] - 3), Math.min(sh - 9, b[1] + b[3] - 3) };
    }

    private static boolean inside(int[] b, double mx, double my) {
        return b != null && mx >= b[0] - 2 && my >= b[1] - 2 && mx <= b[0] + b[2] + 2 && my <= b[1] + b[3] + 2;
    }

    private void begin(int what) {
        mode = what;
        before = mod.snapshot();
        changed = false;
    }

    @Override
    protected boolean click(double mx, double my, int button) {
        double px = mx / panelScale, py = my / panelScale;
        for (Button b : buttons) {
            if (px >= b.x && px < b.x + b.w && py >= b.y && py < b.y + 16) {
                if (b.action != null) {
                    b.action.run();
                    Sounds.play("click");
                }
                return true;
            }
        }
        if (panel != null && px >= panel[0] && px < panel[0] + panel[2] && py >= panel[1] && py < panel[1] + panel[3]) {
            if (!folded && selected >= 0 && inside(track, px, py)) {
                begin(ALPHA);
                track(mx, my);
            }
            return true;
        }
        if (selected >= 0 && boxes[selected] != null) {
            int[] h = handle();
            if (mx >= h[0] - 4 && mx <= h[0] + 13 && my >= h[1] - 4 && my <= h[1] + 13) {
                int[] b = boxes[selected];
                begin(SIZE);
                grabX = (int) mx - (b[0] + b[2]);
                grabY = (int) my - (b[1] + b[3]);
                startSize = b[2] + b[3];
                startScale = scale(GuiSwitch.KEYS[selected]);
                return true;
            }
        }
        // yang terpilih didahulukan, lalu elemen aktif (digambar paling atas), lalu yang mati
        int hit = selected >= 0 && inside(boxes[selected], mx, my) ? selected : -1;
        for (int pass = 0; pass < 2 && hit < 0; pass++) {
            for (int i = boxes.length - 1; i >= 0 && hit < 0; i--) {
                if (mod.on(GuiSwitch.KEYS[i]) == (pass == 0) && inside(boxes[i], mx, my)) hit = i;
            }
        }
        if (hit < 0) {
            selected = -1;
            return true;
        }
        selected = hit;
        grabX = (int) mx - boxes[hit][0];
        grabY = (int) my - boxes[hit][1];
        begin(MOVE);
        return true;
    }

    @Override
    protected boolean drag(double mx, double my, int button, double dx, double dy) {
        if (mode == NONE) return false;
        track(mx, my);
        return true;
    }

    @Override
    protected boolean release(double mx, double my, int button) {
        if (mode != NONE && changed) remember(before);
        mode = NONE;
        guideX = guideY = -1;
        return true;
    }

    private static void rect(class_332 ctx, int[] b, int color) {
        ctx.method_25294(b[0], b[1], b[0] + b[2], b[1] + b[3], color);
    }

    private static void outline(class_332 ctx, int[] b, int color) {
        int x = b[0] - 1, y = b[1] - 1, r = b[0] + b[2] + 1, d = b[1] + b[3] + 1;
        ctx.method_25294(x, y, r, y + 1, color);
        ctx.method_25294(x, d - 1, r, d, color);
        ctx.method_25294(x, y, x + 1, d, color);
        ctx.method_25294(r - 1, y, r, d, color);
    }

    @Override
    public void method_25419() {
        mod.save();
        class_310.method_1551().method_1507(new Menu(mod));
    }

    @Override
    public boolean method_25421() {
        return false;
    }
}

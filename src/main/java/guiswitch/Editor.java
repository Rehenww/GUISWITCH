package guiswitch;

import net.minecraft.*;

/** Layar untuk menggeser elemen HUD dengan mouse atau jari. */
public class Editor extends BaseScreen {
    private final GuiSwitch mod;
    private final int[][] boxes = new int[GuiSwitch.KEYS.length][]; // x, y, lebar, tinggi
    private final int[][] buttons = new int[9][];
    private int selected = -1, grabX, grabY, sw, sh;
    private boolean dragging;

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
        if (dragging) drag(mouseX, mouseY);
        Ui.lite = true;
        try {
            Ui.batch(ctx, () -> paint(ctx, mc, font));
        } finally {
            Ui.lite = false;
        }
    }

    private void paint(class_332 ctx, class_310 mc, class_327 font) {
        ctx.method_25294(0, 0, sw, sh, 0x60000000);
        GuiSwitch.previewName = true;

        // yang mati digambar dulu supaya berada di bawah gambar HUD yang aktif
        for (int n = 0; n < GuiSwitch.KEYS.length * 2; n++) {
            int i = n % GuiSwitch.KEYS.length;
            String key = GuiSwitch.KEYS[i];
            boolean live = i == selected || mod.on(key);
            if (live != (n >= GuiSwitch.KEYS.length)) continue;
            int[] p = mod.place(key, sw, sh);
            float k = mod.elementScale(key);
            // yang aktif digambar asli (sama beratnya dengan HUD biasa); yang mati cukup kotak bernama
            boolean real = live;
            int[] size;
            if (real) {
                size = mod.styled(key, ctx, mc, p[0], p[1], 1, i);
                if (size == null) size = sample(ctx, font, key, i, p[0], p[1]);
                else mod.sizes[i] = size;
            } else {
                size = mod.sizes[i];
                if (size == null) size = new int[] { font.method_1727(GuiSwitch.NAMES[i]) + 8, 13 };
            }
            int[] raw = size;
            size = new int[] { Math.round(raw[0] * k), Math.round(raw[1] * k) };
            int x = Math.max(0, Math.min(p[0], sw - size[0]));
            int y = Math.max(0, Math.min(p[1], sh - size[1]));
            boxes[i] = new int[] { x, y, size[0], size[1] };
            if (!real) placeholder(ctx, font, key, i, x, y, size[0], size[1]);
            if (!mod.on(key)) ctx.method_25294(x, y, x + size[0], y + size[1], 0x60FF0000);
            outline(ctx, boxes[i], i == selected ? GuiSwitch.YELLOW : 0x80FFFFFF);
        }

        GuiSwitch.previewName = false;

        String title = selected < 0 ? "Touch and drag a HUD element" : GuiSwitch.NAMES[selected];
        GuiSwitch.textPill(ctx, font, title, sw / 2 - (font.method_1727(title) + 8) / 2, sh / 2 - 30);
        String key = selected < 0 ? null : GuiSwitch.KEYS[selected];
        String onOff = key != null && !mod.on(key) ? "Show" : "Hide";
        String size = key == null ? "" : " " + Math.round(mod.elementScale(key) * 100) + "%";
        String color = key == null ? "Color" : GuiSwitch.COLOR_NAMES[Math.floorMod(mod.number(key + ".c", 0), GuiSwitch.COLORS.length)];
        String alpha = key == null ? "Opacity" : "Opacity " + mod.number(key + ".a", 100) + "%";
        String corner = key == null ? "" : " " + corner(key);
        String[] labels = { onOff, "Reset all", "Done", "Size -", "Size +" + size, color, alpha, "Corner -", "Corner +" + corner };
        row(ctx, font, labels, 0, 3, sh / 2 - 12);
        row(ctx, font, labels, 3, 7, sh / 2 + 12);
        row(ctx, font, labels, 7, 9, sh / 2 + 36);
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
        Ui.round(ctx, x, y, w, h, Math.min(corner(key), Math.min(w, h) / 2), mod.on(key) ? 0x90000000 : 0x60000000);
        String name = GuiSwitch.NAMES[i];
        if (font.method_1727(name) <= w - 4 && h >= 9) GuiSwitch.draw(ctx, font, name, x + 4, y + Math.max(1, (h - 8) / 2), GuiSwitch.WHITE);
    }

    private void row(class_332 ctx, class_327 font, String[] labels, int from, int to, int y) {
        int total = (to - from - 1) * 4;
        for (int i = from; i < to; i++) total += font.method_1727(labels[i]) + 16;
        int bx = sw / 2 - total / 2;
        for (int i = from; i < to; i++) {
            int w = font.method_1727(labels[i]) + 16;
            buttons[i] = new int[] { bx, y, w, 20 };
            Ui.surface(ctx, bx, y, w, 20, 6, selected < 0 && i >= 3 ? 0.5f : 1);
            GuiSwitch.draw(ctx, font, labels[i], bx + 8, y + 6, GuiSwitch.WHITE);
            bx += w + 4;
        }
    }

    /** Ubah ukuran, warna, atau transparansi elemen terpilih. */
    private void style(int button) {
        if (selected < 0) return;
        String key = GuiSwitch.KEYS[selected];
        if (button == 3 || button == 4) {
            int v = mod.number(key + ".s", 100) + (button == 3 ? -10 : 10);
            mod.put(key + ".s", Math.max(50, Math.min(200, v)));
        } else if (button == 5) {
            mod.put(key + ".c", (mod.number(key + ".c", 0) + 1) % GuiSwitch.COLORS.length);
        } else if (button == 7 || button == 8) {
            mod.put(key + ".r", Math.max(0, Math.min(14, corner(key) + (button == 7 ? -1 : 1))));
        } else {
            int v = mod.number(key + ".a", 100) - 20;
            mod.put(key + ".a", v < 20 ? 100 : v);
        }
    }

    private static void outline(class_332 ctx, int[] b, int color) {
        int x = b[0] - 1, y = b[1] - 1, r = b[0] + b[2] + 1, d = b[1] + b[3] + 1;
        ctx.method_25294(x, y, r, y + 1, color);
        ctx.method_25294(x, d - 1, r, d, color);
        ctx.method_25294(x, y, x + 1, d, color);
        ctx.method_25294(r - 1, y, r, d, color);
    }

    private static boolean inside(int[] b, double mx, double my) {
        return b != null && mx >= b[0] - 2 && my >= b[1] - 2 && mx <= b[0] + b[2] + 2 && my <= b[1] + b[3] + 2;
    }

    private void drag(double mx, double my) {
        int[] b = boxes[selected];
        int x = Math.max(0, Math.min((int) mx - grabX, sw - b[2]));
        int y = Math.max(0, Math.min((int) my - grabY, sh - b[3]));
        if (x != b[0] || y != b[1]) {
            mod.move(GuiSwitch.KEYS[selected], x, y, sw, sh);
            b[0] = x;
            b[1] = y;
        }
    }

    @Override
    protected boolean click(double mx, double my, int button) {
        for (int i = 3; i < 9; i++) {
            if (inside(buttons[i], mx, my)) {
                style(i);
                Sounds.play("click");
                return true;
            }
        }
        if (inside(buttons[0], mx, my)) {
            if (selected >= 0) mod.flip(GuiSwitch.KEYS[selected]);
            return true;
        }
        if (inside(buttons[1], mx, my)) {
            mod.reset();
            selected = -1;
            return true;
        }
        if (inside(buttons[2], mx, my)) {
            method_25419();
            return true;
        }
        for (int i = boxes.length - 1; i >= 0; i--) {
            if (inside(boxes[i], mx, my)) {
                selected = i;
                grabX = (int) mx - boxes[i][0];
                grabY = (int) my - boxes[i][1];
                dragging = true;
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean drag(double mx, double my, int button, double dx, double dy) {
        if (!dragging) return false;
        drag(mx, my);
        return true;
    }

    @Override
    protected boolean release(double mx, double my, int button) {
        dragging = false;
        return true;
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

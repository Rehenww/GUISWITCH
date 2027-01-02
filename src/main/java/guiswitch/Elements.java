package guiswitch;

import java.util.*;
import net.minecraft.*;

/** Pengaturan tiap elemen HUD satu per satu: tampil, kapan, ukuran, dan transparansi. */
public class Elements extends BaseScreen {
    private static final int ROW = 18, W = 496;
    private static final String[] SHORT = { "Classic", "Clear", "Glass", "Solid", "Minimal", "Grad.", "Neon", "Custom" };
    private final GuiSwitch mod;
    private final List<int[]> hits = new ArrayList<>();
    private final List<Runnable> actions = new ArrayList<>();
    private int page;
    private float k = 1;
    private class_332 ctx;
    private class_327 font;

    Elements(GuiSwitch mod) {
        super(class_2561.method_43470("GuiSwitch"));
        this.mod = mod;
    }

    @Override
    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        ctx = context;
        font = class_310.method_1551().field_1772;
        int sw = ctx.method_51421(), sh = ctx.method_51443();
        k = Math.min(1, (sw - 4f) / W);
        Ui.lite = true;
        try {
            Ui.batch(ctx, () -> paint(sw, sh));
        } finally {
            Ui.lite = false;
        }
    }

    private int rows(int high) {
        return Math.max(3, (high - 64) / ROW);
    }

    private void paint(int sw, int sh) {
        Backdrop.draw(ctx, sw, sh, 1);
        hits.clear();
        actions.clear();
        Compat.push(ctx);
        Compat.scale(ctx, k, k);
        int wide = Math.round(sw / k), high = Math.round(sh / k), x = (wide - W) / 2;
        int rows = rows(high), pages = (GuiSwitch.KEYS.length + rows - 1) / rows;
        page = Math.floorMod(page, pages);
        Ui.surface(ctx, x, 2, W, high - 4, 9, 1);
        GuiSwitch.draw(ctx, font, "Per element settings", x + 10, 10, Theme.accent());
        head("Show", x + 116, 24);
        head("When", x + 160, 24);
        head("Size", x + 246, 24);
        head("Opacity", x + 326, 24);
        head("FX", x + 396, 24);
        head("Theme", x + 430, 24);
        for (int r = 0; r < rows && page * rows + r < GuiSwitch.KEYS.length; r++) {
            int i = page * rows + r, y = 36 + r * ROW;
            String key = GuiSwitch.KEYS[i];
            boolean shown = mod.on(key);
            GuiSwitch.draw(ctx, font, GuiSwitch.NAMES[i], x + 10, y + 4, shown ? GuiSwitch.WHITE : 0xFF7C8292);
            button(shown ? "On" : "Off", x + 114, y, 36, shown, () -> mod.flip(key));
            boolean combat = mod.when(key).equals("combat");
            button(combat ? "Combat" : "Always", x + 156, y, 50, combat,
                    () -> mod.put(key + ".w", combat ? "always" : "combat"));
            boolean island = key.equals("island");
            int size = island ? Math.round(Island.size() * 100) : Math.round(mod.elementScale(key) * 100);
            stepper(x + 212, y, size, island ? 75 : 50, island ? 150 : 200, 10, island ? "island.size" : key + ".s");
            stepper(x + 300, y, Math.max(20, Math.min(100, mod.number(key + ".a", 100))), 20, 100, 10, key + ".a");
            boolean fx = mod.on(key + ".fx");
            if (!island) button(fx ? "On" : "Off", x + 388, y, 34, fx, () -> mod.flip(key + ".fx"));
            int th = HudStyle.own(key);
            if (!island) button(th == 0 ? "All" : SHORT[th - 1], x + 428, y, 60, th != 0,
                    () -> mod.put(key + ".th", (th + 1) % (HudStyle.THEMES.length + 1)));
        }
        int bottom = high - 24;
        button("< Prev", x + 10, bottom, 56, false, () -> page--);
        button("Next >", x + 70, bottom, 56, false, () -> page++);
        GuiSwitch.draw(ctx, font, (page + 1) + " / " + pages, x + 134, bottom + 4, GuiSwitch.WHITE);
        String note = mod.on("combat.on") ? "Combat HUD is on" : "\"Combat\" needs Combat HUD";
        GuiSwitch.draw(ctx, font, note, x + 180, bottom + 4, 0xFF9AA3B5);
        button("Done", x + W - 60, bottom, 50, true, this::method_25419);
        Compat.pop(ctx);
    }

    private void head(String s, int x, int y) {
        GuiSwitch.draw(ctx, font, s, x, y, 0xFF9AA3B5);
    }

    private void stepper(int x, int y, int value, int min, int max, int by, String key) {
        button("-", x, y, 16, false, () -> mod.put(key, Math.max(min, value - by)));
        String s = value + "%";
        GuiSwitch.draw(ctx, font, s, x + 40 - font.method_1727(s) / 2, y + 4, GuiSwitch.WHITE);
        button("+", x + 64, y, 16, false, () -> mod.put(key, Math.min(max, value + by)));
    }

    private void button(String label, int x, int y, int w, boolean lit, Runnable r) {
        Ui.round(ctx, x, y, w, 16, 5, lit ? Ui.alpha(Theme.accent(), 0.55f) : 0x30FFFFFF);
        GuiSwitch.draw(ctx, font, label, x + (w - font.method_1727(label)) / 2, y + 4, GuiSwitch.WHITE);
        hits.add(new int[] { x, y, w, 16 });
        actions.add(r);
    }

    @Override
    protected boolean click(double mx, double my, int button) {
        double x = mx / k, y = my / k;
        for (int i = 0; i < hits.size(); i++) {
            int[] h = hits.get(i);
            if (x >= h[0] && x < h[0] + h[2] && y >= h[1] && y < h[1] + h[3]) {
                actions.get(i).run();
                Sounds.play("click");
                return true;
            }
        }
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

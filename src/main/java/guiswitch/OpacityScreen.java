package guiswitch;

import net.minecraft.*;

/** Transparansi tiap elemen HUD, diatur satu per satu. */
public class OpacityScreen extends BaseScreen {
    private static final int COLS = 3;
    private final GuiSwitch mod;
    private int left, top, col, row;

    OpacityScreen(GuiSwitch mod) {
        super(class_2561.method_43470("GuiSwitch"));
        this.mod = mod;
    }

    @Override
    public void method_25394(class_332 ctx, int mouseX, int mouseY, float delta) {
        class_327 font = class_310.method_1551().field_1772;
        int sw = ctx.method_51421(), sh = ctx.method_51443(), rows = (GuiSwitch.KEYS.length + COLS - 1) / COLS;
        col = Math.min(170, (sw - 12) / COLS);
        row = Math.max(12, Math.min(20, (sh - 42) / rows));
        left = (sw - col * COLS) / 2;
        top = Math.max(20, (sh - rows * row - 40) / 2 + 20);
        ctx.method_25294(0, 0, sw, sh, 0xA0000000);
        String title = "Opacity of each HUD element";
        GuiSwitch.textPill(ctx, font, title, sw / 2 - (font.method_1727(title) + 8) / 2, top - 18);
        for (int i = 0; i < GuiSwitch.KEYS.length; i++) {
            String key = GuiSwitch.KEYS[i];
            int x = left + i % COLS * col, y = top + i / COLS * row, value = mod.number(key + ".a", 100);
            Ui.surface(ctx, x + 2, y + 1, col - 4, row - 2, 4, 1);
            int ty = y + (row - 8) / 2;
            String name = GuiSwitch.NAMES[i];
            while (name.length() > 3 && font.method_1727(name) > col - 72) name = name.substring(0, name.length() - 1);
            GuiSwitch.draw(ctx, font, name, x + 6, ty, mod.on(key) ? GuiSwitch.WHITE : 0xFF8B8D9A);
            GuiSwitch.draw(ctx, font, "-", x + col - 60, ty, GuiSwitch.YELLOW);
            String percent = value + "%";
            GuiSwitch.draw(ctx, font, percent, x + col - 32 - font.method_1727(percent) / 2, ty, GuiSwitch.WHITE);
            GuiSwitch.draw(ctx, font, "+", x + col - 11, ty, GuiSwitch.YELLOW);
        }
        int below = top + rows * row + 3;
        Ui.surface(ctx, sw / 2 - 74, below, 70, 16, 5, 1);
        Ui.surface(ctx, sw / 2 + 4, below, 70, 16, 5, 1);
        GuiSwitch.draw(ctx, font, "All 100%", sw / 2 - 39 - font.method_1727("All 100%") / 2, below + 4, GuiSwitch.WHITE);
        GuiSwitch.draw(ctx, font, "Done", sw / 2 + 39 - font.method_1727("Done") / 2, below + 4, GuiSwitch.WHITE);
    }

    @Override
    protected boolean click(double mx, double my, int button) {
        if (row == 0) return false;
        int rows = (GuiSwitch.KEYS.length + COLS - 1) / COLS, below = top + rows * row + 3;
        int sw = left * 2 + col * COLS;
        if (my >= below && my < below + 18) {
            if (mx >= sw / 2 - 74 && mx < sw / 2 - 4) {
                for (String key : GuiSwitch.KEYS) mod.put(key + ".a", 100);
            } else if (mx >= sw / 2 + 4 && mx < sw / 2 + 74) {
                method_25419();
            } else {
                return false;
            }
            Sounds.play("click");
            return true;
        }
        if (mx < left || my < top) return false;
        int c = (int) (mx - left) / col, i = (int) (my - top) / row * COLS + c;
        if (c >= COLS || i >= GuiSwitch.KEYS.length) return false;
        double inside = mx - left - c * col;
        int step = inside >= col - 22 ? 10 : inside >= col - 70 && inside < col - 46 ? -10 : 0;
        if (step == 0) return false;
        String key = GuiSwitch.KEYS[i];
        mod.put(key + ".a", Math.max(20, Math.min(100, mod.number(key + ".a", 100) + step)));
        Sounds.play("click");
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

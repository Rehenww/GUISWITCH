package guiswitch;

import net.minecraft.*;

/** Geser kotak contoh untuk menentukan posisi chat. */
public class ChatPlace extends BaseScreen {
    private static final int W = 170, H = 62;
    private final GuiSwitch mod;
    private int sw, sh, grabX, grabY;
    private boolean dragging;

    ChatPlace(GuiSwitch mod) {
        super(class_2561.method_43470("GuiSwitch"));
        this.mod = mod;
    }

    private int boxX() {
        return 2 + sw * mod.number("chat.x", 0) / 100;
    }

    private int boxY() {
        return sh - 40 - H - sh * mod.number("chat.y", 0) / 100;
    }

    @Override
    public void method_25394(class_332 ctx, int mouseX, int mouseY, float delta) {
        class_327 font = class_310.method_1551().field_1772;
        sw = ctx.method_51421();
        sh = ctx.method_51443();
        ctx.method_25294(0, 0, sw, sh, 0x70000000);
        int x = boxX(), y = boxY(), bg = Math.min(255, 128 * mod.number("chat.bg", 100) / 100);
        ctx.method_25294(x, y, x + W, y + H, bg << 24);
        Ui.ring(ctx, x, y, W, H, 3, Theme.accent());
        int alpha = Math.max(20, mod.number("chat.text", 100)) * 255 / 100;
        String[] lines = { "<Steve> hello!", "<Alex> nice base", "Drag this box" };
        for (int i = 0; i < lines.length; i++) {
            GuiSwitch.draw(ctx, font, lines[i], x + 4, y + H - 32 + i * 10, alpha << 24 | 0xFFFFFF);
        }
        button(ctx, font, "Reset", sw / 2 - 64, 8);
        button(ctx, font, "Done", sw / 2 + 4, 8);
    }

    private static void button(class_332 ctx, class_327 font, String s, int x, int y) {
        Ui.surface(ctx, x, y, 60, 18, 6, 1);
        GuiSwitch.draw(ctx, font, s, x + 30 - font.method_1727(s) / 2, y + 5, GuiSwitch.WHITE);
    }

    private void move(double mx, double my) {
        int x = (int) mx - grabX, y = (int) my - grabY;
        mod.put("chat.x", Math.max(0, Math.min(70, Math.round((x - 2) * 100f / sw))));
        mod.put("chat.y", Math.max(0, Math.min(70, Math.round((sh - 40 - H - y) * 100f / sh))));
    }

    @Override
    protected boolean click(double mx, double my, int button) {
        if (my >= 8 && my < 26 && mx >= sw / 2 - 64 && mx < sw / 2 - 4) {
            Sounds.play("click");
            mod.put("chat.x", 0);
            mod.put("chat.y", 0);
            return true;
        }
        if (my >= 8 && my < 26 && mx >= sw / 2 + 4 && mx < sw / 2 + 64) {
            Sounds.play("click");
            method_25419();
            return true;
        }
        int x = boxX(), y = boxY();
        if (mx >= x && mx < x + W && my >= y && my < y + H) {
            grabX = (int) mx - x;
            grabY = (int) my - y;
            dragging = true;
        }
        return true;
    }

    @Override
    protected boolean drag(double mx, double my, int button, double dx, double dy) {
        if (dragging) move(mx, my);
        return dragging;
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

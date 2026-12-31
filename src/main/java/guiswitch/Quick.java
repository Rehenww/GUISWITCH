package guiswitch;

import net.minecraft.*;

/** Quick Menu: sepuluh tombol kaca melingkar. */
public class Quick extends BaseScreen {
    private final GuiSwitch mod;
    private final long openedAt = System.nanoTime();
    private long closingAt;
    private final int[][] boxes = new int[10][];
    private int hovered = -1;
    private int[] middle;

    Quick(GuiSwitch mod) {
        super(class_2561.method_43470("GuiSwitch Quick Menu"));
        this.mod = mod;
        Sounds.play("open");
    }

    private String[] labels() {
        return new String[] { "HUD: " + state("hud"), "Island: " + state("island"),
                "Theme: " + Theme.PRESETS[Theme.preset()], "Crosshair: " + state("cross.on"),
                "Sound: " + state("sound.on"), "Layout editor", "Notifications", "Control Center", "LiteMiner: " + state("mine.on"), "World map" };
    }

    private String state(String key) {
        return mod.on(key) ? "On" : "Off";
    }

    private float since(long t) {
        return mod.on("anim.screen") ? (System.nanoTime() - t) / 1e9f * mod.speed() : 100;
    }

    @Override
    public void method_25394(class_332 ctx, int mouseX, int mouseY, float delta) {
        class_327 font = class_310.method_1551().field_1772;
        int sw = ctx.method_51421(), sh = ctx.method_51443();
        float open = Ui.clamp(since(openedAt) / 0.3f);
        float close = closingAt == 0 ? 0 : since(closingAt) / 0.15f;
        if (close >= 1) {
            class_310.method_1551().method_1507(null);
            return;
        }
        float a = open * (1 - close), grow = Ui.spring(open) * (1 - close * 0.4f);
        String[] labels = labels();
        Ui.batch(ctx, () -> {
            ctx.method_25294(0, 0, sw, sh, Ui.alpha(0x70000000, a));
            Backdrop.decor(ctx, 0, 0, sw, sh, a * 0.5f);
            int cx = sw / 2, cy = sh / 2;
            int rx = Math.min(146, sw / 2 - 58), ry = Math.min(82, sh / 2 - 18);
            middle = new int[] { cx - 36, cy - 14, 72, 28 };
            Ui.surface(ctx, cx - 36, cy - 14, 72, 28, 9, a);
            if (inside(middle, mouseX, mouseY)) Ui.smooth(ctx, cx - 36, cy - 14, 72, 28, 9, Ui.alpha(Theme.accent(), 0.4f * a));
            Ui.text(ctx, font, "Cinema", cx - font.method_1727("Cinema") / 2f, cy - 4, 1, Ui.alpha(Theme.accent(), a));
            for (int i = 0; i < 10; i++) {
                double angle = i * Math.PI * 2 / 10 - Math.PI / 2;
                int w = Math.max(80, font.method_1727(labels[i]) + 14), h = 22;
                int x = cx + (int) Math.round(Math.cos(angle) * rx * grow) - w / 2;
                int y = cy + (int) Math.round(Math.sin(angle) * ry * grow) - h / 2;
                boxes[i] = new int[] { x, y, w, h };
                boolean over = inside(boxes[i], mouseX, mouseY);
                if (over && hovered != i) {
                    hovered = i;
                    Sounds.play("hover");
                }
                Ui.surface(ctx, x, y, w, h, 7, a);
                if (over) Ui.smooth(ctx, x, y, w, h, 7, Ui.alpha(Theme.accent(), 0.4f * a));
                Ui.text(ctx, font, labels[i], x + (w - font.method_1727(labels[i])) / 2f, y + 7, 1, Ui.alpha(0xFFFFFFFF, a));
            }
        });
    }

    private static boolean inside(int[] b, double x, double y) {
        return b != null && x >= b[0] && y >= b[1] && x < b[0] + b[2] && y < b[1] + b[3];
    }

    @Override
    protected boolean click(double x, double y, int button) {
        if (closingAt != 0) return true;
        if (inside(middle, x, y)) {
            mod.save();
            class_310.method_1551().method_1507(null);
            Cinema.toggle();
            return true;
        }
        for (int i = 0; i < 10; i++) {
            if (!inside(boxes[i], x, y)) continue;
            Sounds.play("click");
            run(i);
            return true;
        }
        method_25419();
        return true;
    }

    private void run(int i) {
        class_310 mc = class_310.method_1551();
        switch (i) {
            case 0: mod.flip("hud"); break;
            case 1: mod.flip("island"); break;
            case 2: Theme.apply((Theme.preset() + 1) % Theme.PRESETS.length); break;
            case 3: mod.flip("cross.on"); break;
            case 4: mod.flip("sound.on"); break;
            case 5: mc.method_1507(new Editor(mod)); return;
            case 6: Menu.open(Menu.NOTIFICATIONS); mc.method_1507(new Menu(mod)); return;
            case 8: LiteMiner.toggle(); return;
            case 9: mc.method_1507(new MapScreen(mod)); return;
            default: mc.method_1507(new Menu(mod)); return;
        }
        mod.save();
    }

    @Override
    public void method_25419() {
        mod.save();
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

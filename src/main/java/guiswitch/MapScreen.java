package guiswitch;

import net.minecraft.*;

/** Peta dunia layar penuh: geser untuk melihat, ketuk untuk memilih titik, lalu jadikan waypoint. */
public class MapScreen extends BaseScreen {
    private static final double[] LEVELS = { 0.25, 0.5, 1, 2, 4 };
    private static final Maps.Surface surface = new Maps.Surface("map_world");
    private static int level = 2;

    private final GuiSwitch mod;
    private double viewX, viewZ, moved;
    private boolean follow = true, pressed;
    private int[] picked; // x, z dunia
    private String message = "";
    private final int[][] buttons = new int[5][];

    MapScreen(GuiSwitch mod) {
        super(class_2561.method_43470("GuiSwitch World Map"));
        this.mod = mod;
    }

    @Override
    public void method_25394(class_332 ctx, int mouseX, int mouseY, float delta) {
        class_310 mc = class_310.method_1551();
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) return;
        class_327 font = mc.field_1772;
        int sw = ctx.method_51421(), sh = ctx.method_51443();
        if (follow) {
            viewX = p.method_23317();
            viewZ = p.method_23321();
        }
        double scale = LEVELS[level];
        Ui.batch(ctx, () -> {
            ctx.method_25294(0, 0, sw, sh, 0xFF101216);
            Atlas atlas = Maps.atlas();
            if (atlas != null) surface.show(ctx, mc, 0, 0, sw, sh, atlas, viewX, viewZ, scale, 0, false);
            Maps.waypoints(ctx, mc, mod, viewX, viewZ, sw / 2, sh / 2, scale, 0, sw / 2.0 - 6, sh / 2.0 - 6, false);
            for (Waypoints.Point w : mod.waypoints.all()) {
                if (!w.dim.equals(Waypoints.dimension(mc))) continue;
                int x = sw / 2 + (int) Math.round((w.x + 0.5 - viewX) * scale), y = sh / 2 + (int) Math.round((w.z + 0.5 - viewZ) * scale);
                if (x > 0 && y > 0 && x < sw && y < sh) label(ctx, font, w.name, x, y + 6, Waypoints.tint(w));
            }
            int px = sw / 2 + (int) Math.round((p.method_23317() - viewX) * scale);
            int py = sh / 2 + (int) Math.round((p.method_23321() - viewZ) * scale);
            if (px > 4 && py > 4 && px < sw - 4 && py < sh - 4) Maps.arrow(ctx, px, py, p.method_36454());
            if (picked != null) {
                int x = sw / 2 + (int) Math.round((picked[0] + 0.5 - viewX) * scale);
                int y = sh / 2 + (int) Math.round((picked[1] + 0.5 - viewZ) * scale);
                ctx.method_25294(x - 5, y, x + 6, y + 1, GuiSwitch.WHITE);
                ctx.method_25294(x, y - 5, x + 1, y + 6, GuiSwitch.WHITE);
            }
            int tx = picked != null ? picked[0] : (int) Math.floor(viewX), tz = picked != null ? picked[1] : (int) Math.floor(viewZ);
            label(ctx, font, (picked != null ? "Selected " : "Center ") + tx + ", " + tz + "   N is up", sw / 2, 6, GuiSwitch.WHITE);
            if (!message.isEmpty()) label(ctx, font, message, sw / 2, 20, Theme.accent());
            String[] names = { "Add waypoint", "My position", "Zoom -", "Zoom +", "Close" };
            int w = Math.min(86, (sw - 24) / 5), left = sw / 2 - (w * 5 + 16) / 2;
            for (int i = 0; i < 5; i++) {
                int x = left + i * (w + 4), y = sh - 24;
                buttons[i] = new int[] { x, y, w, 18 };
                boolean over = inside(buttons[i], mouseX, mouseY);
                Ui.smooth(ctx, x, y, w, 18, 7, over ? Ui.mix(0xFF1E212A, Theme.accent(), 0.4f) : 0xE01E212A);
                Ui.text(ctx, font, names[i], x + (w - font.method_1727(names[i])) / 2f, y + 5, 1, GuiSwitch.WHITE);
            }
        });
    }

    private static void label(class_332 ctx, class_327 font, String s, int cx, int y, int color) {
        int w = font.method_1727(s) + 8;
        ctx.method_25294(cx - w / 2, y, cx + w / 2, y + 12, 0xA0000000);
        Ui.text(ctx, font, s, cx - w / 2f + 4, y + 2, 1, color);
    }

    private static boolean inside(int[] b, double x, double y) {
        return b != null && x >= b[0] && y >= b[1] && x < b[0] + b[2] && y < b[1] + b[3];
    }

    @Override
    protected boolean click(double x, double y, int button) {
        for (int i = 0; i < 5; i++) {
            if (!inside(buttons[i], x, y)) continue;
            pressed = false;
            Sounds.play("click");
            run(i);
            return true;
        }
        pressed = true;
        moved = 0;
        return true;
    }

    private void run(int i) {
        class_310 mc = class_310.method_1551();
        switch (i) {
            case 0: {
                int x = picked != null ? picked[0] : (int) Math.floor(viewX), z = picked != null ? picked[1] : (int) Math.floor(viewZ);
                int y = (int) Math.floor(mc.field_1724.method_23318()); // tinggi titik jauh tidak diketahui
                mod.waypoints.world(mc);
                Waypoints.Point made = mod.waypoints.add("", x, y, z, Waypoints.dimension(mc));
                message = made == null ? "Waypoint list is full" : made.name + " added";
                picked = null;
                break;
            }
            case 1:
                follow = true;
                picked = null;
                break;
            case 2:
                level = Math.max(0, level - 1);
                break;
            case 3:
                level = Math.min(LEVELS.length - 1, level + 1);
                break;
            default:
                method_25419();
        }
    }

    @Override
    protected boolean drag(double x, double y, int button, double dx, double dy) {
        if (!pressed) return true;
        moved += Math.abs(dx) + Math.abs(dy);
        if (moved > 3) {
            follow = false;
            viewX -= dx / LEVELS[level];
            viewZ -= dy / LEVELS[level];
        }
        return true;
    }

    @Override
    protected boolean release(double x, double y, int button) {
        if (pressed && moved <= 3) {
            double scale = LEVELS[level];
            picked = new int[] { (int) Math.floor(viewX + (x - field_22789 / 2) / scale), (int) Math.floor(viewZ + (y - field_22790 / 2) / scale) };
            message = "";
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

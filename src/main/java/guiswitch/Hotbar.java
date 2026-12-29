package guiswitch;

import net.minecraft.*;

/** Hotbar dengan gambar asli Minecraft, ditambah jarak antar-slot dan animasi slot terpilih. */
public final class Hotbar {
    private Hotbar() {}

    static final String[] ANIMS = { "Slide", "Pop", "Glow", "All", "Off" };
    private static final int SLIDE = 0, POP = 1, GLOW = 2, ALL = 3, OFF = 4, MAX_GAP = 6;

    private static final class_2960 BAR = class_2960.method_60656("hud/hotbar"),
            SELECTION = class_2960.method_60656("hud/hotbar_selection"),
            OFF_LEFT = class_2960.method_60656("hud/hotbar_offhand_left"),
            OFF_RIGHT = class_2960.method_60656("hud/hotbar_offhand_right"),
            CHARGE_BACK = class_2960.method_60656("hud/hotbar_attack_indicator_background"),
            CHARGE = class_2960.method_60656("hud/hotbar_attack_indicator_progress");

    /** Menggambar isi slot dengan cara bawaan (jumlah, durability, animasi ambil). */
    public interface Items {
        void draw(int x, int y, class_1799 stack, int seed);
    }

    private static int selected = -1;
    private static float shown;
    private static long changedAt, last;

    static int gap() {
        return Math.max(0, Math.min(MAX_GAP, GuiSwitch.instance.number("bar.gap", 0)));
    }

    static int anim() {
        return Math.floorMod(GuiSwitch.instance.number("bar.anim", SLIDE), ANIMS.length);
    }

    /** false = biarkan hotbar bawaan apa adanya. */
    public static boolean custom() {
        GuiSwitch mod = GuiSwitch.instance;
        return mod != null && mod.active() && (gap() > 0 || anim() != OFF);
    }

    public static void render(class_332 ctx, Items items) {
        class_310 mc = class_310.method_1551();
        class_746 p = mc.field_1724;
        if (p == null) return;
        long now = System.currentTimeMillis(), nano = System.nanoTime();
        float dt = last == 0 ? 0 : Math.min(0.1f, (nano - last) / 1e9f);
        last = nano;
        int slot = Compat.slot(p.method_31548()), mode = anim(), step = 20 + gap();
        if (slot != selected) {
            shown = selected < 0 ? slot : shown;
            selected = slot;
            changedAt = now;
        }
        shown = mode == SLIDE || mode == ALL ? Ui.approach(shown, slot, dt, 22) : slot;
        float age = Math.min(1, (now - changedAt) / 220f), pop = mode == POP || mode == ALL ? (1 - age) * (1 - age) : 0;

        int width = 182 + 8 * gap(), left = ctx.method_51421() / 2 - width / 2, h = ctx.method_51443(), y = h - 22;
        float shake = DamageFx.shake(now);
        Compat.push(ctx);
        Compat.translate(ctx, shake, 0);
        if (gap() == 0) {
            Compat.sprite(ctx, BAR, left, y, 182, 22);
        } else {
            for (int i = 0; i < 9; i++) Compat.region(ctx, BAR, 182, 22, i * 20, 0, left + i * step, y, 22, 22);
        }

        // kotak pilih: digeser pecahan piksel supaya halus
        float sx = left - 1 + shown * step;
        Compat.push(ctx);
        Compat.translate(ctx, sx + 12, y + 11);
        Compat.scale(ctx, 1 + 0.25f * pop, 1 + 0.25f * pop);
        Compat.translate(ctx, -(sx + 12), -(y + 11));
        Compat.translate(ctx, sx, 0);
        Compat.sprite(ctx, SELECTION, 0, y - 1, 24, 23);
        if (mode == GLOW || mode == ALL) {
            float wave = 0.55f + 0.45f * (float) Math.sin(now / 220.0);
            Ui.ring(ctx, -2, y - 3, 28, 27, 4, Ui.alpha(Theme.accent(), wave));
        }
        Compat.pop(ctx);

        class_1799 offhand = p.method_6079();
        boolean offLeft = p.method_6068().method_5928().ordinal() == 0; // tangan kedua ada di kiri
        if (!offhand.method_7960()) {
            Compat.sprite(ctx, offLeft ? OFF_LEFT : OFF_RIGHT, offLeft ? left - 29 : left + width, h - 23, 29, 24);
        }
        for (int i = 0; i < 9; i++) {
            int x = left + 3 + i * step, iy = h - 19;
            boolean bump = i == slot && pop > 0;
            if (bump) {
                Compat.push(ctx);
                Compat.translate(ctx, x + 8, iy + 8);
                Compat.scale(ctx, 1 + 0.3f * pop, 1 + 0.3f * pop);
                Compat.translate(ctx, -(x + 8), -(iy + 8));
            }
            items.draw(x, iy, p.method_31548().method_5438(i), i + 1);
            if (bump) Compat.pop(ctx);
        }
        if (!offhand.method_7960()) items.draw(offLeft ? left - 26 : left + width + 10, h - 19, offhand, 10);

        if ((Object) mc.field_1690.method_42565().method_41753() instanceof Enum<?> attack && attack.ordinal() == 2) { // indikator serangan di hotbar
            float charge = p.method_7261(0);
            if (charge < 1) {
                int x = offLeft ? left + width + 6 : left - 22, top = h - 20, fill = (int) (charge * 19);
                Compat.sprite(ctx, CHARGE_BACK, x, top, 18, 18);
                if (fill > 0) Compat.region(ctx, CHARGE, 18, 18, 0, 18 - fill, x, top + 18 - fill, 18, fill);
            }
        }
        Compat.pop(ctx);
    }
}

package guiswitch;

import java.util.*;
import net.minecraft.*;

/** HUD jeda item: Ender Pearl, Shield, Chorus Fruit, Wind Charge, dan item lain. */
final class Cooldowns {
    private static final int MAX = 6, CELL = 26, WIDTH = 120, HEIGHT = 34;

    private static final class Entry {
        class_1799 stack;
        float progress, from, shown;
        int steps;
        long readyAt;

        float seconds() {
            float done = from - progress;
            return steps < 2 || done <= 0 ? -1 : progress / (done / steps) / 20f;
        }
    }

    private static final class Seen {
        class_1799 stack;
        int age;
    }

    private final Map<class_1792, Entry> active = new LinkedHashMap<>();
    /** Item yang baru dipegang; diingat supaya pearl terakhir tetap terpantau setelah habis. */
    private final Map<class_1792, Seen> hands = new HashMap<>();
    private Object owner;
    private long last = System.nanoTime();

    void tick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null || p != owner) {
            active.clear();
            hands.clear();
            owner = p;
            if (p == null) return;
        }
        hands.values().removeIf(s -> ++s.age > 40);
        remember(p.method_6047());
        remember(p.method_6079());
        class_1661 inv = p.method_31548();
        for (int i = 0; i < inv.method_5439(); i++) watch(p, inv.method_5438(i));
        for (Seen s : hands.values()) watch(p, s.stack);
        long now = System.currentTimeMillis();
        for (Iterator<Entry> it = active.values().iterator(); it.hasNext();) {
            Entry e = it.next();
            float v = Compat.cooldown(p, e.stack);
            if (v <= 0) {
                if (e.readyAt == 0) e.readyAt = now;
                e.progress = 0;
                if (now - e.readyAt > 600) it.remove();
            } else if (e.readyAt != 0 || v > e.progress + 0.001f) { // dipakai lagi
                e.readyAt = 0;
                e.progress = e.from = v;
                e.steps = 0;
            } else if (v < e.progress) {
                e.progress = v;
                e.steps++;
            }
        }
    }

    private void remember(class_1799 stack) {
        if (stack.method_7960()) return;
        Seen s = hands.computeIfAbsent(stack.method_7909(), k -> new Seen());
        s.stack = stack.method_7972();
        s.age = 0;
    }

    private void watch(class_746 p, class_1799 stack) {
        if (stack.method_7960() || active.containsKey(stack.method_7909())) return;
        float v = Compat.cooldown(p, stack);
        if (v <= 0) return;
        Entry e = new Entry();
        e.stack = stack.method_7972();
        e.progress = e.from = e.shown = v;
        active.put(stack.method_7909(), e);
    }

    int[] draw(class_332 ctx, class_327 font, int x, int y) {
        long nano = System.nanoTime();
        float dt = Math.min(0.1f, (nano - last) / 1e9f);
        last = nano;
        List<Entry> list = new ArrayList<>(active.values());
        if (GuiSwitch.previewName) list = sample();
        if (list.isEmpty()) return null;
        int n = Math.min(MAX, list.size()), w = n * CELL + 4, left = x + WIDTH / 2 - w / 2;
        GuiSwitch.box(ctx, left, y, w, HEIGHT, 8, 1);
        for (int i = 0; i < n; i++) {
            Entry e = list.get(i);
            e.shown = Ui.approach(e.shown, e.progress, dt, 24);
            int cx = left + 2 + i * CELL + (CELL - 18) / 2;
            boolean ready = e.readyAt != 0;
            int tone = ready ? 0xFF6EE787 : GuiSwitch.instance.accent();
            float fade = GuiSwitch.fade();
            Ui.round(ctx, cx, y + 2, 18, 18, 4, Ui.alpha(0x50000000, fade));
            int fill = Math.round(18 * Ui.clamp(e.shown));
            if (fill > 0) ctx.method_25294(cx, y + 20 - fill, cx + 18, y + 20, Ui.alpha(tone, 0.55f * fade));
            if (ready) Ui.ring(ctx, cx - 1, y + 1, 20, 20, 5, Ui.alpha(tone, fade));
            ctx.method_51427(e.stack, cx + 1, y + 3);
            ctx.method_25294(cx, y + 21, cx + 18, y + 22, Ui.alpha(0x50FFFFFF, fade));
            ctx.method_25294(cx, y + 21, cx + Math.round(18 * (1 - Ui.clamp(e.shown))), y + 22, Ui.alpha(tone, fade));
            float left2 = e.seconds();
            String text = ready ? "OK" : left2 < 0 ? "..." : left2 < 10
                    ? String.format(Locale.ROOT, "%.1f", left2) : Integer.toString((int) Math.ceil(left2));
            GuiSwitch.draw(ctx, font, text, cx + 9 - font.method_1727(text) / 2, y + 24,
                    ready ? tone : GuiSwitch.WHITE);
        }
        return new int[] { WIDTH, HEIGHT };
    }

    private List<Entry> sample;

    private List<Entry> sample() {
        if (sample == null) {
            sample = new ArrayList<>();
            sample.add(fake(new class_1799((class_1935) class_1802.field_8634), 0.7f, 14));
            sample.add(fake(new class_1799((class_1935) class_1802.field_8255), 0.4f, 12));
        }
        return sample;
    }

    private static Entry fake(class_1799 stack, float progress, int steps) {
        Entry e = new Entry();
        e.stack = stack;
        e.progress = e.shown = progress;
        e.from = 1;
        e.steps = steps;
        return e;
    }
}

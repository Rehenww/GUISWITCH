package guiswitch;

import net.minecraft.*;

/** Tampil/sembunyi, transparansi, posisi Chat dan Tab List. Dipanggil dari mixin. */
public final class ChatTab {
    private ChatTab() {}

    static final int[] HIDE = { 0, 3, 5, 10, 15, 30 };

    private static boolean chat, tab, pushed, pinned, held;
    private static float shown = 1;
    private static long last, messageAt = System.currentTimeMillis();

    static boolean pinned() {
        return pinned;
    }

    static void message() {
        messageAt = System.currentTimeMillis();
    }

    static void toggleChat() {
        GuiSwitch m = GuiSwitch.instance;
        m.flip("chat.show");
        m.save();
        message();
        m.island.notice(m.on("chat.show") ? "Chat shown" : "Chat hidden", "Chat & Tab List");
    }

    static void toggleTab() {
        pinned = !pinned;
        GuiSwitch m = GuiSwitch.instance;
        m.island.notice(pinned ? "Tab list pinned" : "Tab list unpinned", "Chat & Tab List");
    }

    /** Menahan tombol Tab selama tab list disematkan. */
    static void tick(class_310 mc) {
        if (mc.field_1724 == null) pinned = false;
        boolean want = pinned && GuiSwitch.instance.on("tab.show");
        if (want) mc.field_1690.field_1907.method_23481(true);
        else if (held) mc.field_1690.field_1907.method_23481(false);
        held = want;
    }

    /** true berarti chat tidak perlu digambar sama sekali. */
    static boolean visibility(boolean typing, long now, float dt) {
        GuiSwitch m = GuiSwitch.instance;
        int after = m.number("chat.autohide", 0);
        boolean visible = typing || m.on("chat.show") && (after <= 0 || now - messageAt < after * 1000L);
        shown = Ui.clamp(shown + (visible ? dt * 6 : -dt * 2));
        if (typing) shown = 1;
        return shown <= 0;
    }

    public static boolean chatStart(class_332 ctx) {
        GuiSwitch m = GuiSwitch.instance;
        if (m == null) return false;
        boolean typing = class_310.method_1551().field_1755 instanceof class_408;
        long nano = System.nanoTime();
        float dt = last == 0 ? 0 : Math.min(0.1f, (nano - last) / 1e9f);
        last = nano;
        if (visibility(typing, System.currentTimeMillis(), dt)) return true;
        chat = true;
        // saat mengetik posisi dibiarkan asli supaya sentuhan pada tautan tetap tepat
        float x = typing ? 0 : ctx.method_51421() * m.number("chat.x", 0) / 100f;
        float y = typing ? 0 : -ctx.method_51443() * m.number("chat.y", 0) / 100f;
        pushed = x != 0 || y != 0;
        if (pushed) {
            Compat.push(ctx);
            Compat.translate(ctx, x, y);
        }
        return false;
    }

    public static void chatEnd(class_332 ctx) {
        if (pushed) Compat.pop(ctx);
        pushed = false;
        chat = false;
    }

    public static boolean tabStart() {
        GuiSwitch m = GuiSwitch.instance;
        if (m == null) return false;
        if (!m.on("tab.show")) return true;
        tab = true;
        return false;
    }

    public static void tabEnd() {
        tab = false;
    }

    /** Warna kotak dan teks tab list dikalikan transparansi pilihan. */
    public static int fill(int color) {
        return tab ? scale(color, GuiSwitch.instance.number("tab.bg", 100), 0) : color;
    }

    public static int text(int color) {
        return tab ? scale(color, Math.max(20, GuiSwitch.instance.number("tab.text", 100)), 16) : color;
    }

    static int scale(int color, int percent, int least) {
        if (percent == 100) return color;
        int a = color >>> 24;
        if (a == 0) return color;
        a = Math.max(least, Math.min(255, a * percent / 100));
        return a << 24 | color & 0xFFFFFF;
    }

    /** Opsi chat bawaan dikalikan pilihan, hanya selagi chat digambar; null = tidak diubah. */
    public static Object option(Object option, Object value) {
        if (!chat || !(value instanceof Double)) return null;
        class_315 o = class_310.method_1551().field_1690;
        double factor;
        if (option == o.method_42542()) factor = Math.max(20, GuiSwitch.instance.number("chat.text", 100)) / 100.0;
        else if (option == o.method_42550()) factor = GuiSwitch.instance.number("chat.bg", 100) / 100.0;
        else return null;
        factor *= shown;
        return factor == 1 ? null : Math.max(0, Math.min(1, (Double) value * factor));
    }
}

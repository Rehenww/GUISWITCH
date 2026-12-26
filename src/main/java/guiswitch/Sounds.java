package guiswitch;

import net.minecraft.*;

/**
 * Suara antarmuka GuiSwitch. Daftar suara ada di assets/guiswitch/sounds.json, jadi resource pack
 * bisa menggantinya (suara kustom).
 */
final class Sounds {
    private Sounds() {}

    private static boolean broken;
    private static long lastAt;
    static int played;

    /** kind: click, hover, open, close, note */
    static void play(String kind) {
        GuiSwitch mod = GuiSwitch.instance;
        if (broken || mod == null || !mod.on("sound.on") || !mod.on("sound." + (kind.equals("close") ? "open" : kind))) return;
        float volume = Math.max(0, Math.min(100, mod.number("sound.volume", 60))) / 100f;
        long now = System.currentTimeMillis();
        if (volume <= 0 || (kind.equals("hover") && now - lastAt < 90)) return;
        lastAt = now;
        try {
            class_3414 event = class_3414.method_47908(class_2960.method_60655("guiswitch", "ui." + kind));
            float pitch = kind.equals("close") ? 0.8f : kind.equals("hover") ? 1.6f : 1f;
            class_310.method_1551().method_1483().method_4873(class_1109.method_4757(event, pitch, volume));
            played++;
        } catch (Throwable t) {
            broken = true;
            System.err.println("[GuiSwitch] UI sounds are not available: " + t);
        }
    }
}

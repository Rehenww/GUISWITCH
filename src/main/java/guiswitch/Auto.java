package guiswitch;

import java.util.*;
import net.minecraft.*;

/** Ganti preset HUD otomatis menurut keadaan. Pengaturan milik pengguna tidak diubah, hanya ditimpa saat digambar. */
final class Auto {
    static final String[] IDS = { "combat", "here", "spectator", "creative", "adventure", "nether", "end", "thunder",
            "rain", "night", "day", "survival", "overworld", "multiplayer", "singleplayer" };
    static final String[] NAMES = { "Combat", "This world / server", "Spectator", "Creative", "Adventure", "Nether",
            "The End", "Thunder", "Rain", "Night", "Day", "Survival", "Overworld", "Any server", "Singleplayer" };
    static final int[] DELAYS = { 0, 1, 2, 3, 5, 10 }, COOLDOWNS = { 0, 3, 5, 10, 30 }, HOLDS = { 3, 5, 8, 12 };

    private final GuiSwitch mod;
    /** Preset yang sedang dipakai; "" berarti pengaturan sendiri. */
    String current = "", reason = "";
    private String waiting = "";
    private long waitingSince, switchedAt;
    private int age;

    Auto(GuiSwitch mod) {
        this.mod = mod;
    }

    String worldKey(class_310 mc) {
        return "auto.at." + mod.waypoints.world(mc);
    }

    /** Preset untuk satu kondisi; "" berarti tidak diatur. */
    String target(String id, class_310 mc) {
        String key = id.equals("here") ? worldKey(mc) : "auto.r." + id;
        String v = mod.text(key);
        return v == null ? "" : v;
    }

    /** Pilihan berikutnya: tidak ada, preset bawaan, lalu profil tersimpan. */
    void cycle(String id, class_310 mc) {
        List<String> all = new ArrayList<>();
        all.add("");
        all.addAll(Arrays.asList(GuiSwitch.LAYOUTS));
        for (String p : Profiles.list()) all.add("@" + p);
        String key = id.equals("here") ? worldKey(mc) : "auto.r." + id;
        mod.put(key, all.get((all.indexOf(target(id, mc)) + 1) % all.size()));
        mod.save();
        refresh();
    }

    static String label(String target) {
        return target.isEmpty() ? "None" : target.startsWith("@") ? target.substring(1) : target;
    }

    private static String mode(class_310 mc) {
        return mc.field_1761 == null ? "" : mc.field_1761.method_2920().method_8381();
    }

    private boolean holds(String id, class_310 mc) {
        class_746 p = mc.field_1724;
        long time = Math.floorMod(mc.field_1687.method_8532(), 24000L);
        boolean night = time >= 13000 && time < 23000;
        switch (id) {
            case "combat": return mod.combat.fighting(mod.number("auto.hold", 5));
            case "survival":
            case "creative":
            case "adventure":
            case "spectator": return mode(mc).equals(id);
            case "here": return true;
            case "nether": return Waypoints.dimension(mc).endsWith("the_nether");
            case "end": return Waypoints.dimension(mc).endsWith("the_end");
            case "overworld": return Waypoints.dimension(mc).endsWith("overworld");
            case "thunder": return mc.field_1687.method_8546();
            case "rain": return mc.field_1687.method_8419();
            case "night": return night;
            case "day": return !night;
            case "multiplayer": return mc.method_1576() == null;
            case "singleplayer": return mc.method_1576() != null;
            default: return false;
        }
    }

    /** Paksa hitung ulang tanpa menunggu delay. */
    void refresh() {
        switchedAt = 0;
        waitingSince = 0;
    }

    void tick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) {
            current = reason = waiting = "";
            mod.overlay(null);
            return;
        }
        age++;
        if (age % 5 != 0) return;
        String want = "", why = "";
        if (mod.on("auto.on")) {
            for (int i = 0; i < IDS.length; i++) {
                if (!mod.on("auto.e." + IDS[i])) continue;
                String t = target(IDS[i], mc);
                if (t.isEmpty() || !holds(IDS[i], mc)) continue;
                want = t;
                why = NAMES[i];
                break;
            }
        }
        step(want, why, age * 50L, mod.number("auto.delay", 2) * 1000L, mod.number("auto.cooldown", 5) * 1000L);
    }

    /** Terapkan delay dan cooldown; combat dan mematikan fitur langsung berlaku. */
    void step(String want, String why, long now, long delay, long cooldown) {
        if (want.equals(current)) {
            waiting = want;
            waitingSince = 0;
            if (!want.isEmpty()) reason = why;
            return;
        }
        if (!want.equals(waiting) || waitingSince == 0) {
            waiting = want;
            waitingSince = now;
        }
        boolean urgent = why.equals("Combat") || !mod.on("auto.on");
        if (!urgent && (now - waitingSince < delay || switchedAt != 0 && now - switchedAt < cooldown)) return;
        current = want;
        reason = why;
        switchedAt = now;
        waitingSince = 0;
        mod.apply(current, reason);
    }
}

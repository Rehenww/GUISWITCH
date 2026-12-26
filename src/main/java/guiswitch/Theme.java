package guiswitch;

/** Theme Engine: warna, kaca, border, dan sudut untuk semua komponen GuiSwitch, dengan transisi halus. */
final class Theme {
    private Theme() {}

    static final String[] PRESETS = { "Dark", "Ice", "Cyan", "Purple", "Custom RGB",
            "Crimson", "Emerald", "Gold", "Sunset", "Rose", "Ocean", "Mint", "Lime", "Lavender", "Midnight", "Mono", "Candy", "Lava" };
    static final int CUSTOM = 4;
    // urutan: accent, background, lalu angka lama (dipertahankan supaya file tema lama tetap terbaca)
    private static final int[][] VALUES = {
        { 0x7FA8FF, 0x121A2A, 55, 55, 8, 0, 0, 0xFFFFFF, 1 },
        { 0xD6E6FF, 0x8696B0, 48, 80, 11, 0, 1, 0xFFFFFF, 1 },
        { 0x22D3EE, 0x072A33, 56, 70, 9, 0, 0, 0x8EF3FF, 1 },
        { 0xB58CFF, 0x1E1236, 58, 70, 9, 0, 0, 0xD9C2FF, 1 },
        { 0xFF5C6C, 0x3A0E16, 58, 70, 9, 0, 0, 0xFF5C6C, 1 },
        { 0x34D399, 0x0B3324, 58, 70, 9, 0, 0, 0x34D399, 1 },
        { 0xF5C542, 0x35290A, 58, 70, 9, 0, 0, 0xF5C542, 1 },
        { 0xFF8A4C, 0x3A1826, 58, 70, 9, 0, 0, 0xFF8A4C, 1 },
        { 0xFF7EB6, 0x3A1428, 58, 70, 9, 0, 0, 0xFF7EB6, 1 },
        { 0x3B82F6, 0x0A1C40, 58, 70, 9, 0, 0, 0x3B82F6, 1 },
        { 0x8BF0C4, 0x123A32, 58, 70, 9, 0, 0, 0x8BF0C4, 1 },
        { 0xB5F23D, 0x23360C, 58, 70, 9, 0, 0, 0xB5F23D, 1 },
        { 0xC9B6FF, 0x2C2450, 58, 70, 9, 0, 0, 0xC9B6FF, 1 },
        { 0x6366F1, 0x0A0B24, 58, 70, 9, 0, 0, 0x6366F1, 1 },
        { 0xE5E7EB, 0x1C1C20, 58, 70, 9, 0, 0, 0xE5E7EB, 1 },
        { 0xFF6AD5, 0x2E1458, 58, 70, 9, 0, 0, 0xFF6AD5, 1 },
        { 0xFF6A1F, 0x321004, 58, 70, 9, 0, 0, 0xFF6A1F, 1 } };
    private static final String[] KEYS = { "theme.accent", "theme.bg", "theme.opacity", "theme.border",
            "theme.radius", "theme.blur2", "theme.frost", "theme.bcolor", "theme.thick" };
    static final int SLOTS = 4;

    private static final float[] now = new float[14]; // ar ag ab br bg bb opacity border radius frost ui er eg eb
    private static long last;
    private static boolean started;

    /** Nilai yang tersimpan (tujuan transisi). */
    static int get(int i) {
        GuiSwitch mod = GuiSwitch.instance;
        int def = VALUES[0][i];
        if (mod == null) return def;
        // pengaturan dari versi lama tetap dipakai
        if (i == 0) def = GuiSwitch.ACCENTS[Math.floorMod(mod.number("accent", 0), GuiSwitch.ACCENTS.length)] & 0xFFFFFF;
        return mod.number(KEYS[i], def);
    }

    static int uiOpacity() {
        return GuiSwitch.instance == null ? 100 : GuiSwitch.instance.number("theme.ui", 100);
    }

    static int preset() {
        return GuiSwitch.instance == null ? 0 : Math.floorMod(GuiSwitch.instance.number("theme.preset", 0), PRESETS.length);
    }

    /** Mengubah satu nilai; tema menjadi Custom RGB. Disimpan oleh pemanggil. */
    static void change(int i, int value) {
        GuiSwitch mod = GuiSwitch.instance;
        freeze();
        mod.put(KEYS[i], value);
        mod.put("theme.preset", CUSTOM);
    }

    private static void freeze() {
        GuiSwitch mod = GuiSwitch.instance;
        int[] all = new int[KEYS.length];
        for (int k = 0; k < KEYS.length; k++) all[k] = get(k);
        for (int k = 0; k < KEYS.length; k++) mod.put(KEYS[k], all[k]);
    }

    static void apply(int preset) {
        GuiSwitch mod = GuiSwitch.instance;
        if (preset != CUSTOM) {
            int[] values = VALUES[preset < CUSTOM ? preset : preset - 1];
            for (int k = 0; k < KEYS.length; k++) mod.put(KEYS[k], values[k]);
        } else {
            freeze();
        }
        mod.put("theme.preset", preset);
        mod.save();
    }

    /** Warna aksen satu preset (untuk titik warna di daftar tema). */
    static int accentOf(int preset) {
        return preset == CUSTOM ? get(0) : VALUES[preset < CUSTOM ? preset : preset - 1][0];
    }

    static boolean has(int slot) {
        return load(slot) != null;
    }

    static int[] load(int slot) {
        return decode(GuiSwitch.instance.text("saved." + slot));
    }

    /** Teks "n,n,..." menjadi nilai tema; tema lama (7 angka) tetap diterima. */
    static int[] decode(String v) {
        if (v == null) return null;
        String[] parts = v.split(",");
        if (parts.length != 7 && parts.length != KEYS.length) return null;
        int[] out = VALUES[0].clone();
        try {
            for (int k = 0; k < parts.length; k++) out[k] = Integer.parseInt(parts[k].trim());
        } catch (NumberFormatException e) {
            return null;
        }
        return out;
    }

    static String encode() {
        StringBuilder s = new StringBuilder();
        for (int k = 0; k < KEYS.length; k++) s.append(k == 0 ? "" : ",").append(get(k));
        return s.toString();
    }

    static boolean use(int[] v) {
        if (v == null) return false;
        for (int k = 0; k < KEYS.length; k++) GuiSwitch.instance.put(KEYS[k], v[k]);
        GuiSwitch.instance.put("theme.preset", CUSTOM);
        GuiSwitch.instance.save();
        return true;
    }

    static void saveSlot(int slot) {
        GuiSwitch.instance.put("saved." + slot, encode());
        GuiSwitch.instance.save();
    }

    static void loadSlot(int slot) {
        use(load(slot));
    }

    static void deleteSlot(int slot) {
        GuiSwitch.instance.remove("saved." + slot);
        GuiSwitch.instance.save();
    }

    private static void update() {
        long nano = System.nanoTime();
        if (started && nano - last < 3_000_000L) return;
        float dt = Math.min(0.1f, (nano - last) / 1e9f);
        last = nano;
        int accent = get(0), bg = get(1);
        float[] to = { accent >> 16 & 255, accent >> 8 & 255, accent & 255, bg >> 16 & 255, bg >> 8 & 255, bg & 255,
                get(2), get(3), get(4), get(6), uiOpacity(), get(7) >> 16 & 255, get(7) >> 8 & 255, get(7) & 255 };
        for (int i = 0; i < now.length; i++) now[i] = started ? Ui.approach(now[i], to[i], dt, 10) : to[i];
        started = true;
    }

    private static int rgb(int from) {
        return Math.round(now[from]) << 16 | Math.round(now[from + 1]) << 8 | Math.round(now[from + 2]);
    }

    static int accent() {
        update();
        return 0xFF000000 | rgb(0);
    }

    static int background() {
        update();
        return rgb(3);
    }

    static int tint() {
        update();
        return Math.round(now[6] * 2.55f) << 24 | rgb(3);
    }

    static float border() {
        update();
        return now[7] / 55f;
    }

    static float radius() {
        update();
        return now[8] / 8f;
    }

    static float frost() {
        update();
        return now[9];
    }

    static float ui() {
        update();
        return now[10] / 100f;
    }

    static int borderColor() {
        update();
        return rgb(11);
    }

    static int thickness() {
        return Math.max(1, Math.min(3, get(8)));
    }

    static boolean fx() {
        return GuiSwitch.instance == null || GuiSwitch.instance.on("ui.fx");
    }
}

package guiswitch;

import java.util.*;
import net.minecraft.*;

/** Dynamic Island 2.0 (jam, hari, FPS, notifikasi bergaya lirik) dan kompas di bawahnya. */
final class Island {
    static final String[] TYPES = { "item", "advancement", "health", "armor", "tool", "biome", "dimension", "effect", "death", "level", "mob", "village", "sleep", "full" };
    static final String[] TYPE_NAMES = { "Item pickup", "Achievements", "Health", "Armor", "Tools", "New biome", "Dimension", "Effects", "Death", "XP level", "Mob alert", "Village", "Bedtime", "Inventory full" };
    private static final int ITEM = 0, ADVANCEMENT = 1, HEALTH = 2, ARMOR = 3, TOOL = 4, BIOME = 5,
            DIMENSION = 6, EFFECT = 7, DEATH = 8, LEVEL = 9;
    static final int MOB = 10, VILLAGE = 11;
    private static final int SLEEP = 12, FULL = 13;
    private boolean toldSleep, wasFull;

    /** Satu baris riwayat untuk Notification Center (hanya selama game berjalan). */
    static final class Entry {
        int type, color;
        String text, sub;
        long at;
        float frac = -1;
    }

    static final ArrayDeque<Entry> HISTORY = new ArrayDeque<>();
    static final int HISTORY_MAX = 100;

    // gambar piksel 8x8 untuk notifikasi tanpa item
    private static final String[][] ICONS = {
        null,
        { "########", "#.####.#", "#.####.#", ".######.", "..####..", "...##...", "...##...", ".######." },
        { ".##..##.", "########", "########", "########", ".######.", "..####..", "...##...", "........" },
        { "########", "########", "########", "########", "########", ".######.", "..####..", "...##..." },
        null,
        { "......##", "......##", "...#....", "..###...", ".#####..", ".######.", "########", "########" },
        { "..####..", ".#....#.", "#..##..#", "#.#..#.#", "#.#..#.#", "#..##..#", ".#....#.", "..####.." },
        { "...##...", "..#..#..", "..#..#..", ".#....#.", "#......#", "#......#", ".#....#.", "..####.." },
        { ".######.", "########", "#..##..#", "#..##..#", "########", "###..###", ".######.", ".#.##.#." },
        { "...##...", "..####..", ".######.", "########", "..####..", "..####..", "..####..", "..####.." },
        { "########", "########", "#..##..#", "#..##..#", "###..###", "##....##", "##.##.##", "########" },
        { "...##...", "..####..", ".######.", "########", ".#....#.", ".#.##.#.", ".#.##.#.", ".######." },
        { "..####..", ".###....", "###.....", "###.....", "###.....", "###....#", ".######.", "..####.." },
        { "########", "#.####.#", "########", "#..##..#", "########", "#.####.#", "########", "########" } };

    private static final String[] CHEST = { "........", "########", "#......#", "###..###", "#..##..#", "#......#", "########", "........" },
            SHIELD = { "########", "#......#", "#.####.#", "#.####.#", "#.####.#", ".#.##.#.", "..#..#..", "...##..." };

    private static final class Note {
        int type, color, count;
        class_1799 stack;
        class_1792 item;
        Entry entry;
        String text, sub;
        float frac = -1, y = 14;
        long born, at;
    }

    private final List<Note> notes = new ArrayList<>();
    private final Map<class_1792, Integer> counts = new HashMap<>();
    private final Map<String, Integer> warned = new HashMap<>();
    private final class_1799[] worn = new class_1799[4];
    private final boolean[] wornLow = new boolean[4];
    private Object world;
    private int settle, health, ticks;
    private int xpLevel = -1;
    private boolean dead, noXp, noDimension;
    private String dimension;
    private Set<String> effects;
    private String biome, pendingBiome;
    private float width = 200, height = 16, shown, widthSpeed, heightSpeed;
    private static final int[] area = new int[4];
    private static long areaAt;
    static float shownHeading;
    private long last = System.nanoTime(), activeAt = System.currentTimeMillis();
    double speed;
    private double lastX, lastZ;

    private static boolean wants(int type) {
        GuiSwitch mod = GuiSwitch.instance;
        return mod != null && mod.on("island") && mod.on("note." + TYPES[type]);
    }

    private static long life() {
        return Math.max(2, Math.min(10, GuiSwitch.instance.number("island.seconds", 4))) * 1000L;
    }

    static float size() {
        return Math.max(75, Math.min(150, GuiSwitch.instance.number("island.size", 100))) / 100f;
    }

    /** Dipanggil 20 kali per detik. */
    void tick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) {
            world = null;
            dimension = null;
            return;
        }
        if (mc.field_1687 != world) {
            world = mc.field_1687;
            settle = 60;
            health = 0;
            biome = pendingBiome = null;
            counts.clear();
            warned.clear();
            notes.clear();
            effects = null;
            xpLevel = -1;
            toldSleep = wasFull = false;
            checkDimension(mc);
            Arrays.fill(worn, null);
            shown = 0;
            lastX = p.method_23317();
            lastZ = p.method_23321();
        }
        double dx = p.method_23317() - lastX, dz = p.method_23321() - lastZ;
        lastX = p.method_23317();
        lastZ = p.method_23321();
        double moved = Math.sqrt(dx * dx + dz * dz) * 20;
        speed = moved > 200 ? 0 : speed + (moved - speed) * 0.35;
        if (settle > 0) settle--;
        ticks++;

        if (settle == 0) {
            checkHealth(p);
            checkDeath(p);
            checkEffects(p);
            checkLevel(p);
            if (ticks % 10 == 0) checkBiome(mc, p);
            if (ticks % 20 == 0) checkBed(mc);
            checkFull(p);
        }
        // selama inventory atau chest terbuka, hitungan ditahan sampai ditutup
        if (mc.field_1755 != null && Anim.isA(mc.field_1755, "net.minecraft.class_465")) return;

        class_1661 inv = p.method_31548();
        Map<class_1792, Integer> current = new HashMap<>();
        Map<class_1792, class_1799> sample = new HashMap<>();
        for (int i = 0; i < inv.method_5439(); i++) {
            class_1799 s = inv.method_5438(i);
            if (s.method_7960()) continue;
            current.merge(s.method_7909(), s.method_7947(), Integer::sum);
            sample.putIfAbsent(s.method_7909(), s);
        }
        if (settle == 0) {
            for (Map.Entry<class_1792, Integer> e : current.entrySet()) {
                int gained = e.getValue() - counts.getOrDefault(e.getKey(), 0);
                if (gained > 0) received(e.getKey(), sample.get(e.getKey()), gained);
            }
        }
        counts.clear();
        counts.putAll(current);

        checkDurability("main", p.method_6047(), TOOL);
        checkDurability("off", p.method_6079(), TOOL);
        for (int i = 0; i < 4; i++) {
            class_1799 piece = inv.method_5438(36 + i);
            boolean empty = piece.method_7960();
            // armor yang hampir rusak lalu hilang berarti pecah
            if (empty && worn[i] != null && wornLow[i] && settle == 0 && wants(ARMOR)) {
                add(ARMOR, worn[i], "Armor broke!", worn[i].method_7964().getString(), 0xFFFF5566, -1);
            }
            worn[i] = empty ? null : piece.method_7972();
            wornLow[i] = !empty && piece.method_7963() && piece.method_7936() - piece.method_7919() <= piece.method_7936() / 10;
            checkDurability("armor" + i, piece, ARMOR);
        }
    }

    private void checkHealth(class_746 p) {
        float now = p.method_6032(), max = Math.max(1, p.method_6063());
        float part = now / max;
        int level = part <= 0.15f ? 2 : part <= 0.35f ? 1 : 0;
        if (level > health && now > 0 && wants(HEALTH)) {
            add(HEALTH, null, level == 2 ? "Health critical!" : "Low health",
                    String.format(Locale.ROOT, "%.1f hearts left", now / 2), level == 2 ? 0xFFFF4455 : 0xFFFF7A7A, part);
        }
        // baru boleh memberi tahu lagi setelah darah cukup pulih
        if (level > health || part > 0.5f) health = level;
    }

    /** Sekali tiap malam, hanya di Overworld. */
    private void checkBed(class_310 mc) {
        if (!"minecraft:overworld".equals(dimension)) return;
        long time = Math.floorMod(mc.field_1687.method_8532(), 24000L);
        boolean night = time >= 12542 && time < 23460;
        if (night && !toldSleep && wants(SLEEP)) add(SLEEP, null, "You can sleep now", "Night has started", 0xFF9DB7FF, -1);
        toldSleep = night;
    }

    private void checkFull(class_746 p) {
        boolean full = p.method_31548().method_7376() < 0;
        if (full && !wasFull && wants(FULL)) add(FULL, null, "Inventory full", "No empty slot left", 0xFFFFB454, -1);
        wasFull = full;
    }

    /** Peringatan dari fitur lain (World Scanner). */
    void alert(int type, String title, String sub, int color) {
        if (wants(type)) add(type, null, title, sub, color, -1);
    }

    /** Dunia klien baru dengan nama dimensi berbeda berarti pindah dimensi. */
    private void checkDimension(class_310 mc) {
        if (noDimension) return;
        try {
            String id = mc.field_1687.method_27983().method_29177().toString();
            if (dimension != null && !dimension.equals(id) && wants(DIMENSION))
                add(DIMENSION, null, pretty(id), "Changed dimension", 0xFFC4A1FF, -1);
            dimension = id;
        } catch (LinkageError e) {
            noDimension = true;
        }
    }

    /** "minecraft:the_nether" menjadi "The Nether". */
    static String pretty(String id) {
        StringBuilder out = new StringBuilder();
        for (String part : id.substring(id.indexOf(':') + 1).split("_")) {
            if (part.isEmpty()) continue;
            if (out.length() > 0) out.append(' ');
            out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return out.toString();
    }

    private void checkDeath(class_746 p) {
        boolean now = p.method_6032() <= 0;
        if (now && !dead && wants(DEATH)) {
            add(DEATH, null, "You died", String.format(Locale.ROOT, "at %d %d %d", (int) Math.floor(p.method_23317()),
                    (int) Math.floor(p.method_23318()), (int) Math.floor(p.method_23321())), 0xFFFF4455, -1);
        }
        dead = now;
    }

    private void checkEffects(class_746 p) {
        Set<String> now = new HashSet<>();
        for (class_1293 effect : p.method_6026()) {
            class_1291 type = (class_1291) effect.method_5579().comp_349();
            String name = type.method_5560().getString();
            if (effect.method_5578() > 0) name += " " + (effect.method_5578() + 1);
            now.add(name);
            if (effects != null && !effects.contains(name) && wants(EFFECT)) {
                int s = effect.method_5584() / 20;
                add(EFFECT, null, name, effect.method_5584() < 0 ? "Effect started"
                        : String.format(Locale.ROOT, "Effect for %d:%02d", s / 60, s % 60), 0xFFB58CFF, -1);
            }
        }
        effects = now;
    }

    private void checkLevel(class_746 p) {
        if (noXp) return;
        try {
            int level = p.field_7520;
            if (xpLevel >= 0 && level > xpLevel && wants(LEVEL))
                add(LEVEL, null, "Level " + level, "Experience level up", 0xFF9CFF57, -1);
            xpLevel = level;
        } catch (LinkageError e) {
            noXp = true;
        }
    }

    private void checkBiome(class_310 mc, class_746 p) {
        String id;
        try {
            class_6880<?> entry = mc.field_1687.method_23753(p.method_24515());
            java.util.Optional<? extends class_5321<?>> key = entry.method_40230();
            id = key.isPresent() ? key.get().method_29177().toString() : null;
        } catch (LinkageError e) {
            return;
        }
        if (id == null) return;
        // harus terbaca dua kali supaya tidak berkedip di perbatasan
        if (!id.equals(pendingBiome)) {
            pendingBiome = id;
            return;
        }
        if (id.equals(biome)) return;
        boolean first = biome == null;
        biome = id;
        if (first || !wants(BIOME)) return;
        String name = class_2561.method_43471("biome." + id.replace(':', '.').replace('/', '.')).getString();
        add(BIOME, null, name, "Entered new biome", 0xFF8BD8FF, -1);
    }

    /** Pemberitahuan singkat dari GuiSwitch sendiri. */
    void notice(String title, String sub) {
        add(ADVANCEMENT, null, title, sub, Theme.accent(), -1);
    }

    void advancement(String title, String kind) {
        if (!wants(ADVANCEMENT)) return;
        add(ADVANCEMENT, null, title, kind, 0xFFFFD45E, -1);
    }

    private void received(class_1792 item, class_1799 stack, int gained) {
        if (!wants(ITEM)) return;
        long now = System.currentTimeMillis();
        for (Note n : notes) {
            if (n.type == ITEM && n.item == item && now - n.at < life()) {
                n.count += gained;
                n.at = now;
                n.text = "+" + n.count + "  " + stack.method_7964().getString();
                n.entry.text = n.text;
                return;
            }
        }
        Note n = add(ITEM, stack, "+" + gained + "  " + stack.method_7964().getString(), "Added to inventory", 0xFF6EE7B7, -1);
        n.item = item;
        n.count = gained;
    }

    private void checkDurability(String slot, class_1799 s, int type) {
        if (s.method_7960() || !s.method_7963() || s.method_7936() <= 0) {
            warned.remove(slot);
            return;
        }
        int max = s.method_7936(), left = max - s.method_7919();
        int level = left <= Math.max(1, max * 3 / 100) ? 2 : left <= Math.max(2, max / 10) ? 1 : 0;
        if (level == 0) {
            warned.remove(slot);
            return;
        }
        if (level <= warned.getOrDefault(slot, 0) || !wants(type)) return;
        warned.put(slot, level);
        add(type, s, s.method_7964().getString(), (level == 2 ? "About to break!  " : "Low durability  ") + left + "/" + max,
                level == 2 ? 0xFFFF5566 : 0xFFFFB454, left / (float) max);
    }

    private Note add(int type, class_1799 stack, String text, String sub, int color, float frac) {
        Note n = new Note();
        n.type = type;
        n.stack = stack;
        n.text = text;
        n.sub = sub;
        n.color = color;
        n.frac = frac;
        n.born = n.at = System.currentTimeMillis();
        notes.add(0, n);
        while (notes.size() > 4) notes.remove(notes.size() - 1);
        Entry entry = new Entry();
        entry.type = type;
        entry.color = color;
        entry.text = text;
        entry.sub = sub;
        entry.frac = frac;
        entry.at = n.at;
        n.entry = entry;
        HISTORY.addFirst(entry);
        while (HISTORY.size() > HISTORY_MAX) HISTORY.removeLast();
        Sounds.play("note");
        return n;
    }

    /** Contoh notifikasi dari tombol di Control Center. */
    void test() {
        add(BIOME, null, "Cherry Grove", "Entered new biome", 0xFF8BD8FF, -1);
        add(HEALTH, null, "Low health", "3.0 hearts left", 0xFFFF7A7A, 0.3f);
        add(ADVANCEMENT, null, "Stone Age", "Advancement made", 0xFFFFD45E, -1);
    }

    /** Apakah titik ini ada di pulau yang baru saja digambar. */
    static boolean clicked(double x, double y) {
        return System.currentTimeMillis() - areaAt < 1000 && x >= area[0] - 4 && x <= area[2] + 4 && y >= area[1] - 4
                && y <= area[3] + 4;
    }

    void dismiss(Entry entry) {
        HISTORY.remove(entry);
        notes.removeIf(n -> n.entry == entry);
    }

    void clear() {
        HISTORY.clear();
        notes.clear();
    }

    boolean showing() {
        return shown > 0.01f;
    }

    static void icon(class_332 ctx, int type, int x, int y, int color) {
        Ui.round(ctx, x - 1, y - 1, 18, 18, 9, Ui.alpha(color, 0.22f));
        String[] rows = ICONS[type];
        if (rows == null) rows = type == ITEM ? CHEST : SHIELD;
        for (int r = 0; r < 8; r++) {
            int c = 0;
            while (c < 8) {
                if (rows[r].charAt(c) != '#') {
                    c++;
                    continue;
                }
                int end = c;
                while (end < 8 && rows[r].charAt(end) == '#') end++;
                ctx.method_25294(x + 2 + c * 3 / 2, y + 2 + r * 3 / 2, x + 2 + end * 3 / 2, y + 2 + (r + 1) * 3 / 2, color);
                c = end;
            }
        }
    }

    /** x, y adalah pojok kotak 200 piksel; pulau digambar di tengahnya. */
    int[] draw(class_332 ctx, class_310 mc, GuiSwitch mod, int x, int y) {
        class_327 font = mc.field_1772;
        long ms = System.currentTimeMillis(), nano = System.nanoTime(), life = life();
        float dt = Math.min(0.1f, (nano - last) / 1e9f);
        last = nano;
        notes.removeIf(n -> ms - n.at > life);
        boolean lively = mod.on("anim.popup"), fx = lively && Theme.fx();
        float rate = 14 * mod.speed();
        shown = lively ? Ui.approach(shown, mod.on("island") ? 1 : 0, dt, 9 * mod.speed()) : mod.on("island") ? 1 : 0;

        long time = mc.field_1687.method_8532();
        long t = (Math.floorMod(time, 24000L) + 6000) % 24000;
        String clock = String.format(Locale.ROOT, "%02d:%02d", t / 1000, (t % 1000) * 60 / 1000);
        String day = "Day " + Math.max(1, time / 24000 + 1);
        boolean night = t >= 18500 || t < 5500;

        if (!notes.isEmpty()) activeAt = ms;
        int type = islandType();
        boolean notch = mod.number("island.shape", 0) == 1; // menempel di tepi atas
        boolean capsule = notch || type == GuiSwitch.DYNAMIC || type == GuiSwitch.NEO;
        boolean compact = !capsule && mod.on("island.compact") && notes.isEmpty() && ms - activeAt > 4000;
        int top = capsule ? 20 : 16;
        boolean mining = LiteMiner.active();
        if (mining) {
            day = "LiteMiner " + LiteMiner.size();
            compact = false;
        }
        String label = !capsule ? null : mining ? clock + "  LITEMINER " + LiteMiner.size() : label(mc, clock, day);
        float wantW = compact ? font.method_1727(clock) + 26 : Math.max(200, font.method_1727(clock + day) + 90), wantH = top;
        if (capsule) wantW = Math.max(120, font.method_1727(label) + 52);
        if (!notes.isEmpty()) {
            Note n = notes.get(0);
            wantW = Math.max(wantW, Math.max(font.method_1727(n.text), font.method_1727(n.sub)) + 46);
            for (int i = 1; i < notes.size(); i++) wantW = Math.max(wantW, font.method_1727(notes.get(i).text) + 40);
            wantH = top + 26 + (notes.size() - 1) * 11;
        }
        if (!notes.isEmpty()) wantH += 3; // ruang bar waktu
        if (lively) { // pegas: sedikit membal lalu diam, dihitung dalam langkah kecil
            float k = 230 * mod.speed() * mod.speed(), damp = 1.56f * (float) Math.sqrt(k);
            for (float left = dt; left > 0; left -= 1 / 120f) {
                float step = Math.min(left, 1 / 120f);
                widthSpeed += (k * (wantW - width) - damp * widthSpeed) * step;
                heightSpeed += (k * (wantH - height) - damp * heightSpeed) * step;
                width += widthSpeed * step;
                height += heightSpeed * step;
            }
            width = Math.max(40, width);
            height = Math.max(16, height);
        } else {
            width = wantW;
            height = wantH;
            widthSpeed = heightSpeed = 0;
        }
        int w = Math.round(width), h = Math.round(height);
        float scale = size();
        int half = Math.round(w * scale / 2);
        int cx = Math.max(half + 2, Math.min(x + 100, ctx.method_51421() - half - 2));
        int left = cx - w / 2;

        // detik sejak notifikasi terbaru masuk
        float fresh = notes.isEmpty() || !lively ? 9 : (ms - notes.get(0).born) * mod.speed() / 1000f;
        float pop = fresh < 0.5f ? (float) Math.sin(fresh * Math.PI * 4) * (0.5f - fresh) * 0.16f : 0;
        int first = notes.isEmpty() ? -1 : notes.get(0).type;
        boolean danger = first >= HEALTH && first <= TOOL || first == DEATH || first == MOB;
        float shake = fresh < 0.6f && danger ? (float) Math.sin(fresh * 60) * (0.6f - fresh) * 7 : 0;
        float slideIn = (1 - shown) * -(y + h * scale + 6);
        Compat.push(ctx);
        Compat.translate(ctx, cx + shake, y + slideIn);
        Compat.scale(ctx, scale * (1 + pop), scale * (1 + pop));
        Compat.translate(ctx, -cx, -y);
        // pulau selalu bulat: paling sedikit radius 10, pil penuh saat pendek
        int capRound = Math.min(h / 2, Math.max(10, GuiSwitch.corner >= 0 ? GuiSwitch.corner : mod.number("hud.round", 11)));
        Number gui = mc.method_22683().method_4495();
        Ui.fine = Math.max(2, Math.min(8, (int) Math.round(gui.doubleValue() * scale)));
        if (fresh < 0.7f && fx) { // cincin cahaya melebar
            int grow = 1 + Math.round(Ui.easeOut(fresh / 0.7f) * 9);
            Ui.ring(ctx, left - grow, y - grow / 2, w + grow * 2, h + grow, capRound + grow / 2,
                    Ui.alpha(notes.get(0).color, 0.9f * (1 - fresh / 0.7f)));
        }
        int alpha = Math.max(20, Math.min(100, mod.number("island.opacity", 75))) * 255 / 100;
        float opacity = alpha / 255f, own = GuiSwitch.fade(); // transparansi elemen "island"
        if (notch && y <= 14) {
            notch(ctx, left, y, w, h, capRound, (int) Math.ceil(y / scale) + 1,
                    GuiSwitch.bg(Math.min(255, alpha + 55) << 24 | 0x0A0A0E, own));
        } else if (capsule) { // pil hitam pekat
            Ui.round(ctx, left, y, w, h, capRound, GuiSwitch.bg(Math.min(255, alpha + 55) << 24 | 0x0A0A0E, own));
        } else {
            int before = GuiSwitch.corner;
            GuiSwitch.corner = capRound;
            GuiSwitch.panel(ctx, type, left, y, w, h, capRound, (type == GuiSwitch.CLEAR ? Math.min(1, opacity * 1.3f) : opacity) * own);
            GuiSwitch.corner = before;
        }

        if (capsule) {
            badge(ctx, left + 2, y + 2, night);
            String text = font.method_1727(label) > w - 40 ? clock : label; // pulau masih melebar
            GuiSwitch.draw(ctx, font, text, Math.max(left + 21, cx - font.method_1727(text) / 2), y + 6, GuiSwitch.WHITE);
            double pace = !notes.isEmpty() ? 90.0 : speed > 1 ? 150.0 : 260.0;
            for (int i = 0; i < 4; i++) {
                int bar = 3 + (int) Math.round(Math.abs(Math.sin(ms / pace + i * 1.3)) * 5);
                int bx = left + w - 17 + i * 3;
                Ui.round(ctx, bx, y + 10 - (bar + 1) / 2, 2, bar, 1,
                        notes.isEmpty() ? 0xFFFFFFFF : notes.get(0).color);
            }
        } else {
        // baris jam: titik matahari atau bulan, jam, hari, FPS
        int sun = night ? 0xFF9DB7FF : 0xFFFFC857;
        if (fx) {
            float beat = (ms % 2000) / 2000f;
            int halo = 3 + Math.round(beat * 4);
            Ui.ring(ctx, left + 10 - halo, y + 8 - halo, halo * 2, halo * 2, halo, Ui.alpha(sun, 0.7f * (1 - beat)));
        }
        Ui.round(ctx, left + 7, y + 5, 6, 6, 3, sun);
        GuiSwitch.draw(ctx, font, clock, left + 17, y + 4, GuiSwitch.WHITE);
        String fps = mc.method_47599() + " FPS";
        if (w > font.method_1727(clock + day + fps) + 36) {
            GuiSwitch.draw(ctx, font, day, cx - font.method_1727(day) / 2, y + 4, mining ? 0xFF6EE787 : 0xFFD5DDE8);
            GuiSwitch.draw(ctx, font, fps, left + w - 9 - font.method_1727(fps), y + 4, 0xFFD5DDE8);
        }

        }

        float target = top + 1;
        for (int i = 0; i < notes.size(); i++) {
            Note n = notes.get(i);
            n.y = lively ? Ui.approach(n.y, target, dt, rate) : target;
            float in = lively ? Ui.clamp((ms - n.born) * mod.speed() / 220f) : 1;
            float out = lively ? Ui.clamp((life - (ms - n.at)) / 300f) : 1;
            float a = in * out * (i == 0 ? 1 : i == 1 ? 0.55f : 0.3f);
            int ny = y + Math.round(n.y);
            if (ny + (i == 0 ? 22 : 9) > y + h + 2) {
                target += i == 0 ? 26 : 11;
                continue; // tunggu pulau cukup tinggi
            }
            int away = Math.round((1 - out) * -30); // meluncur keluar saat habis waktunya
            if (i == 0) {
                float pulse = lively ? Ui.spring((ms - n.born) * mod.speed() / 380f) : 1;
                int slide = away + (lively ? Math.round((1 - Ui.easeOut((ms - n.born) * mod.speed() / 320f)) * 24) : 0);
                if (a > 0.5f) {
                    Compat.push(ctx);
                    Compat.translate(ctx, left + 16, ny + 11);
                    Compat.scale(ctx, Math.max(0.05f, pulse), Math.max(0.05f, pulse));
                    Compat.translate(ctx, -left - 16, -ny - 11);
                    Ui.round(ctx, left + 5, ny, 22, 22, 6, Ui.alpha(n.color, 0.25f * a));
                    Ui.ring(ctx, left + 5, ny, 22, 22, 6, Ui.alpha(n.color, 0.6f * a));
                    if (n.stack != null) ctx.method_51427(n.stack, left + 8, ny + 3);
                    else icon(ctx, n.type, left + 8, ny + 3, n.color);
                    Compat.pop(ctx);
                }
                Ui.text(ctx, font, n.text, left + 33 + slide, ny + 2, 1, Ui.alpha(GuiSwitch.WHITE, a));
                float blink = danger ? 0.65f + 0.35f * (float) Math.sin(ms / 110.0) : 1;
                Ui.text(ctx, font, n.sub, left + 33 + slide, ny + 12, 1, Ui.alpha(n.color, a * blink));
                if (n.frac >= 0) {
                    Ui.round(ctx, left + 8, ny + 23, w - 16, 2, 1, Ui.alpha(0x40FFFFFF, a));
                    Ui.round(ctx, left + 8, ny + 23, Math.max(2, Math.round((w - 16) * n.frac)), 2, 1, Ui.alpha(n.color, a));
                }
                target += 26;
            } else {
                Ui.text(ctx, font, n.text, cx - font.method_1727(n.text) / 2f + away, ny, 1, Ui.alpha(GuiSwitch.WHITE, a));
                target += 11;
            }
        }
        if (!notes.isEmpty() && h > 30) { // sisa waktu notifikasi teratas
            float rest = Ui.clamp((life - (ms - notes.get(0).at)) / (float) life);
            ctx.method_25294(left + 10, y + h - 3, left + w - 10, y + h - 2, 0x30FFFFFF);
            ctx.method_25294(left + 10, y + h - 3, left + 10 + Math.round((w - 20) * rest), y + h - 2,
                    Ui.alpha(notes.get(0).color, 0.95f));
        }
        Compat.pop(ctx);
        Ui.fine = 0;
        area[0] = cx - Math.round(w * scale / 2);
        area[1] = y;
        area[2] = cx + Math.round(w * scale / 2);
        area[3] = y + Math.max(14, Math.round(h * scale));
        areaAt = ms;
        return new int[] { 200, top };
    }

    /** Poni: sisi atas rata menempel di layar, dengan bahu melengkung di kiri dan kanan. */
    private static void notch(class_332 ctx, int left, int y, int w, int h, int round, int up, int color) {
        int top = y - up;
        Ui.round(ctx, left, top - round, w, up + h + round, round, color); // lengkung atas ada di luar layar
        Ui.flare(ctx, left, top, w, 7, color);
    }

    /** Teks diam: jam dan tempat. */
    private static String label(class_310 mc, String clock, String day) {
        String name = mc.field_1724 == null ? null : GuiSwitch.biomeName(mc, mc.field_1724);
        return clock + "  " + (name == null ? day : name).toUpperCase(Locale.ROOT);
    }

    /** Gambar bulat kecil: matahari di bukit atau bulan di atas kota. */
    private static void badge(class_332 ctx, int x, int y, boolean night) {
        Ui.round(ctx, x, y, 16, 16, 8, night ? 0xFF4A3A7A : 0xFF6DB4F2);
        Ui.round(ctx, x + 8, y + 3, 5, 5, 2, night ? 0xFFFFE2A8 : 0xFFFFD34D);
        int ground = night ? 0xFF1F1838 : 0xFF4E9A43;
        ctx.method_25294(x + 2, y + 10, x + 5, y + 14, ground);
        ctx.method_25294(x + 5, y + 8, x + 8, y + 15, ground);
        ctx.method_25294(x + 8, y + 11, x + 11, y + 15, ground);
        ctx.method_25294(x + 11, y + 9, x + 14, y + 13, ground);
        if (night) ctx.method_25294(x + 6, y + 10, x + 7, y + 11, 0xFFFFD34D);
    }

    /** Jenis pulau: mengikuti jenis HUD, kecuali dipilih sendiri. */
    static int islandType() {
        int own = GuiSwitch.instance.number("island.type", -1);
        return own >= GuiSwitch.CLEAR && own <= GuiSwitch.NEO ? own : GuiSwitch.type();
    }

    /** Kotak pulau yang terakhir digambar: x1, y1, x2, y2. */
    int[] area() {
        return area;
    }

    boolean areaFresh() {
        return System.currentTimeMillis() - areaAt < 500;
    }

    int bottom(int y) {
        return y + Math.round(height * size());
    }

    private static long compassAt;

    /** Pita arah N, E, S, W tanpa latar; tengahnya adalah arah pandang. */
    static int[] compass(class_332 ctx, class_327 font, class_746 p, int accent, int x, int y) {
        String[] names = { "N", "NE", "E", "SE", "S", "SW", "W", "NW" };
        float wanted = ((p.method_36454() + 180) % 360 + 360) % 360;
        long nano = System.nanoTime();
        float dt = Math.min(0.1f, (nano - compassAt) / 1e9f);
        compassAt = nano;
        float turn = ((wanted - shownHeading + 540) % 360) - 180;
        shownHeading = (shownHeading + Ui.approach(0, turn, dt, 12) + 360) % 360;
        float heading = shownHeading;
        int cx = x + 80;
        boolean neo = GuiSwitch.type() == GuiSwitch.NEO;
        if (neo) {
            GuiSwitch.box(ctx, x - 6, y - 4, 172, 26, 7, 1);
            String degrees = Math.round(heading) % 360 + "\u00b0"; // arah kompas: N = 0
            GuiSwitch.draw(ctx, font, degrees, cx - font.method_1727(degrees) / 2, y + 12, 0xFFC9D3E3);
        }
        for (int deg = 0; deg < 360; deg += 15) {
            float d = ((deg - heading + 540) % 360) - 180;
            float off = d * 1.25f;
            if (Math.abs(off) > 80) continue;
            float a = Ui.clamp((80 - Math.abs(off)) / 22f);
            int px = cx + Math.round(off);
            if (deg % 45 == 0) {
                String s = names[deg / 45];
                int color = deg == 0 ? 0xFFFF5566 : GuiSwitch.WHITE;
                if (a > 0.05f) GuiSwitch.draw(ctx, font, s, px - font.method_1727(s) / 2, y, Ui.alpha(color, a));
            } else {
                ctx.method_25294(px, y + 2, px + 1, y + 6, Ui.alpha(0xC0FFFFFF, a));
            }
        }
        if (neo) {
            ctx.method_25294(cx - 1, y - 3, cx + 2, y - 2, accent);
            ctx.method_25294(cx, y - 2, cx + 1, y - 1, accent);
            return new int[] { 160, 22 };
        }
        ctx.method_25294(cx - 1, y + 10, cx + 2, y + 11, accent);
        ctx.method_25294(cx, y + 9, cx + 1, y + 10, accent);
        return new int[] { 160, 12 };
    }
}

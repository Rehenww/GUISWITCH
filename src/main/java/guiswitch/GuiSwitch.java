package guiswitch;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.*;

public class GuiSwitch implements ClientModInitializer {
    static final int BG = 0x54000000, WHITE = 0xFFFFFFFF, RED = 0xFFFF5555, YELLOW = 0xFFFFFF00;
    static final String[] KEYS = { "fps", "day", "coords", "time", "armor", "mainhand", "offhand", "itemname",
            "island", "compass", "speed", "ram", "realtime", "session", "keys", "effects", "target", "count", "slots", "chunk",
            "biome", "dimension", "weather", "health", "hunger", "xp", "ping", "cps", "keyboard", "scanner", "waypoint",
            "info", "perf", "stats", "cooldown", "light", "portal", "saturation", "arrows", "stopwatch", "minimap" };
    static final String[] NAMES = { "FPS", "Day", "Coordinates", "Clock", "Armor", "Main hand", "Off hand", "Item name",
            "Island", "Compass", "Speed", "Memory", "Real clock", "Play time", "Keystrokes", "Effects", "Block info", "Item total", "Free slots", "Chunk",
            "Biome", "Dimension", "Weather", "Health", "Hunger", "Experience", "Ping", "CPS", "Keyboard", "Scanner", "Waypoint",
            "Info card", "FPS card", "Session card", "Cooldowns", "Light level", "Portal coords", "Saturation", "Arrows", "Stopwatch", "Minimap" };
    static final String[] TYPES = { "", "Transparent", "Dynamic", "Outline", "Text only", "Neo" };
    static final int CLEAR = 1, DYNAMIC = 2, OUTLINE = 3, TEXT = 4, NEO = 5;

    /** Warna teks per elemen HUD; 0 berarti warna bawaan. */
    static final int[] COLORS = { 0, 0xFFFF6B6B, 0xFFFFC46B, 0xFFFFF06B, 0xFF6EE787, 0xFF22D3EE, 0xFF6BA8FF, 0xFFC4A1FF, 0xFFFF8FC7,
            0xFFB5F23D, 0xFF9FF5D0, 0xFF2DD4BF, 0xFF8FD3FF, 0xFF8B8CFF, 0xFFF05CFF, 0xFFD9C2FF, 0xFFFF8A75, 0xFFFFD700, 0xFFC7CEDB,
            0xFFE0354B };
    static final String[] COLOR_NAMES = { "Default", "Red", "Orange", "Yellow", "Green", "Cyan", "Blue", "Purple", "Pink",
            "Lime", "Mint", "Teal", "Sky", "Indigo", "Magenta", "Lavender", "Coral", "Gold", "Silver", "Crimson" };
    static final String[] LAYOUTS = { "Full", "Minimal", "PvP", "Survival" };
    private static final String[][] LAYOUT_KEYS = { null,
            { "fps", "coords", "compass", "island", "armor", "itemname", "cooldown", "minimap" },
            { "fps", "ping", "armor", "keys", "cps", "effects", "health", "island", "mainhand", "count", "cooldown", "minimap" },
            { "coords", "compass", "biome", "time", "day", "armor", "hunger", "target", "island", "itemname", "scanner", "waypoint", "cooldown", "minimap" } };
    private static int tint;
    private static float fade = 1;

    static final int[] ACCENTS = { 0xFF7FA8FF, 0xFF6EE7B7, 0xFFFF8FC7, 0xFFFFC46B, 0xFFC4A1FF };
    static GuiSwitch instance;
    static boolean previewName;

    final Island island = new Island();
    final Cooldowns cooldowns = new Cooldowns();
    final Auto auto = new Auto(this);
    final Combat combat = new Combat();
    private static final List<String> FIGHT = Arrays.asList("health", "armor", "mainhand", "offhand", "effects", "cooldown");
    private final float[] appear = new float[KEYS.length];
    private long replayedAt, frameAt;
    private float motionFade = 1;
    private Properties overlay;
    private boolean drawing;
    private final String[] seen = new String[KEYS.length];
    private final long[] changedAt = new long[KEYS.length];
    private final boolean[] appeared = new boolean[KEYS.length];
    final int[][] sizes = new int[KEYS.length][];
    private final float[] press = new float[5];
    private final long[] pressedAt = new long[5];
    private long keysAt = System.nanoTime();
    final Scanner scanner = new Scanner(this);
    final Damage damage = new Damage(this);
    final Waypoints waypoints = new Waypoints(this);
    private final ArrayDeque<Long> leftClicks = new ArrayDeque<>(), rightClicks = new ArrayDeque<>();
    private boolean leftDown, rightDown;
    private final float[] held = new float[26];
    private long boardAt = System.nanoTime();
    private final long startedAt = System.currentTimeMillis();
    private static final Map<Object, Integer> OPTIONS = new IdentityHashMap<>();
    private String lastItem = "";
    private long itemAt, hudAt;
    private Object lastWorld;
    private long joinAt;

    private final Properties cfg = new Properties();
    private boolean visible = true;
    private boolean broken = false;

    @Override
    public void onInitializeClient() {
        instance = this;
        load();
        class_304 quick = KeyBindingHelper.registerKeyBinding(Compat.key("key.guiswitch.quick", 93));
        class_304 toggle = KeyBindingHelper.registerKeyBinding(Compat.key("key.guiswitch.toggle", 344));
        class_304 edit = KeyBindingHelper.registerKeyBinding(Compat.key("key.guiswitch.open", 77));
        class_304 random = KeyBindingHelper.registerKeyBinding(Compat.key("key.guiswitch.random", 78));
        class_304 expand = KeyBindingHelper.registerKeyBinding(Compat.key("key.guiswitch.island", 73));
        class_304 cinema = KeyBindingHelper.registerKeyBinding(Compat.key("key.guiswitch.cinema", 75));
        class_304 chatKey = KeyBindingHelper.registerKeyBinding(Compat.key("key.guiswitch.chat", 72));
        class_304 tabKey = KeyBindingHelper.registerKeyBinding(Compat.key("key.guiswitch.tab", 85));
        class_304 mineKey = KeyBindingHelper.registerKeyBinding(Compat.key("key.guiswitch.liteminer", 66));
        class_304 watchKey = KeyBindingHelper.registerKeyBinding(Compat.key("key.guiswitch.stopwatch", 86));
        class_304 mapKey = KeyBindingHelper.registerKeyBinding(Compat.key("key.guiswitch.map", 74));
        LiteMiner.register();
        Maps.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!broken) {
                island.tick(client);
                scanner.tick(client);
                damage.tick(client);
                World.refresh(this, client);
                waypoints.tick(client);
                Session.tick(client);
                Cosmetics.tick(client);
                cooldowns.tick(client);
                combat.tick(client, number("combat.hp", 3) * 2);
                auto.tick(client);
                DamageFx.tick(client);
                LiteMiner.tick(this, client);
                Maps.tick(this, client);
                Helpers.tick(this, client);
                Vfx.tick(client);
                Blast.tick(client);
                ChatTab.tick(client);
                if (client.field_1724 == null) Cinema.reset();
            }
            while (watchKey.method_1436()) {
                if (client.field_1724 != null) {
                    Stopwatch.press(System.currentTimeMillis());
                    put("stopwatch", "true");
                    save();
                }
            }
            int minePresses = 0;
            while (mineKey.method_1436()) minePresses++;
            LiteMiner.key(this, client, mineKey.method_1434(), minePresses);
            while (mapKey.method_1436()) {
                if (client.field_1724 != null) client.method_1507(new MapScreen(this));
            }
            while (cinema.method_1436()) {
                if (client.field_1724 != null) Cinema.toggle();
            }
            while (chatKey.method_1436()) {
                if (client.field_1724 != null) ChatTab.toggleChat();
            }
            while (tabKey.method_1436()) {
                if (client.field_1724 != null) ChatTab.toggleTab();
            }
            while (toggle.method_1436()) {
                visible = !visible;
                hudAt = 0;
                load();
            }
            while (random.method_1436()) {
                flip("random");
                save();
            }
            while (expand.method_1436()) {
                if (client.field_1724 != null) client.method_1507(new IslandScreen(this));
            }
            while (quick.method_1436()) {
                if (client.field_1724 != null) client.method_1507(new Quick(this));
            }
            while (edit.method_1436()) {
                if (client.field_1724 != null) {
                    System.out.println("[GuiSwitch] opening menu");
                    client.method_1507(new Menu(this));
                }
            }
        });
        Compat.registerWorld(this);
        try {
            net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
                if (!overlay) ChatTab.message();
                chat(message);
            });
            net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.CHAT.register(
                    (message, signed, sender, params, time) -> ChatTab.message());
        } catch (Throwable t) {
            System.err.println("[GuiSwitch] Achievement notifications are not available: " + t);
        }
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            if (broken || !visible || !on("hud")) return;
            drawing = true;
            try {
                class_310 mc = class_310.method_1551();
                if (mc.field_1724 == null || mc.field_1687 == null || hudHidden(mc)
                        || mc.field_1755 instanceof Editor || mc.field_1755 instanceof Menu
                        || mc.field_1755 instanceof Quick || mc.field_1755 instanceof MapScreen) return;
                Cinema.advance();
                if (Cinema.amount() >= 1) return;
                Ui.batch(ctx, () -> {
                    long hitTime = System.currentTimeMillis();
                    DamageFx.draw(ctx, hitTime);
                    float shake = DamageFx.shake(hitTime) + Blast.shake(hitTime);
                    Compat.push(ctx);
                    Compat.translate(ctx, shake, 0);
                    frame(ctx, mc);
                    Compat.pop(ctx);
                    if (Cinema.amount() <= 0) {
                        waypoints.markers(ctx, mc);
                        damage.draw(ctx, mc);
                        if (mc.field_1755 == null) {
                            Blast.draw(ctx);
                            Vfx.draw(ctx);
                        }
                    }
                    reveal(ctx, mc);
                    if (Cinema.amount() <= 0 && mc.field_1755 == null) LiteMiner.hud(ctx, mc.field_1772, hitTime);
                });
            } catch (Throwable t) {
                broken = true;
                System.err.println("[GuiSwitch] HUD disabled after an error:");
                t.printStackTrace();
            } finally {
                drawing = false;
            }
        });
    }

    /** Pesan chat "... has made the advancement [..]" milik pemain sendiri menjadi notifikasi. */
    private void chat(class_2561 message) {
        try {
            if (!(message.method_10851() instanceof class_2588)) return;
            class_2588 content = (class_2588) message.method_10851();
            String type = content.method_11022();
            if (!type.startsWith("chat.type.advancement.")) return;
            Object[] args = content.method_11023();
            class_746 p = class_310.method_1551().field_1724;
            if (p == null || args.length < 2 || !(args[0] instanceof class_2561) || !(args[1] instanceof class_2561)) return;
            if (!((class_2561) args[0]).getString().contains(p.method_5477().getString())) return;
            String title = ((class_2561) args[1]).getString();
            if (title.startsWith("[") && title.endsWith("]")) title = title.substring(1, title.length() - 1);
            island.advancement(title, type.endsWith("challenge") ? "Challenge complete"
                    : type.endsWith("goal") ? "Goal reached" : "Advancement made");
        } catch (Throwable t) {
            System.err.println("[GuiSwitch] Could not read an advancement message: " + t);
        }
    }

    /** "combat" berarti elemen diatur Combat HUD; selain itu "always". */
    String when(String key) {
        String v = text(key + ".w");
        return v != null && !v.isEmpty() ? v : FIGHT.contains(key) ? "combat" : "always";
    }

    /** Apakah elemen seharusnya terlihat sekarang di HUD. */
    boolean visible(String key) {
        if (on("combat.on") && when(key).equals("combat")) return combat.danger(number("combat.hold", 5));
        return on(key);
    }

    private void frame(class_332 ctx, class_310 mc) {
        long now = System.currentTimeMillis();
        if (hudAt == 0) hudAt = now;
        if (hudAt != replayedAt) { // masuk dunia, ganti profil: muncul lagi bergantian
            replayedAt = hudAt;
            for (int i = 0; i < KEYS.length; i++) appear[i] = -i * 0.04f;
        }
        float dt = frameAt == 0 ? 0 : Math.min(100, now - frameAt);
        frameAt = now;
        int style = on("anim.popup") ? Math.floorMod(number("fx.style", 0), Motion.STYLES.length) : Motion.OFF;
        int duration = Math.max(50, Math.min(2000, number("fx.time", 300))), easing = number("fx.ease", 0);
        int sw = ctx.method_51421(), sh = ctx.method_51443();
        for (int i = 0; i < KEYS.length; i++) {
            String key = KEYS[i];
            boolean isIsland = key.equals("island");
            boolean wanted = visible(key);
            // pulau punya animasinya sendiri
            appear[i] = style == Motion.OFF || isIsland ? wanted ? 1 : 0 : Motion.step(appear[i], wanted, dt * speed(), duration);
            // pulau yang baru dimatikan masih digambar sampai selesai meluncur keluar
            if (appear[i] <= 0 && !(isIsland && island.showing())) continue;
            int[] p = place(key, sw, sh);
            float e = isIsland || appear[i] >= 1 ? 1 : Motion.ease(easing, appear[i]);
            int off = 0;
            float scale = on("anim.popup") ? bounce(i, key, mc, now) : 1;
            motionFade = 1;
            if (e != 1) {
                if (style == Motion.ALL || style == Motion.FADE) motionFade = Ui.clamp(e);
                if (style == Motion.ALL || style == Motion.SLIDE) {
                    off = Math.round((1 - e) * (p[0] < sw / 2 ? -40 : 40) * amp());
                }
                if (style == Motion.ALL || style == Motion.SCALE) scale *= 0.55f + 0.45f * e;
            }
            float cine = Cinema.amount();
            if (cine > 0) {
                Compat.push(ctx);
                leave(ctx, key, p, sizes[i], sw, sh, cine);
            }
            // geser dengan matriks supaya tidak ditahan batas tepi layar
            if (off != 0) {
                Compat.push(ctx);
                Compat.translate(ctx, off, 0);
            }
            int[] size = styled(key, ctx, mc, p[0], p[1], scale, i);
            if (off != 0) Compat.pop(ctx);
            if (cine > 0) Compat.pop(ctx);
            motionFade = 1;
            if (size != null) sizes[i] = size;
            else if (wanted && !isIsland) appear[i] = 0; // belum ada isi: animasikan saat muncul
        }
    }

    /** Geser elemen keluar layar menuju tepi terdekat (Cinematic Mode). */
    private static void leave(class_332 ctx, String key, int[] p, int[] size, int sw, int sh, float e) {
        int w = size == null ? 120 : size[0] * 2, h = size == null ? 40 : size[1] * 2;
        boolean middle = key.equals("island") || key.equals("compass") || key.equals("itemname")
                || key.equals("target") || key.equals("cooldown");
        if (middle) Compat.translate(ctx, 0, (p[1] < sh / 2 ? -(p[1] + h + 24) : sh - p[1] + 8) * e);
        else Compat.translate(ctx, (p[0] < sw / 2 ? -(p[0] + w + 8) : sw - p[0] + 8) * e, 0);
    }

    float elementScale(String key) {
        return key.equals("island") ? 1 : Math.max(50, Math.min(200, number(key + ".s", 100))) / 100f;
    }

    /** Menggambar satu elemen dengan ukuran, warna, dan transparansinya sendiri. */
    int[] styled(String key, class_332 ctx, class_310 mc, int x, int y, float pulse, int i) {
        float own = elementScale(key);
        int chosen = number(key + ".c", 0);
        if (chosen == 0) chosen = number("hud.color", 0); // warna untuk semua HUD
        tint = COLORS[Math.floorMod(chosen, COLORS.length)];
        corner = number(key + ".r", -1);
        fade = Math.max(20, Math.min(100, number("hud.alpha", 100))) / 100f
                * Math.max(20, Math.min(100, number(key + ".a", 100))) / 100f * motionFade;
        boolean push = own != 1 || pulse != 1;
        if (push) {
            int[] s = sizes[i] != null ? sizes[i] : new int[] { 60, 16 };
            float cx = x + s[0] / 2f, cy = y + s[1] / 2f;
            Compat.push(ctx);
            Compat.translate(ctx, x, y);
            Compat.scale(ctx, own, own);
            Compat.translate(ctx, -x, -y);
            Compat.translate(ctx, cx, cy);
            Compat.scale(ctx, pulse, pulse);
            Compat.translate(ctx, -cx, -cy);
        }
        Vfx.element = drawing ? key : null;
        HudStyle.key = key;
        try {
            return element(key, ctx, mc, x, y);
        } finally {
            Vfx.element = null;
            HudStyle.key = null;
            if (push) Compat.pop(ctx);
            tint = 0;
            fade = 1;
            corner = -1;
        }
    }

    float amp() {
        return Math.max(0, Math.min(200, number("intensity", 100))) / 100f;
    }

    void layout(int n) {
        String[] show = LAYOUT_KEYS[n];
        for (String k : KEYS) put(k, Boolean.toString(show == null || Arrays.asList(show).contains(k)));
        reset();
        save();
    }

    /** Jarak tambahan crosshair dinamis saat bergerak atau menyerang. */
    int crossSpread() {
        if (!on("cross.dynamic")) return 0;
        class_310 mc = class_310.method_1551();
        int spread = (int) Math.min(5, island.speed / 1.5);
        return mc.field_1690.field_1886.method_1434() ? spread + 3 : spread;
    }

    /** Skala elemen: membal saat baru muncul, berdenyut saat isinya berubah. */
    private float bounce(int i, String key, class_310 mc, long now) {
        String sig = signature(key, mc);
        if (sig == null) return 1;
        if (seen[i] != null && !seen[i].equals(sig)) {
            changedAt[i] = now;
            appeared[i] = seen[i].isEmpty();
        }
        seen[i] = sig;
        float t = (now - changedAt[i]) * speed() / (appeared[i] ? 380f : 260f);
        if (sig.isEmpty() || t >= 1) return 1;
        return appeared[i] ? 0.5f + 0.5f * Ui.spring(t) : 1 + 0.16f * (1 - t) * (1 - t);
    }

    /** Ringkasan isi elemen; "" berarti sedang kosong, null berarti tidak dipantau. */
    private String signature(String key, class_310 mc) {
        class_746 p = mc.field_1724;
        switch (key) {
            case "day":
                return Long.toString(mc.field_1687.method_8532() / 24000);
            case "target": {
                String name = targetName(mc);
                return name == null ? "" : name;
            }
            case "mainhand":
                return stamp(p.method_6047());
            case "offhand":
                return stamp(p.method_6079());
            case "armor": {
                StringBuilder all = new StringBuilder();
                for (int slot = 36; slot < 40; slot++) all.append(stamp(p.method_31548().method_5438(slot)));
                return all.toString();
            }
            case "count":
                return p.method_6047().method_7960() || p.method_6047().method_7963() ? ""
                        : Integer.toString(sum(p, p.method_6047()));
            case "slots":
                return Integer.toString(freeSlots(p));
            case "chunk":
                return ((int) Math.floor(p.method_23317()) >> 4) + "," + ((int) Math.floor(p.method_23321()) >> 4);
            case "effects":
                return p.method_6026().isEmpty() ? "" : Integer.toString(p.method_6026().size());
            default:
                return null;
        }
    }

    private static boolean shooter(class_1799 s) {
        return s.method_7909() instanceof class_1753 || s.method_7909() instanceof class_1764;
    }

    private static String stamp(class_1799 s) {
        if (s.method_7960()) return "";
        return s.method_7964().getString() + (s.method_7963() ? s.method_7919() : 0);
    }

    private static int freeSlots(class_746 p) {
        int free = 0;
        for (int i = 0; i < 36; i++) if (p.method_31548().method_5438(i).method_7960()) free++;
        return free;
    }

    private static int sum(class_746 p, class_1799 held) {
        class_1661 inv = p.method_31548();
        int sum = 0;
        for (int i = 0; i < inv.method_5439(); i++) {
            class_1799 s = inv.method_5438(i);
            if (!s.method_7960() && s.method_7909() == held.method_7909()) sum += s.method_7947();
        }
        return sum;
    }

    /** Transisi saat masuk dunia: cahaya memudar, dua panel kaca membuka, lalu sapaan. */
    private void reveal(class_332 ctx, class_310 mc) {
        long now = System.currentTimeMillis();
        if (mc.field_1687 != lastWorld) {
            lastWorld = mc.field_1687;
            joinAt = now;
            hudAt = now + 250;
        }
        float t = (now - joinAt) * speed() / 1600f;
        if (t >= 1 || !on("anim.screen")) return;
        int sw = ctx.method_51421(), sh = ctx.method_51443();
        float open = Ui.easeOut(t / 0.6f);
        ctx.method_25294(0, 0, sw, sh, Ui.alpha(0xB0BFD8FF, 1 - Ui.easeOut(t / 0.45f)));
        int half = Math.round((sh / 2) * (1 - open));
        if (half > 6) {
            panel(ctx, type(), -8, -8, sw + 16, half + 8, 10, 1);
            panel(ctx, type(), -8, sh - half, sw + 16, half + 8, 10, 1);
        }
        class_327 font = mc.field_1772;
        String hello = "Welcome to your world";
        float in = Ui.spring(t / 0.35f), out = Ui.clamp((1 - t) / 0.2f);
        int w = font.method_1727(hello) + 28;
        int y = sh / 3 + Math.round((1 - in) * 24);
        panel(ctx, type(), sw / 2 - w / 2, y, w, 22, 11, out);
        Ui.text(ctx, font, hello, sw / 2f - (w - 28) / 2f, y + 7, 1, Ui.alpha(WHITE, out));
    }

    /** Nama item di atas hotbar, muncul saat ganti item. */
    private int[] itemName(class_332 ctx, class_327 font, class_746 p, int x, int y) {
        class_1799 stack = p.method_6047();
        String name = stack.method_7960() ? "" : stack.method_7964().getString();
        String id = Compat.slot(p.method_31548()) + name;
        long now = System.currentTimeMillis();
        if (!id.equals(lastItem)) {
            lastItem = id;
            itemAt = now;
        }
        float in = 1, out = 1, a = 1;
        if (!previewName) {
            if (name.isEmpty()) return null;
            long age = now - itemAt;
            long shown = on("itemcard") ? 3200 : 2200;
            if (age > shown) return new int[] { 120, 20 };
            if (on("anim.popup")) {
                in = Ui.spring(age * speed() / 320f);
                a = Ui.clamp(age * speed() / 160f);
                out = Ui.clamp((shown - age) / 350f);
            }
        } else {
            name = "Item name";
        }
        a *= out;
        if (on("itemcard") && !stack.method_7960()) {
            Neo.item(ctx, font, stack, name, x + 60, y + 20 + Math.round((1 - in) * 10), a);
            return new int[] { 120, 20 };
        }
        int w = font.method_1727(name) + (stack.method_7960() ? 14 : 32);
        int grown = Math.max(20, Math.round(w * (0.6f + 0.4f * in)));
        int cx = Math.max(w / 2 + 2, Math.min(x + 60, ctx.method_51421() - w / 2 - 2));
        int top = y + Math.round((1 - in) * 12 + (1 - out) * -6);
        box(ctx, cx - grown / 2, top, grown, 20, 10, a);
        int tx = cx - w / 2 + 7;
        if (!stack.method_7960()) {
            if (a > 0.5f) ctx.method_51427(stack, tx - 1, top + 2);
            tx += 19;
        }
        Ui.text(ctx, font, name, tx, top + 6, 1, Ui.alpha(WHITE, a));
        return new int[] { 120, 20 };
    }

    /** Dipakai mixin untuk menyembunyikan nama item bawaan supaya tidak dobel. */
    public static boolean replacesItemName() {
        GuiSwitch m = instance;
        if (m == null || !m.visible || m.broken) return false;
        boolean was = m.drawing;
        m.drawing = true;
        boolean replaces = m.visible("itemname");
        m.drawing = was;
        return replaces;
    }

    /** Nilai pengganti untuk opsi gamma dan blur menu; null berarti biarkan bawaan. */
    public static Object optionValue(Object option) {
        GuiSwitch m = instance;
        if (m == null) return null;
        int percent = m.number("gamma", 0);
        boolean blurring = class_310.method_1551() != null && class_310.method_1551().field_1755 instanceof Menu;
        if (percent <= 0 && !blurring) return null;
        Integer kind = OPTIONS.get(option);
        if (kind == null) {
            kind = 0;
            try {
                java.lang.reflect.Field f = option.getClass().getDeclaredField("field_38280");
                f.setAccessible(true);
                String name = ((class_2561) f.get(option)).getString();
                if (name.equals(class_2561.method_43471("options.gamma").getString())) kind = 1;
                else if (name.equals(class_2561.method_43471("options.accessibility.menu_background_blurriness").getString())) kind = 2;
            } catch (ReflectiveOperationException e) {
                System.err.println("[GuiSwitch] Gamma is not available: " + e);
            }
            OPTIONS.put(option, kind);
        }
        if (kind == 1 && percent > 0) return percent / 100.0;
        if (kind == 2 && blurring) return 0; // tanpa blur di belakang menu GuiSwitch
        return null;
    }

    float speed() {
        String v = cfg.getProperty("speed", "1");
        return v.equals("0") ? 0.6f : v.equals("2") ? 1.8f : 1f;
    }

    int accent() {
        return Theme.accent();
    }

    void put(String key, int value) {
        cfg.setProperty(key, Integer.toString(value));
    }

    void put(String key, String value) {
        cfg.setProperty(key, value);
    }

    String text(String key) {
        return cfg.getProperty(key);
    }

    void remove(String key) {
        cfg.remove(key);
    }

    /** Semua pengaturan kembali ke bawaan; tema buatan sendiri tetap disimpan. */
    void resetAll() {
        cfg.stringPropertyNames().stream().filter(k -> !k.startsWith("saved.") && !k.startsWith("wp.w") && !k.startsWith("wp.sp_") && !k.startsWith("wp.mp_")).forEach(cfg::remove);
        save();
    }

    java.util.Properties snapshot() {
        return (java.util.Properties) cfg.clone();
    }

    void restore(java.util.Properties old) {
        cfg.clear();
        cfg.putAll(old);
    }

    /** Kembalikan satu elemen ke posisi dan gaya bawaan. */
    void reset(String key) {
        for (String end : new String[] { ".x", ".y", ".s", ".c", ".a", ".r", ".fx", ".th" }) cfg.remove(key + end);
        if (key.equals("island")) cfg.remove("island.size");
    }

    void testIsland() {
        island.test();
    }

    /** Nilai tersimpan; selagi HUD digambar, preset otomatis boleh menimpa tampilan. */
    private String raw(String key) {
        return drawing && overlay != null && visual(key) ? overlay.getProperty(key) : cfg.getProperty(key);
    }

    static boolean visual(String key) {
        if (key.startsWith("hud.") || key.startsWith("island.") || key.equals("style") || key.equals("islandpos")) return true;
        int dot = key.indexOf('.');
        String head = dot < 0 ? key : key.substring(0, dot);
        return Arrays.asList(KEYS).contains(head);
    }

    /** HUD mod sedang berjalan (tidak disembunyikan dan tidak rusak). */
    boolean active() {
        return visible && !broken && on("hud");
    }

    void overlay(Properties p) {
        overlay = p;
    }

    /** Dipanggil Auto saat preset berganti; "" kembali ke pengaturan sendiri. */
    void apply(String target, String why) {
        Properties p = null;
        if (target.startsWith("@")) {
            p = new Properties();
            if (!Profiles.load(target.substring(1), p)) p = null;
        } else {
            int n = Arrays.asList(LAYOUTS).indexOf(target);
            if (n >= 0) {
                p = (Properties) cfg.clone();
                String[] show = LAYOUT_KEYS[n];
                for (String k : KEYS) p.setProperty(k, Boolean.toString(show == null || Arrays.asList(show).contains(k)));
            }
        }
        overlay = p;
        hudAt = 0; // elemen meluncur masuk lagi
        Vfx.sweep();
        if (on("auto.notify")) island.notice(p == null ? "Your own HUD" : "Preset: " + Auto.label(target),
                p == null ? "Auto preset off" : why);
    }

    int number(String key, int def) {
        String v = raw(key);
        if (v == null) return def;
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    void set(String key, int value) {
        cfg.setProperty(key, Integer.toString(value));
        save();
    }

    // ---------- konfigurasi ----------

    private Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("guiswitch-hud.properties");
    }

    private void load() {
        Config.load(cfg, file());
        // sekali saja saat naik ke 1.4.4: semua HUD pindah ke latar VCraft
        if (number("config.version", 0) < 144) { // hanya pengaturan sebelum 1.4.4
            put("style", CLEAR);
            cfg.remove("island.type");
            put("config.version", Config.VERSION);
        }
    }

    void save() {
        cfg.setProperty("config.version", Integer.toString(Config.VERSION));
        Config.write(cfg, file());
    }

    boolean saveProfile(String name) {
        return Profiles.save(name, cfg);
    }

    boolean loadProfile(String name) {
        java.util.Properties points = new java.util.Properties();
        for (String k : cfg.stringPropertyNames()) {
            if (k.endsWith(".list") || k.endsWith(".target") || k.startsWith("saved.")) points.setProperty(k, cfg.getProperty(k));
        }
        if (!Profiles.load(name, cfg)) return false;
        cfg.putAll(points);
        hudAt = 0;
        Vfx.sweep();
        save();
        return true;
    }

    /** Saklar yang bawaannya mati. */
    private static final Set<String> OFF = new HashSet<>(Arrays.asList("hud.themed", "random", "mine.on", "time", "island.compact", "biome",
            "dimension", "weather", "health", "hunger", "xp", "ping", "auto.on", "combat.on", "cps", "keyboard", "scanner", "scanner.players", "info", "perf", "stats", "light", "portal", "saturation", "stopwatch", "map.square", "mine.hold", "sprint.auto", "spawns", "vfx.glow", "vfx.grad", "vfx.shadow", "vfx.cross", "vfx.spark", "vfx.hit", "vfx.trail", "vfx.sweep", "cross.on", "cross.dynamic", "sound.hover"));

    boolean on(String key) {
        // saklar utama mematikan semua animasi sekaligus
        if (key.startsWith("anim.") && !on("ui.anim")) return false;
        boolean off = OFF.contains(key);
        String v = raw(key);
        return !"false".equalsIgnoreCase(v == null ? (off ? "false" : "true") : v.trim());
    }

    void flip(String key) {
        boolean current = !"false".equalsIgnoreCase(cfg.getProperty(key, Boolean.toString(on(key))).trim());
        cfg.setProperty(key, Boolean.toString(!current));
    }

    void move(String key, int x, int y, int sw, int sh) {
        cfg.setProperty(key + ".x", Float.toString(x * 100f / sw));
        cfg.setProperty(key + ".y", Float.toString(y * 100f / sh));
    }

    void reset() {
        cfg.stringPropertyNames().stream().filter(k -> k.endsWith(".x") || k.endsWith(".y") || k.endsWith(".s")
                        || k.endsWith(".c") || k.endsWith(".a") || k.endsWith(".r")
                        || k.endsWith(".fx") || k.endsWith(".th"))
                .forEach(cfg::remove);
    }

    private int coord(String key, int def, int size) {
        String v = raw(key);
        if (v == null) return def;
        try {
            return Math.round(Float.parseFloat(v.trim()) * size / 100f);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    int[] place(String key, int sw, int sh) {
        int dx = sw / 100, dy = sh / 100;
        boolean neo = type() == NEO;
        switch (key) {
            case "info": dy = sh * 12 / 100; break;
            case "perf": dy = sh * 12 / 100 + 52; break;
            case "stats": dy = sh * 12 / 100 + 118; break;
            case "minimap": dx = sw - Maps.size(this) - 5; dy = 5; break;
            case "day": dy = sh * 25 / 100; break;
            case "coords": dy = sh * 30 / 100; break;
            case "time": dy = sh * 40 / 100; break;
            case "armor": dy = sh * 50 / 100; if (neo) dx = sw - 64; break;
            case "mainhand": dx = sw * 60 / 100; dy = sh * 68 / 100; break;
            case "offhand": dx = sw * 60 / 100; dy = sh * 78 / 100; break;
            case "itemname": dx = sw / 2 - 60; dy = sh - 82; break;
            case "island": {
                int side = Math.floorMod(number("islandpos", 0), 3), half = Math.round(100 * Island.size());
                dx = side == 1 ? 4 + half - 100 : side == 2 ? sw - 4 - half - 100 : sw / 2 - 100;
                dy = 4;
                break;
            }
            case "target": dx = sw / 2 - 60; dy = place("compass", sw, sh)[1] + (neo ? 27 : 15); break;
            case "count": dx = sw / 2 + 98; dy = sh - 18; break;
            case "slots": dx = sw / 2 + 98; dy = sh - 34; break;
            case "chunk": dy = sh * 35 / 100; break;
            case "biome": dx = sw * 80 / 100; dy = sh * 22 / 100; break;
            case "dimension": dx = sw * 80 / 100; dy = sh * 28 / 100; break;
            case "weather": dx = sw * 80 / 100; dy = sh * 34 / 100; break;
            case "health": dx = sw * 80 / 100; dy = sh * 42 / 100; break;
            case "hunger": dx = sw * 80 / 100; dy = sh * 48 / 100; break;
            case "xp": dx = sw * 80 / 100; dy = sh * 54 / 100; break;
            case "ping": dx = sw * 80 / 100; dy = sh * 60 / 100; break;
            case "light": dy = sh * 56 / 100; break;
            case "arrows": dx = sw / 2 + 12; dy = sh / 2 + 10; break;
            case "stopwatch": dx = sw / 2 - 30; dy = sh * 16 / 100; break;
            case "portal": dy = sh * 62 / 100; break;
            case "saturation": dy = sh * 88 / 100; break;
            case "cps": dx = neo ? sw / 2 + 98 : sw / 2 - 30; dy = neo ? sh - 20 : sh * 66 / 100; break;
            case "cooldown": dx = sw / 2 + 20; dy = sh / 2 - 17; break;
            case "waypoint": dx = sw * 80 / 100; dy = on("minimap") ? Maps.size(this) + 26 : sh * 12 / 100; break;
            case "scanner": dx = sw * 78 / 100; dy = sh * 70 / 100; break;
            case "keyboard": dx = sw * 24 / 100; dy = sh * 52 / 100; break;
            // kompas ikut turun saat pulau membesar, kecuali sudah digeser sendiri
            case "compass": dx = sw / 2 - 80; dy = (on("island") && number("islandpos", 0) == 0 ? island.bottom(coord("island.y", 4, sh)) : 4) + 4; break;
            case "speed": dy = sh * 6 / 100; break;
            case "ram": dy = sh * 11 / 100; break;
            case "realtime": dy = sh * 16 / 100; break;
            case "session": dy = sh * 20 / 100; break;
            case "keys": dx = sw * 24 / 100; dy = sh * 68 / 100; break;
            case "effects": dy = sh * 76 / 100; if (neo) { dx = sw - 90; dy = sh * 30 / 100; } break;
            default: break;
        }
        return new int[] { coord(key + ".x", dx, sw), coord(key + ".y", dy, sh) };
    }

    private static boolean hudHidden(class_310 mc) {
        try {
            return mc.field_1690.field_1842;
        } catch (NoSuchFieldError e) {
            return false;
        }
    }

    // ---------- elemen HUD: menggambar di (x, y) dan mengembalikan ukuran, null kalau kosong ----------

    int[] element(String key, class_332 ctx, class_310 mc, int x, int y) {
        class_746 p = mc.field_1724;
        class_327 font = mc.field_1772;
        long time = mc.field_1687.method_8532();
        switch (key) {
            case "fps":
                return textPill(ctx, font, mc.method_47599() + " FPS", x, y);
            case "day":
                return textPill(ctx, font, "Day: " + Math.max(1, time / 24000 + 1), x, y);
            case "time": {
                long t = (Math.floorMod(time, 24000L) + 6000) % 24000;
                return textPill(ctx, font, String.format(Locale.ROOT, "Time: %02d:%02d",
                        t / 1000, (t % 1000) * 60 / 1000), x, y);
            }
            case "coords":
                return coords(ctx, font, p, x, y);
            case "armor":
                return armor(ctx, font, p, x, y);
            case "mainhand":
                return held(ctx, font, p.method_6047(), x, y);
            case "offhand":
                return held(ctx, font, p.method_6079(), x, y);
            case "itemname":
                return itemName(ctx, font, p, x, y);
            case "island":
                return island.draw(ctx, mc, this, x, y);
            case "compass":
{
                int[] size = Island.compass(ctx, font, p, accent(), x, y);
                waypoints.compass(ctx, font, mc, Island.shownHeading, x, y);
                return size;
            }
            case "speed":
                return textPill(ctx, font, String.format(Locale.ROOT, "Speed: %.1f b/s", island.speed), x, y);
            case "ram": {
                Runtime r = Runtime.getRuntime();
                return textPill(ctx, font, "RAM: " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / "
                        + r.maxMemory() / 1048576 + " MB", x, y);
            }
            case "realtime": {
                java.time.LocalTime now = java.time.LocalTime.now();
                return textPill(ctx, font, String.format(Locale.ROOT, "Real: %02d:%02d", now.getHour(), now.getMinute()), x, y);
            }
            case "session": {
                long s = (System.currentTimeMillis() - startedAt) / 1000;
                return textPill(ctx, font, String.format(Locale.ROOT, "Played: %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60), x, y);
            }
            case "keys":
                return keystrokes(ctx, font, mc.field_1690, x, y);
            case "effects":
                return effects(ctx, font, p, x, y);
            case "target":
                return target(ctx, font, mc, x, y);
            case "light": {
                int level = mc.field_1687.method_8314(class_1944.field_9282, p.method_24515());
                return textPill(ctx, font, level == 0 ? "Light 0 - mobs can spawn" : "Light " + level, x, y);
            }
            case "portal": {
                String dim = mc.field_1687.method_27983().method_29177().toString();
                boolean nether = dim.equals("minecraft:the_nether");
                if (!nether && !dim.equals("minecraft:overworld")) return null;
                double k = nether ? 8 : 0.125;
                return textPill(ctx, font, (nether ? "Overworld " : "Nether ") + (int) Math.floor(p.method_23317() * k) + ", "
                        + (int) Math.floor(p.method_23321() * k), x, y);
            }
            case "saturation":
                return textPill(ctx, font, String.format(Locale.ROOT, "Food %d  Sat %.1f",
                        p.method_7344().method_7586(), p.method_7344().method_7589()), x, y);
            case "arrows": {
                if (!shooter(p.method_6047()) && !shooter(p.method_6079())) return null;
                int arrows = 0;
                class_1661 inv = p.method_31548();
                for (int i = 0; i < inv.method_5439(); i++) {
                    class_1799 s = inv.method_5438(i);
                    if (s.method_7909() instanceof class_1744) arrows += s.method_7947();
                }
                return textPill(ctx, font, "Arrows: " + arrows, x, y);
            }
            case "stopwatch":
                return textPill(ctx, font, Stopwatch.text(System.currentTimeMillis()), x, y);
            case "minimap":
                return Maps.draw(ctx, font, mc, this, x, y);
            case "count":
                return total(ctx, font, p, x, y);
            case "slots": {
                return textPill(ctx, font, "Free slots: " + freeSlots(p), x, y);
            }
            case "chunk": {
                int bx = (int) Math.floor(p.method_23317()), bz = (int) Math.floor(p.method_23321());
                return textPill(ctx, font, "Chunk " + (bx >> 4) + ", " + (bz >> 4) + "  [" + (bx & 15) + ", " + (bz & 15) + "]", x, y);
            }
            case "biome": {
                String name = biomeName(mc, p);
                return name == null ? null : textPill(ctx, font, "Biome: " + name, x, y);
            }
            case "dimension": {
                try {
                    return textPill(ctx, font, "Dimension: " + Island.pretty(mc.field_1687.method_27983().method_29177().toString()), x, y);
                } catch (LinkageError e) {
                    return null;
                }
            }
            case "weather": {
                try {
                    return textPill(ctx, font, "Weather: " + (mc.field_1687.method_8419() ? "Rain" : "Clear"), x, y);
                } catch (LinkageError e) {
                    return null;
                }
            }
            case "health":
                return barPill(ctx, font, String.format(Locale.ROOT, "Health: %.1f / %.0f", p.method_6032(), p.method_6063()), x, y,
                        0, p.method_6032() / Math.max(1, p.method_6063()), 0xFFFF5566);
            case "hunger": {
                try {
                    return barPill(ctx, font, "Hunger: " + p.method_7344().method_7586() + " / 20", x, y,
                            1, p.method_7344().method_7586() / 20f, 0xFFE0A040);
                } catch (LinkageError e) {
                    return null;
                }
            }
            case "xp": {
                try {
                    return barPill(ctx, font, "Level " + p.field_7520 + "  (" + Math.round(p.field_7510 * 100) + "%)", x, y,
                            2, p.field_7510, 0xFF7CFF6B);
                } catch (LinkageError e) {
                    return null;
                }
            }
            case "info":
                return Neo.info(ctx, font, mc, p, x, y);
            case "perf":
                return Neo.perf(ctx, font, mc, x, y);
            case "stats":
                return Neo.stats(ctx, font, x, y);
            case "cooldown":
                return cooldowns.draw(ctx, font, x, y);
            case "waypoint":
                return waypoints.draw(ctx, font, mc, x, y);
            case "scanner":
                return scanner.draw(ctx, font, x, y);
            case "cps":
                return cps(ctx, font, mc.field_1690, x, y);
            case "keyboard":
                return keyboard(ctx, font, mc, x, y);
            case "ping": {
                int ms = ping(mc, p);
                return ms < 0 ? null : textPill(ctx, font, "Ping: " + ms + " ms", x, y);
            }
            default:
                return null;
        }
    }

    static String biomeName(class_310 mc, class_746 p) {
        try {
            var key = mc.field_1687.method_23753(p.method_24515()).method_40230();
            if (!key.isPresent()) return null;
            String id = ((class_5321<?>) key.get()).method_29177().toString();
            return class_2561.method_43471("biome." + id.replace(':', '.').replace('/', '.')).getString();
        } catch (LinkageError e) {
            return null;
        }
    }

    /** Ping dari daftar pemain; -1 kalau tidak tersedia. Di singleplayer hasilnya 0. */
    static int ping(class_310 mc, class_746 p) {
        try {
            class_640 entry = mc.method_1562().method_2871(p.method_5667());
            return entry == null ? -1 : entry.method_2959();
        } catch (LinkageError | NullPointerException e) {
            return -1;
        }
    }

    /** Klik per detik, dihitung dari tombol serang dan pakai. */
    private int[] cps(class_332 ctx, class_327 font, class_315 o, int x, int y) {
        long ms = System.currentTimeMillis();
        boolean l = o.field_1886.method_1434(), r = o.field_1904.method_1434();
        if (l && !leftDown) leftClicks.add(ms);
        if (r && !rightDown) rightClicks.add(ms);
        leftDown = l;
        rightDown = r;
        while (!leftClicks.isEmpty() && ms - leftClicks.peek() > 1000) leftClicks.poll();
        while (!rightClicks.isEmpty() && ms - rightClicks.peek() > 1000) rightClicks.poll();
        String count = leftClicks.size() + " | " + rightClicks.size();
        int w = font.method_1727(count + " CPS") + 16;
        box(ctx, x, y, w, 16, 8, 1);
        draw(ctx, font, count, x + 8, y + 4, WHITE);
        draw(ctx, font, "CPS", x + 8 + font.method_1727(count + " "), y + 4, accent());
        return new int[] { w, 16 };
    }

    // label, kode GLFW, x, y, lebar
    private static final Object[][] BOARD = {
        { "Esc", 256, 0, 0, 22 }, { "1", 49, 24, 0, 16 }, { "2", 50, 42, 0, 16 }, { "3", 51, 60, 0, 16 }, { "4", 52, 78, 0, 16 }, { "5", 53, 96, 0, 16 },
        { "Tab", 258, 0, 18, 26 }, { "Q", 81, 28, 18, 16 }, { "W", 87, 46, 18, 16 }, { "E", 69, 64, 18, 16 }, { "R", 82, 82, 18, 16 }, { "T", 84, 100, 18, 16 },
        { "Caps", 280, 0, 36, 30 }, { "A", 65, 32, 36, 16 }, { "S", 83, 50, 36, 16 }, { "D", 68, 68, 36, 16 }, { "F", 70, 86, 36, 16 }, { "G", 71, 104, 36, 16 },
        { "Shift", 340, 0, 54, 38 }, { "Z", 90, 40, 54, 16 }, { "X", 88, 58, 54, 16 }, { "C", 67, 76, 54, 16 }, { "V", 86, 94, 54, 16 },
        { "Ctrl", 341, 0, 72, 26 }, { "Alt", 342, 28, 72, 22 }, { "", 32, 52, 72, 68 } };

    private int[] keyboard(class_332 ctx, class_327 font, class_310 mc, int x, int y) {
        long nano = System.nanoTime();
        float dt = Math.min(0.1f, (nano - boardAt) / 1e9f);
        boardAt = nano;
        long window = 0;
        try {
            window = mc.method_22683().method_4490();
        } catch (LinkageError e) {
            return null;
        }
        for (int i = 0; i < BOARD.length; i++) {
            Object[] k = BOARD[i];
            boolean down = org.lwjgl.glfw.GLFW.glfwGetKey(window, (Integer) k[1]) == 1;
            held[i] = Ui.approach(held[i], down ? 1 : 0, dt, down ? 30 : 9);
            int kx = x + (Integer) k[2], ky = y + (Integer) k[3], w = (Integer) k[4];
            box(ctx, kx, ky, w, 16, 5, 1);
            if (held[i] > 0.02f) Ui.round(ctx, kx + 1, ky + 1, w - 2, 14, Math.min(7, cornerFor(type())), Ui.alpha(accent(), 0.8f * held[i] * fade));
            String label = (String) k[0];
            draw(ctx, font, label, kx + (w - font.method_1727(label) + 1) / 2, ky + 4, WHITE);
        }
        return new int[] { 122, 88 };
    }

    private int[] keystrokes(class_332 ctx, class_327 font, class_315 o, int x, int y) {
        long nano = System.nanoTime();
        float dt = Math.min(0.1f, (nano - keysAt) / 1e9f);
        keysAt = nano;
        key(ctx, font, 0, "W", o.field_1894.method_1434(), dt, x + 18, y, 16);
        key(ctx, font, 1, "A", o.field_1913.method_1434(), dt, x, y + 18, 16);
        key(ctx, font, 2, "S", o.field_1881.method_1434(), dt, x + 18, y + 18, 16);
        key(ctx, font, 3, "D", o.field_1849.method_1434(), dt, x + 36, y + 18, 16);
        key(ctx, font, 4, "JUMP", o.field_1903.method_1434(), dt, x, y + 36, 52);
        return new int[] { 52, 52 };
    }

    private void key(class_332 ctx, class_327 font, int i, String label, boolean down, float dt, int x, int y, int w) {
        long ms = System.currentTimeMillis();
        if (down && press[i] < 0.05f) pressedAt[i] = ms;
        press[i] = Ui.approach(press[i], down ? 1 : 0, dt, down ? 30 : 9);
        float v = press[i];
        Compat.push(ctx);
        Compat.translate(ctx, x + w / 2f, y + 8);
        Compat.scale(ctx, 1 - 0.12f * v, 1 - 0.12f * v);
        Compat.translate(ctx, -x - w / 2f, -y - 8);
        box(ctx, x, y, w, 16, 5, 1);
        if (v > 0.02f) Ui.round(ctx, x + 1, y + 1, w - 2, 14, Math.min(7, cornerFor(type())), Ui.alpha(accent(), 0.8f * v));
        draw(ctx, font, label, x + (w - font.method_1727(label)) / 2 + 1, y + 4, WHITE);
        Compat.pop(ctx);
        float ripple = (ms - pressedAt[i]) / 350f;
        if (ripple < 1 && on("anim.popup") && Theme.fx()) {
            int g = Math.round(Ui.easeOut(ripple) * 5);
            Ui.ring(ctx, x - g, y - g, w + g * 2, 16 + g * 2, 5 + g, Ui.alpha(accent(), 1 - ripple));
        }
    }

    private static int[] effects(class_332 ctx, class_327 font, class_746 p, int x, int y) {
        int width = 0, top = y;
        for (class_1293 effect : p.method_6026()) {
            class_1291 type = (class_1291) effect.method_5579().comp_349();
            String name = type.method_5560().getString();
            if (effect.method_5578() > 0) name += " " + (effect.method_5578() + 1);
            int s = effect.method_5584() / 20;
            name += effect.method_5584() < 0 ? "  --:--" : String.format(Locale.ROOT, "  %d:%02d", s / 60, s % 60);
            width = Math.max(width, textPill(ctx, font, name, x, y)[0]);
            y += 15;
        }
        return width == 0 ? null : new int[] { width, y - top - 2 };
    }

    private static String targetName(class_310 mc) {
        class_239 hit = mc.field_1765;
        if (!(hit instanceof class_3965) || hit.method_17783() != class_239.class_240.field_1332) return null;
        try {
            return mc.field_1687.method_8320(((class_3965) hit).method_17777()).method_26204().method_9518().getString();
        } catch (LinkageError e) {
            return null;
        }
    }

    /** Kartu blok yang sedang ditunjuk: ikon, nama, dan alat yang cocok. */
    private static int[] target(class_332 ctx, class_327 font, class_310 mc, int x, int y) {
        String name = targetName(mc);
        if (name == null) return null;
        class_2680 state = mc.field_1687.method_8320(((class_3965) mc.field_1765).method_17777());
        String tool = tool(state);
        class_1799 icon = null;
        try {
            icon = new class_1799((class_1935) state.method_26204());
        } catch (LinkageError | ClassCastException e) {
            // tanpa ikon kalau tidak cocok
        }
        if (icon != null && icon.method_7960()) icon = null;
        int textX = icon == null ? 8 : 28;
        int w = Math.max(font.method_1727(name), font.method_1727(tool)) + textX + 10;
        int left = Math.max(0, Math.min(x + 60 - w / 2, ctx.method_51421() - w));
        box(ctx, left, y, w, 27, 8, 1);
        if (icon != null) ctx.method_51427(icon, left + 7, y + 5);
        draw(ctx, font, name, left + textX, y + 4, WHITE);
        draw(ctx, font, tool, left + textX, y + 15, 0xFFFFD45E);
        return new int[] { 120, 27 };
    }

    private static String tool(class_2680 state) {
        try {
            if (state.method_26164(class_3481.field_33713)) return "Axe";
            if (state.method_26164(class_3481.field_33715)) return "Pickaxe";
            if (state.method_26164(class_3481.field_33716)) return "Shovel";
            if (state.method_26164(class_3481.field_33714)) return "Hoe";
        } catch (LinkageError e) {
            return "Block";
        }
        return "Any tool";
    }

    /** Jumlah seluruh item yang sama dengan yang dipegang, dari semua slot. */
    private static int[] total(class_332 ctx, class_327 font, class_746 p, int x, int y) {
        class_1799 held = p.method_6047();
        if (held.method_7960() || held.method_7963()) return null;
        String text = "x" + sum(p, held);
        int w = font.method_1727(text) + 24;
        pill(ctx, x, y, w, 16);
        ctx.method_51427(held, x + 2, y);
        draw(ctx, font, text, x + 20, y + 4, WHITE);
        return new int[] { w, 16 };
    }

    private static int[] coords(class_332 ctx, class_327 font, class_746 p, int x, int y) {
        String[] labels = { "X: ", "Y: ", "Z: " };
        int[] colors = { 0xFF55FF55, 0xFF5555FF, 0xFFFF5555 };
        double[] values = { p.method_23317(), p.method_23318(), p.method_23321() };
        String[] text = new String[3];
        int total = 0;
        for (int i = 0; i < 3; i++) {
            text[i] = String.format(Locale.ROOT, "%.2f", values[i]);
            total += font.method_1727(labels[i] + text[i]);
        }
        int space = font.method_1727(" ");
        int width = total + space * 2 + 8;
        pill(ctx, x, y, width, 13);
        int cx = x + 4;
        for (int i = 0; i < 3; i++) {
            draw(ctx, font, labels[i], cx, y + 2, colors[i]);
            cx += font.method_1727(labels[i]);
            draw(ctx, font, text[i], cx, y + 2, WHITE);
            cx += font.method_1727(text[i]) + space;
        }
        return new int[] { width, 13 };
    }

    private static int[] armor(class_332 ctx, class_327 font, class_746 p, int x, int y) {
        class_1661 inv = p.method_31548();
        int width = 0, top = y;
        for (int slot = 39; slot >= 36; slot--) {
            class_1799 stack = inv.method_5438(slot);
            if (stack.method_7960()) continue;
            String label = durability(stack);
            int w = label.isEmpty() ? 19 : 24 + font.method_1727(label);
            pill(ctx, x, y, w, 16);
            icon(ctx, font, stack, x + 3, y);
            if (!label.isEmpty()) draw(ctx, font, label, x + 22, y + 4, low(stack) ? RED : WHITE);
            width = Math.max(width, w);
            y += 18;
        }
        return width == 0 ? null : new int[] { width, y - top - 2 };
    }

    private static void icon(class_332 ctx, class_327 font, class_1799 stack, int x, int y) {
        ctx.method_51427(stack, x, y);
        ctx.method_51431(font, stack, x, y);
        // tanda seru berkedip saat durability tinggal 10% atau kurang
        if (low(stack)) draw(ctx, font, "!!", x - 3, y - 3,
                System.currentTimeMillis() / 250 % 2 == 0 ? RED : 0xFFFFFF55);
    }

    private static int[] held(class_332 ctx, class_327 font, class_1799 stack, int x, int y) {
        if (stack.method_7960()) return null;
        List<String> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        lines.add(stack.method_7964().getString());
        colors.add(WHITE);
        String dur = durability(stack);
        if (!dur.isEmpty()) {
            lines.add(dur);
            colors.add(low(stack) ? RED : WHITE);
        }
        try {
            for (var e : stack.method_58657().method_57539()) {
                lines.add(class_1887.method_8179(e.getKey(), e.getIntValue()).getString());
                colors.add(0xFFFF55FF);
            }
        } catch (LinkageError ignored) {
            // daftar enchant dilewati kalau API tidak cocok
        }
        int textW = 0;
        for (String l : lines) textW = Math.max(textW, font.method_1727(l));
        int textH = lines.size() * 10 - 1;
        int w = textW + 27, h = Math.max(16, textH) + 3;
        x = Math.max(0, Math.min(x, ctx.method_51421() - w));
        y = Math.max(0, Math.min(y, ctx.method_51443() - h));
        pill(ctx, x, y, w, h);
        icon(ctx, font, stack, x + 3, y + 1 + (Math.max(16, textH) - 16) / 2);
        int ty = y + 2 + (Math.max(16, textH) - textH) / 2;
        for (int i = 0; i < lines.size(); i++) {
            draw(ctx, font, lines.get(i), x + 23, ty + i * 10, colors.get(i));
        }
        return new int[] { w, h };
    }

    private static String durability(class_1799 s) {
        if (!s.method_7963() || s.method_7936() <= 0) return "";
        return (s.method_7936() - s.method_7919()) + "/" + s.method_7936();
    }

    private static boolean low(class_1799 s) {
        return s.method_7963() && s.method_7936() - s.method_7919() <= s.method_7936() * 0.1f;
    }

    /** Kotak HUD sesuai tipe: kaca atau bawaan. */
    static void pill(class_332 ctx, int x, int y, int w, int h) {
        box(ctx, x, y, w, h, 6, 1);
    }

    static int type() {
        int v = instance == null ? CLEAR : instance.number("style", CLEAR);
        return v < CLEAR || v > NEO ? CLEAR : v; // jenis kaca lama menjadi Transparent
    }

    /** Lengkungan elemen yang sedang digambar; -1 = ikut pengaturan semua HUD. */
    static int corner = -1;

    static int cornerFor(int type) {
        if (corner >= 0) return corner;
        int all = instance == null ? -1 : instance.number("hud.round", -1);
        return all >= 0 ? all : type == NEO ? 7 : type == OUTLINE ? 4 : 1;
    }

    /** Latar kotak HUD: warna hitam tembus pandang, atau warna tema kalau dipilih. */
    static int hudBackground() {
        if (instance == null) return BG;
        int a = Math.max(0, Math.min(90, instance.number("hud.bga", 33))) * 255 / 100;
        int rgb = instance.on("hud.themed") ? Ui.mix(Theme.background(), Theme.accent(), 0.3f) & 0xFFFFFF : 0;
        return a << 24 | rgb;
    }

    /** Menyetel lengkungan semua HUD sekaligus. */
    void roundAll(int v) {
        for (String k : KEYS) remove(k + ".r");
        put("hud.round", v);
    }

    static final String[] BACKGROUNDS = { "Default", "See-through", "Solid" };

    /** Warna latar menurut pilihan transparansi: bawaan, tembus pandang, atau pekat. */
    static int bg(int color, float a) {
        int mode = instance == null ? 0 : Math.floorMod(instance.number("hud.bg", 0), BACKGROUNDS.length);
        if (mode == 0) return Ui.alpha(color, a);
        return Ui.alpha((mode == 1 ? 0x50000000 : 0xFF000000) | color & 0xFFFFFF, a);
    }

    /** Latar satu kotak HUD menurut jenisnya. */
    static void panel(class_332 ctx, int type, int x, int y, int w, int h, int r, float a) {
        int round = Math.max(0, Math.min(cornerFor(type), Math.min(w, h) / 2));
        int theme = HudStyle.key == null || HudStyle.key.equals("island") ? HudStyle.CLASSIC : HudStyle.current();
        if (theme != HudStyle.CLASSIC) {
            // tema menggantikan latar bawaan; kotak yang nyaris siku diberi sedikit lengkung
            if (corner < 0 && instance.number("hud.round", -1) < 0 && cornerFor(type) <= 1) round = Math.min(4, Math.min(w, h) / 2);
            Vfx.under(ctx, x, y, w, h, round, a);
            HudStyle.paint(ctx, theme, x, y, w, h, round, a);
            HudStyle.line(ctx, x, y, w, h, round, a);
            Vfx.over(ctx, x, y, w, h, round, a);
            return;
        }
        if (type != TEXT) Vfx.under(ctx, x, y, w, h, round, a);
        switch (type) {
            case CLEAR: // latar VCraft
            case DYNAMIC: { // hanya pulaunya yang berbentuk kapsul; kotak lain memakai latar VCraft
                int c = bg(hudBackground(), a);
                if (round == 1) {
                    ctx.method_25294(x + 1, y, x + w - 1, y + 1, c);
                    ctx.method_25294(x, y + 1, x + w, y + h - 1, c);
                    ctx.method_25294(x + 1, y + h - 1, x + w - 1, y + h, c);
                } else {
                    Ui.round(ctx, x, y, w, h, round, c);
                }
                break;
            }
            case OUTLINE:
                Ui.round(ctx, x, y, w, h, round, bg(0x20000000, a));
                HudStyle.edge(ctx, x, y, w, h, round, Ui.alpha(instance.accent(), a));
                break;
            case TEXT:
                break;
            case NEO: { // gelap bening bernuansa tema, dengan garis terang tipis
                Ui.round(ctx, x, y, w, h, round, bg(0xB8000000 | Ui.mix(0x0D1117, Theme.accent(), 0.12f) & 0xFFFFFF, a));
                HudStyle.edge(ctx, x, y, w, h, round, Ui.alpha(0x46FFFFFF, a));
                if (w > round * 2 + 4) ctx.method_25294(x + round, y + 1, x + w - round, y + 2, Ui.alpha(0x26FFFFFF, a));
                break;
            }
        }
        HudStyle.line(ctx, x, y, w, h, round, a);
        if (type != TEXT) Vfx.over(ctx, x, y, w, h, round, a);
    }

    static float fade() {
        return fade;
    }

    static void box(class_332 ctx, int x, int y, int w, int h, int r, float a) {
        panel(ctx, type(), x, y, w, h, r, a * fade);
    }

    static int[] textPill(class_332 ctx, class_327 font, String s, int x, int y) {
        int w = font.method_1727(s) + 8;
        x = Math.max(0, Math.min(x, ctx.method_51421() - w));
        pill(ctx, x, y, w, 13);
        draw(ctx, font, s, x + 4, y + 2, WHITE);
        return new int[] { w, 13 };
    }

    /** Pill teks dengan bar tipis kalau "Bar trail" dinyalakan. */
    private static int[] barPill(class_332 ctx, class_327 font, String s, int x, int y, int id, float value, int color) {
        int[] size = textPill(ctx, font, s, x, y);
        if (Vfx.element != null) {
            int left = Math.max(0, Math.min(x, ctx.method_51421() - size[0]));
            Vfx.trail(ctx, id, value, left, y + 11, size[0], color);
        }
        return size;
    }

    static void draw(class_332 ctx, class_327 font, String s, int x, int y, int color) {
        if (color == WHITE && tint != 0) color = tint;
        if (fade < 1) color = Ui.alpha(color, Math.max(0.1f, fade));
        ctx.method_27535(font, class_2561.method_43470(s), x, y, color);
    }
}

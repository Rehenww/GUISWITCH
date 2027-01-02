package guiswitch;

import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.*;

/** Control Center. Semua koordinat memakai tinggi virtual 360. */
public class Menu extends BaseScreen {
    private static final int V = 360, GREY = 0xFF8D95A6, WHITE = 0xFFF2F4F8;
    private static int CARD = 0xFF1E212A, HOVER = 0xFF292E3A, OFF = 0xFF3A404E, SIDE = 0xFF0E1014;
    private static final int WIN_Y = 14, WIN_H = 332;
    private int winX, winW;
    static final int HUD = 1, ISLAND = 2, NOTIFICATIONS = 3, THEMES = 4, COLORS = 5, CROSSHAIR = 6, SOUND = 7,
            PROFILES = 8, STATS = 9, EFFECTS = 10, EXTRAS = 11, SCANNER = 12, DAMAGE = 13, SKY = 14, WAYPOINTS = 15, AUTO = 16, CHAT = 17, MINE = 18, MAP = 20;
    private static final String[] PAGES = { "Dashboard", "HUD", "Island", "Notifications", "Themes", "Colors & Shape",
            "Crosshair", "Sound", "Profiles", "Statistics", "Effects", "Extras", "Scanner", "Damage", "Sky & World", "Waypoints", "Auto preset", "Chat & Tab", "LiteMiner", "About", "Map" };
    private static final String[] SUBS = { "Quick control of everything", "Choose what shows on screen",
            "Dynamic Island and its notifications", "History of this game session", "Presets and your own themes",
            "Colors, corner roundness and HUD background", "Make your own crosshair", "GuiSwitch interface sounds",
            "Save and switch whole setups", "Real numbers from your world's statistics file", "Animations, transitions, Combat HUD, background",
            "Gameplay tools", "What is around you", "Feedback when you hit or get hit",
            "Sky themes, clouds and dropped items", "Saved places, distance and markers",
            "Switch HUD presets by what is happening", "Show, fade and move chat and the tab list",
            "Shapeless, 3x3, tunnel and stairs",
            "GuiSwitch 1.20.0", "Minimap and world map" };
    /** Gaya menu yang bisa dipilih pemain; bawaannya papan blok. */
    static final String[] STYLES = { "Folders", "Icon rail", "Top tabs", "Block board" };
    private static final int FOLDERS = 0, RAIL = 1, TABS = 2, BOARD = 3, ABOUT = 19;
    private static final String[] GROUPS = { "Home", "HUD", "Style", "World", "Tools" };
    private static final int[][] MEMBERS = { { 0, PROFILES, STATS, ABOUT }, { HUD, ISLAND, NOTIFICATIONS, AUTO, CHAT },
            { THEMES, COLORS, CROSSHAIR, EFFECTS, SOUND }, { SKY, MAP, WAYPOINTS, SCANNER, DAMAGE }, { MINE, EXTRAS } };
    private static final String[][] ICONS = {
        { "....#....", "...###...", "..#####..", ".#######.", "#########", ".##...##.", ".##...##.", ".##...##.", "........." },
        { "#########", "#.......#", "#.###...#", "#.......#", "#...###.#", "#.......#", "#########", "...###...", "..#####.." },
        { "......###", ".....####", "....####.", "...####..", "..###....", ".##......", "###......", "###......", "........." },
        { "..#####..", ".#..#..#.", "#..#.#..#", "#########", "#..#.#..#", "#########", "#..#.#..#", ".#..#..#.", "..#####.." },
        { ".##...##.", "###...###", "####.####", ".#######.", "...###...", "...###...", "...###...", "...###...", "...###..." } };
    private static int filter = -1, sheet, tab, rules;
    private static String picked, typing;
    // kolom pencarian (null = tidak mencari) dan isian waypoint
    private String query, input, renaming;
    private static int page;
    // Block board: papan depan, satu halaman, atau daftar semua halaman
    private static final int HOME = 0, PAGE = 1, ALL = 2;
    private static boolean direct;
    private int view = HOME, inset;

    private static final class Slider {
        final int id, x, w, min, max;
        final IntConsumer set;

        Slider(int id, int x, int w, int min, int max, IntConsumer set) {
            this.id = id;
            this.x = x;
            this.w = w;
            this.min = min;
            this.max = max;
            this.set = set;
        }
    }

    private final GuiSwitch mod;
    private final long openedAt = System.nanoTime();
    private long pageAt = System.nanoTime(), last = System.nanoTime(), closingAt, clickAt, resetAt;
    private final List<int[]> hits = new ArrayList<>();
    private final List<Runnable> actions = new ArrayList<>();
    private final List<int[]> tracks = new ArrayList<>();
    private final List<Slider> sliders = new ArrayList<>();
    private Slider dragging;
    private final float[] knob = new float[64];
    private int rh = 27;
    private float alpha = 1, scale = 1;
    private boolean failed;
    private int clickX, clickY, item;
    private class_332 ctx;
    private class_327 font;
    private int mx, my;
    private float dt;

    Menu(GuiSwitch mod) {
        super(class_2561.method_43470("GuiSwitch"));
        this.mod = mod;
        if (direct) view = PAGE;
        direct = false;
        for (int i = 0; i < knob.length; i++) knob[i] = -1;
        typing = null;
        Sounds.play("open");
    }

    static void open(int n) {
        page = n;
        direct = true;
    }

    private float since(long t) {
        if (!mod.on("anim.screen")) return 100;
        return (System.nanoTime() - t) / 1e9f * mod.speed();
    }

    @Override
    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        if (failed) return;
        try {
            Ui.lite = true;
            try {
                Ui.batch(context, () -> frame(context, mouseX, mouseY));
            } finally {
                Ui.lite = false;
            }
        } catch (Throwable t) {
            failed = true;
            System.err.println("[GuiSwitch] Menu closed after an error:");
            t.printStackTrace();
            class_310.method_1551().method_1507(null);
        }
    }

    private void frame(class_332 context, int mouseX, int mouseY) {
        ctx = context;
        font = class_310.method_1551().field_1772;
        long now = System.nanoTime();
        dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        scale = ctx.method_51443() / (float) V;
        int vw = Math.round(ctx.method_51421() / scale);
        mx = Math.round(mouseX / scale);
        my = Math.round(mouseY / scale);
        int bg = Theme.background();
        CARD = Ui.mix(0x1E212A, bg, 0.35f);
        HOVER = Ui.mix(0x292E3A, bg, 0.35f);
        OFF = Ui.mix(0x3A404E, bg, 0.3f);
        SIDE = Ui.mix(0x0E1014, bg, 0.3f);
        hits.clear();
        actions.clear();
        tracks.clear();
        sliders.clear();

        float open = since(openedAt) / 0.45f;
        float close = closingAt == 0 ? 0 : since(closingAt) / 0.18f;
        if (close >= 1) {
            class_310.method_1551().method_1507(null);
            return;
        }
        alpha = Ui.clamp(open * 2.2f) * (1 - close);

        Compat.push(ctx);
        Compat.scale(ctx, scale, scale);
        Backdrop.draw(ctx, vw + 1, V + 1, alpha);
        winW = Math.min(vw - 24, 660);
        winX = (vw - winW) / 2;
        int move = menuMove();
        float gone = 1 - Ui.spring(open) + close;
        float zoom = move == 0 ? 0.95f + 0.05f * Ui.spring(open) - 0.04f * close : 1;
        if (move == 1) Compat.translate(ctx, 0, 60 * gone);
        if (move == 2) Compat.translate(ctx, -80 * gone, 0);
        Compat.translate(ctx, vw / 2f, V / 2f);
        Compat.scale(ctx, zoom, zoom);
        Compat.translate(ctx, -vw / 2f, -V / 2f);
        int style = style();
        if (style == BOARD && view == HOME && query == null) {
            board(vw);
            Compat.pop(ctx);
            return;
        }
        Ui.surface(ctx, winX, WIN_Y, winW, WIN_H, 10, alpha);
        ctx.method_25294(winX + 40, WIN_Y - 1, winX + winW - 40, WIN_Y + 1, a(Theme.accent()));
        int nav = style == FOLDERS ? 136 : style == RAIL ? 148 : 0;
        Backdrop.decor(ctx, winX + nav + 4, WIN_Y + 4, winW - nav - 8, WIN_H - 8, alpha * 0.45f);
        if (style == FOLDERS) folders(winX, nav);
        else if (style == RAIL) rail(winX, nav);
        else if (style == TABS) tabs(winX, winW);
        inset = style == BOARD ? 30 : 0;
        if (style == BOARD) back(winX + 10, WIN_Y + 10);
        if (style == BOARD && view == ALL && query == null) allPages(winX, winW);
        else panel(winX + nav, winW - nav);
        if (style != BOARD || view != ALL) star(winX + winW - 58, WIN_Y + 8);
        closeButton(winX + winW - 30, WIN_Y + 8);
        Compat.pop(ctx);
    }

    private int a(int color) {
        return Ui.alpha(color, alpha);
    }

    private void text(String s, float x, float y, float size, int color) {
        Ui.text(ctx, font, s, x, y, size, a(color));
    }

    private String fit(String s, int width) {
        if (font.method_1727(s) <= width) return s;
        while (s.length() > 1 && font.method_1727(s + "..") > width) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    private boolean over(int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    private void hit(int x, int y, int w, int h, Runnable r) {
        hits.add(new int[] { x, y, w, h });
        actions.add(r);
    }

    private void closeButton(int x, int y) {
        Ui.smooth(ctx, x, y, 22, 22, 6, a(over(x, y, 22, 22) ? 0xFFB23A48 : CARD));
        for (int i = 0; i < 7; i++) {
            ctx.method_25294(x + 8 + i, y + 8 + i, x + 9 + i, y + 9 + i, a(WHITE));
            ctx.method_25294(x + 14 - i, y + 8 + i, x + 15 - i, y + 9 + i, a(WHITE));
        }
        hit(x - 3, y - 3, 28, 28, this::method_25419);
    }

    private void icon(int i, int x, int y, int color) {
        String[] rows = ICONS[i];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (rows[r].charAt(c) == '#') ctx.method_25294(x + c, y + r, x + c + 1, y + r + 1, color);
            }
        }
    }

    private int style() {
        return Math.floorMod(mod.number("menu.look", BOARD), STYLES.length);
    }

    private static int group(int n) {
        for (int g = 0; g < MEMBERS.length; g++) for (int m : MEMBERS[g]) if (m == n) return g;
        return 0;
    }

    private int tint(boolean chosen, int x, int y, int w, int h, int base) {
        return chosen ? Ui.mix(SIDE, Theme.accent(), 0.3f) : over(x, y, w, h) ? HOVER : base;
    }

    private void logo(int x, int y, boolean name) {
        Ui.smooth(ctx, x, y, 22, 22, 6, a(Theme.accent()));
        text("G", x + 6, y + 4, 1.6f, ink(Theme.accent()));
        if (name) {
            text("GuiSwitch", x + 28, y + 2, 1.2f, WHITE);
            text("by Renewww", x + 28, y + 14, 1, GREY);
        }
    }

    /** Gaya A: kategori yang terbuka menampilkan halamannya. */
    private void folders(int x, int nav) {
        Ui.smooth(ctx, x, WIN_Y, nav, WIN_H, 10, a(SIDE));
        logo(x + 10, WIN_Y + 8, true);
        int y = WIN_Y + 40;
        for (int g = 0; g < GROUPS.length; g++) {
            boolean open = g == group(page);
            int first = MEMBERS[g][0];
            Ui.smooth(ctx, x + 6, y, nav - 12, 24, 7, a(tint(open, x + 6, y, nav - 12, 24, CARD)));
            icon(g, x + 14, y + 7, a(open ? Theme.accent() : GREY));
            text(GROUPS[g], x + 30, y + 8, 1, WHITE);
            text(open ? "-" : "+", x + nav - 18, y + 8, 1, GREY);
            hit(x + 6, y, nav - 12, 24, () -> select(first));
            y += 27;
            if (!open) continue;
            for (int n : MEMBERS[g]) {
                boolean here = n == page;
                if (here) Ui.smooth(ctx, x + 16, y, nav - 22, 18, 6, a(Theme.accent()));
                text(PAGES[n], x + 24, y + 5, 1, here ? ink(Theme.accent()) : over(x + 16, y, nav - 22, 18) ? WHITE : 0xFFB9C0CE);
                hit(x + 16, y, nav - 22, 18, () -> select(n));
                y += 19;
            }
        }
    }

    /** Gaya B: rel ikon kategori dan daftar halaman di sebelahnya. */
    private void rail(int x, int nav) {
        Ui.smooth(ctx, x, WIN_Y, nav, WIN_H, 10, a(SIDE));
        logo(x + 11, WIN_Y + 8, false);
        for (int g = 0; g < GROUPS.length; g++) {
            boolean open = g == group(page);
            int y = WIN_Y + 40 + g * 56, first = MEMBERS[g][0];
            Ui.smooth(ctx, x + 3, y, 38, 44, 9, a(tint(open, x + 3, y, 38, 44, SIDE)));
            icon(g, x + 18, y + 10, a(open ? Theme.accent() : GREY));
            text(GROUPS[g], x + 22 - font.method_1727(GROUPS[g]) / 2, y + 27, 1, open ? WHITE : GREY);
            hit(x + 3, y, 38, 44, () -> select(first));
        }
        ctx.method_25294(x + 44, WIN_Y + 8, x + 45, WIN_Y + WIN_H - 8, a(CARD));
        text(GROUPS[group(page)], x + 52, WIN_Y + 14, 1.4f, WHITE);
        int y = WIN_Y + 40;
        for (int n : MEMBERS[group(page)]) {
            boolean here = n == page;
            Ui.smooth(ctx, x + 48, y, nav - 52, 30, 7, a(here ? Theme.accent() : over(x + 48, y, nav - 52, 30) ? HOVER : CARD));
            text(fit(PAGES[n], nav - 60), x + 54, y + 11, 1, here ? ink(Theme.accent()) : WHITE);
            hit(x + 48, y, nav - 52, 30, () -> select(n));
            y += 34;
        }
    }

    /** Gaya C: kategori di bilah atas, halaman sebagai tombol kecil di bawahnya. */
    private void tabs(int x, int w) {
        boolean wide = w >= 580;
        logo(x + 10, WIN_Y + 8, wide);
        int from = x + (wide ? 112 : 38), to = x + w - 64 - (wide ? 100 : 22);
        int pill = (to - from - 4 * (GROUPS.length - 1)) / GROUPS.length;
        for (int g = 0; g < GROUPS.length; g++) {
            boolean open = g == group(page);
            int px = from + g * (pill + 4), first = MEMBERS[g][0], tw = font.method_1727(GROUPS[g]);
            Ui.smooth(ctx, px, WIN_Y + 8, pill, 22, 11, a(open ? Theme.accent() : over(px, WIN_Y + 8, pill, 22) ? HOVER : CARD));
            int tone = open ? ink(Theme.accent()) : WHITE;
            boolean withIcon = pill >= tw + 24;
            int sx = px + (pill - tw - (withIcon ? 13 : 0)) / 2;
            if (withIcon) icon(g, sx, WIN_Y + 14, a(tone));
            text(GROUPS[g], sx + (withIcon ? 13 : 0), WIN_Y + 15, 1, tone);
            hit(px, WIN_Y + 6, pill, 26, () -> select(first));
        }
        int cx = x + 12;
        for (int n : MEMBERS[group(page)]) {
            boolean here = n == page && query == null;
            int cw = font.method_1727(PAGES[n]) + 20;
            Ui.smooth(ctx, cx, WIN_Y + 36, cw, 20, 10, a(tint(here, cx, WIN_Y + 36, cw, 20, CARD)));
            if (here) Ui.smooth(ctx, cx + 9, WIN_Y + 53, cw - 18, 2, 1, a(Theme.accent()));
            text(PAGES[n], cx + 10, WIN_Y + 42, 1, WHITE);
            hit(cx, WIN_Y + 35, cw, 22, () -> select(n));
            cx += cw + 6;
        }
    }

    // ---------- Block board ----------

    /** Papan depan: kotak besar berwarna untuk fitur utama. */
    private void board(int vw) {
        int w = Math.min(vw - 20, 580), x = (vw - w) / 2, wide = (w - 18) * 212 / 562, col = (w - 18 - wide) / 2;
        int x2 = x + wide + 9, x3 = x2 + col + 9, last = x + w - x3;
        item = 0;

        block(x, 22, 31, 31, 8, 0xFFFFB020);
        text("G", x + 10, 29, 2.2f, 0xFF1A1206);
        text("GuiSwitch", x + 39, 27, 1.7f, WHITE);
        text("by Renewww", x + 39, 43, 1, 0xFFB9C4D6);
        int close = x + w - 26, fps = close - 57, find = x + 47 + Math.round(font.method_1727("GuiSwitch") * 1.7f), fw = fps - find - 8;
        block(find, 24, fw, 26, 7, over(find, 24, fw, 26) ? 0xFF222838 : 0xFF151822);
        text(fit("Find anything", fw - 16), find + 10, 33, 1, GREY);
        hit(find, 24, fw, 26, () -> {
            query = "";
            input = typing = null;
            pageAt = System.nanoTime();
        });
        block(fps, 24, 49, 26, 7, 0xFF151822);
        String rate = class_310.method_1551().method_47599() + " FPS";
        text(rate, fps + (49 - font.method_1727(rate)) / 2f, 33, 1, 0xFFC8FF3D);
        block(close, 24, 26, 26, 7, over(close, 24, 26, 26) ? 0xFFB23A48 : 0xFF151822);
        for (int i = 0; i < 7; i++) {
            ctx.method_25294(close + 10 + i, 33 + i, close + 11 + i, 34 + i, a(WHITE));
            ctx.method_25294(close + 16 - i, 33 + i, close + 17 - i, 34 + i, a(WHITE));
        }
        hit(close, 24, 26, 26, this::method_25419);

        // peta: satu kotak tinggi
        float keep = alpha;
        int off = enter(), mx0 = x + off, cy = 188, r = Math.min(52, wide / 2 - 18), cx = mx0 + wide - r - 10;
        int points = mod.waypoints.all().size();
        block(mx0, 67, wide, 222, 10, 0xFF2F9E5A);
        disc(cx, cy, r, 0xFF0F1B13);
        disc(cx, cy, r - 4, 0xFF4F8C36);
        disc(cx + 6, cy - 8, r - 20, 0xFF77AC48);
        disc(cx + 15, cy - 18, r / 3 + 3, 0xFFD9D08E);
        disc(cx + 15, cy - 18, r / 3, 0xFF3F76E4);
        for (int i = 0; i < 9; i++) ctx.method_25294(cx - i / 2 - 1, cy - 5 + i, cx + i / 2 + 1, cy - 4 + i, a(WHITE));
        boardToggle("minimap", x, mx0 + wide - 38, 74);
        int open = font.method_1727("Open (J)") + 18;
        Ui.smooth(ctx, mx0 + 11, 250, open, 23, 6, a(over(x + 11, 250, open, 23) ? 0xFF23402D : 0xFF0F1B13));
        text("Open (J)", mx0 + 20, 258, 1, WHITE);
        hit(x + 11, 250, open, 23, () -> class_310.method_1551().method_1507(new MapScreen(mod)));
        tile(mx0, x, 67, wide, 222, "Map", (mod.on("minimap") ? "Minimap on" : "Minimap off") + " - " + points + " waypoint"
                + (points == 1 ? "" : "s"), MAP);
        alpha = keep;

        off = enter();
        int t = x2 + off;
        block(t, 67, col, 107, 10, 0xFFE0564A);
        for (int i = 0; i < 9; i++) square(t + col - 60 + i % 3 * 14, 121 + i / 3 * 14, 11, 11, 3, 0xF2FFFFFF);
        boardToggle("mine.on", x2, t + col - 38, 74);
        tile(t, x2, 67, col, 107, "LiteMiner", LiteMiner.SHAPES[LiteMiner.shape()] + " - " + LiteMiner.size() + " blocks", MINE);
        alpha = keep;

        off = enter();
        t = x3 + off;
        int shown = 0;
        for (String k : GuiSwitch.KEYS) if (mod.on(k)) shown++;
        block(t, 67, last, 107, 10, 0xFF4A6CF0);
        square(t + last - 62, 115, 46, 35, 5, WHITE);
        square(t + last - 59, 118, 40, 29, 3, 0xFF4A6CF0);
        square(t + last - 53, 124, 15, 3, 1, WHITE);
        square(t + last - 53, 134, 10, 3, 1, WHITE);
        square(t + last - 48, 153, 18, 3, 1, WHITE);
        boardToggle("hud", x3, t + last - 38, 74);
        tile(t, x3, 67, last, 107, "HUD", shown + " of " + GuiSwitch.KEYS.length + " shown", HUD);
        alpha = keep;

        off = enter();
        t = x2 + off;
        block(t, 182, col, 107, 10, 0xFF8B52D9);
        int[] dots = { 0xFF7FA8FF, 0xFF6EE7B7, 0xFFFF8FC7, 0xFFFFC46B };
        for (int i = 0; i < 4; i++) square(t + 11 + i * 19, 258, 15, 15, 4, dots[i]);
        for (int i = 0; i < 26; i++) square(t + col - 58 + i, 260 - i, 10, 3, 1, i < 5 ? 0xFFFFC46B : WHITE);
        tile(t, x2, 182, col, 107, "Style", "Theme: " + Theme.PRESETS[Theme.preset()], THEMES);
        alpha = keep;

        off = enter();
        t = x3 + off;
        block(t, 182, last, 107, 10, 0xFFF29B2E);
        int px = t + last - 44;
        disc(px - 13, 246, 6, WHITE);
        disc(px, 239, 6, WHITE);
        disc(px + 13, 246, 6, WHITE);
        square(px - 12, 254, 25, 19, 9, WHITE);
        tile(t, x3, 182, last, 107, "Pet & Outfit", outfit(), EXTRAS);
        alpha = keep;

        String[] names = { "Profiles", "Layout", "Sound", "Effects", "All settings" };
        Runnable[] runs = { () -> select(PROFILES), this::editor, () -> select(SOUND), () -> select(EFFECTS), () -> {
            view = ALL;
            pageAt = System.nanoTime();
        } };
        int bw = (w - 8 * (names.length - 1)) / names.length;
        for (int i = 0; i < names.length; i++) {
            off = enter();
            int bx = x + i * (bw + 8);
            block(bx, 299 + off / 3, bw, 36, 8, over(bx, 299, bw, 36) ? 0xFF262C3D : 0xFF171B27);
            String s = fit(names[i], bw - 8);
            text(s, bx + (bw - font.method_1727(s)) / 2f, 312 + off / 3, 1, WHITE);
            hit(bx, 299, bw, 36, runs[i]);
            alpha = keep;
        }
    }

    private String outfit() {
        int pet = Math.floorMod(mod.number("pet", 1), Pet.KINDS.length);
        int hat = Math.floorMod(mod.number("hat", 1), Cosmetics.HATS.length);
        int wings = Math.floorMod(mod.number("wings", 1), Cosmetics.WINGS.length);
        String s = (pet == 0 ? "" : ", " + Pet.KINDS[pet]) + (hat == 0 ? "" : ", " + Cosmetics.HATS[hat])
                + (wings == 0 ? "" : ", " + Cosmetics.WINGS[wings] + " wings");
        return s.isEmpty() ? "Nothing on" : s.substring(2);
    }

    /** Warna tanpa transparansi menu, lalu diberi transparansi animasi. */
    private void square(int x, int y, int w, int h, int r, int color) {
        Ui.smooth(ctx, x, y, w, h, r, a(color));
    }

    private void disc(int x, int y, int r, int color) {
        // digambar per baris di skala setengah supaya benar-benar bulat
        int d = r * 2, tone = a(color);
        Compat.push(ctx);
        Compat.translate(ctx, x, y);
        Compat.scale(ctx, 0.5f, 0.5f);
        for (int row = -d; row < d; row++) {
            int half = (int) Math.round(Math.sqrt(d * d - (row + 0.5) * (row + 0.5)));
            ctx.method_25294(-half, row, half, row + 1, tone);
        }
        Compat.pop(ctx);
    }

    /** Kotak dengan bibir gelap di bawah, seperti balok. */
    private void block(int x, int y, int w, int h, int r, int color) {
        square(x, y, w, h, r, Ui.mix(color, 0xFF000000, 0.35f) | 0xFF000000);
        square(x, y, w, h - 5, r, color);
    }

    /** Judul kotak; seluruh kotak membuka halamannya (didaftarkan setelah sakelar). */
    private void tile(int drawX, int x, int y, int w, int h, String title, String sub, int target) {
        text(title, drawX + 11, y + 13, w < 140 ? 1.2f : 1.6f, WHITE);
        text(fit(sub, w - 22), drawX + 11, y + 31, 1, 0xDDFFFFFF);
        if (over(x, y, w, h)) square(drawX + 10, y + 42, 20, 2, 1, WHITE);
        hit(x, y, w, h, () -> select(target));
    }

    private void boardToggle(String key, int slot, int x, int y) {
        int id = item;
        item++;
        boolean on = mod.on(key);
        knob[id] = knob[id] < 0 ? (on ? 1 : 0) : Ui.approach(knob[id], on ? 1 : 0, dt, 16 * mod.speed());
        square(x, y, 31, 17, 6, 0x66000000);
        square(x + 2 + Math.round(knob[id] * 14), y + 2, 13, 13, 4, on ? WHITE : 0xFFC9CEDA);
        hit(x - 4, y - 4, 39, 25, () -> {
            mod.flip(key);
            mod.save();
        });
    }

    private void back(int x, int y) {
        Ui.smooth(ctx, x, y, 22, 22, 6, a(over(x, y, 22, 22) ? HOVER : CARD));
        for (int i = 0; i < 5; i++) {
            ctx.method_25294(x + 7 + i, y + 11 - i, x + 9 + i, y + 12 - i, a(WHITE));
            ctx.method_25294(x + 7 + i, y + 11 + i, x + 9 + i, y + 12 + i, a(WHITE));
        }
        hit(x - 3, y - 3, 28, 28, () -> {
            view = HOME;
            query = input = typing = null;
            pageAt = System.nanoTime();
        });
    }

    private void allPages(int x, int w) {
        item = 0;
        rh = 30;
        text("All settings", x + 44, WIN_Y + 14, 1.6f, WHITE);
        searchBox(x + w - 218, WIN_Y + 8, 154);
        int cw = w - 24, each = (cw - 18) / 4, n = 0;
        for (int g = 0; g < MEMBERS.length; g++) {
            for (int p : MEMBERS[g]) {
                button(PAGES[p], x + 12 + n % 4 * (each + 6), WIN_Y + 50 + n / 4 * 36, each, 0xFF8FA0B8, () -> select(p));
                n++;
            }
        }
        cycle("Menu style", STYLES[style()], x + 12, WIN_Y + 50 + (n + 3) / 4 * 36 + 6, cw,
                () -> mod.set("menu.look", (style() + 1) % STYLES.length));
    }

    private boolean pinned(int n) {
        return favorites().contains(n);
    }

    /** Halaman favorit, disimpan sebagai nomor halaman dipisah koma. */
    private List<Integer> favorites() {
        List<Integer> out = new ArrayList<>();
        String saved = mod.text("menu.fav");
        if (saved == null) return out;
        for (String part : saved.split(",")) {
            try {
                int n = Integer.parseInt(part.trim());
                if (n >= 0 && n < PAGES.length && out.size() < 4) out.add(n);
            } catch (NumberFormatException ignored) {
                // isi rusak dilewati
            }
        }
        return out;
    }

    private void pin(int n) {
        List<Integer> list = favorites();
        if (!list.remove(Integer.valueOf(n))) {
            if (list.size() >= 4) list.remove(0); // yang paling lama diganti
            list.add(n);
        }
        StringBuilder text = new StringBuilder();
        for (int i : list) text.append(text.length() == 0 ? "" : ",").append(i);
        mod.put("menu.fav", text.toString());
        mod.save();
    }

    private void star(int x, int y) {
        Ui.smooth(ctx, x, y, 22, 22, 6, a(over(x, y, 22, 22) ? HOVER : CARD));
        String[] rows = { "....#....", "....#....", "...###...", "#########", ".#######.", "..#####..", "..##.##..", ".##...##.", "........." };
        int color = a(pinned(page) ? 0xFFFFD45E : GREY);
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (rows[r].charAt(c) == '#') ctx.method_25294(x + 6 + c, y + 7 + r, x + 7 + c, y + 8 + r, color);
            }
        }
        hit(x - 2, y - 3, 26, 28, () -> pin(page));
    }

    /** Warna tulisan di atas warna aksen. */
    private static int ink(int color) {
        int light = (color >> 16 & 255) * 3 + (color >> 8 & 255) * 6 + (color & 255);
        return light > 1700 ? 0xFF10131A : 0xFFFFFFFF;
    }

    private void select(int n) {
        view = PAGE;
        if (n == page && query == null) return;
        query = null;
        input = null;
        page = n;
        pageAt = System.nanoTime();
        resetAt = 0;
        typing = null;
        for (int i = 0; i < knob.length; i++) knob[i] = -1;
    }

    // ---------- komponen ----------

    /** Animasi masuk bergantian untuk satu baris; mengembalikan geseran x dan mengatur transparansi. */
    private int enter() {
        float e = Ui.clamp((since(pageAt) - item++ * 0.018f) / 0.3f);
        alpha *= Ui.easeOut(e);
        return Math.round((1 - Ui.spring(e)) * 30);
    }

    private void row(int x, int y, int w, int h) {
        boolean over = over(x, y, w, h);
        Ui.smooth(ctx, x, y, w, h, 8, a(over ? HOVER : CARD));
        // garis tipis di tepi atas supaya kartu terlihat timbul
        ctx.method_25294(x + 8, y, x + w - 8, y + 1, a(over ? Ui.mix(HOVER, Theme.accent(), 0.6f) : 0x22FFFFFF));
    }

    private void toggle(String label, String key, int x, int y, int w) {
        float keep = alpha;
        int id = item, off = enter();
        row(x + off, y, w, rh);
        text(fit(label, w - 50), x + off + 9, y + (rh - 7) / 2, 1, WHITE);
        boolean on = mod.on(key);
        knob[id] = knob[id] < 0 ? (on ? 1 : 0) : Ui.approach(knob[id], on ? 1 : 0, dt, 16 * mod.speed());
        if (on) Ui.smooth(ctx, x + off, y + 6, 2, rh - 12, 1, a(Theme.accent()));
        int sx = x + off + w - 34, sy = y + (rh - 14) / 2;
        Ui.smooth(ctx, sx, sy, 26, 14, 7, a(Ui.mix(OFF, Theme.accent(), Ui.clamp(knob[id]))));
        Ui.smooth(ctx, sx + 2 + Math.round(knob[id] * 12), sy + 2, 10, 10, 5, a(WHITE));
        hit(x, y, w, rh, () -> {
            mod.flip(key);
            mod.save();
        });
        alpha = keep;
    }

    /** Baris dengan nilai yang diputar tiap disentuh. */
    private void cycle(String label, String value, int x, int y, int w, Runnable r) {
        float keep = alpha;
        int off = enter();
        row(x + off, y, w, rh);
        int bw = font.method_1727(value) + 16, bx = x + off + w - bw - 5, ty = y + (rh - 7) / 2;
        text(fit(label, w - bw - 18), x + off + 8, ty, 1, WHITE);
        Ui.smooth(ctx, bx, y + (rh - 16) / 2, bw, 16, 5, a(OFF));
        text(value, bx + 8, ty, 1, WHITE);
        hit(x, y, w, rh, r);
        alpha = keep;
    }

    private void button(String label, int x, int y, int w, int color, Runnable r) {
        float keep = alpha;
        int off = enter();
        boolean over = over(x, y, w, rh), disabled = (color >>> 24) < 0xFF;
        boolean main = color == Theme.accent(), red = color == 0xFFFF6B6B, green = color == 0xFF6EE7B7;
        boolean solid = main && w > 180;
        int fill = disabled ? CARD : solid ? color : main || red || green ? Ui.mix(CARD, color, 0.28f) : 0xFF2B303C;
        if (over && !disabled) fill = Ui.mix(fill, 0xFFFFFF, 0.1f);
        int tone = disabled ? 0xFF596070 : solid ? ink(color) : main || red || green ? Ui.mix(color, 0xFFFFFF, 0.55f) : WHITE;
        Ui.smooth(ctx, x + off, y, w, rh, 8, a(fill));
        if (!disabled) ctx.method_25294(x + off + 8, y, x + off + w - 8, y + 1, a(0x2AFFFFFF));
        String s = fit(label, w - 8);
        text(s, x + off + (w - font.method_1727(s)) / 2f, y + (rh - 7) / 2, 1, tone);
        hit(x, y, w, rh, r);
        alpha = keep;
    }

    private void slider(String label, int value, int min, int max, String unit, int color, int x, int y, int w, IntConsumer set) {
        float keep = alpha;
        int id = item, off = enter();
        row(x + off, y, w, rh);
        int tw = w < 250 ? w / 3 : w / 2 - 10, tx = x + off + w - tw - 8, ty = y + (rh - 7) / 2, mid = y + rh / 2;
        String shown = value + unit;
        text(fit(label, w - tw - font.method_1727(shown) - 28), x + off + 8, ty, 1, WHITE);
        text(shown, tx - font.method_1727(shown) - 8, ty, 1, GREY);
        float part = Ui.clamp((value - min) / (float) (max - min));
        knob[id] = knob[id] < 0 ? part : Ui.approach(knob[id], part, dt, 28);
        int fill = Math.round(tw * knob[id]);
        Ui.smooth(ctx, tx, mid - 1, tw, 3, 1, a(OFF));
        Ui.smooth(ctx, tx, mid - 1, Math.max(3, fill), 3, 1, a(color));
        int grow = dragging != null && dragging.id == id ? 1 : 0;
        Ui.smooth(ctx, tx + fill - 4 - grow, mid - 4 - grow, 9 + grow * 2, 9 + grow * 2, 4 + grow, a(WHITE));
        tracks.add(new int[] { tx - 8, y, tw + 16, rh });
        sliders.add(new Slider(id, x + w - tw - 8, tw, min, max, set));
        alpha = keep;
    }

    /** Contoh kecil yang memakai tema saat ini. */
    private void preview(int x, int y, int w, int h) {
        float keep = alpha;
        int off = enter();
        x += off;
        Ui.smooth(ctx, x, y, w, h, 10, a(0xFF5E7F9E));
        ctx.method_25294(x + 4, y + h / 2, x + w - 4, y + h - 4, a(0xFF5C7F3A));
        int type = GuiSwitch.type();
        HudStyle.key = "preview"; // pratinjau memakai tema HUD dan garis atas yang dipilih
        GuiSwitch.panel(ctx, type, x + w / 2 - 55, y + 6, 110, 16, 8, alpha);
        Ui.smooth(ctx, x + w / 2 - 48, y + 11, 6, 6, 3, a(0xFFFFC857));
        text("12:00   Day 1", x + w / 2 - 38, y + 10, 1, WHITE);
        GuiSwitch.panel(ctx, type, x + 10, y + h - 22, 74, 15, 6, alpha);
        text("Preview HUD", x + 14, y + h - 18, 1, WHITE);
        GuiSwitch.panel(ctx, type, x + w - 64, y + h - 24, 52, 18, 6, alpha);
        HudStyle.key = null;
        Ui.smooth(ctx, x + w - 56, y + h - 17, 36, 4, 2, a(Theme.accent()));
        alpha = keep;
    }

    private void panel(int x, int w) {
        boolean top = style() == TABS;
        if (top) {
            searchBox(x + w - 64 - (w >= 580 ? 100 : 22), WIN_Y + 8, w >= 580 ? 100 : 22);
        } else {
            float head = Ui.easeOut(since(pageAt) / 0.3f);
            float keep = alpha;
            alpha = keep * head;
            text(query != null ? "Search" : PAGES[page], x + 14 + inset, WIN_Y + 12 - (1 - head) * 6, 1.6f, WHITE);
            text(fit(query != null ? "Find any setting" : SUBS[page], w - 24 - inset), x + 14 + inset, WIN_Y + 32, 1, GREY);
            alpha = keep;
            searchBox(x + w - 218, WIN_Y + 8, 154);
        }
        item = 0;
        rh = 27;
        int cx = x + 12, cw = w - 24, two = (cw - 6) / 2, y = WIN_Y + (top ? 62 : 58), step = 31;
        int right = cx + two + 6;
        if (query != null) {
            searchPage(cx, cw, y);
            return;
        }
        switch (page) {
            case 0: dashboard(cx, cw, y, step); break;
            case HUD: hudPage(cx, right, two, cw, y); break;
            case ISLAND: islandPage(cx, cw, y); break;
            case NOTIFICATIONS: notifications(cx, cw, y); break;
            case THEMES: themes(cx, cw, y); break;
            case COLORS: colors(cx, cw, y); break;
            case CROSSHAIR: crosshair(cx, right, two, cw, y); break;
            case SOUND: sound(cx, right, two, cw, y, step); break;
            case PROFILES: profiles(cx, cw, y); break;
            case STATS: stats(cx, cw, y); break;
            case SCANNER: scannerPage(cx, right, two, cw, y); break;
            case DAMAGE: damagePage(cx, right, two, cw, y); break;
            case SKY: skyPage(cx, cw, y); break;
            case WAYPOINTS: waypointPage(cx, right, two, cw, y); break;
            case AUTO: autoPage(cx, right, two, cw, y); break;
            case CHAT: chatPage(cx, right, two, cw, y); break;
            case EFFECTS: effectsPage(cx, right, two, cw, y, step); break;
            case MINE: minePage(cx, right, two, cw, y); break;
            case MAP: mapPage(cx, right, two, cw, y); break;
            case EXTRAS: {
                toggle("Random block placing (N key)", "random", cx, y, cw);
                toggle("Remove dark background in menus", "nodark", cx, y + step, cw);
                int[] levels = { 0, 200, 500, 1000, 1500 };
                int level = 0;
                for (int i = 0; i < levels.length; i++) if (mod.number("gamma", 0) == levels[i]) level = i;
                int next = levels[(level + 1) % levels.length];
                cycle("Gamma (brightness)", levels[level] == 0 ? "Off" : levels[level] + "%", cx, y + 2 * step, cw,
                        () -> mod.set("gamma", next));
                button("Layout editor", cx, y + 3 * step, two, Theme.accent(), this::editor);
                button("Restore default layout", right, y + 3 * step, two, 0xFF8FA0B8, this::restoreLayout);
                pick("Pet", "pet", Pet.KINDS, cx, y + 4 * step, two);
                cycle("Pet side", mod.number("pet.side", 0) == 1 ? "Left" : "Right", right, y + 4 * step, two,
                        () -> mod.set("pet.side", mod.number("pet.side", 0) == 1 ? 0 : 1));
                pick("Hat (3D)", "hat", Cosmetics.HATS, cx, y + 5 * step, two);
                pick("Wings (3D)", "wings", Cosmetics.WINGS, right, y + 5 * step, two);
                toggle("Item card above hotbar", "itemcard", cx, y + 6 * step, two);
                toggle("Auto sprint", "sprint.auto", cx, y + 7 * step, two);
                toggle("Mob spawn marks", "spawns", right, y + 7 * step, two);
                slider("Pet size", mod.number("pet.size", 100), 50, 200, "%", Theme.accent(), right, y + 6 * step, two,
                        v -> mod.put("pet.size", v));
                break;
            }
            default:
                text("HUD, menus and animations by GuiSwitch.", cx + 4, y + 8, 1, WHITE);
                text("Developer: Renewww", cx + 4, y + 30, 1.4f, Theme.accent());
                text("M: open this menu", cx + 4, y + 60, 1, WHITE);
                text("] : quick menu", cx + 4, y + 74, 1, WHITE);
                text("Right Shift: show / hide HUD", cx + 4, y + 88, 1, WHITE);
                text("J: world map   N: random blocks   B: LiteMiner   V: stopwatch", cx + 4, y + 102, 1, WHITE);
                text("Keys can be changed in Options > Controls.", cx + 4, y + 122, 1, GREY);
                text("Settings are saved automatically.", cx + 4, y + 134, 1, GREY);
                break;
        }
    }

    private void minePage(int cx, int right, int two, int cw, int y) {
        toggle("LiteMiner (B key)", "mine.on", cx, y, (cw - 6) / 2);
        cycle("B key", LiteMiner.holdMode() ? "Hold to mine" : "On / off", right, y, two,
                () -> {
                    mod.flip("mine.hold");
                    mod.save();
                });
        text("Shape (hold B and scroll to switch)", cx + 4, y + 33, 1, GREY);
        int count = LiteMiner.SHAPES.length, w = (cw - 6 * (count - 1)) / count, chosen = LiteMiner.shape();
        for (int i = 0; i < count; i++) {
            int n = i, x = cx + i * (w + 6), top = y + 44;
            boolean on = i == chosen;
            Ui.smooth(ctx, x, top, w, 54, 9, a(on ? Ui.mix(CARD, Theme.accent(), 0.35f) : over(x, top, w, 54) ? HOVER : CARD));
            if (on) Ui.smooth(ctx, x + 10, top + 51, w - 20, 2, 1, a(Theme.accent()));
            for (int r = 0; r < 7; r++) {
                for (int c = 0; c < 7; c++) {
                    if (LiteMiner.ART[i][r].charAt(c) != '#') continue;
                    int px = x + w / 2 - 14 + c * 4, py = top + 6 + r * 4;
                    ctx.method_25294(px, py, px + 3, py + 3, a(on ? Theme.accent() : GREY));
                }
            }
            String name = fit(LiteMiner.SHAPES[i], w - 4);
            text(name, x + (w - font.method_1727(name)) / 2f, top + 39, 1, on ? WHITE : 0xFFB9C0CE);
            hit(x, top, w, 54, () -> mod.set("mine.shape", n));
        }
        text(chosen == Vein.AREA ? "3x3 breaks one layer: 9 blocks" : "Max blocks", cx + 4, y + 106, 1, GREY);
        int sw = (cw - 6 * (LiteMiner.SIZES.length - 1)) / LiteMiner.SIZES.length, now = LiteMiner.size();
        for (int i = 0; i < LiteMiner.SIZES.length; i++) {
            int n = LiteMiner.SIZES[i];
            button(Integer.toString(n), cx + i * (sw + 6), y + 117, sw, n == now ? Theme.accent() : 0xFF56627A,
                    () -> mod.set("mine.max", n));
        }
        toggle("Uses hunger", "mine.hunger", cx, y + 151, two);
        toggle("Outline preview", "mine.outline", right, y + 151, two);
        int color = Math.floorMod(mod.number("mine.color", 0), LiteMiner.COLORS.length);
        text("Outline color: " + LiteMiner.COLORS[color], cx + 4, y + 184, 1, GREY);
        int dots = LiteMiner.COLORS.length, dw = (cw - 5 * (dots - 1)) / dots;
        long ms = System.currentTimeMillis();
        for (int i = 0; i < dots; i++) {
            int n = i, x = cx + i * (dw + 5), top = y + 195;
            Ui.smooth(ctx, x, top, dw, 18, 7, a(i == color ? WHITE : CARD));
            Ui.smooth(ctx, x + 2, top + 2, dw - 4, 14, 5, a(0xFF000000 | LiteMiner.color(i, ms)));
            if (i == 0) text("T", x + dw / 2f - 2, top + 5, 1, ink(Theme.accent()));
            if (i == dots - 1) text("R", x + dw / 2f - 2, top + 5, 1, 0xFF101216);
            hit(x, top, dw, 18, () -> mod.set("mine.color", n));
        }
        text("Own world only. Chests and liquids are skipped.", cx + 4, y + 222, 1, GREY);
        text("Stops before the tool breaks.", cx + 4, y + 244, 1, GREY);
    }

    private void mapPage(int cx, int right, int two, int cw, int y) {
        toggle("Minimap", "minimap", cx, y, two);
        toggle("Rotate with view", "map.rotate", right, y, two);
        toggle("Square shape", "map.square", cx, y + 31, two);
        toggle("Coordinates", "map.coords", right, y + 31, two);
        toggle("Mobs and players", "map.entities", cx, y + 62, two);
        toggle("Waypoints", "map.waypoints", right, y + 62, two);
        text("Size", cx + 4, y + 97, 1, GREY);
        segments(Maps.SIZE_NAMES, Math.floorMod(mod.number("map.size", 1), Maps.SIZE_NAMES.length), cx, y + 108, cw, n -> mod.set("map.size", n));
        text("Zoom", cx + 4, y + 140, 1, GREY);
        segments(Maps.ZOOM_NAMES, Math.floorMod(mod.number("map.zoom", 1), Maps.ZOOM_NAMES.length), cx, y + 151, cw, n -> mod.set("map.zoom", n));
        int cave = Math.floorMod(mod.number("map.cave", 0), Maps.CAVE_NAMES.length);
        button("Cave map: " + Maps.CAVE_NAMES[cave], cx, y + 182, cw, 0xFF56627A,
                () -> mod.set("map.cave", (cave + 1) % Maps.CAVE_NAMES.length));
        button("Open world map (J)", cx, y + 212, two, Theme.accent(),
                () -> class_310.method_1551().method_1507(new MapScreen(mod)));
        button("Add waypoint here", right, y + 212, two, Theme.accent(), () -> mod.waypoints.addHere());
        text("The map remembers places you have been.", cx + 4, y + 244, 1, GREY);
    }

    static final String[] HUD_TABS = { "Basics", "Status", "World", "Info", "Look", "Themes" };
    static final String[][] HUD_GROUPS = {
        { "fps", "coords", "compass", "island", "armor", "mainhand", "offhand", "itemname", "cooldown", "arrows" },
        { "health", "hunger", "saturation", "xp", "effects", "speed", "keys", "keyboard", "cps", "ping" },
        { "day", "time", "biome", "dimension", "weather", "chunk", "light", "portal", "target", "waypoint", "minimap" },
        { "realtime", "session", "ram", "count", "slots", "scanner", "info", "perf", "stats", "stopwatch" } };
    private static int hudTab;

    /** Deretan pilihan berbentuk pil di dalam satu jalur. */
    private void segments(String[] names, int chosen, int x, int y, int w, IntConsumer set) {
        float keep = alpha;
        Ui.smooth(ctx, x, y, w, 24, 12, a(SIDE));
        int each = (w - 4) / names.length;
        for (int i = 0; i < names.length; i++) {
            int n = i, sx = x + 2 + i * each;
            boolean on = i == chosen;
            if (on) Ui.smooth(ctx, sx, y + 2, each, 20, 10, a(Theme.accent()));
            else if (over(sx, y + 2, each, 20)) Ui.smooth(ctx, sx, y + 2, each, 20, 10, a(HOVER));
            String s = fit(names[i], each - 4);
            text(s, sx + (each - font.method_1727(s)) / 2f, y + 8, 1, on ? ink(Theme.accent()) : 0xFFB9C0CE);
            hit(sx, y, each, 24, () -> {
                set.accept(n);
                pageAt = System.nanoTime();
                for (int k = 0; k < knob.length; k++) knob[k] = -1;
            });
        }
        alpha = keep;
    }

    private void hudPage(int cx, int right, int two, int cw, int y) {
        segments(HUD_TABS, hudTab, cx, y, cw, n -> hudTab = n);
        y += 32;
        if (hudTab < HUD_GROUPS.length) {
            List<String> keys = Arrays.asList(GuiSwitch.KEYS);
            rh = 30;
            String[] group = HUD_GROUPS[hudTab];
            for (int i = 0; i < group.length; i++) {
                toggle(GuiSwitch.NAMES[keys.indexOf(group[i])], group[i], i % 2 == 0 ? cx : right, y + (i / 2) * 36, two);
            }
            rh = 27;
            button("Layout editor", cx, y + 186, two, Theme.accent(), this::editor);
            button("Per element settings", right, y + 186, two, Theme.accent(),
                    () -> class_310.method_1551().method_1507(new Elements(mod)));
            return;
        }
        if (hudTab > HUD_GROUPS.length) {
            themesTab(cx, cw, y);
            return;
        }
        int type = GuiSwitch.type();
        int fifth = (cw - 24) / 5;
        text("HUD shape", cx + 4, y, 1, GREY);
        for (int i = GuiSwitch.CLEAR; i <= GuiSwitch.NEO; i++) {
            int n = i;
            button(GuiSwitch.TYPES[i], cx + (i - 1) * (fifth + 6), y + 11, fifth, i == type ? Theme.accent() : 0xFF56627A,
                    () -> Neo.choose(mod, n));
        }
        text("Ready layouts", cx + 4, y + 48, 1, GREY);
        int four = (cw - 18) / 4;
        for (int i = 0; i < GuiSwitch.LAYOUTS.length; i++) {
            int n = i;
            button(GuiSwitch.LAYOUTS[i], cx + i * (four + 6), y + 59, four, 0xFF8FA0B8, () -> mod.layout(n));
        }
        int bg = Math.floorMod(mod.number("hud.bg", 0), GuiSwitch.BACKGROUNDS.length);
        cycle("HUD background", GuiSwitch.BACKGROUNDS[bg], cx, y + 100, two,
                () -> mod.set("hud.bg", (bg + 1) % GuiSwitch.BACKGROUNDS.length));
        slider("HUD opacity", mod.number("hud.alpha", 100), 20, 100, "%", Theme.accent(), right, y + 100, two,
                v -> mod.put("hud.alpha", v));
    }

    private static final String[] THEME_TABS = { "Top line", "Custom theme" };
    private static int themeTab;

    /** Tab "Themes": pilih tema HUD, atur garis atas, dan warna tema Custom. */
    private void themesTab(int cx, int cw, int y) {
        int four = (cw - 18) / 4, now = HudStyle.global();
        rh = 22;
        for (int i = 0; i < HudStyle.THEMES.length; i++) {
            int n = i;
            button(HudStyle.THEMES[i], cx + (i % 4) * (four + 6), y + (i / 4) * 26, four,
                    i == now ? Theme.accent() : 0xFF56627A, () -> HudStyle.choose(mod, n));
        }
        segments(THEME_TABS, themeTab, cx, y + 56, cw, n -> themeTab = n);
        int two = (cw - 6) / 2, right = cx + two + 6;
        rh = 24;
        if (themeTab == 0) {
            toggle("Top accent line", "accentline", cx, y + 86, two);
            toggle("Use theme color", "accentline.theme", right, y + 86, two);
            slider("Thickness", mod.number("accentline.h", 2), 1, 4, "", Theme.accent(), cx, y + 114, cw,
                    v -> mod.put("accentline.h", v));
            rgb("Line ", "accentline.color", HudStyle.LINE_DEFAULT, cx, cw, y + 142);
        } else {
            rgb("Fill ", "hudc.fill", HudStyle.FILL_DEFAULT, cx, cw, y + 86);
            rgb("Border ", "hudc.bcolor", HudStyle.BORDER_DEFAULT, cx, cw, y + 114);
            slider("Opacity", mod.number("hudc.op", 70), 0, 100, "%", Theme.accent(), cx, y + 142, two,
                    v -> mod.put("hudc.op", v));
            toggle("Border", "hudc.border", right, y + 142, two);
        }
        rh = 27;
        // pratinjau memakai tema dan garis yang sedang dipilih
        preview(cx, y + 169, cw, 48);
        text("One theme per HUD: Per element settings", cx + 4, y + 222, 1, GREY);
    }

    private void rgb(String label, String key, int def, int cx, int cw, int y) {
        int three = (cw - 12) / 3, color = mod.number(key, def);
        int[] tone = { 0xFFFF6B6B, 0xFF6EE787, 0xFF6BA8FF };
        String[] channel = { "R", "G", "B" };
        for (int i = 0; i < 3; i++) {
            int shift = 16 - i * 8;
            slider(label + channel[i], color >> shift & 255, 0, 255, "", tone[i], cx + i * (three + 6), y, three, v -> {
                mod.put(key, mod.number(key, def) & ~(255 << shift) | v << shift);
                if (key.equals("accentline.color") && mod.on("accentline.theme")) mod.flip("accentline.theme");
            });
        }
    }

    private void skyPage(int cx, int cw, int y) {
        rh = 24;
        int three = (cw - 12) / 3, sky = Math.floorMod(mod.number("sky", 0), World.SKIES.length);
        text("Sky theme", cx + 4, y, 1, GREY);
        for (int i = 0; i < World.SKIES.length; i++) {
            float keep = alpha;
            int x = cx + (i % 3) * (three + 6), top = y + 11 + (i / 3) * 28, off = enter(), n = i;
            row(x + off, top, three, rh);
            if (i == sky) Ui.smooth(ctx, x + off, top + rh - 2, three, 2, 1, a(Theme.accent()));
            int[] c = World.COLORS[i];
            Ui.smooth(ctx, x + off + 6, top + 4, 16, 16, 5, a(0xFF000000 | (c == null ? 0x78A7FF : c[0])));
            ctx.method_25294(x + off + 8, top + 12, x + off + 20, top + 18, a(0xFF000000 | (c == null ? 0xC0D8FF : c[1])));
            text(fit(World.SKIES[i], three - 34), x + off + 28, top + 8, 1, i == sky ? Theme.accent() : WHITE);
            hit(x, top, three, rh, () -> mod.set("sky", n));
            alpha = keep;
        }
        choice("Clouds", "clouds", World.CLOUDS, 0, cx, cw, y + 98);
        choice("Dropped items", "drops", World.DROPS, 1, cx, cw, y + 140);
        text("Sky and clouds change the Overworld only.", cx + 4, y + 184, 1, GREY);
        text("Shader packs (Iris) can override them.", cx + 4, y + 196, 1, GREY);
    }

    private void searchBox(int x, int y, int w) {
        boolean on = query != null;
        Ui.smooth(ctx, x, y, w, 22, 6, a(on ? Ui.mix(CARD, Theme.accent(), 0.25f) : over(x, y, w, 22) ? HOVER : CARD));
        // kaca pembesar
        Ui.smooth(ctx, x + 6, y + 6, 8, 8, 4, a(on ? Theme.accent() : GREY));
        Ui.smooth(ctx, x + 8, y + 8, 4, 4, 2, a(CARD));
        for (int i = 0; i < 4; i++) ctx.method_25294(x + 12 + i, y + 12 + i, x + 14 + i, y + 14 + i, a(on ? Theme.accent() : GREY));
        if (w > 40) {
            String shown = !on ? w > 120 ? "Search settings" : "Search" : query + "_";
            while (font.method_1727(shown) > w - 28) shown = shown.substring(1);
            text(shown, x + 22, y + 7, 1, on ? WHITE : GREY);
        }
        hit(x, y, w, 22, () -> {
            if (query == null) {
                query = "";
                input = typing = null;
                pageAt = System.nanoTime();
            }
        });
    }

    /** Daftar semua pengaturan: nama, halaman, kunci sakelar (null kalau bukan sakelar), kata tambahan. */
    private static List<Object[]> index() {
        List<Object[]> out = new ArrayList<>();
        Object[][] fixed = {
            { "HUD enabled", 0, "hud" }, { "Dynamic Island", ISLAND, "island" }, { "UI animations", EFFECTS, "ui.anim" },
            { "Visual effects", EFFECTS, "ui.fx" }, { "Explosion effects (TNT, creeper)", EFFECTS, null, "ledakan tnt creeper blast" }, { "HUD glow and gradient", EFFECTS, "vfx.glow", "vfx shadow neon" }, { "Particles: hit and slot sparks", EFFECTS, "vfx.hit", "partikel" }, { "Crosshair hit pulse", EFFECTS, "vfx.cross" }, { "Health, hunger, XP bar trail", EFFECTS, "vfx.trail", "animasi" }, { "RGB block outline", EFFECTS, "blockrgb" },
            { "Remove dark backgrounds", EXTRAS, "nodark" }, { "Reset settings", 0, null },
            { "HUD type: transparent, dynamic, outline, text, neo", HUD, null },
            { "Pet: cat, dog, bird", EXTRAS, null, "kucing anjing burung companion" },
            { "Cosmetics: hat and wings", EXTRAS, null, "topi sayap kosmetik crown headphones" },
            { "Item card above hotbar", EXTRAS, "itemcard", "durability enchant" }, { "HUD layout preset", HUD, null },
            { "Cinematic mode", EFFECTS, null, "sinema hide hud" }, { "Cinema black bars", EFFECTS, "cine.bars" }, { "Cinema hide hand", EFFECTS, "cine.hand" }, { "Item cooldown HUD", HUD, "cooldown", "ender pearl shield jeda" }, { "Auto preset by dimension, combat, server, weather, time", AUTO, "auto.on", "otomatis" },
            { "Chat: show, hide, auto-hide, position", CHAT, "chat.show" }, { "Tab list: show, pin, opacity", CHAT, "tab.show" },
            { "Transitions: fade, slide, scale, easing", EFFECTS, null, "animasi durasi" }, { "Combat HUD", EFFECTS, "combat.on", "low health" },
            { "Menu background", EFFECTS, null, "latar" }, { "Damage HUD effect", EFFECTS, null, "damage hit" },
            { "Selected slot animation", EFFECTS, null, "hotbar" }, { "Hotbar spacing", EFFECTS, null, "slot" }, { "Per element settings", HUD, null, "toggle elemen" }, { "HUD themes: glass, solid, neon, gradient", HUD, null, "tema" }, { "HUD top accent line", HUD, "accentline", "garis warna atas" }, { "HUD opacity", HUD, null }, { "Opacity per HUD element", HUD, null, "transparan satu satu" }, { "HUD see-through or solid", HUD, null, "transparan transparent" }, { "Layout editor: move and resize", HUD, null, "drag position size" },
            { "Island size, opacity, duration", ISLAND, null }, { "Island position", ISLAND, null },
            { "Island shape: notch or floating", ISLAND, null, "poni" },
            { "Compact island when idle", ISLAND, "island.compact" }, { "Notification history", NOTIFICATIONS, null },
            { "Theme presets and saved themes", THEMES, null, "export import" }, { "Accent and menu color", COLORS, null, "rgb" },
            { "HUD text color", COLORS, null }, { "HUD corners and menu corners", COLORS, null, "round shape" },
            { "HUD background", COLORS, null }, { "Theme color on HUD", COLORS, "hud.themed" }, { "Menu opacity", COLORS, null },
            { "Custom crosshair", CROSSHAIR, "cross.on" }, { "Dynamic crosshair", CROSSHAIR, "cross.dynamic" },
            { "Interface sounds and volume", SOUND, "sound.on" }, { "Profiles", PROFILES, null, "save load" },
            { "Statistics", STATS, null }, { "Screen and inventory animation", EFFECTS, "anim.screen" },
            { "Menu button animation", EFFECTS, "anim.button" }, { "HUD popup animation", EFFECTS, "anim.popup" },
            { "Gliding block outline", EFFECTS, "anim.block" }, { "Animation speed and intensity", EFFECTS, null },
            { "Random block placing", EXTRAS, "random" }, { "Gamma (brightness)", EXTRAS, null, "bright dark fullbright" },
            { "World Scanner", SCANNER, "scanner.on", "radar" }, { "Mob approaching alert", SCANNER, "note.mob" },
            { "Village nearby alert", SCANNER, "note.village" }, { "Damage indicator", DAMAGE, "damage.on" },
            { "Damage screen effect", DAMAGE, "damage.screen" }, { "Attacker direction", DAMAGE, "damage.direction" },
            { "Damage numbers", DAMAGE, "damage.numbers" }, { "Damage you deal and mob HP", DAMAGE, "damage.dealt" },
            { "Sky theme", SKY, null, "sunset sakura aurora galaxy" }, { "Clouds: cirrus, puffy, hearts", SKY, null, "awan" },
            { "Dropped items 3D", SKY, null, "drop physics" }, { "Add waypoint", WAYPOINTS, null, "coordinates marker location compass" },
            { "Waypoint markers on screen", WAYPOINTS, "wp.markers" }, { "Waypoint light beam", WAYPOINTS, "wp.beam" },
            { "Waypoints on compass", WAYPOINTS, "wp.compass" }, { "Save death point", WAYPOINTS, "wp.death" },
            { "LiteMiner", MINE, "mine.on", "vein veinmine tambang ore tree" },
            { "LiteMiner shape", MINE, null, "tunnel 3x3 stairs shapeless vein hold scroll" },
            { "LiteMiner outline preview", MINE, "mine.outline" }, { "LiteMiner hunger cost", MINE, "mine.hunger" },
            { "Menu style", 0, null, "sidebar tabs folders rail layout" }, { "Favorite pages", 0, null, "star pin" },
            { "Auto sprint", EXTRAS, "sprint.auto", "lari run" }, { "Mob spawn marks", EXTRAS, "spawns", "light overlay cahaya gelap" },
            { "Bedtime and inventory full alerts", ISLAND, null, "tidur sleep penuh" },
            { "Minimap", MAP, "minimap", "peta map radar" }, { "World map", MAP, null, "peta besar" },
            { "Minimap rotate, shape, size, zoom", MAP, null, "putar bulat kotak" }, { "Minimap mobs and players", MAP, "map.entities" }, { "Map mob heads and names", MAP, null, "kepala wajah nama mob" }, { "Cave map", MAP, null, "goa underground" },
            { "LiteMiner outline color", MINE, null, "warna rainbow" },
            { "Keys and about", ABOUT, null, "credit version" } };
        for (Object[] f : fixed) out.add(f);
        for (int i = 0; i < GuiSwitch.KEYS.length; i++) {
            if (!GuiSwitch.KEYS[i].equals("island") && !GuiSwitch.KEYS[i].equals("minimap")) out.add(new Object[] { "Show " + GuiSwitch.NAMES[i], HUD, GuiSwitch.KEYS[i], "hud" });
        }
        for (int i = 0; i < Island.TYPES.length; i++) {
            out.add(new Object[] { "Notify: " + Island.TYPE_NAMES[i], ISLAND, "note." + Island.TYPES[i], "notification" });
        }
        return out;
    }

    static List<Object[]> search(String text) {
        List<Object[]> out = new ArrayList<>();
        String[] words = text.toLowerCase(Locale.ROOT).trim().split("\\s+");
        for (Object[] e : index()) {
            String all = (e[0] + " " + PAGES[(Integer) e[1]] + " " + (e.length > 3 ? e[3] : "")).toLowerCase(Locale.ROOT);
            boolean match = true;
            for (String w : words) match &= all.contains(w);
            if (match) out.add(e);
        }
        // nama yang cocok didahulukan
        out.sort(Comparator.comparingInt(e -> e[0].toString().toLowerCase(Locale.ROOT).contains(words[0]) ? 0 : 1));
        return out;
    }

    private void searchPage(int cx, int cw, int y) {
        rh = 25;
        if (query.trim().isEmpty()) {
            text("Type with the keyboard, or tap a word:", cx + 4, y + 4, 1, GREY);
            String[] words = { "sky", "waypoint", "crosshair", "island", "corner", "damage", "sound", "color", "animation" };
            int three = (cw - 12) / 3;
            for (int i = 0; i < words.length; i++) {
                String w = words[i];
                button(w, cx + (i % 3) * (three + 6), y + 18 + (i / 3) * 29, three, 0xFF56627A, () -> query = w);
            }
            button("Close search", cx, y + 110, cw, Theme.accent(), () -> query = null);
            return;
        }
        List<Object[]> found = search(query);
        for (int i = 0; i < found.size() && i < 7; i++) {
            Object[] e = found.get(i);
            int top = y + i * 28, page = (Integer) e[1];
            String key = (String) e[2];
            float keep = alpha;
            int off = enter();
            row(cx + off, top, cw, rh);
            int end = cx + off + cw - (key == null ? 10 : 38);
            text(fit((String) e[0], cw - 150), cx + off + 8, top + 9, 1, WHITE);
            text(PAGES[page], end - font.method_1727(PAGES[page]), top + 9, 1, GREY);
            if (key != null) {
                boolean on = mod.on(key);
                Ui.smooth(ctx, cx + off + cw - 30, top + 6, 22, 12, 6, a(on ? Theme.accent() : OFF));
                Ui.smooth(ctx, cx + off + cw - (on ? 18 : 28), top + 8, 8, 8, 4, a(WHITE));
                hit(cx + cw - 36, top, 36, rh, () -> {
                    mod.flip(key);
                    mod.save();
                });
            }
            hit(cx, top, cw, rh, () -> select(page));
            alpha = keep;
        }
        String more = found.isEmpty() ? "Nothing found" : found.size() > 7 ? (found.size() - 7) + " more, keep typing" : "";
        text(more, cx + 4, y + 200, 1, GREY);
        button("Erase", cx, y + 214, (cw - 6) / 2, 0xFF8FA0B8, () -> query = "");
        button("Close search", cx + (cw - 6) / 2 + 6, y + 214, (cw - 6) / 2, Theme.accent(), () -> query = null);
    }

    private void effectsPage(int cx, int right, int two, int cw, int y, int step) {
        String[] tabs = { "General", "Motion", "Combat HUD", "Background", "Hotbar", "Visual FX" };
        int four = (cw - 20) / 6;
        rh = 20;
        for (int i = 0; i < tabs.length; i++) {
            int n = i;
            button(tabs[i], cx + i * (four + 4), y - 4, four, i == tab ? Theme.accent() : 0xFF56627A, () -> tab = n);
        }
        rh = 27;
        y += 24;
        if (tab == 5) {
            visualTab(cx, right, two, y);
        } else if (tab == 1) {
            choice("Effect", "fx.style", Motion.STYLES, 0, cx, cw, y);
            choice("Easing", "fx.ease", Motion.EASINGS, 0, cx, cw, y + 48);
            int now = mod.number("fx.time", 300);
            text("Duration", cx + 4, y + 96, 1, GREY);
            int w = (cw - 6 * (Motion.TIMES.length - 1)) / Motion.TIMES.length;
            for (int i = 0; i < Motion.TIMES.length; i++) {
                int ms = Motion.TIMES[i];
                button(ms + " ms", cx + i * (w + 6), y + 107, w, ms == now ? Theme.accent() : 0xFF56627A,
                        () -> mod.set("fx.time", ms));
            }
            text("Used when a HUD element appears or hides.", cx + 4, y + 148, 1, GREY);
            text("Needs \"HUD popups and effects\" on. Island keeps its own animation.", cx + 4, y + 160, 1, GREY);
            cycle("Menu open and close", Vfx.MENU[menuMove()], cx, y + 176, cw,
                    () -> mod.set("menu.anim", (menuMove() + 1) % Vfx.MENU.length));
        } else if (tab == 2) {
            toggle("Combat HUD", "combat.on", cx, y, cw);
            number("Low health", "combat.hp", new int[] { 0, 2, 3, 4, 5 }, 3, " hearts", cx, y + step, two);
            number("Stay after safe", "combat.hold", Auto.HOLDS, 5, "s", right, y + step, two);
            button("Choose combat elements", cx, y + 2 * step, cw, Theme.accent(),
                    () -> class_310.method_1551().method_1507(new Elements(mod)));
            text("Elements set to \"Combat\" show only while you fight, take damage", cx + 4, y + 3 * step + 6, 1, GREY);
            text("or have low health, then hide again. Default: health, armor,", cx + 4, y + 3 * step + 18, 1, GREY);
            text("held items, effects and cooldowns.", cx + 4, y + 3 * step + 30, 1, GREY);
        } else if (tab == 4) {
            choice("Damage effect", "dmg.fx", DamageFx.STYLES, 0, cx, cw, y);
            number("Strength", "dmg.power", new int[] { 50, 100, 150 }, 100, "%", cx, y + 42, two);
            button("Test damage effect", right, y + 42, two, Theme.accent(),
                    () -> DamageFx.hit(1, System.currentTimeMillis()));
            choice("Selected slot animation", "bar.anim", Hotbar.ANIMS, 0, cx, cw, y + 76);
            slider("Hotbar spacing", Hotbar.gap(), 0, 6, " px", Theme.accent(), cx, y + 122, cw, v -> mod.put("bar.gap", v));
            text("Animation Off and spacing 0 keeps the vanilla hotbar untouched.", cx + 4, y + 154, 1, GREY);
            text("Touch launchers may tap the wrong slot when spacing is above 0.", cx + 4, y + 166, 1, GREY);
        } else if (tab == 3) {
            choice("Background behind GuiSwitch menus", "menu.bg", Backdrop.NAMES, 0, cx, cw, y);
            text("Aurora, Stars and Grid move. Dim or Off is lightest for slow phones.", cx + 4, y + 48, 1, GREY);
        } else {
            String[] speeds = { "Relaxed", "Normal", "Fast" };
            int s = Math.floorMod(mod.number("speed", 1), 3);
            toggle("UI animations (all)", "ui.anim", cx, y, two);
            toggle("Visual effects (shine, rings)", "ui.fx", right, y, two);
            toggle("Screen and inventory open", "anim.screen", cx, y + step, two);
            toggle("Menu buttons and lists", "anim.button", right, y + step, two);
            toggle("HUD popups and effects", "anim.popup", cx, y + 2 * step, cw);
            toggle("Gliding block outline", "anim.block", cx, y + 3 * step, two);
            toggle("RGB block outline", "blockrgb", right, y + 3 * step, two);
            cycle("Animation speed", speeds[s], cx, y + 4 * step, two, () -> mod.set("speed", (s + 1) % 3));
            slider("Intensity", mod.number("intensity", 100), 0, 200, "%", Theme.accent(), right, y + 4 * step, two,
                    v -> mod.put("intensity", v));
            toggle("Cinema: black bars", "cine.bars", cx, y + 5 * step, two);
            toggle("Cinema: hide hand", "cine.hand", right, y + 5 * step, two);
        }
    }

    private int menuMove() {
        return Math.floorMod(mod.number("menu.anim", 0), Vfx.MENU.length);
    }

    private void visualTab(int cx, int right, int two, int y) {
        int step = 26;
        rh = 22;
        int now = Vfx.current();
        cycle("Preset", now < 0 ? "Custom" : Vfx.PRESETS[now], cx, y, two, () -> Vfx.preset((Vfx.current() + 1) % Vfx.PRESETS.length));
        int half = (two - 6) / 2;
        button("Save mine", right, y, half, Theme.accent(), Vfx::saveMine);
        button("Load mine", right + half + 6, y, half, mod.text("saved.vfx") == null ? 0x8056627A : 0xFF56627A, Vfx::loadMine);
        toggle("HUD glow", "vfx.glow", cx, y + step, two);
        toggle("Gradient edge", "vfx.grad", right, y + step, two);
        toggle("Soft shadow", "vfx.shadow", cx, y + 2 * step, two);
        toggle("Bar trail", "vfx.trail", right, y + 2 * step, two);
        toggle("Crosshair hit pulse", "vfx.cross", cx, y + 3 * step, two);
        toggle("Hit sparks", "vfx.hit", right, y + 3 * step, two);
        toggle("Slot sparks", "vfx.spark", cx, y + 4 * step, two);
        toggle("Profile sweep", "vfx.sweep", right, y + 4 * step, two);
        int color = Math.floorMod(mod.number("vfx.colors", 0), Vfx.COLOR_NAMES.length);
        cycle("Colors", Vfx.COLOR_NAMES[color], cx, y + 5 * step, two, () -> mod.set("vfx.colors", (color + 1) % Vfx.COLOR_NAMES.length));
        number("Effect length", "vfx.time", Vfx.TIMES, 500, " ms", right, y + 5 * step, two);
        slider("Strength", mod.number("vfx.power", 100), 0, 200, "%", Theme.accent(), cx, y + 6 * step, two,
                v -> mod.put("vfx.power", v));
        button("Per element on/off", right, y + 6 * step, two, Theme.accent(),
                () -> class_310.method_1551().method_1507(new Elements(mod)));
        int blast = Blast.style(), half2 = (two - 6) / 2;
        cycle("Explosion FX", Blast.STYLES[blast], cx, y + 7 * step, two, () -> mod.set("blast.style", (blast + 1) % Blast.STYLES.length));
        button(mod.on("blast.flash") ? "Flash: On" : "Flash: Off", right, y + 7 * step, half2, 0xFF56627A, () -> {
            mod.flip("blast.flash");
            mod.save();
        });
        button("Test blast", right + half2 + 6, y + 7 * step, half2, Theme.accent(), () -> {
            class_310.method_1551().method_1507(null);
            Blast.test();
        });
    }

    private void autoPage(int cx, int right, int two, int cw, int y) {
        rh = 18;
        class_310 mc = class_310.method_1551();
        toggle("Auto preset", "auto.on", cx, y, two);
        toggle("Notify on Island", "auto.notify", right, y, two);
        int three = (cw - 12) / 3;
        number("Delay", "auto.delay", Auto.DELAYS, 2, "s", cx, y + 23, three);
        number("Cooldown", "auto.cooldown", Auto.COOLDOWNS, 5, "s", cx + three + 6, y + 23, three);
        number("Combat", "auto.hold", Auto.HOLDS, 5, "s", cx + 2 * (three + 6), y + 23, three);
        boolean world = mc.field_1724 != null;
        int per = 9, pages = (Auto.IDS.length + per - 1) / per;
        rules = Math.floorMod(rules, pages);
        for (int r = 0; r < per && rules * per + r < Auto.IDS.length; r++) {
            int i = rules * per + r;
            String id = Auto.IDS[i];
            int top = y + 46 + r * 19;
            toggle(Auto.NAMES[i], "auto.e." + id, cx, top, cw - 112);
            String target = world || !id.equals("here") ? mod.auto.target(id, mc) : "";
            button(fit(Auto.label(target), 100), cx + cw - 106, top, 106,
                    target.isEmpty() ? 0xFF56627A : Theme.accent(), () -> {
                        if (world || !id.equals("here")) mod.auto.cycle(id, mc);
                    });
        }
        button("More conditions " + (rules + 1) + "/" + pages, cx, y + 221, two, 0xFF8FA0B8, () -> rules++);
        button("Save my HUD as a profile", right, y + 221, two, Theme.accent(),
                () -> mod.saveProfile(Profiles.unused("Profile", Profiles.list())));
        String now = mod.auto.current.isEmpty() ? "your own HUD" : Auto.label(mod.auto.current) + " (" + mod.auto.reason + ")";
        text(fit("Top rule wins. Now: " + now, cw - 8), cx + 4, y + 246, 1, GREY);
    }

    private void chatPage(int cx, int right, int two, int cw, int y) {
        rh = 22;
        toggle("Show chat (H)", "chat.show", cx, y, two);
        toggle("Show tab list", "tab.show", right, y, two);
        number("Auto-hide chat", "chat.autohide", ChatTab.HIDE, 0, "s", cx, y + 25, two);
        button(ChatTab.pinned() ? "Tab list pinned (U)" : "Pin tab list (U)", right, y + 25, two,
                ChatTab.pinned() ? Theme.accent() : 0xFF56627A, ChatTab::toggleTab);
        String[] labels = { "Chat text", "Chat background", "Tab text", "Tab background" };
        String[] keys = { "chat.text", "chat.bg", "tab.text", "tab.bg" };
        for (int i = 0; i < 4; i++) {
            String key = keys[i];
            slider(labels[i], mod.number(key, 100), i % 2 == 0 ? 20 : 0, 100, "%", Theme.accent(),
                    i < 2 ? cx : right, y + 52 + i % 2 * 28, two, v -> mod.put(key, v));
        }
        button("Move chat (drag)", cx, y + 112, two, Theme.accent(), () -> {
            mod.save();
            class_310.method_1551().method_1507(new ChatPlace(mod));
        });
        button("Reset chat and tab", right, y + 112, two, 0xFF8FA0B8, () -> {
            for (String k : new String[] { "chat.text", "chat.bg", "tab.text", "tab.bg", "chat.x", "chat.y",
                    "chat.autohide", "chat.show", "tab.show" }) mod.remove(k);
            mod.save();
        });
        text("Tab list follows vanilla: it shows on servers, or when a", cx + 4, y + 140, 1, GREY);
        text("scoreboard is set. It does not show alone in your own world.", cx + 4, y + 152, 1, GREY);
    }

    /** Sakelar berputar untuk daftar angka; 0 ditulis "Off". */
    private void number(String label, String key, int[] values, int def, String unit, int x, int y, int w) {
        int now = mod.number(key, def), at = 0;
        for (int i = 0; i < values.length; i++) if (values[i] == now) at = i;
        int next = values[(at + 1) % values.length];
        cycle(label, now == 0 ? "Off" : now + unit, x, y, w, () -> mod.set(key, next));
    }

    private void waypointPage(int cx, int right, int two, int cw, int y) {
        rh = 22;
        Waypoints points = mod.waypoints;
        button("Add here", cx, y, two, Theme.accent(), points::addHere);
        button("Add by coordinates", right, y, two, Theme.accent(), () -> {
            input = "";
            renaming = null;
        });
        toggle("On-screen markers", "wp.markers", cx, y + 25, two);
        toggle("Light beam", "wp.beam", right, y + 25, two);
        toggle("Marks on compass", "wp.compass", cx, y + 50, two);
        toggle("Save death point", "wp.death", right, y + 50, two);
        if (input != null) {
            Ui.smooth(ctx, cx, y + 76, cw - 116, 22, 6, a(Ui.mix(CARD, Theme.accent(), 0.25f)));
            String shown = input + "_";
            while (font.method_1727(shown) > cw - 130) shown = shown.substring(1);
            text(shown, cx + 8, y + 83, 1, WHITE);
            button("Save", cx + cw - 110, y + 76, 52, 0xFF6EE7B7, this::finishInput);
            button("Cancel", cx + cw - 54, y + 76, 54, 0xFF8FA0B8, () -> input = null);
            text(renaming != null ? "Type a new name" : "Type: x z   or   x y z   or   Base 100 64 -200", cx + 4, y + 102, 1, GREY);
        } else {
            text("Waypoints are kept separately for each world.", cx + 4, y + 82, 1, GREY);
        }
        List<Waypoints.Point> all = points.all();
        Waypoints.Point target = points.target();
        class_310 mc = class_310.method_1551();
        int rows = 5, pages = Math.max(1, (all.size() + rows - 1) / rows);
        sheet = Math.max(0, Math.min(sheet, pages - 1));
        for (int i = 0; i < rows && sheet * rows + i < all.size(); i++) {
            Waypoints.Point w = all.get(sheet * rows + i);
            int top = y + 113 + i * 25;
            float keep = alpha;
            int off = enter();
            row(cx + off, top, cw, rh);
            Ui.smooth(ctx, cx + off + 6, top + 7, 8, 8, 4, a(Waypoints.tint(w)));
            boolean tracked = target != null && target.name.equals(w.name);
            String where = w.x + " " + w.y + " " + w.z;
            if (mc.field_1724 != null && mc.field_1687 != null) {
                where = w.dim.equals(Waypoints.dimension(mc)) ? Waypoints.distance(w, mc.field_1724) + " m "
                        + Waypoints.bearing(w, mc.field_1724) + "  " + where : Island.pretty(w.dim);
            }
            int room = cw - 174;
            String name = fit(w.name, room / 2);
            text(name, cx + off + 18, top + 7, 1, tracked ? Waypoints.tint(w) : WHITE);
            text(fit(where, room - font.method_1727(name) - 6), cx + off + 24 + font.method_1727(name), top + 7, 1, GREY);
            alpha = keep;
            button(tracked ? "Untrack" : "Track", cx + cw - 148, top, 50, tracked ? Theme.accent() : 0xFF56627A,
                    () -> points.track(tracked ? null : w.name));
            button("Rename", cx + cw - 96, top, 48, 0xFF8FA0B8, () -> {
                renaming = w.name;
                input = w.name;
            });
            button("Delete", cx + cw - 46, top, 46, 0xFFFF6B6B, () -> points.delete(w.name));
        }
        if (all.isEmpty()) text("No waypoints in this world yet.", cx + 4, y + 120, 1, GREY);
        if (pages > 1) button("Page " + (sheet + 1) + "/" + pages, cx, y + 240, cw, 0xFF8FA0B8, () -> sheet = (sheet + 1) % pages);
    }

    private void finishInput() {
        if (input == null) return;
        boolean done = renaming != null ? mod.waypoints.rename(renaming, input) : mod.waypoints.addTyped(input);
        if (done) input = renaming = null;
    }

    /** Pilihan bernomor yang berputar; bawaannya pilihan kedua. */
    private void pick(String label, String key, String[] names, int x, int y, int w) {
        int now = Math.floorMod(mod.number(key, 1), names.length);
        cycle(label, names[now], x, y, w, () -> mod.set(key, (now + 1) % names.length));
    }

    /** Judul lalu deretan tombol; yang terpilih berwarna aksen. */
    private void choice(String label, String key, String[] names, int def, int cx, int cw, int y) {
        text(label, cx + 4, y, 1, GREY);
        int w = (cw - 6 * (names.length - 1)) / names.length, now = Math.floorMod(mod.number(key, def), names.length);
        for (int i = 0; i < names.length; i++) {
            int n = i;
            button(names[i], cx + i * (w + 6), y + 11, w, i == now ? Theme.accent() : 0xFF56627A, () -> mod.set(key, n));
        }
    }

    private void scannerPage(int cx, int right, int two, int cw, int y) {
        rh = 22;
        Scanner s = mod.scanner;
        toggle("World Scanner", "scanner.on", cx, y, two);
        toggle("Show box on HUD", "scanner", right, y, two);
        toggle("Mob approaching alert", "note.mob", cx, y + 25, two);
        toggle("Village nearby alert", "note.village", right, y + 25, two);
        slider("Alert range", s.range(), 4, 32, "m", Theme.accent(), cx, y + 50, two, v -> mod.put("scanner.range", v));
        toggle("Include players", "scanner.players", right, y + 50, two);
        String[] name = { "Hostile", "Animals", "Villagers", "Items" };
        int[] value = { s.hostile, s.animals, s.villagers, s.items };
        int four = (cw - 18) / 4;
        for (int i = 0; i < 4; i++) {
            int x = cx + i * (four + 6);
            Ui.smooth(ctx, x, y + 78, four, 34, 6, a(CARD));
            text(name[i], x + 8, y + 83, 1, GREY);
            text(Integer.toString(value[i]), x + 8, y + 95, 1.5f, i == 0 && value[i] > 0 ? 0xFFFF7A6B : WHITE);
        }
        String info = (s.light < 0 ? "" : "Block light " + s.light + (s.light == 0 ? " (mobs can spawn)" : "") + "    ")
                + (s.lava >= 0 ? "Lava " + s.lava + " m away!" : "No lava close by");
        text(fit(info, cw - 8), cx + 4, y + 118, 1, s.lava >= 0 ? 0xFFFF7A6B : GREY);
        if (s.nearest.isEmpty()) text("Nothing detected within " + Scanner.RADIUS + " m.", cx + 4, y + 134, 1, GREY);
        for (int i = 0; i < 6 && i < s.nearest.size(); i++) {
            Scanner.Found f = s.nearest.get(i);
            int top = y + 131 + i * 17;
            Ui.smooth(ctx, cx, top, cw, 15, 4, a(CARD));
            Ui.smooth(ctx, cx + 5, top + 5, 5, 5, 2, a(f.hostile ? 0xFFFF6B6B : 0xFF6EE787));
            text(fit(f.name + (f.count > 1 ? "  x" + f.count : ""), cw - 90), cx + 16, top + 4, 1, WHITE);
            String where = f.distance + " m " + f.direction;
            text(where, cx + cw - font.method_1727(where) - 8, top + 4, 1, GREY);
        }
        text("Only what your game already sees. Some servers forbid radars.", cx + 4, y + 238, 1, GREY);
    }

    private void damagePage(int cx, int right, int two, int cw, int y) {
        rh = 24;
        toggle("Damage indicator", "damage.on", cx, y, cw);
        toggle("Screen edge effect", "damage.screen", cx, y + 28, two);
        toggle("Attacker direction", "damage.direction", right, y + 28, two);
        toggle("Damage numbers", "damage.numbers", cx, y + 56, two);
        toggle("Damage you deal + mob HP", "damage.dealt", right, y + 56, two);
        text("Colors by type", cx + 4, y + 90, 1, GREY);
        int three = (cw - 12) / 3;
        Damage.Kind[] kinds = Damage.Kind.values();
        for (int i = 0; i < kinds.length; i++) {
            int x = cx + (i % 3) * (three + 6), top = y + 103 + (i / 3) * 25;
            Ui.smooth(ctx, x, top, three, 21, 5, a(CARD));
            Ui.smooth(ctx, x + 7, top + 6, 9, 9, 4, a(0xFF000000 | kinds[i].color));
            text(kinds[i].label, x + 22, top + 7, 1, WHITE);
        }
    }

    // ---------- notifikasi, crosshair, suara, profil, statistik ----------

    private void notifications(int cx, int cw, int y) {
        int three = (cw - 12) / 3;
        List<Island.Entry> list = new ArrayList<>();
        for (Island.Entry e : Island.HISTORY) if (filter < 0 || e.type == filter) list.add(e);
        int rows = 7, pages = Math.max(1, (list.size() + rows - 1) / rows);
        sheet = Math.max(0, Math.min(sheet, pages - 1));
        rh = 22;
        cycle("Show", filter < 0 ? "All" : Island.TYPE_NAMES[filter], cx, y, three, () -> {
            filter = filter + 1 >= Island.TYPES.length ? -1 : filter + 1;
            sheet = 0;
        });
        button("Clear all", cx + three + 6, y, three, 0xFFFF6B6B, Island.HISTORY::clear);
        button("Settings", cx + 2 * (three + 6), y, three, Theme.accent(), () -> select(ISLAND));
        if (list.isEmpty()) {
            text("No notifications yet. They appear here while you play.", cx + 4, y + 40, 1, GREY);
            return;
        }
        for (int i = 0; i < rows && sheet * rows + i < list.size(); i++) {
            Island.Entry e = list.get(sheet * rows + i);
            int top = y + 26 + i * 29;
            float keep = alpha;
            int off = enter();
            row(cx + off, top, cw, 27);
            Island.icon(ctx, e.type, cx + off + 6, top + 6, a(e.color));
            String time = String.format(java.util.Locale.ROOT, "%tR", e.at);
            text(fit(e.text, cw - 80), cx + off + 30, top + 5, 1, WHITE);
            text(fit(Island.TYPE_NAMES[e.type] + "  -  " + e.sub, cw - 80), cx + off + 30, top + 16, 1, e.color);
            text(time, cx + off + cw - font.method_1727(time) - 8, top + 10, 1, GREY);
            alpha = keep;
        }
        if (pages > 1) {
            button("< Newer", cx, y + 231, three, 0xFF8FA0B8, () -> sheet--);
            text((sheet + 1) + " / " + pages, cx + cw / 2f - 12, y + 238, 1, GREY);
            button("Older >", cx + 2 * (three + 6), y + 231, three, 0xFF8FA0B8, () -> sheet++);
        }
    }

    private void crosshair(int cx, int right, int two, int cw, int y) {
        rh = 22;
        toggle("Custom crosshair", "cross.on", cx, y, two);
        toggle("Dynamic (move / attack)", "cross.dynamic", right, y, two);
        int shape = Math.floorMod(Crosshair.get(0), Crosshair.SHAPES.length);
        cycle("Shape", Crosshair.SHAPES[shape], cx, y + 25, two, () -> mod.set("cross.shape", (shape + 1) % Crosshair.SHAPES.length));
        int color = Crosshair.get(6);
        cycle("Center dot", Crosshair.get(4) == 1 ? "On" : "Off", right, y + 25, two, () -> mod.set("cross.dot", 1 - Crosshair.get(4)));
        slider("Size", Crosshair.get(1), 1, 16, "", Theme.accent(), cx, y + 50, two, v -> mod.put("cross.size", v));
        slider("Thickness", Crosshair.get(2), 1, 4, "", Theme.accent(), right, y + 50, two, v -> mod.put("cross.thick", v));
        slider("Gap", Crosshair.get(3), 0, 10, "", Theme.accent(), cx, y + 75, two, v -> mod.put("cross.gap", v));
        cycle("Outline", Crosshair.get(5) == 1 ? "On" : "Off", right, y + 75, two, () -> mod.set("cross.outline", 1 - Crosshair.get(5)));
        String[] channel = { "R", "G", "B" };
        int[] tone = { 0xFFFF6B6B, 0xFF6EE787, 0xFF6BA8FF };
        int three = (cw - 12) / 3;
        for (int i = 0; i < 3; i++) {
            int shift = 16 - i * 8;
            slider(channel[i], color >> shift & 255, 0, 255, "", tone[i], cx + i * (three + 6), y + 100, three,
                    v -> mod.put("cross.color", Crosshair.get(6) & ~(255 << shift) | v << shift));
        }
        int four = (cw - 18) / 4;
        for (int i = 0; i < Crosshair.PRESETS.length; i++) {
            int n = i;
            button(Crosshair.PRESETS[i], cx + i * (four + 6), y + 125, four, 0xFF8FA0B8, () -> Crosshair.preset(n));
        }
        // pratinjau: separuh terang, separuh gelap, diperbesar 3x
        int py = y + 152, ph = 96;
        Ui.smooth(ctx, cx, py, cw, ph, 10, a(0xFF8FB4E8));
        ctx.method_25294(cx + cw / 2, py + 4, cx + cw - 4, py + ph - 4, a(0xFF39452F));
        Compat.push(ctx);
        Compat.translate(ctx, cx + cw / 2f, py + ph / 2f);
        Compat.scale(ctx, 2f, 2f);
        if (alpha > 0.9f) Crosshair.draw(ctx, 0, 0, mod.on("cross.dynamic") ? (int) (Math.abs(System.currentTimeMillis() / 180 % 8 - 4)) : 0);
        Compat.pop(ctx);
    }

    private void sound(int cx, int right, int two, int cw, int y, int step) {
        toggle("Interface sounds", "sound.on", cx, y, cw);
        slider("Volume", mod.number("sound.volume", 60), 0, 100, "%", Theme.accent(), cx, y + step, cw, v -> mod.put("sound.volume", v));
        toggle("Click", "sound.click", cx, y + 2 * step, two);
        toggle("Hover (quick menu)", "sound.hover", right, y + 2 * step, two);
        toggle("Menu open / close", "sound.open", cx, y + 3 * step, two);
        toggle("Island notification", "sound.note", right, y + 3 * step, two);
        button("Test sound", cx, y + 4 * step, cw, Theme.accent(), () -> Sounds.play("note"));
        text("Custom sounds: a resource pack can replace guiswitch:ui.*", cx + 4, y + 5 * step + 6, 1, GREY);
        text("Volume also follows the game's Master volume.", cx + 4, y + 5 * step + 18, 1, GREY);
    }

    private void profiles(int cx, int cw, int y) {
        rh = 22;
        List<String> all = Profiles.list();
        if (picked != null && !all.contains(picked)) picked = null;
        int three = (cw - 12) / 3, rows = 5, pages = Math.max(1, (all.size() + rows - 1) / rows);
        sheet = Math.max(0, Math.min(sheet, pages - 1));
        button("New profile (save current)", cx, y, three * 2 + 6, Theme.accent(), () -> {
            String name = Profiles.unused("Profile", Profiles.list());
            if (mod.saveProfile(name)) picked = name;
        });
        button(pages > 1 ? "Page " + (sheet + 1) + "/" + pages : all.size() + " saved", cx + 2 * (three + 6), y, three,
                0xFF8FA0B8, () -> sheet = (sheet + 1) % pages);
        for (int i = 0; i < rows && sheet * rows + i < all.size(); i++) {
            String name = all.get(sheet * rows + i);
            boolean chosen = name.equals(picked);
            String label = chosen && typing != null ? typing + "_" : name;
            button(label, cx, y + 26 + i * 25, cw, chosen ? Theme.accent() : 0xFF56627A, () -> {
                picked = name;
                typing = null;
            });
        }
        int by = y + 155;
        if (picked == null) {
            text("Tap a profile to load, overwrite, rename or delete it.", cx + 4, by + 8, 1, GREY);
        } else if (typing != null) {
            button("Save name", cx, by, three, 0xFF6EE7B7, this::finishRename);
            button("Cancel", cx + three + 6, by, three, 0xFF8FA0B8, () -> typing = null);
            text("Type a new name with the keyboard", cx + 4, by + 32, 1, GREY);
        } else {
            String name = picked;
            button("Load", cx, by, three, 0xFF6EE7B7, () -> mod.loadProfile(name));
            button("Overwrite", cx + three + 6, by, three, Theme.accent(), () -> mod.saveProfile(name));
            button("Rename", cx + 2 * (three + 6), by, three, 0xFF8FA0B8, () -> typing = name);
            boolean sure = resetAt != 0 && System.nanoTime() - resetAt < 3_000_000_000L;
            button(sure ? "Tap again to delete" : "Delete", cx, by + 25, three, 0xFFFF6B6B, () -> {
                if (sure) {
                    Profiles.delete(name);
                    picked = null;
                    resetAt = 0;
                } else {
                    resetAt = System.nanoTime();
                }
            });
        }
        text("Import / export: copy .properties files in", cx + 4, y + 220, 1, GREY);
        text("config/guiswitch/profiles/", cx + 4, y + 232, 1, WHITE);
    }

    private void stats(int cx, int cw, int y) {
        Stats.Result r = Stats.read(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir());
        if (r == null) {
            text("No statistics file found.", cx + 4, y + 8, 1, WHITE);
            text("Play a singleplayer world and pause once so it gets saved.", cx + 4, y + 22, 1, GREY);
            text("Server statistics are kept by the server, not on your phone.", cx + 4, y + 34, 1, GREY);
            return;
        }
        text(fit("World: " + r.world, cw - 8), cx + 4, y, 1, Theme.accent());
        int two = (cw - 6) / 2;
        for (int i = 0; i < r.rows.size(); i++) {
            int x = cx + (i % 2) * (two + 6), top = y + 14 + (i / 2) * 40;
            float keep = alpha;
            int off = enter();
            Ui.smooth(ctx, x + off, top, two, 36, 10, a(CARD));
            text(r.rows.get(i)[0], x + off + 8, top + 6, 1, GREY);
            text(r.rows.get(i)[1], x + off + 8, top + 19, 1.3f, WHITE);
            alpha = keep;
        }
        text("From the last saved singleplayer world (updates on save).", cx + 4, y + 218, 1, GREY);
    }

    private void cinema() {
        mod.save();
        class_310.method_1551().method_1507(null);
        Cinema.toggle();
    }

    private void editor() {
        class_310.method_1551().method_1507(new Editor(mod));
    }

    private void restoreLayout() {
        mod.reset();
        mod.put("islandpos", 0);
        mod.save();
    }

    private void dashboard(int cx, int cw, int y, int step) {
        int enabled = 0;
        for (String k : GuiSwitch.KEYS) if (mod.on(k)) enabled++;
        Runtime r = Runtime.getRuntime();
        String[][] tiles = {
            { "FPS", Integer.toString(class_310.method_1551().method_47599()) },
            { "Memory", (r.totalMemory() - r.freeMemory()) / 1048576 + " MB" },
            { "HUD items", enabled + " / " + GuiSwitch.KEYS.length },
            { "Theme", Theme.PRESETS[Theme.preset()] } };
        int tw = (cw - 18) / 4;
        for (int i = 0; i < 4; i++) {
            float keep = alpha;
            int x = cx + i * (tw + 6), off = enter();
            Ui.smooth(ctx, x + off, y, tw, 44, 10, a(CARD));
            Ui.smooth(ctx, x + off + 8, y + 7, 14, 2, 1, a(Theme.accent()));
            text(tiles[i][0], x + off + 8, y + 14, 1, GREY);
            String v = tiles[i][1];
            float size = font.method_1727(v) * 1.3f > tw - 12 ? 1 : 1.3f;
            text(fit(v, tw - 12), x + off + 8, y + 27, size, WHITE);
            alpha = keep;
        }
        int two = (cw - 6) / 2, right = cx + two + 6, top = y + 52;
        toggle("HUD enabled", "hud", cx, top, two);
        toggle("Dynamic Island", "island", right, top, two);
        toggle("UI animations", "ui.anim", cx, top + step, two);
        toggle("Visual effects", "ui.fx", right, top + step, two);
        toggle("RGB block outline", "blockrgb", cx, top + 2 * step, two);
        toggle("Remove dark backgrounds", "nodark", right, top + 2 * step, two);
        button("Layout editor", cx, top + 3 * step + 4, two, Theme.accent(), this::editor);
        button("Choose a theme", right, top + 3 * step + 4, two, Theme.accent(), () -> select(3));
        button("Cinematic mode (K)", cx, top + 5 * step + 4, two, 0xFF8FA0B8, this::cinema);
        button("Restore default layout", cx, top + 4 * step + 4, two, 0xFF8FA0B8, this::restoreLayout);
        cycle("Menu style", STYLES[style()], right, top + 5 * step + 4, two,
                () -> mod.set("menu.look", (style() + 1) % STYLES.length));
        List<Integer> pins = favorites();
        int row = top + 6 * step + 4, quarter = (cw - 18) / 4;
        if (pins.isEmpty()) text("Tap the star on any page to pin it here.", cx + 4, row + 6, 1, GREY);
        for (int i = 0; i < pins.size(); i++) {
            int n = pins.get(i);
            button(PAGES[n], cx + i * (quarter + 6), row, quarter, 0xFF8FA0B8, () -> select(n));
        }
        boolean sure = resetAt != 0 && System.nanoTime() - resetAt < 3_000_000_000L;
        button(sure ? "Tap again to reset everything" : "Reset settings", right, top + 4 * step + 4, two, 0xFFFF6B6B, () -> {
            if (sure) {
                mod.resetAll();
                resetAt = 0;
            } else {
                resetAt = System.nanoTime();
            }
        });
    }

    private void islandPage(int cx, int cw, int y) {
        rh = 22;
        int w = (cw - 6) / 2, right = cx + w + 6, step = 25;
        int style = mod.number("island.type", -1);
        int pos = Math.floorMod(mod.number("islandpos", 0), 3);
        String[] places = { "Center", "Left", "Right" };
        toggle("Dynamic Island", "island", cx, y, w);
        cycle("Style", style < GuiSwitch.CLEAR || style > GuiSwitch.NEO ? "Same as HUD" : GuiSwitch.TYPES[style], right, y, w,
                () -> mod.set("island.type", style < GuiSwitch.CLEAR ? GuiSwitch.CLEAR : style >= GuiSwitch.NEO ? -1 : style + 1));
        cycle("Position", places[pos], cx, y + step, w, () -> {
            mod.remove("island.x");
            mod.remove("island.y");
            mod.set("islandpos", (pos + 1) % 3);
        });
        button("Drag to any position", right, y + step, w, Theme.accent(), this::editor);
        slider("Size", mod.number("island.size", 100), 75, 150, "%", Theme.accent(), cx, y + 2 * step, w,
                v -> mod.put("island.size", v));
        slider("Opacity", mod.number("island.opacity", 75), 20, 100, "%", Theme.accent(), right, y + 2 * step, w,
                v -> mod.put("island.opacity", v));
        slider("Duration", mod.number("island.seconds", 4), 2, 10, "s", Theme.accent(), cx, y + 3 * step, w,
                v -> mod.put("island.seconds", v));
        toggle("Compact when idle", "island.compact", right, y + 3 * step, w);
        int third = (cw - 12) / 3;
        for (int i = 0; i < Island.TYPES.length; i++) {
            toggle(Island.TYPE_NAMES[i], "note." + Island.TYPES[i], cx + i % 3 * (third + 6), y + (4 + i / 3) * step, third);
        }
        int shape = mod.number("island.shape", 0) == 1 ? 1 : 0;
        cycle("Shape", shape == 1 ? "Notch" : "Floating", cx, y + 9 * step, w, () -> mod.set("island.shape", 1 - shape));
        button("Test notifications", right, y + 9 * step, w, Theme.accent(), () -> {
            mod.testIsland();
            method_25419();
        });
    }

    private void themes(int cx, int cw, int y) {
        int chip = (cw - 20) / 6;
        for (int i = 0; i < Theme.PRESETS.length; i++) {
            float keep = alpha;
            int x = cx + (i % 6) * (chip + 4), top = y + (i / 6) * 21, off = enter(), n = i;
            boolean chosen = Theme.preset() == i;
            Ui.smooth(ctx, x + off, top, chip, 18, 6, a(chosen ? Theme.accent() : CARD));
            Ui.smooth(ctx, x + off + 5, top + 5, 8, 8, 4, a(chosen ? ink(Theme.accent()) : 0xFF000000 | Theme.accentOf(i)));
            text(fit(Theme.PRESETS[i], chip - 18), x + off + 16, top + 5, 1, chosen ? ink(Theme.accent()) : WHITE);
            hit(x, top, chip, 18, () -> Theme.apply(n));
            alpha = keep;
        }
        rh = 22;
        int bw = Math.min(56, (cw - 110) / 3);
        for (int i = 0; i < Theme.SLOTS; i++) {
            int slot = i + 1, top = y + 68 + i * 25;
            float keep = alpha;
            int off = enter();
            int[] saved = Theme.load(slot);
            row(cx + off, top, cw, rh);
            Ui.smooth(ctx, cx + off + 8, top + 5, 11, 11, 5, a(saved == null ? 0x40FFFFFF : 0xFF000000 | saved[0]));
            text("Theme " + slot + (saved == null ? "  (empty)" : ""), cx + off + 26, top + 7, 1, WHITE);
            alpha = keep;
            int bx = cx + cw - 3 * bw - 12;
            button("Save", bx, top, bw, Theme.accent(), () -> Theme.saveSlot(slot));
            button("Load", bx + bw + 4, top, bw, saved == null ? 0x668FA0B8 : 0xFF6EE7B7, () -> Theme.loadSlot(slot));
            button("Delete", bx + 2 * (bw + 4), top, bw, saved == null ? 0x668FA0B8 : 0xFFFF6B6B, () -> Theme.deleteSlot(slot));
        }
        int two = (cw - 6) / 2;
        List<String> files = Profiles.names("themes", ".theme");
        button("Export theme to file", cx, y + 172, two, Theme.accent(), Profiles::exportTheme);
        String next = files.isEmpty() ? null : files.get(Math.floorMod(sheet, files.size()));
        button(next == null ? "Import: no files yet" : "Import " + next, cx + two + 6, y + 172, two,
                next == null ? 0x668FA0B8 : 0xFF6EE7B7, () -> {
                    if (next != null && Profiles.importTheme(next)) sheet++;
                });
        text("Theme files: config/guiswitch/themes/", cx + 4, y + 204, 1, GREY);
    }

    private void colors(int cx, int cw, int y) {
        rh = 25;
        String[] channel = { "R", "G", "B" };
        int[] tone = { 0xFFFF6B6B, 0xFF6EE787, 0xFF6BA8FF };
        String[] parts = { "Accent ", "Menu tint " };
        int three = (cw - 12) / 3;
        for (int part = 0; part < 2; part++) {
            int color = Theme.get(part);
            for (int i = 0; i < 3; i++) {
                int shift = 16 - i * 8, p = part;
                slider(parts[part] + channel[i], color >> shift & 255, 0, 255, "", tone[i], cx + i * (three + 6),
                        y + part * 28, three, v -> Theme.change(p, Theme.get(p) & ~(255 << shift) | v << shift));
            }
        }
        slider("Menu opacity", Theme.uiOpacity(), 30, 100, "%", Theme.accent(), cx, y + 56, cw, v -> mod.put("theme.ui", v));
        text("HUD text color (all)", cx + 4, y + 86, 1, GREY);
        int sw = (cw - 36) / 10, picked = Math.floorMod(mod.number("hud.color", 0), GuiSwitch.COLORS.length);
        for (int i = 0; i < GuiSwitch.COLORS.length; i++) {
            int x = cx + (i % 10) * (sw + 4), top = y + 97 + (i / 10) * 18, n = i;
            if (i == picked) Ui.smooth(ctx, x - 1, top - 1, sw + 2, 16, 5, a(WHITE));
            Ui.smooth(ctx, x, top, sw, 14, 4, a(i == 0 ? 0xFFFFFFFF : GuiSwitch.COLORS[i]));
            if (i == 0) text("Aa", x + (sw - 11) / 2f, top + 3, 1, 0xFF10131A);
            hit(x, top, sw, 16, () -> mod.set("hud.color", n));
        }
        int two = (cw - 6) / 2, right = cx + two + 6;
        int round = mod.number("hud.round", GuiSwitch.type() == GuiSwitch.OUTLINE ? 4 : 1);
        slider("HUD corners", round, 0, 12, "", Theme.accent(), cx, y + 136, two, v -> mod.roundAll(v));
        slider("Menu corners", Ui.menuCorner(), 0, 16, "", Theme.accent(), right, y + 136, two, v -> mod.put("ui.round", v));
        slider("HUD background", mod.number("hud.bga", 33), 0, 90, "%", Theme.accent(), cx, y + 164, two,
                v -> mod.put("hud.bga", v));
        toggle("Theme color on HUD", "hud.themed", right, y + 164, two);
        preview(cx, y + 193, cw, 62);
        text("Corners for one HUD only: Layout editor", cx + 4, y + 260, 1, GREY);
    }

    // ---------- sentuhan ----------

    private void slide(double vx) {
        float part = Ui.clamp((float) (vx - dragging.x) / dragging.w);
        dragging.set.accept(Math.round(dragging.min + part * (dragging.max - dragging.min)));
    }

    @Override
    protected boolean click(double x, double y, int button) {
        if (closingAt != 0) return true;
        double vx = x / scale, vy = y / scale;
        clickAt = System.nanoTime();
        clickX = (int) vx;
        clickY = (int) vy;
        for (int i = 0; i < tracks.size(); i++) {
            int[] t = tracks.get(i);
            if (vx >= t[0] && vy >= t[1] && vx < t[0] + t[2] && vy < t[1] + t[3]) {
                dragging = sliders.get(i);
                slide(vx);
                Sounds.play("click");
                return true;
            }
        }
        for (int i = 0; i < hits.size(); i++) {
            int[] h = hits.get(i);
            if (vx >= h[0] && vy >= h[1] && vx < h[0] + h[2] && vy < h[1] + h[3]) {
                Sounds.play("click");
                actions.get(i).run();
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean drag(double x, double y, int button, double dx, double dy) {
        if (dragging == null) return false;
        slide(x / scale);
        return true;
    }

    @Override
    protected boolean release(double x, double y, int button) {
        if (dragging != null) {
            dragging = null;
            mod.save();
        }
        return true;
    }

    @Override
    public void method_25419() {
        mod.save();
        if (closingAt == 0) {
            closingAt = System.nanoTime(); // tutup setelah animasi selesai
            Sounds.play("close");
        }
    }

    /** Mengetik nama profil baru (keyboard). */
    @Override
    protected boolean type(char c, int modifiers) {
        boolean letter = Character.isLetterOrDigit(c) || c == ' ' || c == '-' || c == '_';
        if (input != null) {
            if (letter && input.length() < 40) input += c;
            return true;
        }
        if (typing == null) {
            // mengetik di mana saja di menu langsung mencari
            if (!letter || (query == null && c == ' ')) return query != null;
            if (query == null) query = "";
            if (query.length() < 30) query += c;
            return true;
        }
        if (typing.length() < 20 && !Profiles.clean("a" + c).equals("a")) typing += c;
        else if (c == ' ' && typing.length() < 20) typing += c;
        return true;
    }

    @Override
    protected boolean key(int key, int scan, int modifiers) {
        if (input != null) {
            if (key == 259 && !input.isEmpty()) input = input.substring(0, input.length() - 1);
            else if (key == 257 || key == 335) finishInput();
            else if (key == 256) input = null;
            return true;
        }
        if (query != null) {
            if (key == 259 && !query.isEmpty()) query = query.substring(0, query.length() - 1);
            else if (key == 256) query = null;
            else if ((key == 257 || key == 335) && !query.trim().isEmpty()) {
                List<Object[]> found = search(query);
                if (!found.isEmpty()) select((Integer) found.get(0)[1]);
            }
            return true;
        }
        if (typing != null) {
            if (key == 259 && !typing.isEmpty()) typing = typing.substring(0, typing.length() - 1); // backspace
            else if (key == 257 || key == 335) finishRename(); // enter
            else if (key == 256) typing = null; // escape
            return true;
        }
        if (key == 256 && style() == BOARD && view != HOME) {
            view = HOME;
            pageAt = System.nanoTime();
            return true;
        }
        if (key == 256) {
            method_25419();
            return true;
        }
        return false;
    }

    private void finishRename() {
        if (picked != null && Profiles.rename(picked, typing)) picked = Profiles.clean(typing);
        typing = null;
    }

    @Override
    public boolean method_25421() {
        return false;
    }
}

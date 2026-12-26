package guiswitch;

import net.minecraft.*;

/** Alat gambar dan kurva animasi. */
public final class Ui {
    private Ui() {}

    private static java.lang.reflect.Method managed;
    private static boolean searched, batching;
    /** Mode hemat untuk menu: tanpa tepi halus dan kilap bertingkat. */
    static boolean lite;

    /** Gambar banyak kotak dalam satu kiriman ke GPU (DrawContext.draw(Runnable)). */
    public static void batch(class_332 ctx, Runnable r) {
        if (!searched) {
            searched = true;
            for (java.lang.reflect.Method m : class_332.class.getDeclaredMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 1 && p[0] == Runnable.class && m.getReturnType() == void.class
                        && java.lang.reflect.Modifier.isPublic(m.getModifiers())) managed = m;
            }
            if (managed == null) System.out.println("[GuiSwitch] batched drawing is not available");
        }
        if (managed == null || batching) {
            r.run();
            return;
        }
        batching = true;
        try {
            managed.invoke(ctx, r);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new RuntimeException(e.getCause());
        } catch (IllegalAccessException e) {
            managed = null;
            r.run();
        } finally {
            batching = false;
        }
    }

    public static float clamp(float v) { return v < 0 ? 0 : v > 1 ? 1 : v; }

    public static float easeOut(float t) {
        float u = 1 - clamp(t);
        return 1 - u * u * u;
    }

    /** Sedikit melewati target lalu kembali. */
    public static float spring(float t) {
        float u = clamp(t) - 1;
        return 1 + 2.2f * u * u * u + 1.2f * u * u;
    }

    /** Mendekati target dengan kecepatan yang sama di FPS berapa pun. */
    public static float approach(float cur, float target, float dt, float rate) {
        return cur + (target - cur) * (1 - (float) Math.exp(-rate * dt));
    }

    public static int alpha(int color, float a) {
        int v = Math.round((color >>> 24) * clamp(a));
        return (color & 0xFFFFFF) | (v << 24);
    }

    /** Kotak sudut bulat dengan tepi halus (digambar pada resolusi 2x). */
    public static void round(class_332 ctx, int x, int y, int w, int h, int r, int color) {
        shape(ctx, x, y, w, h, r, color, false);
    }

    /** Garis tepi sudut bulat. */
    public static void ring(class_332 ctx, int x, int y, int w, int h, int r, int color) {
        shape(ctx, x, y, w, h, r, color, true);
    }

    /** Kotak bulat yang lebih halus (digambar pada resolusi 2x). */
    public static void smooth(class_332 ctx, int x, int y, int w, int h, int r, int color) {
        if ((color >>> 24) == 0 || w <= 0 || h <= 0) return;
        // pengaturan "Menu corners": hanya untuk kartu, tombol, dan jendela (bukan titik dan sakelar)
        if (w >= 14 && h >= 14) r = Math.min(20, Math.round(r * menuCorner() / 6f));
        class_4587 m = ctx.method_51448();
        m.method_22903();
        m.method_22905(0.5f, 0.5f, 1f);
        round(ctx, x * 2, y * 2, w * 2, h * 2, r * 2, color);
        m.method_22909();
    }

    static int menuCorner() {
        return GuiSwitch.instance == null ? 6 : Math.max(0, Math.min(16, GuiSwitch.instance.number("ui.round", 6)));
    }

    /** Campuran dua warna RGB; hasilnya pekat. */
    static int mix(int a, int b, float t) {
        int out = 0xFF000000;
        for (int s = 0; s <= 16; s += 8) out |= Math.round((a >> s & 255) * (1 - t) + (b >> s & 255) * t) << s;
        return out;
    }

    /** Permukaan datar menu: gelap pekat dengan garis tepi tipis. */
    static void surface(class_332 ctx, int x, int y, int w, int h, int r, float a) {
        smooth(ctx, x - 1, y - 1, w + 2, h + 2, r + 1, alpha(0x30FFFFFF, a));
        smooth(ctx, x, y, w, h, r, alpha(mix(0x14161C, Theme.background(), 0.35f), a * 0.97f * Theme.ui()));
    }

    /** Baris sudut yang lekukannya sama digabung supaya perintah gambar sedikit (penting di HP). */
    private static void shape(class_332 ctx, int x, int y, int w, int h, int r, int color, boolean outline) {
        if ((color >>> 24) == 0 || w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        int soft = alpha(color, 0.4f);
        int i = 0;
        while (i < r) {
            int n = Math.round(inset(r, i));
            int j = i + 1;
            while (j < r && Math.round(inset(r, j)) == n) j++;
            for (int side = 0; side < 2; side++) {
                int top = side == 0 ? y + i : y + h - j;
                int bottom = side == 0 ? y + j : y + h - i;
                if (!outline) {
                    ctx.method_25294(x + n, top, x + w - n, bottom, color);
                } else if (i == 0) {
                    ctx.method_25294(x + n, side == 0 ? y : y + h - 1, x + w - n, side == 0 ? y + 1 : y + h, color);
                    if (j - i > 1) edges(ctx, x + n, w - n * 2, side == 0 ? top + 1 : top, side == 0 ? bottom : bottom - 1, color);
                } else {
                    edges(ctx, x + n, w - n * 2, top, bottom, color);
                }
                if (n > 0 && !lite) edges(ctx, x + n - 1, w - n * 2 + 2, top, bottom, soft);
            }
            i = j;
        }
        if (!outline) {
            if (h > r * 2) ctx.method_25294(x, y + r, x + w, y + h - r, color);
        } else if (r == 0) {
            ctx.method_25294(x, y, x + w, y + 1, color);
            ctx.method_25294(x, y + h - 1, x + w, y + h, color);
            edges(ctx, x, w, y + 1, y + h - 1, color);
        } else {
            edges(ctx, x, w, y + r, y + h - r, color);
        }
    }

    private static void edges(class_332 ctx, int x, int w, int top, int bottom, int color) {
        if (bottom <= top) return;
        ctx.method_25294(x, top, x + 1, bottom, color);
        ctx.method_25294(x + w - 1, top, x + w, bottom, color);
    }

    private static float inset(int r, int row) {
        float dy = r - row - 0.5f;
        return r - (float) Math.sqrt(Math.max(0, r * r - dy * dy));
    }

    static int hue(float t) {
        float h = (t - (float) Math.floor(t)) * 6;
        int up = Math.round((h - (int) h) * 175) + 80, down = 335 - up;
        switch ((int) h) {
            case 0: return 0xFF000000 | 255 << 16 | up << 8 | 80;
            case 1: return 0xFF000000 | down << 16 | 255 << 8 | 80;
            case 2: return 0xFF000000 | 80 << 16 | 255 << 8 | up;
            case 3: return 0xFF000000 | 80 << 16 | down << 8 | 255;
            case 4: return 0xFF000000 | up << 16 | 80 << 8 | 255;
            default: return 0xFF000000 | 255 << 16 | 80 << 8 | down;
        }
    }

    public static void text(class_332 ctx, class_327 font, String s, float x, float y, float scale, int color) {
        if ((color >>> 24) < 8) return; // font vanilla menganggap alpha kecil = pekat
        class_4587 m = ctx.method_51448();
        m.method_22903();
        m.method_46416(x, y, 0);
        m.method_22905(scale, scale, 1f);
        ctx.method_27535(font, class_2561.method_43470(s), 0, 0, color);
        m.method_22909();
    }
}

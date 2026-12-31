package guiswitch;

/** Bentuk peliharaan, topi dan sayap. Satuan 1/16 blok, +z depan, y atas. */
final class Models {
    private Models() {}

    private static final int WHITE = 0xFFF6EC, INK = 0x1C1420, GLINT = 0xFFFFFF, BLUSH = 0xFF9AA8;

    // ---------- peliharaan ----------

    /** kind 1 kucing, 2 anjing, 3 burung. flap dan wag dalam radian; blink = mata tertutup. */
    static Mesh pet(int kind, double flap, double wag, boolean blink, double time) {
        Mesh m = new Mesh();
        if (kind == 3) bird(m, flap, wag, blink);
        else if (kind == 2) dog(m, flap, wag, blink, time);
        else cat(m, flap, wag, blink, time);
        return m;
    }

    private static void eyes(Mesh m, double x, double y, double z, double r, boolean blink) {
        for (int side = -1; side <= 1; side += 2) {
            m.lift(0.8).push(side * x, y, z, 0, side * 0.3, 0);
            if (blink) {
                m.ball(side * x, y - 0.1, z, r * 1.05, 0.16, 0.34, INK);
            } else {
                m.ball(side * x, y, z, r, r * 1.3, 0.42, INK);
                m.lift(1.4).ball(side * x - 0.28, y + r * 0.55, z + 0.38, r * 0.38, r * 0.38, 0.16, GLINT);
                m.ball(side * x + 0.3, y - r * 0.6, z + 0.38, r * 0.17, r * 0.17, 0.12, GLINT);
            }
            m.pop();
        }
        m.lift(0);
    }

    private static void flyer(Mesh m, double y, double z, double flap, int near, int far) {
        for (int side = -1; side <= 1; side += 2) {
            double span = 6.2;
            for (int i = 0; i < 9; i++) {
                double u0 = i / 9.0, u1 = (i + 1) / 9.0;
                double[] a = tip(side, u0, span, y + 1.6 * Math.sin(u0 * 2.6), z, flap);
                double[] b = tip(side, u1, span, y + 1.6 * Math.sin(u1 * 2.6), z, flap);
                double[] c = tip(side, u1, span, y - 2.4 + 2.6 * u1 * u1 - 0.5 * (i % 2), z - 0.3, flap);
                double[] d = tip(side, u0, span, y - 2.4 + 2.6 * u0 * u0 - 0.5 * ((i + 1) % 2), z - 0.3, flap);
                m.sheet(a, b, c, d, near, near, far, far);
            }
        }
    }

    private static double[] tip(int side, double u, double span, double y, double z, double flap) {
        double angle = flap * (0.5 + u);
        return new double[] { side * (1.8 + u * span * Math.cos(angle)), y + u * span * Math.sin(angle), z - u * 1.2 };
    }

    private static void paws(Mesh m, int color, double time) {
        for (int i = 0; i < 4; i++) {
            double x = (i & 1) == 0 ? -1.5 : 1.5, z = i < 2 ? 0.7 : -2.7;
            m.ball(x, -3.3 + 0.18 * Math.sin(time * 3 + i * 1.7), z, 0.85, 0.95, 1.05, color);
        }
    }

    private static void cat(Mesh m, double flap, double wag, boolean blink, double time) {
        int fur = 0xF7A14A, stripe = 0xD9762A, pink = 0xFF8FA3, scarf = 0x3D8BFF;
        m.ball(0, -1.2, -1.2, 2.5, 2.3, 3, 14, 9, (x, y, z) -> y < -0.35 ? WHITE : z < 0.2 && Math.sin(z * 11) > 0.55 ? stripe : fur);
        paws(m, WHITE, time);
        m.lathe(0, 0.9, 2, 14, new double[][] { { 2.0, -0.2, scarf }, { 2.45, 0.35, scarf }, { 1.9, 1.0, scarf } });
        m.lift(0.6).ball(0, -0.4, 3.35, 0.62, 0.62, 0.5, 0xFFD45E).lift(0);
        m.push(0, 1, 1.6, 0, 0, 0.08 * Math.sin(time * 1.3));
        m.ball(0, 3.5, 2, 4, 3.4, 3.3, 22, 15, (x, y, z) -> y < -0.28 && z > 0.45 ? WHITE
                : y > 0.55 && Math.abs(Math.sin(x * 9)) > 0.75 && z > -0.2 && Math.abs(x) < 0.55 ? stripe : fur);
        for (int side = -1; side <= 1; side += 2) {
            m.push(side * 2.4, 5.6, 1.8, 0, 0, -side * (0.32 + 0.06 * Math.sin(time * 2.1 + side)));
            m.lathe(side * 2.4, 1.8, 2, 10, new double[][] { { 1.55, 5.4, fur }, { 0.9, 7.2, fur }, { 0.05, 8.6, stripe } });
            m.lift(0.7).ball(side * 2.4, 6.4, 2.85, 0.6, 1.1, 0.35, pink).lift(0);
            m.pop();
        }
        eyes(m, 1.55, 3.45, 5.05, 0.82, blink);
        m.lift(0.5).ball(0, 1.95, 4.9, 1.35, 0.85, 0.8, WHITE);
        m.lift(1.2).ball(0, 2.45, 5.65, 0.42, 0.3, 0.25, pink);
        m.lift(0.6).ball(-2.7, 2.35, 4.45, 0.62, 0.36, 0.25, BLUSH);
        m.ball(2.7, 2.35, 4.45, 0.62, 0.36, 0.25, BLUSH).lift(0);
        m.pop();
        for (int i = 0; i < 7; i++) { // ekor melengkung dari bola yang menyambung
            double t = i / 6.0, sway = Math.sin(wag + t * 2.2) * 1.8 * t;
            m.ball(sway, -1 + 4.2 * t * t, -3.8 - 2.6 * Math.sin(t * 2.2), 0.95 - 0.25 * t, 0.95 - 0.25 * t, 0.95 - 0.25 * t,
                    i > 4 ? WHITE : i % 2 == 0 ? fur : stripe);
        }
        flyer(m, 1.2, -1.6, flap, 0xFFFFFF, 0xBFD4FF);
    }

    private static void dog(Mesh m, double flap, double wag, boolean blink, double time) {
        int fur = 0xE0A766, dark = 0x8E5A32, collar = 0xE8454F, tongue = 0xFF7385;
        m.ball(0, -1.2, -1.2, 2.7, 2.4, 3.1, 14, 9, (x, y, z) -> y < -0.3 ? WHITE : y > 0.6 && z < 0.1 ? dark : fur);
        paws(m, WHITE, time);
        m.lathe(0, 0.9, 2, 14, new double[][] { { 2.1, -0.2, collar }, { 2.5, 0.35, collar }, { 2.0, 0.95, collar } });
        m.lift(0.6).ball(0, -0.5, 3.45, 0.68, 0.68, 0.3, 0xFFD45E).lift(0);
        m.push(0, 1, 1.6, 0, 0, 0.12 * Math.sin(time * 1.1));
        m.ball(0, 3.5, 2, 3.8, 3.4, 3.2, 22, 15, (x, y, z) -> Math.abs(x) < 0.16 + 0.5 * Math.max(0, 0.1 - y) && z > 0.4 ? WHITE
                : (x - 0.42) * (x - 0.42) + (y - 0.05) * (y - 0.05) < 0.13 && z > 0.3 ? dark : fur);
        for (int side = -1; side <= 1; side += 2) {
            m.push(side * 3.2, 5.6, 1.8, 0, 0, side * (0.3 + 0.1 * Math.abs(Math.sin(flap))));
            m.lift(0.5).ball(side * 3.7, 3.6, 1.9, 1.05, 2.6, 1.6, dark).lift(0);
            m.pop();
        }
        eyes(m, 1.55, 3.9, 4.85, 0.76, blink);
        m.lift(0.5).ball(0, 2.1, 5, 1.75, 1.25, 1.5, WHITE);
        m.lift(1.3).ball(0, 2.85, 6.45, 0.72, 0.5, 0.42, INK);
        m.lift(1.1).ball(0, 0.95, 5.75, 0.62, 0.7 + 0.18 * Math.sin(time * 6), 0.35, tongue).lift(0);
        m.pop();
        for (int i = 0; i < 5; i++) {
            double t = i / 4.0, sway = Math.sin(wag * 2.4) * 2.2 * t;
            m.ball(sway, -0.4 + 3.4 * t, -4.1 - 1.3 * t, 0.9 - 0.2 * t, 0.9 - 0.2 * t, 0.9 - 0.2 * t, i > 2 ? WHITE : dark);
        }
        flyer(m, 1.2, -1.6, flap, 0xFFFFFF, 0xFFD9B0);
    }

    private static void bird(Mesh m, double flap, double wag, boolean blink) {
        int blue = 0x49B6FF, deep = 0x2273D8, belly = 0xFFF3DF, beak = 0xFFB52E;
        m.ball(0, 1, 0, 3.6, 3.7, 3.4, 24, 17, (x, y, z) -> z > 0.35 && y < 0.02 ? belly : y > 0.75 ? deep : blue);
        eyes(m, 1.5, 2, 3.15, 0.74, blink);
        m.lift(1).push(0, 1.1, 3.4, Math.PI / 2, 0, 0).lathe(0, 3.4, 2, 10, new double[][] { { 1.05, 1.1, beak }, { 0.5, 2.3, beak }, { 0.02, 3.1, 0xF08C10 } }).pop();
        m.lift(0.6).ball(-2.45, 0.8, 2.7, 0.6, 0.36, 0.22, BLUSH);
        m.ball(2.45, 0.8, 2.7, 0.6, 0.36, 0.22, BLUSH).lift(0);
        for (int i = -1; i <= 1; i++) { // jambul
            m.push(0, 4.4, 0, -0.35, 0, i * 0.45);
            m.ball(0, 5.6, 0, 0.45, 1.4, 0.45, i == 0 ? deep : blue);
            m.pop();
        }
        for (int i = -1; i <= 1; i++) { // ekor
            m.push(0, 0, -2.6, 0.25, i * 0.38 + wag * 0.3, 0);
            m.ball(0, 0, -4.6, 0.75, 0.3, 2.3, i == 0 ? deep : blue);
            m.pop();
        }
        for (int side = -1; side <= 1; side += 2) {
            m.ball(side * 1.3, -2.8, 0.8, 0.5, 0.5, 0.9, beak);
        }
        flyer(m, 1.6, -0.4, flap, deep, 0x8FD3FF);
    }

    // ---------- topi (kepala: x dan z -4..4, y 0..8) ----------

    private static double[] p(double r, double y, int color) {
        return new double[] { r, y, color };
    }

    static void hat(Mesh m, int kind, double time) {
        switch (kind) {
            case 1: { // headphone
                for (int side = -1; side <= 1; side += 2) {
                    m.ball(side * 5, 3.8, 0, 1.3, 2.5, 2.5, 0x2F6BE0);
                    m.lift(0.8).ball(side * 6.1, 3.8, 0, 0.45, 1.5, 1.5, 0x9CC1FF).lift(0);
                }
                for (int i = 0; i <= 16; i++) {
                    double a = Math.PI * i / 16;
                    m.ball(Math.cos(a) * 5, 4.6 + Math.sin(a) * 4.8, 0, 0.75, 0.75, 1, 0x262A34);
                }
                break;
            }
            case 2: // topi tinggi
                m.lathe(0, 0, 3.2, 24, new double[][] { p(4.3, 7.9, 0x14151B), p(6.4, 7.9, 0x23252F), p(6.5, 8.5, 0x30333F),
                        p(4.1, 8.7, 0x1D1F28), p(4.15, 10.4, 0xD0394B), p(3.95, 14.4, 0x22242E), p(4.3, 15, 0x2E313D), p(0, 15.1, 0x2E313D) });
                break;
            case 3: { // mahkota
                m.lathe(0, 0, 3.5, 24, new double[][] { p(4.55, 7.6, 0xD99A14), p(4.65, 8.2, 0xF2C230), p(4.6, 9.8, 0xFFD95A), p(4.3, 9.8, 0xB97F0E) });
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * i / 4, x = Math.sin(a) * 4.5, z = Math.cos(a) * 4.5;
                    m.lathe(x, z, 2, 8, new double[][] { p(1.15, 9.7, 0xF2C230), p(0.5, 11, 0xFFD95A), p(0.05, 12, 0xFFF0A8) });
                    m.lift(0.8).ball(x * 1.06, 8.8, z * 1.06, 0.55, 0.6, 0.55, i % 2 == 0 ? 0xE0344F : 0x3BA7F0).lift(0);
                }
                break;
            }
            case 4: // topi jerami
                m.lathe(0, 0, 2.6, 28, new double[][] { p(4.4, 7.9, 0xC9A454), p(6.2, 7.7, 0xE9C872), p(7.8, 7.6, 0xD9B45E),
                        p(7.7, 8.1, 0xF0D388), p(4.6, 8.6, 0xE9C872), p(4.5, 9.8, 0xC2453C), p(4.1, 11.2, 0xEFD080), p(2.6, 11.9, 0xF6DA90), p(0, 12, 0xF6DA90) });
                break;
            case 5: { // penyihir
                double sway = 0.6 * Math.sin(time * 1.6);
                m.lathe(0, 0, 2.4, 28, new double[][] { p(4.4, 8, 0x3B2268), p(7.6, 7.6, 0x52329A), p(7.5, 8.1, 0x6241B4), p(4.6, 8.7, 0x52329A),
                        p(4.4, 9.8, 0xF2C230), p(3.3, 11.8, 0x5C3AA6) });
                m.push(0, 11.5, 0, -0.22, 0, 0.05 * sway);
                m.lathe(0, 0, 2, 16, new double[][] { p(3.5, 10.8, 0x5C3AA6), p(2.2, 14.2, 0x6946B8) });
                m.push(0, 14, 0, -0.45, 0, 0.1 * sway);
                m.lathe(0, 0, 2, 12, new double[][] { p(2.45, 13.2, 0x6946B8), p(1.1, 16.6, 0x7652C6), p(0.05, 18.6, 0x8560D6) });
                m.pop().pop();
                m.lift(1).ball(0, 11, 4.3, 0.95, 0.95, 0.35, 0xFFE06A).lift(0);
                break;
            }
            case 6: { // santa
                double sway = 0.12 * Math.sin(time * 2.2);
                m.lathe(0, 0, 2.6, 24, new double[][] { p(4.2, 7.4, 0xD9DDE8), p(5.2, 8, 0xFFFFFF), p(5.1, 9.2, 0xFFFFFF), p(4.3, 9.6, 0xF2F4FA) });
                m.lathe(0, 0, 2.4, 24, new double[][] { p(4.45, 9.3, 0xD8313F), p(3.4, 11.6, 0xE23947), p(2.3, 13, 0xE23947) });
                m.push(1.2, 12.6, 0, 0, 0, -1.05 + sway);
                m.lathe(1.2, 0, 2, 12, new double[][] { p(2.3, 12.4, 0xE23947), p(1.1, 15.6, 0xC82A37), p(0.5, 17.6, 0xC82A37) });
                m.ball(1.2, 18.2, 0, 1.45, 1.45, 1.45, 0xFFFFFF);
                m.pop();
                break;
            }
            case 7: // topi bisbol
                m.lathe(0, 0, 3.6, 24, new double[][] { p(4.45, 7, 0x1D4FB8), p(4.55, 8.6, 0x2F6BE0), p(4.0, 9.9, 0x3D7DF0), p(2.6, 10.6, 0x4A8AF8), p(0, 10.8, 0x4A8AF8) });
                m.ball(0, 7.4, 5.6, 3.9, 0.42, 2.8, 0x1D4FB8);
                m.lift(0.8).ball(0, 8.9, 4.5, 1.1, 0.8, 0.2, 0xFFFFFF).ball(0, 10.85, 0, 0.6, 0.35, 0.6, 0x1D4FB8).lift(0);
                break;
            case 8: { // lingkaran cahaya
                double y = 11.4 + 0.35 * Math.sin(time * 2);
                m.lathe(0, 0, 2, 28, new double[][] { p(3.2, y, 0xFFD93D), p(3.7, y - 0.5, 0xFFE46B), p(4.4, y, 0xFFF3A6), p(3.7, y + 0.5, 0xFFFBD0), p(3.2, y, 0xFFD93D) });
                break;
            }
            case 9: // tanduk
                for (int side = -1; side <= 1; side += 2) {
                    horn(m, side, 3.6, 7, 0.55, 1.35, 0x8E1826, 0xC22B3A, 0xFF7A70);
                }
                break;
            case 10: // telinga kelinci
                for (int side = -1; side <= 1; side += 2) {
                    m.push(side * 2.2, 8, 0, -0.06, 0, -side * (0.16 + 0.05 * Math.sin(time * 1.8 + side)));
                    m.ball(side * 2.2, 12.2, 0, 1.45, 4.4, 0.9, 0xF4F4F8);
                    m.lift(0.8).ball(side * 2.2, 12.2, 0.75, 0.75, 3.3, 0.3, 0xFFA3BB).lift(0);
                    m.pop();
                }
                break;
            case 11: // telinga kucing
                for (int side = -1; side <= 1; side += 2) {
                    m.push(side * 2.9, 8, 0, 0, 0, -side * 0.22);
                    m.lathe(side * 2.9, 0, 2, 12, new double[][] { p(1.95, 7.7, 0x2E313C), p(1.1, 10.2, 0x3A3E4B), p(0.05, 12.2, 0x474C5C) });
                    m.lift(0.8).ball(side * 2.9, 9.1, 1.25, 0.75, 1.3, 0.4, 0xFF9AB4).lift(0);
                    m.pop();
                }
                break;
            default: // koboi
                m.lathe(0, 0, 2.4, 28, new double[][] { p(4.4, 8, 0x5A3418), p(7.4, 7.8, 0x8A5A30), p(8.2, 8.9, 0x9A6838), p(7.9, 9.2, 0x7A4A26),
                        p(4.5, 8.7, 0x6E4222), p(4.4, 9.9, 0x32200F), p(3.9, 12.4, 0x8C5830), p(2.2, 12.9, 0x9A6838), p(0, 12.2, 0x7A4A26) });
        }
    }

    private static void horn(Mesh m, int side, double x, double y, double lean, double r, int a, int b, int c) {
        m.push(side * x, y, 0, 0, 0, -side * lean);
        m.lathe(side * x, 0, 2, 10, new double[][] { p(r, y, a), p(r * 0.75, y + 2.2, b) });
        m.push(side * x, y + 2.2, 0, 0, 0, side * lean * 1.25);
        m.lathe(side * x, 0, 2, 10, new double[][] { p(r * 0.85, y + 1.6, b), p(r * 0.4, y + 4.2, b), p(0.02, y + 5.8, c) });
        m.pop().pop();
    }

    // ---------- sayap (leher di 0, punggung di z = -2) ----------

    /** Profil sayap: tepi atas dan bawah dari pangkal ke ujung, warna pangkal/ujung untuk atas dan bawah. */
    private static final class Shape {
        final double[] top, bottom;
        final int[] colors; // dari atas ke bawah
        final double scallop;

        Shape(double[] top, double[] bottom, double scallop, int... colors) {
            this.top = top;
            this.bottom = bottom;
            this.scallop = scallop;
            this.colors = colors;
        }
    }

    private static final Shape[] WINGS = { null,
        new Shape(new double[] { -1, 2.5, 4.5, 5.5, 5, 3 }, new double[] { -7, -10, -9.5, -6.5, -3, 2 }, 1.2, 0xFFFFFF, 0xF4F7FF, 0xD6E0F5, 0xB9C8EA), // angel
        new Shape(new double[] { -1, 3, 5.5, 4.5, 3.5, 2 }, new double[] { -7, -8, -7, -8, -5, 1 }, -2.4, 0x2A1016, 0x8E2233, 0xB02E42, 0x5A1620), // demon
        new Shape(new double[] { 0, 5.5, 7.5, 7, 6, 3 }, new double[] { -7, -11, -9, -6, -7.5, -2 }, 0.8, 0x2B2140, 0xFFB347, 0xFF7A3D, 0x8E5BE8, 0x2B2140), // butterfly
        new Shape(new double[] { 0, 5, 8, 6.5, 4.5, 2 }, new double[] { -7, -9, -10, -8, -6, -2 }, -2.8, 0x12351F, 0x3BA25A, 0x2F8A48, 0x8FD67A), // dragon
        new Shape(new double[] { -1, 3, 5.5, 7, 8, 8.5 }, new double[] { -8, -11, -10, -8, -4, 3 }, 2.2, 0xFFF4A0, 0xFFC93C, 0xFF7A2A, 0xD92A22), // phoenix
        new Shape(new double[] { 0, 5, 7, 7, 5, 2 }, new double[] { -5, -9, -8, -4, -3, 0 }, 0.6, 0xF7A8E0, 0xFFE4F7, 0xD5F6FF, 0x9FE0F5), // fairy
        new Shape(new double[] { -1, 3, 3, 6, 6, 9 }, new double[] { -6, -9, -7, -6, -2, 3 }, 2.8, 0xFFFFFF, 0xCDEEFF, 0x8CD2FF, 0x4FA6EE), // ice
        new Shape(new double[] { -1, 2.5, 4.5, 5.5, 5, 3 }, new double[] { -8, -11, -10, -7, -4, 1 }, 1.2, 0xFF5A5A, 0xFFA23C, 0xFFE24A, 0x55D86A, 0x4AA8FF, 0x9B6BF0), // rainbow
        new Shape(new double[] { -1, 3.5, 6, 7, 6, 3 }, new double[] { -9, -12, -11, -9, -7, -2 }, 2.6, 0x6A3A9A, 0x231E30, 0x15151C, 0x3A2458) }; // shadow

    private static double along(double[] v, double u) {
        double at = u * (v.length - 1);
        int i = Math.min(v.length - 2, (int) at);
        double k = at - i, a = v[Math.max(0, i - 1)], b = v[i], c = v[i + 1], d = v[Math.min(v.length - 1, i + 2)];
        // Catmull-Rom supaya tepinya melengkung mulus
        return 0.5 * (2 * b + (c - a) * k + (2 * a - 5 * b + 4 * c - d) * k * k + (3 * b - a - 3 * c + d) * k * k * k);
    }

    private static int blend(int[] colors, double v) {
        double at = v * (colors.length - 1);
        int i = Math.min(colors.length - 2, (int) at);
        double k = at - i;
        int a = colors[i], b = colors[i + 1], out = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            out |= (int) Math.round((a >> shift & 255) + ((b >> shift & 255) - (a >> shift & 255)) * k) << shift;
        }
        return out;
    }

    /** Kedua sayap; flap = sudut kepak ke belakang dalam radian. */
    static void wings(Mesh m, int kind, double flap) {
        Shape s = WINGS[kind];
        int strips = 30, steps = 7, feathers = 10;
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < strips; i++) {
                double u0 = i / (double) strips, u1 = (i + 1) / (double) strips;
                double dim = 1 - 0.16 * ((i * feathers / strips) % 2); // selang-seling helai bulu
                for (int j = 0; j < steps; j++) {
                    double v0 = j / (double) steps, v1 = (j + 1) / (double) steps;
                    int top = Mesh.shade(blend(s.colors, v0), dim), low = Mesh.shade(blend(s.colors, v1), dim);
                    m.sheet(wing(s, side, u0, v0, flap, feathers), wing(s, side, u1, v0, flap, feathers),
                            wing(s, side, u1, v1, flap, feathers), wing(s, side, u0, v1, flap, feathers), top, top, low, low);
                }
            }
        }
    }

    private static double[] wing(Shape s, int side, double u, double v, double flap, int feathers) {
        double top = along(s.top, u), low = along(s.bottom, u);
        low -= s.scallop * Math.abs(Math.sin(u * feathers * Math.PI / 2)) * (1 - u * 0.5);
        if (low > top - 0.4) low = top - 0.4;
        double angle = flap * (0.55 + 0.75 * u), span = 17 * u;
        return new double[] { side * (1 + span * Math.cos(angle)), top + (low - top) * v,
                -2.6 - span * Math.sin(angle) - 0.5 * v };
    }
}

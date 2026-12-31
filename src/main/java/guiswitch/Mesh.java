package guiswitch;

import java.util.*;

/** Model 3D halus dari bola, tabung putar dan bidang. Tanpa kelas Minecraft supaya mudah diuji. */
final class Mesh {
    interface Paint {
        /** (x, y, z): arah dari pusat bola, panjang 1. */
        int at(double x, double y, double z);
    }

    private static final class Quad {
        final double[] v = new double[12];
        final int[] color = new int[4];
        final double[] middle = new double[3];
        boolean sheet; // dua sisi, tanpa bayangan arah
        double lift;   // detail kecil diurutkan di depan permukaan tempatnya menempel
    }

    private final List<Quad> quads = new ArrayList<>();
    private double[] m = { 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0 };
    private final ArrayDeque<double[]> saved = new ArrayDeque<>();
    private double lift;

    Mesh lift(double amount) {
        lift = amount;
        return this;
    }

    /** Putar bagian berikutnya terhadap titik (px, py, pz): dulu sumbu x, lalu y, lalu z. */
    Mesh push(double px, double py, double pz, double ax, double ay, double az) {
        saved.push(m);
        double[] t = m;
        t = mul(t, new double[] { 1, 0, 0, px, 0, 1, 0, py, 0, 0, 1, pz });
        t = mul(t, new double[] { Math.cos(az), -Math.sin(az), 0, 0, Math.sin(az), Math.cos(az), 0, 0, 0, 0, 1, 0 });
        t = mul(t, new double[] { Math.cos(ay), 0, Math.sin(ay), 0, 0, 1, 0, 0, -Math.sin(ay), 0, Math.cos(ay), 0 });
        t = mul(t, new double[] { 1, 0, 0, 0, 0, Math.cos(ax), -Math.sin(ax), 0, 0, Math.sin(ax), Math.cos(ax), 0 });
        m = mul(t, new double[] { 1, 0, 0, -px, 0, 1, 0, -py, 0, 0, 1, -pz });
        return this;
    }

    Mesh pop() {
        m = saved.pop();
        return this;
    }

    private static double[] mul(double[] a, double[] b) {
        double[] r = new double[12];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 4; j++) {
                r[i * 4 + j] = a[i * 4] * b[j] + a[i * 4 + 1] * b[4 + j] + a[i * 4 + 2] * b[8 + j] + (j == 3 ? a[i * 4 + 3] : 0);
            }
        }
        return r;
    }

    private void point(double[] out, int at, double x, double y, double z) {
        for (int i = 0; i < 3; i++) out[at + i] = m[i * 4] * x + m[i * 4 + 1] * y + m[i * 4 + 2] * z + m[i * 4 + 3];
    }

    private void add(double[][] p, int[] color, double cx, double cy, double cz, boolean sheet) {
        Quad q = new Quad();
        for (int i = 0; i < 4; i++) {
            point(q.v, i * 3, p[i][0], p[i][1], p[i][2]);
            q.color[i] = color[i];
        }
        point(q.middle, 0, cx, cy, cz);
        q.sheet = sheet;
        q.lift = lift;
        quads.add(q);
    }

    /** Bidang dua sisi dengan warna per sudut (sayap). */
    Mesh sheet(double[] a, double[] b, double[] c, double[] d, int ca, int cb, int cc, int cd) {
        add(new double[][] { a, b, c, d }, new int[] { ca, cb, cc, cd }, 0, 0, 0, true);
        return this;
    }

    Mesh ball(double cx, double cy, double cz, double rx, double ry, double rz, int color) {
        return ball(cx, cy, cz, rx, ry, rz, 10, 7, (x, y, z) -> color);
    }

    /** Bola lonjong; paint mewarnai tiap potongan menurut arahnya (perut putih, belang, dan lain-lain). */
    Mesh ball(double cx, double cy, double cz, double rx, double ry, double rz, int round, int high, Paint paint) {
        for (int j = 0; j < high; j++) {
            double a0 = Math.PI * j / high - Math.PI / 2, a1 = Math.PI * (j + 1) / high - Math.PI / 2;
            for (int i = 0; i < round; i++) {
                double b0 = Math.PI * 2 * i / round, b1 = Math.PI * 2 * (i + 1) / round;
                double am = (a0 + a1) / 2, bm = (b0 + b1) / 2;
                int color = paint.at(Math.cos(am) * Math.sin(bm), Math.sin(am), Math.cos(am) * Math.cos(bm));
                double[][] p = new double[4][];
                double[] as = { a0, a0, a1, a1 }, bs = { b0, b1, b1, b0 };
                for (int k = 0; k < 4; k++) {
                    p[k] = new double[] { cx + rx * Math.cos(as[k]) * Math.sin(bs[k]), cy + ry * Math.sin(as[k]),
                            cz + rz * Math.cos(as[k]) * Math.cos(bs[k]) };
                }
                add(p, new int[] { color, color, color, color }, cx, cy, cz, false);
            }
        }
        return this;
    }

    /**
     * Benda putar di sumbu tegak. profile berisi { jari-jari, tinggi, warna } dari bawah ke atas.
     * box = 2 lingkaran, makin besar makin kotak (pas untuk kepala Minecraft).
     */
    Mesh lathe(double cx, double cz, double box, int sides, double[][] profile) {
        for (int j = 0; j + 1 < profile.length; j++) {
            double[] low = profile[j], high = profile[j + 1];
            int color = (int) high[2];
            double mid = (low[1] + high[1]) / 2;
            for (int i = 0; i < sides; i++) {
                double[] a = around(box, Math.PI * 2 * i / sides), b = around(box, Math.PI * 2 * (i + 1) / sides);
                double[][] p = { { cx + a[0] * low[0], low[1], cz + a[1] * low[0] }, { cx + b[0] * low[0], low[1], cz + b[1] * low[0] },
                        { cx + b[0] * high[0], high[1], cz + b[1] * high[0] }, { cx + a[0] * high[0], high[1], cz + a[1] * high[0] } };
                // cakram datar (tepi topi, puncak) dianggap bidang dua sisi
                boolean flat = Math.abs(high[1] - low[1]) < 0.05;
                add(p, new int[] { color, color, color, color }, cx, flat ? mid - 1 : mid, cz, false);
            }
        }
        return this;
    }

    private static double[] around(double box, double angle) {
        double s = Math.sin(angle), c = Math.cos(angle), k = 2 / box;
        return new double[] { Math.signum(s) * Math.pow(Math.abs(s), k), Math.signum(c) * Math.pow(Math.abs(c), k) };
    }

    int size() {
        return quads.size();
    }

    /** Satu sisi siap gambar: 4 titik dan 4 warna ARGB; far = jarak dari kamera untuk pengurutan. */
    static final class Done {
        final float[] v = new float[12];
        final int[] color = new int[4];
        double far;
    }

    /**
     * Ke dunia: skala unit, putar yaw, geser ke origin (relatif kamera di titik asal). Sisi yang
     * membelakangi kamera dibuang dan cahaya datang dari atas depan.
     */
    void bake(List<Done> out, double unit, double yaw, double ox, double oy, double oz) {
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        for (Quad q : quads) {
            Done d = new Done();
            double[][] w = new double[4][3];
            double fx = 0, fy = 0, fz = 0;
            for (int i = 0; i < 4; i++) {
                double x = q.v[i * 3] * unit, y = q.v[i * 3 + 1] * unit, z = q.v[i * 3 + 2] * unit;
                w[i][0] = ox + x * cos - z * sin;
                w[i][1] = oy + y;
                w[i][2] = oz + x * sin + z * cos;
                fx += w[i][0] / 4;
                fy += w[i][1] / 4;
                fz += w[i][2] / 4;
            }
            double light = 1;
            if (!q.sheet) {
                double[] a = minus(w[2], w[0]), b = minus(w[3], w[1]);
                double nx = a[1] * b[2] - a[2] * b[1], ny = a[2] * b[0] - a[0] * b[2], nz = a[0] * b[1] - a[1] * b[0];
                double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
                if (len < 1e-12) continue; // segitiga hilang di kutub bola
                double mx = q.middle[0] * unit, my = q.middle[1] * unit, mz = q.middle[2] * unit;
                double side = nx * (fx - (ox + mx * cos - mz * sin)) + ny * (fy - (oy + my))
                        + nz * (fz - (oz + mx * sin + mz * cos));
                if (side < 0) len = -len;
                nx /= len;
                ny /= len;
                nz /= len;
                if (nx * fx + ny * fy + nz * fz > 0) continue; // membelakangi kamera
                light = 0.72 + 0.28 * ny + 0.08 * (nx * 0.5 + nz * 0.5);
            }
            for (int i = 0; i < 4; i++) {
                d.v[i * 3] = (float) w[i][0];
                d.v[i * 3 + 1] = (float) w[i][1];
                d.v[i * 3 + 2] = (float) w[i][2];
                d.color[i] = shade(q.color[i], light);
            }
            d.far = Math.sqrt(fx * fx + fy * fy + fz * fz) - q.lift * unit;
            out.add(d);
        }
    }

    private static double[] minus(double[] a, double[] b) {
        return new double[] { a[0] - b[0], a[1] - b[1], a[2] - b[2] };
    }

    /** Alpha 0 pada warna masukan berarti pekat. */
    static int shade(int color, double k) {
        int alpha = color >>> 24 == 0 ? 255 : color >>> 24;
        return alpha << 24 | channel(color >> 16, k) << 16 | channel(color >> 8, k) << 8 | channel(color, k);
    }

    private static int channel(int v, double k) {
        return (int) Math.max(0, Math.min(255, Math.round((v & 255) * k)));
    }
}

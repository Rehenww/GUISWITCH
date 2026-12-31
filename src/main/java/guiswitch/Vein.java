package guiswitch;

import java.util.*;

/** Hitungan urat blok untuk LiteMiner. Sengaja tanpa kelas Minecraft supaya mudah diuji. */
final class Vein {
    private Vein() {}

    interface Match {
        boolean at(int x, int y, int z);
    }

    /** Blok yang menyambung (termasuk diagonal) dengan titik awal, terdekat dulu; titik awal tidak ikut. */
    static List<int[]> flood(int x, int y, int z, int max, Match match) {
        List<int[]> out = new ArrayList<>();
        Set<List<Integer>> seen = new HashSet<>();
        ArrayDeque<int[]> open = new ArrayDeque<>();
        seen.add(List.of(x, y, z));
        open.add(new int[] { x, y, z });
        while (!open.isEmpty() && out.size() < max) {
            int[] c = open.poll();
            for (int dx = -1; dx <= 1 && out.size() < max; dx++) {
                for (int dy = -1; dy <= 1 && out.size() < max; dy++) {
                    for (int dz = -1; dz <= 1 && out.size() < max; dz++) {
                        int[] n = { c[0] + dx, c[1] + dy, c[2] + dz };
                        if (!seen.add(List.of(n[0], n[1], n[2])) || !match.at(n[0], n[1], n[2])) continue;
                        out.add(n);
                        open.add(n);
                    }
                }
            }
        }
        return out;
    }

    /**
     * Garis tepi gabungan semua blok: rusuk di antara dua blok yang rata tidak digambar.
     * Tiap rusuk berupa { x, y, z, sumbu } dengan panjang satu blok.
     */
    static List<int[]> edges(Collection<int[]> blocks) {
        Set<List<Integer>> set = new HashSet<>();
        for (int[] b : blocks) set.add(List.of(b[0], b[1], b[2]));
        Set<List<Integer>> done = new HashSet<>();
        List<int[]> out = new ArrayList<>();
        for (int[] b : blocks) {
            for (int axis = 0; axis < 3; axis++) {
                int u = (axis + 1) % 3, v = (axis + 2) % 3;
                for (int i = 0; i < 4; i++) {
                    int[] p = { b[0], b[1], b[2] };
                    p[u] += i & 1;
                    p[v] += i >> 1;
                    if (!done.add(List.of(p[0], p[1], p[2], axis))) continue;
                    // empat sel yang mengelilingi rusuk ini
                    boolean[] in = new boolean[4];
                    int count = 0;
                    for (int k = 0; k < 4; k++) {
                        int[] c = { p[0], p[1], p[2] };
                        c[u] -= k & 1;
                        c[v] -= k >> 1;
                        in[k] = set.contains(List.of(c[0], c[1], c[2]));
                        if (in[k]) count++;
                    }
                    if (count == 1 || count == 3 || (count == 2 && in[0] == in[3])) {
                        out.add(new int[] { p[0], p[1], p[2], axis });
                    }
                }
            }
        }
        return out;
    }

    static final int VEIN = 0, TUNNEL_SMALL = 1, TUNNEL_BIG = 2, AREA = 3, STAIRS = 4;

    /**
     * Bentuk galian selain urat, tanpa titik awal, urut dari yang terdekat. (fx, fz) arah hadap
     * mendatar, rise tinggi titik awal dari kaki pemain, flat berarti pemain menatap ke atas/bawah.
     */
    static List<int[]> shape(int kind, int x, int y, int z, int fx, int fz, int rise, boolean flat, int max, Match match) {
        List<int[]> out = new ArrayList<>();
        int sx = -fz, sz = fx; // arah samping
        // tinggi terowongan disesuaikan supaya lantai tidak ikut tergali
        int low = rise <= 0 ? 0 : -1;
        int length = kind == AREA ? 1 : 64;
        for (int d = 0; d < length && out.size() < max; d++) {
            if (kind == AREA) {
                for (int a = -1; a <= 1; a++) {
                    for (int b = -1; b <= 1; b++) {
                        int[] c = flat ? new int[] { x + a, y, z + b } : new int[] { x + sx * a, y + b, z + sz * a };
                        add(out, c, x, y, z, max, match);
                    }
                }
            } else if (kind == TUNNEL_BIG) {
                for (int h = low; h <= low + 2; h++) {
                    for (int a = -1; a <= 1; a++) add(out, new int[] { x + fx * d + sx * a, y + h, z + fz * d + sz * a }, x, y, z, max, match);
                }
            } else {
                int drop = kind == STAIRS ? d : 0, tall = kind == STAIRS ? 3 : 2;
                int from = rise >= 1 ? -1 : 0;
                for (int h = 0; h < tall; h++) add(out, new int[] { x + fx * d, y + from + h - drop, z + fz * d }, x, y, z, max, match);
            }
        }
        return out;
    }

    private static void add(List<int[]> out, int[] c, int x, int y, int z, int max, Match match) {
        if (out.size() >= max || c[0] == x && c[1] == y && c[2] == z) return;
        if (match.at(c[0], c[1], c[2])) out.add(c);
    }
}

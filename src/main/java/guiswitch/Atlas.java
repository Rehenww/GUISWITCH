package guiswitch;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Ingatan peta satu dimensi: warna per blok, dibagi petak 256x256, disimpan ke disk. Tanpa kode Minecraft. */
final class Atlas {
    static final int SIDE = 256;
    private static final int KEEP = 96; // sekitar 25 MB paling banyak

    private static final class Region {
        final int[] colors = new int[SIDE * SIDE]; // 0 = belum dijelajahi
        boolean dirty;
    }

    private final Path folder;
    private final LinkedHashMap<Long, Region> loaded = new LinkedHashMap<>(16, 0.75f, true);
    private final Set<Long> missing = new HashSet<>(); // supaya disk tidak ditanya berulang
    private long lastKey;
    private Region last;

    Atlas(Path folder) {
        this.folder = folder;
    }

    private Path file(long key) {
        return folder.resolve("r_" + (int) (key >> 32) + "_" + (int) key + ".gz");
    }

    private Region region(int rx, int rz, boolean create) {
        long key = (long) rx << 32 | rz & 0xFFFFFFFFL;
        if (last != null && lastKey == key) return last;
        Region r = loaded.get(key);
        if (r == null && !missing.contains(key)) {
            r = read(key);
            if (r == null) missing.add(key);
        }
        if (r == null) {
            if (!create) return null;
            r = new Region();
            missing.remove(key);
        }
        if (!loaded.containsKey(key)) {
            loaded.put(key, r);
            trim();
        }
        lastKey = key;
        last = r;
        return r;
    }

    private void trim() {
        Iterator<Map.Entry<Long, Region>> it = loaded.entrySet().iterator();
        while (loaded.size() > KEEP && it.hasNext()) {
            Map.Entry<Long, Region> e = it.next();
            if (e.getValue().dirty) write(e.getKey(), e.getValue());
            if (e.getValue() == last) last = null;
            it.remove();
        }
    }

    int get(int x, int z) {
        Region r = region(x >> 8, z >> 8, false);
        return r == null ? 0 : r.colors[(z & 255) * SIDE + (x & 255)];
    }

    /** Warna satu chunk 16x16, urut z lalu x; nilai 0 tidak menimpa yang sudah ada. */
    void put(int chunkX, int chunkZ, int[] colors) {
        Region r = region(chunkX >> 4, chunkZ >> 4, true);
        for (int i = 0; i < 256; i++) {
            if (colors[i] == 0) continue;
            int at = (((chunkZ & 15) << 4) + (i >> 4)) * SIDE + ((chunkX & 15) << 4) + (i & 15);
            if (r.colors[at] != colors[i]) {
                r.colors[at] = colors[i];
                r.dirty = true;
            }
        }
    }

    /**
     * Mengisi gambar w x h berpusat di (cx, cz). scale = piksel per blok, angle = putaran dalam radian
     * (0: utara di atas), round memotong jadi lingkaran. Tempat yang belum dijelajahi diisi empty.
     */
    void render(int[] out, int w, int h, double cx, double cz, double scale, double angle, boolean round, int empty) {
        double cos = Math.cos(angle) / scale, sin = Math.sin(angle) / scale;
        double radius = Math.min(w, h) / 2.0;
        for (int py = 0; py < h; py++) {
            double dy = py + 0.5 - h / 2.0;
            for (int px = 0; px < w; px++) {
                double dx = px + 0.5 - w / 2.0;
                if (round && dx * dx + dy * dy > radius * radius) {
                    out[py * w + px] = 0;
                    continue;
                }
                int bx = (int) Math.floor(cx + dx * cos - dy * sin), bz = (int) Math.floor(cz + dx * sin + dy * cos);
                int color = get(bx, bz);
                if (scale < 1 && color != 0) {
                    // dilihat dari jauh: rata-rata dua titik supaya tidak berbintik
                    int other = get((int) Math.floor(cx + (dx + 0.5) * cos - (dy + 0.5) * sin),
                            (int) Math.floor(cz + (dx + 0.5) * sin + (dy + 0.5) * cos));
                    if (other != 0) color = (color >>> 1 & 0x7F7F7F7F) + (other >>> 1 & 0x7F7F7F7F) + (color & other & 0x01010101);
                }
                // tempat asing: kisi samar tiap 64 blok supaya geserannya terasa
                if (color == 0) color = (bx & 63) == 0 || (bz & 63) == 0 ? empty + 0x0C0C10 : empty;
                out[py * w + px] = color;
            }
        }
    }

    /** Posisi titik dunia pada gambar, relatif terhadap pusatnya (kebalikan render). */
    static double[] project(double dx, double dz, double scale, double angle) {
        double cos = Math.cos(angle), sin = Math.sin(angle);
        return new double[] { (dx * cos + dz * sin) * scale, (-dx * sin + dz * cos) * scale };
    }

    void save() {
        for (Map.Entry<Long, Region> e : loaded.entrySet()) {
            if (e.getValue().dirty) write(e.getKey(), e.getValue());
        }
    }

    private Region read(long key) {
        Path f = file(key);
        if (!Files.exists(f)) return null;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(Files.newInputStream(f))))) {
            Region r = new Region();
            for (int i = 0; i < r.colors.length; i++) r.colors[i] = in.readInt();
            return r;
        } catch (IOException e) {
            System.err.println("[GuiSwitch] Could not read map region " + f + ": " + e);
            return null;
        }
    }

    private void write(long key, Region r) {
        try {
            Files.createDirectories(folder);
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(file(key)))))) {
                for (int c : r.colors) out.writeInt(c);
            }
            r.dirty = false;
        } catch (IOException e) {
            System.err.println("[GuiSwitch] Could not save the map: " + e);
        }
    }
}

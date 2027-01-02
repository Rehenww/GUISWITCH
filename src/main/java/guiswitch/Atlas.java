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

    /** Ringkasan 64x64 per petak (satu titik = 4x4 blok) untuk zoom jauh, supaya disk tidak dibaca berulang. */
    private static final int SMALL = 64, KEEP_SMALL = 600, LOADS = 8;
    private final LinkedHashMap<Long, int[]> overviews = new LinkedHashMap<>(16, 0.75f, true);
    private long smallKey;
    private int[] small;
    private int loads;
    /** true kalau gambar terakhir masih menunggu petak dimuat. */
    boolean pending;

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
        int[] o = overviews.get((long) (chunkX >> 4) << 32 | (chunkZ >> 4) & 0xFFFFFFFFL);
        if (o != null) {
            int ox = (chunkX & 15) * 4, oz = (chunkZ & 15) * 4;
            for (int z = oz; z < oz + 4; z++) for (int x = ox; x < ox + 4; x++) o[z * SMALL + x] = average(r, x, z);
        }
    }

    private static int average(Region r, int sx, int sz) {
        int red = 0, green = 0, blue = 0, n = 0;
        for (int z = sz * 4; z < sz * 4 + 4; z++) {
            for (int x = sx * 4; x < sx * 4 + 4; x++) {
                int c = r.colors[z * SIDE + x];
                if (c == 0) continue;
                red += c >> 16 & 255;
                green += c >> 8 & 255;
                blue += c & 255;
                n++;
            }
        }
        return n == 0 ? 0 : 0xFF000000 | red / n << 16 | green / n << 8 | blue / n;
    }

    /** Warna ringkas; memuat paling banyak LOADS petak baru per gambar. */
    private int coarse(int x, int z) {
        long key = (long) (x >> 8) << 32 | (z >> 8) & 0xFFFFFFFFL;
        if (small == null || smallKey != key) {
            int[] o = overviews.get(key);
            if (o == null) {
                Region r = loaded.get(key);
                if (r == null) {
                    if (missing.contains(key)) return 0;
                    if (loads >= LOADS) {
                        pending = true;
                        return 0;
                    }
                    loads++;
                    r = read(key);
                    if (r == null) {
                        missing.add(key);
                        return 0;
                    }
                }
                o = new int[SMALL * SMALL];
                for (int sz = 0; sz < SMALL; sz++) for (int sx = 0; sx < SMALL; sx++) o[sz * SMALL + sx] = average(r, sx, sz);
                overviews.put(key, o);
                if (overviews.size() > KEEP_SMALL) {
                    Iterator<Long> oldest = overviews.keySet().iterator();
                    oldest.next();
                    oldest.remove();
                }
            }
            small = o;
            smallKey = key;
        }
        return small[((z & 255) >> 2) * SMALL + ((x & 255) >> 2)];
    }

    /**
     * Mengisi gambar w x h berpusat di (cx, cz). scale = piksel per blok, angle = putaran dalam radian
     * (0: utara di atas), round memotong jadi lingkaran. Tempat yang belum dijelajahi diisi empty.
     */
    void render(int[] out, int w, int h, double cx, double cz, double scale, double angle, boolean round, int empty) {
        double cos = Math.cos(angle) / scale, sin = Math.sin(angle) / scale;
        double radius = Math.min(w, h) / 2.0;
        boolean far = scale <= 0.25;
        pending = false;
        loads = 0;
        small = null;
        for (int py = 0; py < h; py++) {
            double dy = py + 0.5 - h / 2.0;
            for (int px = 0; px < w; px++) {
                double dx = px + 0.5 - w / 2.0;
                if (round && dx * dx + dy * dy > radius * radius) {
                    out[py * w + px] = 0;
                    continue;
                }
                int bx = (int) Math.floor(cx + dx * cos - dy * sin), bz = (int) Math.floor(cz + dx * sin + dy * cos);
                int color = far ? coarse(bx, bz) : get(bx, bz);
                if (!far && scale < 1 && color != 0) {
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
            // disingkirkan, bukan ditimpa, supaya masih bisa diselamatkan
            try {
                Files.move(f, f.resolveSibling(f.getFileName() + ".bad"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                // biarkan di tempatnya
            }
            return null;
        }
    }

    private void write(long key, Region r) {
        try {
            Files.createDirectories(folder);
            // tulis ke file sementara dulu: game yang mati mendadak tidak merusak peta
            Path temp = folder.resolve("r.tmp");
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(temp))))) {
                for (int c : r.colors) out.writeInt(c);
            }
            try {
                Files.move(temp, file(key), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file(key), StandardCopyOption.REPLACE_EXISTING);
            }
            r.dirty = false;
        } catch (IOException e) {
            System.err.println("[GuiSwitch] Could not save the map: " + e);
        }
    }
}

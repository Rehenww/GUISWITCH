package guiswitch;

/** Pewarnaan medan dan bingkai minimap. Hitungan murni, tanpa kelas Minecraft. */
final class MapArt {
    private MapArt() {}

    static int mix(int a, int b, double k) {
        k = Math.max(0, Math.min(1, k));
        int out = 0;
        for (int s = 0; s <= 16; s += 8) out |= (int) Math.round((a >> s & 255) * (1 - k) + (b >> s & 255) * k) << s;
        return out;
    }

    /**
     * Relief: lebih tinggi dari tetangga utara/barat jadi terang, lebih rendah jadi gelap; dataran tinggi
     * sedikit lebih terang; grain memberi butiran halus supaya tidak rata seperti cat.
     */
    static int terrain(int rgb, int height, int north, int west, int x, int z, double grain) {
        double slope = Math.max(-0.3, Math.min(0.24, (height - north) * 0.085 + (height - west) * 0.055));
        double high = Math.max(-0.1, Math.min(0.12, (height - 64) * 0.0018));
        int hash = (x * 73428767 ^ z * 91227153) >>> 13 & 15;
        return Mesh.shade(rgb, 1 + slope + high + (hash / 15.0 - 0.5) * grain);
    }

    /** Air bening di tepi dangkal, makin pekat dan gelap di tempat dalam. */
    static int water(int floor, int tint, int depth) {
        int deep = Mesh.shade(tint, Math.max(0.55, 0.98 - depth * 0.028)) & 0xFFFFFF;
        return mix(floor, deep, 0.52 + depth * 0.075);
    }

    /**
     * Membingkai gambar peta persegi: bagian dalam (dikurangi margin) tetap, tepinya digelapkan sedikit,
     * lalu garis gelap, garis warna aksen, garis gelap, dan bayangan lembut.
     */
    static void frame(int[] px, int side, int margin, boolean round, int accent) {
        double half = side / 2.0 - margin, corner = round ? half : 14;
        for (int y = 0; y < side; y++) {
            for (int x = 0; x < side; x++) {
                double qx = Math.abs(x + 0.5 - side / 2.0) - (half - corner), qy = Math.abs(y + 0.5 - side / 2.0) - (half - corner);
                double d = Math.hypot(Math.max(qx, 0), Math.max(qy, 0)) + Math.min(Math.max(qx, qy), 0) - corner;
                int i = y * side + x;
                if (d < -10) continue;
                if (d < 0) px[i] = Mesh.shade(px[i], 1 - 0.3 * (d + 10) / 10);
                else if (d < 2) px[i] = 0xFF0C0E14;
                else if (d < 4.5) px[i] = 0xFF000000 | accent & 0xFFFFFF;
                else if (d < 6) px[i] = 0xFF0C0E14;
                else px[i] = (int) Math.max(0, 110 - (d - 6) * 55) << 24;
            }
        }
    }
}

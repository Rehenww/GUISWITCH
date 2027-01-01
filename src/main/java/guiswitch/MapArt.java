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
        // cahaya dari barat laut: lereng menghadap cahaya terang, sebaliknya jatuh bayangan
        double slope = Math.max(-0.42, Math.min(0.34, (height - north) * 0.125 + (height - west) * 0.085));
        double high = Math.max(-0.16, Math.min(0.2, (height - 64) * 0.003));
        int mixed = x * 374761393 + z * 668265263;
        int hash = (mixed ^ mixed >>> 13) * 1274126177 >>> 28; // acak merata, tidak membentuk garis
        return Mesh.shade(vivid(rgb, 1.22), 1 + slope + high + (hash / 15.0 - 0.5) * grain * 0.7);
    }

    /** Warna lebih hidup: tiap kanal dijauhkan dari abu-abunya. */
    static int vivid(int rgb, double k) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        double grey = r * 0.3 + g * 0.59 + b * 0.11;
        int out = 0;
        for (int c : new int[] { r, g, b }) out = out << 8 | (int) Math.max(0, Math.min(255, Math.round(grey + (c - grey) * k)));
        return out;
    }

    /** Air bening di tepi dangkal, makin pekat dan gelap di tempat dalam. */
    static int water(int floor, int tint, int depth) {
        // dangkal: kehijauan terang dan dasarnya terlihat; dalam: biru tua
        int shallow = mix(tint, 0x5FD6D0, 0.45);
        int deep = Mesh.shade(tint, Math.max(0.42, 0.95 - depth * 0.045)) & 0xFFFFFF;
        int water = mix(shallow, deep, depth / 7.0);
        return mix(floor, water, 0.55 + depth * 0.09);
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

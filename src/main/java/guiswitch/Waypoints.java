package guiswitch;

import net.minecraft.*;

import java.util.*;

/** Waypoint per dunia atau server: daftar, kotak HUD, penanda di layar, tiang cahaya, dan tanda di kompas. */
final class Waypoints {
    static final class Point {
        String name, dim;
        int x, y, z, color;
    }

    static final int MAX = 30;
    private static final int[] TINTS = { 0xFF4FD6FF, 0xFFFFC857, 0xFF6EE787, 0xFFFF7AB6, 0xFFB58CFF, 0xFFFF8A5C };
    private final GuiSwitch mod;
    private String world = "world";
    private Object lastWorld;
    private boolean dead, broken, beamBroken;
    private String cachedText;
    private List<Point> cached = new ArrayList<>();

    Waypoints(GuiSwitch mod) {
        this.mod = mod;
    }

    private String key(String end) {
        return "wp." + world + end;
    }

    // ---------- daftar ----------

    List<Point> all() {
        String text = mod.text(key(".list"));
        if (text == null) text = "";
        if (text.equals(cachedText)) return cached;
        List<Point> out = new ArrayList<>();
        for (String row : text.split("\\|")) {
            String[] f = row.split(";");
            if (f.length != 6) continue;
            try {
                Point p = new Point();
                p.name = f[0];
                p.x = Integer.parseInt(f[1]);
                p.y = Integer.parseInt(f[2]);
                p.z = Integer.parseInt(f[3]);
                p.dim = f[4];
                p.color = Integer.parseInt(f[5]);
                out.add(p);
            } catch (NumberFormatException ignored) {
                // baris rusak dilewati
            }
        }
        cachedText = text;
        cached = out;
        return out;
    }

    private void store(List<Point> list) {
        StringBuilder s = new StringBuilder();
        for (Point p : list) {
            if (s.length() > 0) s.append('|');
            s.append(p.name).append(';').append(p.x).append(';').append(p.y).append(';').append(p.z).append(';')
                    .append(p.dim).append(';').append(p.color);
        }
        mod.put(key(".list"), s.toString());
        mod.save();
    }

    private Point find(String name) {
        for (Point p : all()) if (p.name.equals(name)) return p;
        return null;
    }

    static String clean(String name) {
        return Profiles.clean(name == null ? "" : name);
    }

    /** Menambah waypoint dan langsung melacaknya; null kalau daftar penuh. */
    Point add(String name, int x, int y, int z, String dim) {
        List<Point> list = new ArrayList<>(all());
        // titik mati tetap disimpan walau daftar sudah penuh
        if (list.size() >= MAX && !"Last death".equals(name)) return null;
        List<String> taken = new ArrayList<>();
        for (Point p : list) taken.add(p.name);
        name = clean(name);
        if (name.isEmpty()) name = Profiles.unused("Waypoint", taken);
        else if (taken.contains(name)) name = Profiles.unused(name, taken);
        Point p = new Point();
        p.name = name;
        p.x = x;
        p.y = y;
        p.z = z;
        p.dim = dim;
        p.color = list.size() % TINTS.length;
        list.add(p);
        store(list);
        track(p.name);
        return p;
    }

    Point addHere() {
        class_310 mc = class_310.method_1551();
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) return null;
        refresh(mc);
        return add("", floor(p.method_23317()), floor(p.method_23318()), floor(p.method_23321()), dimension(mc));
    }

    /** "x z", "x y z", atau nama lalu angkanya. */
    boolean addTyped(String text) {
        String[] parts = text.trim().split("\\s+");
        int first = parts.length;
        while (first > 0 && parts.length - first < 3 && parts[first - 1].matches("-?\\d{1,8}")) first--;
        int numbers = parts.length - first;
        class_310 mc = class_310.method_1551();
        if (numbers < 2 || mc.field_1724 == null || mc.field_1687 == null) return false;
        refresh(mc);
        String name = String.join(" ", Arrays.copyOfRange(parts, 0, first));
        int x = Integer.parseInt(parts[first]), z = Integer.parseInt(parts[parts.length - 1]);
        int y = numbers == 3 ? Integer.parseInt(parts[first + 1]) : floor(mc.field_1724.method_23318());
        return add(name, x, y, z, dimension(mc)) != null;
    }

    void delete(String name) {
        List<Point> list = new ArrayList<>(all());
        list.removeIf(p -> p.name.equals(name));
        store(list);
    }

    boolean rename(String from, String to) {
        to = clean(to);
        Point p = find(from);
        if (p == null || to.isEmpty() || find(to) != null) return false;
        boolean tracked = from.equals(mod.text(key(".target")));
        p.name = to;
        List<Point> list = new ArrayList<>(all());
        store(list);
        if (tracked) track(to);
        return true;
    }

    void track(String name) {
        mod.put(key(".target"), name == null ? "" : name);
        mod.save();
    }

    Point target() {
        String name = mod.text(key(".target"));
        return name == null || name.isEmpty() ? null : find(name);
    }

    // ---------- dunia ----------

    static String dimension(class_310 mc) {
        try {
            return mc.field_1687.method_27983().method_29177().toString();
        } catch (LinkageError e) {
            return "minecraft:overworld";
        }
    }

    /** Kunci daftar: nama dunia tunggal atau alamat server. */
    /** Nama unik dunia atau server yang sedang dimainkan. */
    String world(class_310 mc) {
        refresh(mc);
        return world;
    }

    private void refresh(class_310 mc) {
        if (mc.field_1687 == lastWorld) return;
        lastWorld = mc.field_1687;
        String id = "world";
        try {
            class_1132 server = mc.method_1576();
            if (server != null) {
                id = "sp_" + server.method_27728().method_150();
            } else {
                class_642 entry = mc.method_1558();
                if (entry != null) id = "mp_" + entry.field_3761;
            }
        } catch (LinkageError | RuntimeException e) {
            System.err.println("[GuiSwitch] Could not identify the world: " + e);
        }
        world = id.replaceAll("[^\\p{L}\\p{N}]", "_");
        cachedText = null;
        dead = false;
    }

    void tick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) {
            lastWorld = null;
            return;
        }
        refresh(mc);
        boolean now = p.method_6032() <= 0;
        if (now && !dead && mod.on("wp.death")) {
            delete("Last death");
            String before = mod.text(key(".target"));
            add("Last death", floor(p.method_23317()), floor(p.method_23318()), floor(p.method_23321()), dimension(mc));
            if (before != null && !before.isEmpty() && !before.equals("Last death")) track(before);
        }
        dead = now;
    }

    // ---------- hitungan ----------

    private static int floor(double v) {
        return (int) Math.floor(v);
    }

    static int distance(Point w, class_746 p) {
        double dx = w.x + 0.5 - p.method_23317(), dz = w.z + 0.5 - p.method_23321();
        return (int) Math.round(Math.sqrt(dx * dx + dz * dz));
    }

    static String bearing(Point w, class_746 p) {
        return Scanner.bearing(w.x + 0.5 - p.method_23317(), w.z + 0.5 - p.method_23321());
    }

    static int tint(Point w) {
        return TINTS[Math.floorMod(w.color, TINTS.length)];
    }

    /** Petunjuk belok relatif terhadap arah pandang. */
    static String turn(Point w, class_746 p) {
        double angle = Math.toDegrees(Math.atan2(-(w.x + 0.5 - p.method_23317()), w.z + 0.5 - p.method_23321()));
        double d = ((angle - p.method_36454()) % 360 + 540) % 360 - 180;
        return Math.abs(d) < 20 ? "ahead" : Math.abs(d) > 150 ? "behind" : d > 0 ? "turn right" : "turn left";
    }

    // ---------- gambar ----------

    /** Kotak HUD waypoint yang dilacak; null kalau tidak ada. */
    int[] draw(class_332 ctx, class_327 font, class_310 mc, int x, int y) {
        Point w = target();
        class_746 p = mc.field_1724;
        if (w == null || p == null) return null;
        String top, low;
        if (!w.dim.equals(dimension(mc))) {
            top = w.name;
            low = "In " + Island.pretty(w.dim);
        } else {
            top = w.name + "  " + distance(w, p) + " m " + bearing(w, p);
            low = String.format(Locale.ROOT, "X %+d  Z %+d  Y %+d  %s", w.x - floor(p.method_23317()),
                    w.z - floor(p.method_23321()), w.y - floor(p.method_23318()), turn(w, p));
        }
        int width = Math.max(font.method_1727(top) + 10, font.method_1727(low)) + 12;
        x = Math.max(0, Math.min(x, ctx.method_51421() - width));
        GuiSwitch.box(ctx, x, y, width, 26, 6, 1);
        ctx.method_25294(x + 6, y + 6, x + 10, y + 10, tint(w));
        GuiSwitch.draw(ctx, font, top, x + 14, y + 4, GuiSwitch.WHITE);
        GuiSwitch.draw(ctx, font, low, x + 6, y + 15, 0xFFC8D2E0);
        return new int[] { width, 26 };
    }

    /** Titik berwarna pada pita kompas. */
    void compass(class_332 ctx, class_327 font, class_310 mc, float heading, int x, int y) {
        if (!mod.on("wp.compass")) return;
        class_746 p = mc.field_1724;
        String dim = dimension(mc);
        Point tracked = target();
        for (Point w : all()) {
            if (!w.dim.equals(dim)) continue;
            double deg = Math.toDegrees(Math.atan2(w.x + 0.5 - p.method_23317(), -(w.z + 0.5 - p.method_23321())));
            double off = (((deg - heading) % 360 + 540) % 360 - 180) * 1.25;
            boolean main = tracked != null && tracked.name.equals(w.name);
            if (Math.abs(off) > 80 && !main) continue;
            int px = x + 80 + (int) Math.round(Math.max(-80, Math.min(80, off)));
            diamond(ctx, px, y + 15, main ? 3 : 2, tint(w));
            if (main) {
                String s = distance(w, p) + " m";
                GuiSwitch.draw(ctx, font, s, px - font.method_1727(s) / 2, y + 20, tint(w));
            }
        }
    }

    private static void diamond(class_332 ctx, int cx, int cy, int r, int color) {
        for (int i = -r; i <= r; i++) {
            int half = r - Math.abs(i);
            ctx.method_25294(cx - half, cy + i, cx + half + 1, cy + i + 1, color);
        }
    }

    /** Penanda lokasi: titik dunia diproyeksikan ke layar dari posisi kamera. */
    void markers(class_332 ctx, class_310 mc) {
        if (broken || !mod.on("wp.markers") || all().isEmpty()) return;
        try {
            class_746 p = mc.field_1724;
            class_4184 camera = mc.field_1773.method_19418();
            class_243 eye = Compat.cameraPos(camera);
            double yaw = Math.toRadians(camera.method_19330()), pitch = Math.toRadians(camera.method_19329());
            double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
            int fov = 70;
            try {
                Object v = mc.field_1690.method_41808().method_41753();
                if (v instanceof Integer) fov = (Integer) v;
            } catch (LinkageError ignored) {
                // tetap 70
            }
            int sw = ctx.method_51421(), sh = ctx.method_51443();
            double focal = sh / 2.0 / Math.tan(Math.toRadians(fov) / 2);
            class_327 font = mc.field_1772;
            String dim = dimension(mc);
            Point tracked = target();
            int shown = 0;
            for (Point w : all()) {
                boolean main = tracked != null && tracked.name.equals(w.name);
                if (!w.dim.equals(dim) || (!main && shown >= 8)) continue;
                int dist = distance(w, p);
                if (dist < 3) continue;
                double dx = w.x + 0.5 - eye.field_1352, dy = w.y + 1.5 - eye.field_1351, dz = w.z + 0.5 - eye.field_1350;
                double ahead = -dx * sy * cp - dy * sp + dz * cy * cp;
                double right = -dx * cy - dz * sy;
                double up = -dx * sy * sp + dy * cp + dz * cy * sp;
                double px, py;
                if (ahead > 0.1) {
                    px = sw / 2.0 + right / ahead * focal;
                    py = sh / 2.0 - up / ahead * focal;
                } else {
                    px = right >= 0 ? sw * 2 : -sw;
                    py = sh / 2.0;
                }
                boolean outside = px < 8 || px > sw - 8 || py < 8 || py > sh - 24;
                if (outside && !main) continue;
                shown++;
                String label = (main ? w.name + "  " : "") + dist + " m";
                int half = font.method_1727(label) / 2 + 2;
                int x = (int) Math.max(half + 2, Math.min(sw - half - 2, px));
                int y = (int) Math.max(12, Math.min(sh - 56, py));
                diamond(ctx, x, y, main ? 4 : 3, tint(w));
                ctx.method_25294(x - half, y + 6, x + half, y + 16, 0x70000000);
                ctx.method_27535(font, class_2561.method_43470(label), x - half + 2, y + 7, main ? tint(w) : 0xFFFFFFFF);
            }
        } catch (LinkageError | RuntimeException e) {
            broken = true;
            System.err.println("[GuiSwitch] Waypoint markers disabled: " + e);
        }
    }

    /** Tiang cahaya di waypoint yang dilacak. */
    void beam(class_4597 consumers, class_4587.class_4665 entry, class_243 camera) {
        if (beamBroken || !mod.on("wp.beam")) return;
        try {
            class_310 mc = class_310.method_1551();
            Point w = target();
            if (w == null || consumers == null || mc.field_1687 == null || !w.dim.equals(dimension(mc))) return;
            double dx = w.x + 0.5 - camera.field_1352, dz = w.z + 0.5 - camera.field_1350;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < 4) return;
            // yang jauh ditarik mendekat (arahnya tetap) supaya tidak terpotong jarak pandang
            double max = Math.max(48, mc.field_1690.method_38521() * 14);
            if (dist > max) {
                dx *= max / dist;
                dz *= max / dist;
                dist = max;
            }
            float x = (float) dx, z = (float) dz, half = (float) Math.max(0.2, dist * 0.004);
            float low = (float) (w.y - camera.field_1351), high = low + 128;
            int strong = tint(w) & 0xFFFFFF | 0x90000000, faint = tint(w) & 0xFFFFFF | 0x08000000;
            class_4588 out = Compat.buffer(consumers, Compat.quads());
            for (int side = 0; side < 2; side++) {
                float ox = side == 0 ? half : 0, oz = side == 0 ? 0 : half;
                out.method_56824(entry, x - ox, low, z - oz).method_39415(strong);
                out.method_56824(entry, x + ox, low, z + oz).method_39415(strong);
                out.method_56824(entry, x + ox, high, z + oz).method_39415(faint);
                out.method_56824(entry, x - ox, high, z - oz).method_39415(faint);
            }
        } catch (Throwable t) {
            beamBroken = true;
            System.err.println("[GuiSwitch] Waypoint beam disabled: " + t);
        }
    }
}

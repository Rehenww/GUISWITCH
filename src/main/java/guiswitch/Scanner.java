package guiswitch;

import net.minecraft.*;

import java.util.*;

/**
 * World Scanner: membaca entitas yang sudah dikirim ke klien di sekitar pemain, lalu memberi peringatan
 * mob mendekat dan village (dikenali dari villager yang terlihat, karena klien tidak tahu data struktur).
 */
final class Scanner {
    static final int RADIUS = 48, VILLAGE_RADIUS = 64;

    static final class Found {
        String name, direction;
        int distance, count;
        boolean hostile;
    }

    private final GuiSwitch mod;
    int hostile, animals, villagers, items, players, others, light = -1, lava = -1;
    final List<Found> nearest = new ArrayList<>();
    private final Map<Integer, Double> last = new HashMap<>();
    private final Set<Integer> alerted = new HashSet<>();
    private Object world;
    private int ticks, villageGone, cooldown;
    private boolean village, failed;

    Scanner(GuiSwitch mod) {
        this.mod = mod;
    }

    boolean enabled() {
        return mod.on("scanner.on");
    }

    int range() {
        return Math.max(4, Math.min(32, mod.number("scanner.range", 12)));
    }

    void tick(class_310 mc) {
        if (failed || !enabled()) return;
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null) {
            world = null;
            return;
        }
        if (world != mc.field_1687) {
            world = mc.field_1687;
            last.clear();
            alerted.clear();
            village = false;
            villageGone = 0;
        }
        if (cooldown > 0) cooldown--;
        if (++ticks % 10 != 0) return;
        try {
            scan(mc, p);
        } catch (LinkageError | RuntimeException e) {
            failed = true;
            System.err.println("[GuiSwitch] World Scanner disabled: " + e);
        }
    }

    private void scan(class_310 mc, class_746 p) {
        double px = p.method_23317(), py = p.method_23318(), pz = p.method_23321();
        int h = 0, a = 0, v = 0, i = 0, pl = 0, o = 0;
        Map<String, Found> byName = new HashMap<>();
        Map<Integer, Double> now = new HashMap<>();
        double vx = 0, vz = 0;
        int inVillage = 0;
        String alertName = null, alertSub = null;
        double alertDistance = Double.MAX_VALUE;
        int fresh = 0;
        for (class_1297 e : mc.field_1687.method_18112()) {
            if ((Object) e == p || !e.method_5805()) continue;
            double dx = e.method_23317() - px, dy = e.method_23318() - py, dz = e.method_23321() - pz;
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (e instanceof class_1646 && d <= VILLAGE_RADIUS) {
                inVillage++;
                vx += dx;
                vz += dz;
            }
            if (d > RADIUS) continue;
            boolean enemy = e instanceof class_1569;
            if (enemy) h++;
            else if (e instanceof class_1646) v++;
            else if (e instanceof class_1429) a++;
            else if (e instanceof class_1542) i++;
            else if (e instanceof class_1657) pl++;
            else if (e instanceof class_1309) o++;
            else continue;
            if (e instanceof class_1657 && !mod.on("scanner.players")) continue;
            String name = e.method_5477().getString();
            Found f = byName.computeIfAbsent(name, n -> {
                Found n2 = new Found();
                n2.name = n;
                n2.distance = Integer.MAX_VALUE;
                return n2;
            });
            f.count++;
            f.hostile = enemy;
            if (d < f.distance) {
                f.distance = (int) Math.round(d);
                f.direction = bearing(dx, dz);
            }
            if (!enemy) continue;
            int id = e.method_5628();
            now.put(id, d);
            if (d <= range() && !alerted.contains(id)) {
                fresh++;
                if (d < alertDistance) {
                    alertDistance = d;
                    Double before = last.get(id);
                    alertName = name;
                    alertSub = (before != null && before - d > 0.3 ? "Approaching - " : "Nearby - ")
                            + Math.round(d) + " m, " + bearing(dx, dz);
                }
            }
        }
        hostile = h;
        animals = a;
        villagers = v;
        items = i;
        players = pl;
        others = o;
        nearest.clear();
        nearest.addAll(byName.values());
        nearest.sort(Comparator.<Found>comparingInt(f -> f.hostile ? 0 : 1).thenComparingInt(f -> f.distance));

        // peringatan: sekali per mob, lagi hanya setelah ia sempat menjauh
        alerted.removeIf(id -> !now.containsKey(id) || now.get(id) > range() + 8);
        if (fresh > 0 && cooldown == 0) {
            String title = fresh > 1 ? fresh + " hostile mobs" : alertName;
            if (fresh > 1) alertSub = "Closest: " + alertName + ", " + alertSub.substring(alertSub.indexOf("- ") + 2);
            mod.island.alert(Island.MOB, title, alertSub, 0xFFFF6B4A);
            for (Map.Entry<Integer, Double> m : now.entrySet()) if (m.getValue() <= range()) alerted.add(m.getKey());
            cooldown = 80;
        }
        last.clear();
        last.putAll(now);

        if (inVillage >= 2) {
            villageGone = 0;
            if (!village) {
                village = true;
                double cx = vx / inVillage, cz = vz / inVillage;
                mod.island.alert(Island.VILLAGE, "Village nearby", inVillage + " villagers, "
                        + Math.round(Math.sqrt(cx * cx + cz * cz)) + " m " + bearing(cx, cz), 0xFF6EE787);
            }
        } else if (inVillage == 0 && ++villageGone >= 60) { // 30 detik tanpa villager
            village = false;
        }
        readBlocks(mc, p);
    }

    /** Cahaya di posisi pemain dan lava terdekat (bahaya); tidak mencari bijih atau peti. */
    private void readBlocks(class_310 mc, class_746 p) {
        try {
            class_2338 at = p.method_24515();
            if (at == null) return;
            light = mc.field_1687.method_8314(class_1944.field_9282, at);
            if (ticks % 40 != 0) return;
            double best = Double.MAX_VALUE;
            for (int x = -6; x <= 6; x++) {
                for (int y = -4; y <= 2; y++) {
                    for (int z = -6; z <= 6; z++) {
                        double d = Math.sqrt(x * x + y * y + z * z);
                        if (d >= best) continue;
                        if (mc.field_1687.method_8320(at.method_10069(x, y, z)).method_26227().method_15767(class_3486.field_15518)) best = d;
                    }
                }
            }
            lava = best == Double.MAX_VALUE ? -1 : (int) Math.round(best);
        } catch (LinkageError e) {
            light = -1;
        }
    }

    /** Arah mata angin; utara = -Z. */
    static String bearing(double dx, double dz) {
        String[] names = { "N", "NE", "E", "SE", "S", "SW", "W", "NW" };
        double deg = Math.toDegrees(Math.atan2(dx, -dz));
        return names[Math.floorMod((int) Math.round(deg / 45), 8)];
    }

    /** Kotak ringkas di HUD. */
    int[] draw(class_332 ctx, class_327 font, int x, int y) {
        String top = "Hostile " + hostile + "   Animals " + animals;
        String mid = "Villagers " + villagers + "   Items " + items;
        Found near = null;
        for (Found f : nearest) {
            if (f.hostile) {
                near = f;
                break;
            }
        }
        String low = !enabled() ? "Scanner is off" : lava >= 0 ? "Lava " + lava + " m!" :
                near == null ? "No hostile mobs" : near.name + " " + near.distance + " m " + near.direction;
        int w = Math.max(font.method_1727(top), Math.max(font.method_1727(mid), font.method_1727(low))) + 12;
        GuiSwitch.box(ctx, x, y, w, 36, 4, 1);
        GuiSwitch.draw(ctx, font, top, x + 6, y + 4, GuiSwitch.WHITE);
        GuiSwitch.draw(ctx, font, mid, x + 6, y + 14, GuiSwitch.WHITE);
        GuiSwitch.draw(ctx, font, low, x + 6, y + 24, lava >= 0 || near != null ? 0xFFFF7A6B : 0xFF8CF0A0);
        return new int[] { w, 36 };
    }
}

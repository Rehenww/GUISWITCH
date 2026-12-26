package guiswitch;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/** Membaca file statistik asli Minecraft (saves/<dunia>/stats/<uuid>.json). Tidak ada angka karangan. */
final class Stats {
    private Stats() {}

    static final class Result {
        String world;
        final List<String[]> rows = new ArrayList<>();
    }

    private static Result cached;
    private static long cachedAt;

    /** null kalau belum ada file statistik. */
    static Result read(Path gameDir) {
        long now = System.currentTimeMillis();
        if (now - cachedAt < 3000) return cached;
        cachedAt = now;
        cached = null;
        Path saves = gameDir.resolve("saves");
        if (!Files.isDirectory(saves)) return null;
        Path newest = null;
        long newestAt = Long.MIN_VALUE;
        try (Stream<Path> worlds = Files.list(saves)) {
            for (Path world : (Iterable<Path>) worlds::iterator) {
                Path dir = world.resolve("stats");
                if (!Files.isDirectory(dir)) continue;
                try (Stream<Path> files = Files.list(dir)) {
                    for (Path f : (Iterable<Path>) files::iterator) {
                        if (!f.toString().endsWith(".json")) continue;
                        long at = Files.getLastModifiedTime(f).toMillis();
                        if (at > newestAt) {
                            newestAt = at;
                            newest = f;
                        }
                    }
                }
            }
            if (newest == null) return null;
            cached = parse(new String(Files.readAllBytes(newest), StandardCharsets.UTF_8));
            cached.world = newest.getParent().getParent().getFileName().toString();
        } catch (IOException | RuntimeException e) {
            System.err.println("[GuiSwitch] Could not read statistics: " + e);
            cached = null;
        }
        return cached;
    }

    static Result parse(String json) {
        Object root = new Json(json).value();
        Map<?, ?> stats = map(map(root).get("stats"));
        Map<?, ?> custom = map(stats.get("minecraft:custom"));
        Result r = new Result();
        long ticks = number(custom, "minecraft:play_time");
        long cm = 0;
        for (Map.Entry<?, ?> e : custom.entrySet()) {
            String k = e.getKey().toString();
            // fall = jarak jatuh, tidak dihitung sebagai perjalanan
            if (k.endsWith("_one_cm") && !k.equals("minecraft:fall_one_cm")) cm += ((Number) e.getValue()).longValue();
        }
        row(r, "Play time", ticks / 72000 + "h " + ticks / 1200 % 60 + "m");
        row(r, "Distance", cm >= 100000 ? String.format(Locale.ROOT, "%.2f km", cm / 100000.0) : cm / 100 + " m");
        row(r, "Mobs defeated", Long.toString(number(custom, "minecraft:mob_kills")));
        row(r, "Blocks mined", Long.toString(total(stats, "minecraft:mined")));
        row(r, "Items crafted", Long.toString(total(stats, "minecraft:crafted")));
        row(r, "Deaths", Long.toString(number(custom, "minecraft:deaths")));
        row(r, "Jumps", Long.toString(number(custom, "minecraft:jump")));
        row(r, "Player kills", Long.toString(number(custom, "minecraft:player_kills")));
        row(r, "Damage dealt", Long.toString(number(custom, "minecraft:damage_dealt") / 10));
        row(r, "Damage taken", Long.toString(number(custom, "minecraft:damage_taken") / 10));
        return r;
    }

    private static void row(Result r, String name, String value) {
        r.rows.add(new String[] { name, value });
    }

    private static Map<?, ?> map(Object o) {
        return o instanceof Map ? (Map<?, ?>) o : Collections.emptyMap();
    }

    private static long number(Map<?, ?> m, String key) {
        Object v = m.get(key);
        return v instanceof Number ? ((Number) v).longValue() : 0;
    }

    private static long total(Map<?, ?> stats, String key) {
        long sum = 0;
        for (Object v : map(stats.get(key)).values()) if (v instanceof Number) sum += ((Number) v).longValue();
        return sum;
    }

    /** Pembaca JSON kecil: objek, teks, dan angka (cukup untuk file statistik). */
    private static final class Json {
        private final String s;
        private int i;

        Json(String s) {
            this.s = s;
        }

        private char next() {
            while (Character.isWhitespace(s.charAt(i))) i++;
            return s.charAt(i);
        }

        Object value() {
            char c = next();
            if (c == '"') return string();
            if (c == '{') {
                Map<String, Object> m = new LinkedHashMap<>();
                i++;
                if (next() == '}') {
                    i++;
                    return m;
                }
                while (true) {
                    next();
                    String key = string();
                    if (next() != ':') throw new IllegalArgumentException("bad json");
                    i++;
                    m.put(key, value());
                    char sep = next();
                    i++;
                    if (sep == '}') return m;
                    if (sep != ',') throw new IllegalArgumentException("bad json");
                }
            }
            int start = i;
            while (i < s.length() && "-+.0123456789eE".indexOf(s.charAt(i)) >= 0) i++;
            return Double.valueOf(s.substring(start, i));
        }

        private String string() {
            StringBuilder out = new StringBuilder();
            i++;
            while (s.charAt(i) != '"') {
                if (s.charAt(i) == '\\') i++;
                out.append(s.charAt(i++));
            }
            i++;
            return out.toString();
        }
    }
}

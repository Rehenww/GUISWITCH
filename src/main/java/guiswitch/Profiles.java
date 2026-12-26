package guiswitch;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/** Profil (seluruh pengaturan) dan file tema yang bisa dibagikan. */
final class Profiles {
    private Profiles() {}

    static List<String> names(String folder, String ext) {
        List<String> out = new ArrayList<>();
        Path dir = Config.dir(folder);
        if (!Files.isDirectory(dir)) return out;
        try (Stream<Path> files = Files.list(dir)) {
            files.map(f -> f.getFileName().toString()).filter(n -> n.endsWith(ext))
                    .forEach(n -> out.add(n.substring(0, n.length() - ext.length())));
        } catch (IOException e) {
            System.err.println("[GuiSwitch] Could not list " + folder + ": " + e);
        }
        out.sort(String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    static List<String> list() {
        return names("profiles", ".properties");
    }

    private static Path profile(String name) {
        return Config.dir("profiles").resolve(name + ".properties");
    }

    /** Nama baru yang belum dipakai, misalnya "Profile 2". */
    static String unused(String prefix, List<String> taken) {
        for (int i = 1; ; i++) {
            String name = prefix + " " + i;
            if (!taken.contains(name)) return name;
        }
    }

    static boolean save(String name, Properties cfg) {
        return Config.write(cfg, profile(name));
    }

    static boolean load(String name, Properties cfg) {
        Properties p = new Properties();
        if (!Config.read(p, profile(name))) return false;
        cfg.clear();
        cfg.putAll(p);
        return true;
    }

    static void delete(String name) {
        try {
            Files.deleteIfExists(profile(name));
            Files.deleteIfExists(Config.dir("profiles").resolve(name + ".properties.bak"));
        } catch (IOException e) {
            System.err.println("[GuiSwitch] Could not delete profile: " + e);
        }
    }

    /** Huruf, angka, spasi, - dan _ saja, supaya aman jadi nama file. */
    static String clean(String name) {
        StringBuilder s = new StringBuilder();
        for (char c : name.toCharArray()) if (Character.isLetterOrDigit(c) || c == ' ' || c == '-' || c == '_') s.append(c);
        String out = s.toString().trim();
        return out.length() > 20 ? out.substring(0, 20).trim() : out;
    }

    static boolean rename(String from, String to) {
        to = clean(to);
        if (to.isEmpty() || list().contains(to)) return false;
        try {
            Files.move(profile(from), profile(to));
            return true;
        } catch (IOException e) {
            System.err.println("[GuiSwitch] Could not rename profile: " + e);
            return false;
        }
    }

    static String exportTheme() {
        Properties p = new Properties();
        p.setProperty("theme", Theme.encode());
        String name = unused("Theme", names("themes", ".theme"));
        return Config.write(p, Config.dir("themes").resolve(name + ".theme")) ? name : null;
    }

    static boolean importTheme(String name) {
        Properties p = new Properties();
        if (!Config.read(p, Config.dir("themes").resolve(name + ".theme"))) return false;
        return Theme.use(Theme.decode(p.getProperty("theme")));
    }
}

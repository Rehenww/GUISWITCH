package guiswitch;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Properties;

/** Simpan dan muat file pengaturan dengan aman: tulis ke file sementara, cadangan .bak, lalu ganti. */
final class Config {
    private Config() {}

    static final int VERSION = 152;

    static Path dir(String child) {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("guiswitch").resolve(child);
    }

    static boolean read(Properties into, Path file) {
        if (!Files.exists(file)) return false;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[GuiSwitch] Could not read " + file.getFileName() + ": " + e);
            return false;
        }
        // file kosong atau berisi nol (mati mendadak) dianggap rusak
        if (p.isEmpty() || p.stringPropertyNames().stream().anyMatch(k -> k.indexOf('\0') >= 0)) return false;
        into.clear();
        into.putAll(p);
        return true;
    }

    /** Memuat file utama; kalau rusak memakai cadangan. */
    static void load(Properties cfg, Path file) {
        cfg.clear();
        if (read(cfg, file)) return;
        Path backup = backup(file);
        if (read(cfg, backup)) System.err.println("[GuiSwitch] Config restored from backup");
    }

    private static Path backup(Path file) {
        return file.resolveSibling(file.getFileName() + ".bak");
    }

    static boolean write(Properties cfg, Path file) {
        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            try (Writer w = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                cfg.store(w, "GuiSwitch " + VERSION);
            }
            if (read(new Properties(), file)) Files.copy(file, backup(file), StandardCopyOption.REPLACE_EXISTING);
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            System.err.println("[GuiSwitch] Could not save " + file.getFileName() + ": " + e);
            return false;
        }
    }
}

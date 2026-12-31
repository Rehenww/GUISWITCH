package guiswitch;

import java.util.Locale;

/** Stopwatch satu tombol: mulai, berhenti, lalu kembali ke nol. */
final class Stopwatch {
    private Stopwatch() {}

    private static long startedAt, saved;
    private static boolean running;

    static void press(long now) {
        if (running) {
            saved = now - startedAt;
            running = false;
        } else if (saved > 0) {
            saved = 0;
        } else {
            startedAt = now;
            running = true;
        }
    }

    static String text(long now) {
        long ms = running ? now - startedAt : saved;
        return String.format(Locale.ROOT, "%02d:%02d.%d", ms / 60000, ms / 1000 % 60, ms / 100 % 10);
    }
}

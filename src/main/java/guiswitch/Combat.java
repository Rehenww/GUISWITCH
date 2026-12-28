package guiswitch;

import net.minecraft.*;

/** Mendeteksi pertarungan dan HP rendah; dipakai Combat HUD dan Auto Profile. */
final class Combat {
    private long age, fightAt, lowAt;

    void tick(class_310 mc, int lowHealth) {
        class_746 p = mc.field_1724;
        if (p == null) {
            fightAt = lowAt = 0;
            return;
        }
        boolean hitting = mc.field_1690.field_1886.method_1434() && mc.field_1692 instanceof class_1309;
        update(p.field_6235 > 0 || hitting, lowHealth > 0 && p.method_6032() > 0 && p.method_6032() <= lowHealth);
    }

    /** Dipanggil sekali per tick. */
    void update(boolean fight, boolean low) {
        age++;
        if (fight) fightAt = age;
        if (low) lowAt = age;
    }

    boolean fighting(int holdSeconds) {
        return fightAt != 0 && age - fightAt < holdSeconds * 20L;
    }

    /** Sedang bertarung atau HP rendah, ditahan beberapa detik sesudahnya. */
    boolean danger(int holdSeconds) {
        return fighting(holdSeconds) || lowAt != 0 && age - lowAt < holdSeconds * 20L;
    }
}

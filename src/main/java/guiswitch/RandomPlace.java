package guiswitch;

import java.util.Random;
import net.minecraft.*;

/** Setelah menaruh blok, pindah ke slot hotbar lain yang berisi blok secara acak. */
public final class RandomPlace {
    private RandomPlace() {}

    private static final Random RNG = new Random();
    private static boolean holdingBlock;

    public static void before(class_746 player) {
        holdingBlock = player.method_6047().method_7909() instanceof class_1747;
    }

    public static void after(class_746 player, class_1269 result) {
        GuiSwitch mod = GuiSwitch.instance;
        if (mod == null || !holdingBlock || !mod.on("random") || !result.method_23665()) return;
        holdingBlock = false;
        class_1661 inv = player.method_31548();
        int[] slots = new int[9];
        int n = 0;
        for (int i = 0; i < 9; i++) {
            if (inv.method_5438(i).method_7909() instanceof class_1747) slots[n++] = i;
        }
        if (n > 0) Compat.slot(inv, slots[RNG.nextInt(n)]);
    }
}

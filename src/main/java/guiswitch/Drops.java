package guiswitch;

import net.minecraft.*;
import org.joml.Quaternionf;

/** Item yang dijatuhkan digambar tebal: tergeletak di tanah, atau melayang seperti bawaan. */
public final class Drops {
    private Drops() {}

    private static boolean broken;

    public static int mode() {
        GuiSwitch mod = GuiSwitch.instance;
        if (broken || mod == null) return 0;
        int mode = mod.number("drops", 1);
        return mode == 1 || mode == 2 ? mode : 0;
    }

    public static void failed(Throwable t) {
        broken = true;
        System.err.println("[GuiSwitch] 3D dropped items disabled after an error:");
        t.printStackTrace();
    }

    /** Menyusun posisi salinan item; {@code one} menggambar satu model. */
    public static boolean draw(class_4587 matrices, int mode, float age, int id, boolean resting, int count, boolean block,
            Runnable one) {
        int pushed = 0;
        try {
            float spin = id * 2.39996f;
            int copies = count > 32 ? 4 : count > 16 ? 3 : count > 1 ? 2 : 1;
            matrices.method_22903();
            pushed++;
            if (mode == 2) { // melayang dan berputar seperti bawaan, hanya lebih tebal
                float bob = (float) Math.sin(age / 10 + spin) * 0.1f + 0.1f;
                matrices.method_46416(0, bob + 0.25f * (block ? 0.25f : 0.5f), 0);
                matrices.method_22907(new Quaternionf().rotationY(age / 20 + spin));
            }
            for (int i = 0; i < copies; i++) {
                matrices.method_22903();
                pushed++;
                float dx = i == 0 ? 0 : (float) Math.cos(spin + i * 2.1f) * 0.09f;
                float dz = i == 0 ? 0 : (float) Math.sin(spin + i * 2.1f) * 0.09f;
                if (mode == 2) {
                    matrices.method_46416(dx, i * 0.02f, dz + (block ? 0 : i * 0.06f));
                    if (!block) matrices.method_22905(1, 1, 2.5f);
                } else if (block) {
                    // blok duduk di tanah; model GROUND berukuran 0,25 dan terangkat 3/16
                    matrices.method_46416(dx, 0.127f + i * 0.004f, dz);
                    Quaternionf turn = new Quaternionf().rotationY(spin + i * 0.8f);
                    if (!resting) turn.rotateX(age * 0.22f);
                    matrices.method_22907(turn);
                    matrices.method_46416(0, -0.1875f, 0);
                } else {
                    // benda pipih rebah menghadap atas, ditumpuk bila banyak
                    matrices.method_46416(dx, (resting ? 0.048f : 0.25f) + i * 0.07f, dz);
                    Quaternionf turn = new Quaternionf().rotationY(spin + i * 0.9f);
                    turn.rotateX(resting ? (float) (-Math.PI / 2) : age * 0.3f);
                    matrices.method_22907(turn);
                    matrices.method_22905(1, 1, 3f);
                    matrices.method_46416(0, -0.125f, 0); // membatalkan angkatan bawaan model
                }
                one.run();
                matrices.method_22909();
                pushed--;
            }
            return true;
        } catch (Throwable t) {
            failed(t);
            return false;
        } finally {
            while (pushed-- > 0) matrices.method_22909();
        }
    }
}

package guiswitch;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.*;

/** Outline pelangi pada blok yang sedang ditunjuk, menggantikan garis hitam bawaan. */
final class BlockGlow {
    private BlockGlow() {}

    private static final int[][] EDGES = {
        { 0, 1 }, { 2, 3 }, { 4, 5 }, { 6, 7 }, { 0, 2 }, { 1, 3 }, { 4, 6 }, { 5, 7 }, { 0, 4 }, { 1, 5 }, { 2, 6 }, { 3, 7 } };
    // digambar beberapa lapis supaya garisnya terlihat tebal di layar HP
    private static final float[] LAYERS = { 0.002f, 0.005f, 0.008f };
    private static boolean broken;
    private static double sx, sy, sz;
    private static int tx, ty, tz;
    private static long seenAt, movedAt;

    /** false berarti garis bawaan tidak perlu digambar. */
    static boolean draw(WorldRenderContext context, WorldRenderContext.BlockOutlineContext block) {
        GuiSwitch mod = GuiSwitch.instance;
        if (broken || mod == null || !mod.on("blockrgb")) return true;
        try {
            class_2338 pos = block.blockPos();
            class_265 shape = block.blockState().method_26218(context.world(), pos);
            class_4588 lines = block.vertexConsumer();
            class_4587.class_4665 entry = context.matrixStack().method_23760();
            int px = pos.method_10263(), py = pos.method_10264(), pz = pos.method_10260();
            long nano = System.nanoTime(), ms = System.currentTimeMillis();
            float dt = Math.min(0.1f, (nano - seenAt) / 1e9f);
            boolean idle = nano - seenAt > 300_000_000L;
            seenAt = nano;
            if (px != tx || py != ty || pz != tz) {
                tx = px;
                ty = py;
                tz = pz;
                movedAt = ms;
            }
            double far = Math.abs(px - sx) + Math.abs(py - sy) + Math.abs(pz - sz);
            if (idle || far > 6 || !mod.on("anim.block")) {
                sx = px;
                sy = py;
                sz = pz;
            } else {
                float k = Ui.approach(0, 1, dt, 20);
                sx += (px - sx) * k;
                sy += (py - sy) * k;
                sz += (pz - sz) * k;
            }
            float ox = (float) (sx - block.cameraX());
            float oy = (float) (sy - block.cameraY());
            float oz = (float) (sz - block.cameraZ());
            // garis sedikit mengembang lalu pas saat pindah blok
            float since = (ms - movedAt) / 220f;
            float swell = since < 1 && mod.on("anim.block") ? 0.05f * (1 - since) * (1 - since) : 0;
            float time = (System.currentTimeMillis() % 2500) / 2500f;
            for (class_238 box : shape.method_1090()) {
                for (float layer : LAYERS) {
                    float grow = layer + swell;
                    float[] xs = { (float) box.field_1323 - grow, (float) box.field_1320 + grow };
                    float[] ys = { (float) box.field_1322 - grow, (float) box.field_1325 + grow };
                    float[] zs = { (float) box.field_1321 - grow, (float) box.field_1324 + grow };
                    for (int[] edge : EDGES) {
                        int a = edge[0], b = edge[1];
                        edge(lines, entry, ox, oy, oz, xs[a & 1], ys[a >> 1 & 1], zs[a >> 2 & 1],
                                xs[b & 1], ys[b >> 1 & 1], zs[b >> 2 & 1], time);
                    }
                }
            }
            return false;
        } catch (Throwable t) {
            broken = true;
            System.err.println("[GuiSwitch] Block outline disabled after an error:");
            t.printStackTrace();
            return true;
        }
    }

    private static void edge(class_4588 lines, class_4587.class_4665 entry, float ox, float oy, float oz,
            float x1, float y1, float z1, float x2, float y2, float z2, float time) {
        float dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        float length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1e-4f) return;
        float nx = dx / length, ny = dy / length, nz = dz / length;
        int steps = Math.max(1, Math.round(length * 8));
        for (int i = 0; i < steps; i++) {
            for (int end = 0; end < 2; end++) {
                float k = (i + end) / (float) steps;
                float x = x1 + dx * k, y = y1 + dy * k, z = z1 + dz * k;
                int c = Ui.hue((x + y + z) / 3f - time);
                lines.method_56824(entry, ox + x, oy + y, oz + z)
                        .method_1336(c >> 16 & 255, c >> 8 & 255, c & 255, 255)
                        .method_60831(entry, nx, ny, nz);
            }
        }
    }
}

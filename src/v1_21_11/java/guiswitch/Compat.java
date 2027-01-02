package guiswitch;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.*;

/** Bagian yang berbeda antar versi Minecraft (1.21.11). */
public final class Compat {
    private Compat() {}

    /** 1.21.5 ke atas: sapi, babi, ayam punya tekstur dengan tata letak baru. */
    static final boolean NEW_MOB_LAYOUT = true;

    static class_2960 skin(class_742 p) { return p.method_52814().comp_1626().comp_3627(); }

    /** Potongan w x h piksel tekstur mulai (u, v), digambar apa adanya di (x, y). */
    static void part(class_332 ctx, class_2960 id, int x, int y, int u, int v, int w, int h, int texW, int texH) {
        ctx.method_25302(net.minecraft.class_10799.field_56883, id, x, y, (float) u, (float) v, w, h, w, h, texW, texH);
    }

    /** Warna awan terakhir dari game, dicatat CloudMixin. */
    public static int clouds = 0xFFFFFFFF;

    private static class_304.class_11900 category;

    /** Partikel bawaan menurut namanya; null kalau tidak ada. */
    static class_2394 particle(String id) {
        Object found = net.minecraft.class_7923.field_41180.method_63535(class_2960.method_60656(id));
        return found instanceof class_2394 ? (class_2394) found : null;
    }

    static void push(class_332 ctx) { ctx.method_51448().pushMatrix(); }

    static void pop(class_332 ctx) { ctx.method_51448().popMatrix(); }

    static void translate(class_332 ctx, float x, float y) { ctx.method_51448().translate(x, y); }

    static void scale(class_332 ctx, float x, float y) { ctx.method_51448().scale(x, y); }

    static class_304 key(String id, int code) {
        if (category == null) {
            category = class_304.class_11900.method_74698(class_2960.method_60655("guiswitch", "main"));
        }
        return new class_304(id, class_3675.class_307.field_1668, code, category, 0);
    }

    static float cooldown(class_746 p, class_1799 stack) {
        return p.method_7357().method_7905(stack, 0f);
    }

    static void sprite(class_332 ctx, class_2960 id, int x, int y, int w, int h) {
        ctx.method_52706(net.minecraft.class_10799.field_56883, id, x, y, w, h);
    }

    static void region(class_332 ctx, class_2960 id, int texW, int texH, int u, int v, int x, int y, int w, int h) {
        ctx.method_70846(net.minecraft.class_10799.field_56883, id, texW, texH, u, v, x, y, w, h);
    }

    static class_1043 texture(String name, int w, int h) {
        return new class_1043(() -> "guiswitch " + name, w, h, true);
    }

    static void upload(class_1043 texture, int[] argb, int w, int h) {
        class_1011 image = texture.method_4525();
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) image.method_61941(x, y, argb[y * w + x]);
        texture.method_4524();
    }

    static void image(class_332 ctx, class_2960 id, int x, int y, int w, int h) {
        ctx.method_25290(net.minecraft.class_10799.field_56883, id, x, y, 0f, 0f, w, h, w, h);
    }

    static int slot(class_1661 inventory) { return inventory.method_67532(); }

    static void slot(class_1661 inventory, int value) { inventory.method_61496(value); }

    static class_243 cameraPos(class_4184 camera) { return camera.method_71156(); }

    static class_1921 quads() { return class_12249.method_76023(); }

    static class_4588 buffer(class_4597 consumers, class_1921 layer) { return consumers.method_73477(layer); }

    static class_1921 lines() { return class_12249.method_76015(); }

    static void lineWidth(class_4588 lines) { lines.method_75298(2.5f); }

    static void registerWorld(GuiSwitch mod) {
        try {
            WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> {
                class_243 camera = context.worldState().field_63082.field_63078;
                return BlockGlow.draw(context.consumers().method_73477(class_12249.method_76015()),
                        context.matrices().method_23760(), outline.comp_4935(), outline.comp_4932(),
                        camera.field_1352, camera.field_1351, camera.field_1350);
            });
        } catch (Throwable t) {
            System.err.println("[GuiSwitch] Block outline is not available: " + t);
        }
        try {
            WorldRenderEvents.AFTER_ENTITIES.register(context -> {
                class_4597 consumers = context.consumers();
                if (consumers == null) return;
                class_4587.class_4665 entry = context.matrices().method_23760();
                class_243 camera = context.worldState().field_63082.field_63078;
                class_243 color = new class_243((clouds >> 16 & 255) / 255.0, (clouds >> 8 & 255) / 255.0,
                        (clouds & 255) / 255.0);
                World.drawClouds(consumers, entry, camera, color);
                if (!Cinema.active()) mod.waypoints.beam(consumers, entry, camera);
                Pet.draw(consumers, entry, camera);
                Cosmetics.draw(consumers, entry, camera);
                LiteMiner.draw(consumers, entry, camera);
                Helpers.draw(consumers, entry, camera);
            });
        } catch (Throwable t) {
            System.err.println("[GuiSwitch] Cirrus clouds and waypoint beam are not available: " + t);
        }
    }
}

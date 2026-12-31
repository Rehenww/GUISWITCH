package guiswitch;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.*;

/** Bagian yang berbeda antar versi Minecraft (1.21.1). */
final class Compat {
    private Compat() {}

    static void push(class_332 ctx) { ctx.method_51448().method_22903(); }

    static void pop(class_332 ctx) { ctx.method_51448().method_22909(); }

    static void translate(class_332 ctx, float x, float y) { ctx.method_51448().method_46416(x, y, 0); }

    static void scale(class_332 ctx, float x, float y) { ctx.method_51448().method_22905(x, y, 1f); }

    static class_304 key(String id, int code) {
        return new class_304(id, class_3675.class_307.field_1668, code, "category.guiswitch");
    }

    static float cooldown(class_746 p, class_1799 stack) {
        return p.method_7357().method_7905(stack.method_7909(), 0f);
    }

    static void sprite(class_332 ctx, class_2960 id, int x, int y, int w, int h) {
        ctx.method_52706(id, x, y, w, h);
    }

    static void region(class_332 ctx, class_2960 id, int texW, int texH, int u, int v, int x, int y, int w, int h) {
        ctx.method_52708(id, texW, texH, u, v, x, y, w, h);
    }

    static int slot(class_1661 inventory) { return inventory.field_7545; }

    static void slot(class_1661 inventory, int value) { inventory.field_7545 = value; }

    static class_243 cameraPos(class_4184 camera) { return camera.method_19326(); }

    static class_1921 quads() { return class_1921.method_49042(); }

    static class_4588 buffer(class_4597 consumers, class_1921 layer) { return consumers.getBuffer(layer); }

    static class_1921 lines() { return class_1921.method_23594(); }

    static void lineWidth(class_4588 lines) {}

    static void registerWorld(GuiSwitch mod) {
        try {
            WorldRenderEvents.BLOCK_OUTLINE.register((context, block) -> {
                class_2338 pos = block.blockPos();
                return BlockGlow.draw(block.vertexConsumer(), context.matrixStack().method_23760(),
                        block.blockState().method_26218(context.world(), pos), pos,
                        block.cameraX(), block.cameraY(), block.cameraZ());
            });
        } catch (Throwable t) {
            System.err.println("[GuiSwitch] Block outline is not available: " + t);
        }
        try {
            WorldRenderEvents.AFTER_ENTITIES.register(context -> {
                class_4597 consumers = context.consumers();
                if (consumers == null) return;
                class_4587.class_4665 entry = context.matrixStack().method_23760();
                class_243 camera = context.camera().method_19326();
                World.drawClouds(consumers, entry, camera, context.world().method_23785(1f));
                if (!Cinema.active()) mod.waypoints.beam(consumers, entry, camera);
                Pet.draw(consumers, entry, camera);
                Cosmetics.draw(consumers, entry, camera);
                LiteMiner.draw(consumers, entry, camera);
            });
        } catch (Throwable t) {
            System.err.println("[GuiSwitch] Cirrus clouds and waypoint beam are not available: " + t);
        }
    }
}

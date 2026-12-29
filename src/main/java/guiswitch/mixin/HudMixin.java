package guiswitch.mixin;

import guiswitch.Cinema;
import guiswitch.GuiSwitch;
import guiswitch.Hotbar;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_746;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_329.class)
public abstract class HudMixin {
    @Shadow(remap = false)
    private void method_1762(class_332 ctx, int x, int y, class_9779 tick, class_1657 player, class_1799 stack, int seed) {}

    @Inject(method = "method_1759", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$hotbar(class_332 ctx, class_9779 tick, CallbackInfo ci) {
        class_746 p = class_310.method_1551().field_1724;
        if (p == null || !Hotbar.custom()) return;
        Hotbar.render(ctx, (x, y, stack, seed) -> method_1762(ctx, x, y, tick, p, stack, seed));
        ci.cancel();
    }

    @Inject(method = "method_1753", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$cinemaStart(class_332 ctx, class_9779 tick, CallbackInfo ci) {
        if (Cinema.hideHud(ctx)) ci.cancel();
    }

    @Inject(method = "method_1753", at = @At("RETURN"), remap = false, require = 0)
    private void guiswitch$cinemaEnd(class_332 ctx, class_9779 tick, CallbackInfo ci) {
        Cinema.overlay(ctx);
    }

    @Inject(method = "method_1749", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$hideVanillaName(class_332 ctx, CallbackInfo ci) {
        if (GuiSwitch.replacesItemName()) ci.cancel();
    }
}

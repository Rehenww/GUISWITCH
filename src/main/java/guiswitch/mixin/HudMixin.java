package guiswitch.mixin;

import guiswitch.Cinema;
import guiswitch.GuiSwitch;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_329.class)
public abstract class HudMixin {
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

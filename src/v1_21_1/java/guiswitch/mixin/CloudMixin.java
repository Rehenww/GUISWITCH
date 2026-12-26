package guiswitch.mixin;

import guiswitch.World;
import net.minecraft.class_5294;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_5294.class)
public abstract class CloudMixin {
    @Inject(method = "method_28108", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$hideClouds(CallbackInfoReturnable<Float> ci) {
        if (World.hidesClouds()) ci.setReturnValue(Float.NaN);
    }
}

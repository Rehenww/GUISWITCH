package guiswitch.mixin;

import guiswitch.World;
import net.minecraft.class_243;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_638.class)
public abstract class SkyMixin {
    @Inject(method = "method_23777", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void guiswitch$sky(CallbackInfoReturnable<class_243> ci) {
        ci.setReturnValue(World.sky(ci.getReturnValue()));
    }

    @Inject(method = "method_23785", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void guiswitch$cloudColor(CallbackInfoReturnable<class_243> ci) {
        ci.setReturnValue(World.cloudColor(ci.getReturnValue()));
    }
}

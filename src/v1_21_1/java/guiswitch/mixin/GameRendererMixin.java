package guiswitch.mixin;

import guiswitch.Zoom;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Zoom: perkecil sudut pandang dunia (tangan tidak ikut). */
@Mixin(class_757.class)
public abstract class GameRendererMixin {
    @Inject(method = "method_3196", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void guiswitch$zoom(class_4184 camera, float delta, boolean world, CallbackInfoReturnable<Double> ci) {
        if (!world) return;
        float factor = Zoom.factor();
        if (factor < 0.999f) ci.setReturnValue(ci.getReturnValue() * factor);
    }
}

package guiswitch.mixin;

import guiswitch.World;
import net.minecraft.class_243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Warna kabut Overworld (DimensionEffects.Overworld). */
@Mixin(targets = "net.minecraft.class_5294$class_5297")
public abstract class FogMixin {
    @Inject(method = "method_28112", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void guiswitch$fog(class_243 color, float sun, CallbackInfoReturnable<class_243> ci) {
        ci.setReturnValue(World.fog(ci.getReturnValue(), sun));
    }
}

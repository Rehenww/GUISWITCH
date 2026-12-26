package guiswitch.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import guiswitch.Anim;
import net.minecraft.class_332;
import net.minecraft.class_437;

@Mixin(class_437.class)
public abstract class BackgroundMixin {
    @Inject(method = "method_52752", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$noDim(class_332 ctx, CallbackInfo ci) {
        if (Anim.hideDark()) ci.cancel();
    }

    @Inject(method = "method_57736", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$noDarkening(class_332 ctx, int x, int y, int w, int h, CallbackInfo ci) {
        if (Anim.hideDark()) ci.cancel();
    }
}

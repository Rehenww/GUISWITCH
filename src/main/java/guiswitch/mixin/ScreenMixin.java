package guiswitch.mixin;

import guiswitch.Anim;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_437.class)
public abstract class ScreenMixin {
    @Inject(method = "method_47413", at = @At("HEAD"), remap = false, require = 0)
    private void guiswitch$start(class_332 ctx, int x, int y, float delta, CallbackInfo ci) {
        Anim.screenStart(this, ctx);
    }

    @Inject(method = "method_47413", at = @At("TAIL"), remap = false, require = 0)
    private void guiswitch$end(class_332 ctx, int x, int y, float delta, CallbackInfo ci) {
        Anim.screenEnd(this, ctx);
    }
}

package guiswitch.mixin;

import guiswitch.Anim;
import net.minecraft.class_332;
import net.minecraft.class_339;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_339.class)
public abstract class WidgetMixin {
    @Inject(method = "method_25394", at = @At("HEAD"), remap = false, require = 0)
    private void guiswitch$start(class_332 ctx, int x, int y, float d, CallbackInfo ci) {
        Anim.widgetStart(this, ctx);
    }

    @Inject(method = "method_25394", at = @At("TAIL"), remap = false, require = 0)
    private void guiswitch$end(class_332 ctx, int x, int y, float d, CallbackInfo ci) {
        Anim.widgetEnd(ctx);
    }
}

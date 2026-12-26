package guiswitch.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import guiswitch.Crosshair;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_332.class)
public abstract class CrosshairMixin {
    @Inject(method = "method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$crosshair(RenderPipeline pipeline, class_2960 texture, int x, int y, int w, int h,
            CallbackInfo ci) {
        if (Crosshair.replace((class_332) (Object) this, texture, x, y, w, h)) ci.cancel();
    }
}

package guiswitch.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import guiswitch.Anim;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_332.class)
public abstract class TextureMixin {
    @Inject(method = "method_25290(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIFFIIII)V",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$noListBox(RenderPipeline pipeline, class_2960 id, int x, int y, float u, float v, int w,
            int h, int tw, int th, CallbackInfo ci) {
        String path = id.toString();
        if ((path.endsWith("menu_list_background.png") || path.endsWith("menu_background.png")) && Anim.hideDark()) ci.cancel();
    }
}

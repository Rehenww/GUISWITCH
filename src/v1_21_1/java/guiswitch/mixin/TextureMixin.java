package guiswitch.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import guiswitch.Anim;
import net.minecraft.class_2960;
import net.minecraft.class_332;

@Mixin(class_332.class)
public abstract class TextureMixin {
    @Inject(method = "method_25290", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$noListBox(class_2960 id, int x, int y, float u, float v, int w, int h, int tw, int th, CallbackInfo ci) {
        String path = id.toString();
        if ((path.endsWith("menu_list_background.png") || path.endsWith("menu_background.png")) && Anim.hideDark()) ci.cancel();
    }
}

package guiswitch.mixin;

import guiswitch.Compat;
import guiswitch.World;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Warna awan mengikuti tema; awan bawaan disembunyikan bila diminta. */
@Mixin(class_761.class)
public abstract class CloudMixin {
    @ModifyVariable(method = "method_62204", at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false, require = 0)
    private int guiswitch$cloudColor(int color) {
        class_243 out = World.cloudColor(new class_243((color >> 16 & 255) / 255.0, (color >> 8 & 255) / 255.0,
                (color & 255) / 255.0));
        int tinted = color & 0xFF000000 | (int) (out.field_1352 * 255) << 16 | (int) (out.field_1351 * 255) << 8
                | (int) (out.field_1350 * 255);
        Compat.clouds = tinted;
        return tinted;
    }

    @Inject(method = "method_62204", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$hideClouds(CallbackInfo ci) {
        if (World.hidesClouds()) ci.cancel();
    }
}

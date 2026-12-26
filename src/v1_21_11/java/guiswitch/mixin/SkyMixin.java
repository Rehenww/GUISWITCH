package guiswitch.mixin;

import guiswitch.World;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Warna langit (SkyRendering). */
@Mixin(class_9975.class)
public abstract class SkyMixin {
    @Inject(method = "method_74926", at = @At("TAIL"), remap = false, require = 0)
    private void guiswitch$sky(class_638 world, float delta, class_4184 camera, class_12076 state, CallbackInfo ci) {
        int c = state.field_63097;
        class_243 out = World.sky(new class_243((c >> 16 & 255) / 255.0, (c >> 8 & 255) / 255.0, (c & 255) / 255.0));
        state.field_63097 = c & 0xFF000000 | (int) (out.field_1352 * 255) << 16 | (int) (out.field_1351 * 255) << 8
                | (int) (out.field_1350 * 255);
    }
}

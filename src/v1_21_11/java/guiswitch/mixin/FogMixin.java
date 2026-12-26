package guiswitch.mixin;

import guiswitch.World;
import net.minecraft.*;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Warna kabut / cakrawala Overworld. */
@Mixin(class_758.class)
public abstract class FogMixin {
    @Inject(method = "method_62185", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void guiswitch$fog(class_4184 camera, float delta, class_638 world, int distance, float darkness,
            CallbackInfoReturnable<Vector4f> ci) {
        Vector4f c = ci.getReturnValue();
        if (c == null || !World.inOverworld()) return;
        float sun = Math.max(0, Math.min(1, c.z()));
        class_243 out = World.fog(new class_243(c.x(), c.y(), c.z()), sun);
        ci.setReturnValue(new Vector4f((float) out.field_1352, (float) out.field_1351, (float) out.field_1350, c.w()));
    }
}

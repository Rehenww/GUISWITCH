package guiswitch.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import guiswitch.RandomPlace;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_3965;
import net.minecraft.class_636;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_636.class)
public abstract class PlaceMixin {
    @Inject(method = "method_2896", at = @At("HEAD"), remap = false, require = 0)
    private void guiswitch$before(class_746 p, class_1268 hand, class_3965 hit, CallbackInfoReturnable<class_1269> ci) {
        RandomPlace.before(p);
    }

    @Inject(method = "method_2896", at = @At("RETURN"), remap = false, require = 0)
    private void guiswitch$after(class_746 p, class_1268 hand, class_3965 hit, CallbackInfoReturnable<class_1269> ci) {
        RandomPlace.after(p, ci.getReturnValue());
    }
}

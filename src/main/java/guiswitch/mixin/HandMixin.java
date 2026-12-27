package guiswitch.mixin;

import guiswitch.Cinema;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_757.class)
public abstract class HandMixin {
    @Inject(method = "method_3172", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$hand(CallbackInfo ci) {
        if (Cinema.hidesHand()) ci.cancel();
    }
}

package guiswitch.mixin;

import guiswitch.IslandScreen;
import net.minecraft.class_408;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_408.class)
public abstract class ChatMixin {
    @Inject(method = "method_25402", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$island(double x, double y, int button, CallbackInfoReturnable<Boolean> ci) {
        if (IslandScreen.openFromClick(x, y)) ci.setReturnValue(true);
    }
}

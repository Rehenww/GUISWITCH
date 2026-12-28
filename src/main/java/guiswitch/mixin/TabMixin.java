package guiswitch.mixin;

import guiswitch.ChatTab;
import net.minecraft.class_355;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_355.class)
public abstract class TabMixin {
    @Inject(method = "method_1919", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$start(CallbackInfo ci) {
        if (ChatTab.tabStart()) ci.cancel();
    }

    @Inject(method = "method_1919", at = @At("RETURN"), remap = false, require = 0)
    private void guiswitch$end(CallbackInfo ci) {
        ChatTab.tabEnd();
    }
}

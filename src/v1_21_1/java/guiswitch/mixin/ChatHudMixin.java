package guiswitch.mixin;

import guiswitch.ChatTab;
import net.minecraft.class_332;
import net.minecraft.class_338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_338.class)
public abstract class ChatHudMixin {
    @Inject(method = "method_1805", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$start(class_332 ctx, int tick, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        if (ChatTab.chatStart(ctx)) ci.cancel();
    }

    @Inject(method = "method_1805", at = @At("RETURN"), remap = false, require = 0)
    private void guiswitch$end(class_332 ctx, int tick, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        ChatTab.chatEnd(ctx);
    }
}

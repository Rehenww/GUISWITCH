package guiswitch.mixin;

import guiswitch.IslandScreen;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_408.class)
public abstract class ChatMixin {
    @Inject(method = "method_25402", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$island(class_11909 click, boolean doubled, CallbackInfoReturnable<Boolean> ci) {
        if (IslandScreen.openFromClick(click.comp_4798(), click.comp_4799())) ci.setReturnValue(true);
    }
}

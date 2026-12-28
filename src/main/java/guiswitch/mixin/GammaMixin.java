package guiswitch.mixin;

import guiswitch.ChatTab;
import guiswitch.GuiSwitch;
import net.minecraft.class_7172;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_7172.class)
public abstract class GammaMixin {
    @Inject(method = "method_41753", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$gamma(CallbackInfoReturnable<Object> ci) {
        Object value = GuiSwitch.optionValue(this);
        if (value != null) ci.setReturnValue(value);
    }

    @Inject(method = "method_41753", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void guiswitch$chat(CallbackInfoReturnable<Object> ci) {
        Object value = ChatTab.option(this, ci.getReturnValue());
        if (value != null) ci.setReturnValue(value);
    }
}

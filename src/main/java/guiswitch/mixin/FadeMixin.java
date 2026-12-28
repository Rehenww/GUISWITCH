package guiswitch.mixin;

import guiswitch.ChatTab;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Transparansi tab list; di luar tab list warnanya tidak disentuh. */
@Mixin(class_332.class)
public abstract class FadeMixin {
    @ModifyVariable(method = "method_25294", at = @At("HEAD"), argsOnly = true, ordinal = 4, remap = false, require = 0)
    private int guiswitch$fill(int color) {
        return ChatTab.fill(color);
    }

    @ModifyVariable(method = "method_51430", at = @At("HEAD"), argsOnly = true, ordinal = 2, remap = false, require = 0)
    private int guiswitch$text(int color) {
        return ChatTab.text(color);
    }
}

package guiswitch.mixin;

import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_634.class)
public abstract class BlastMixin {
    // TAIL hanya tercapai di thread utama, jadi aman menyentuh dunia
    @Inject(method = "method_11124", at = @At("TAIL"), remap = false, require = 0)
    private void guiswitch$blast(class_2664 packet, CallbackInfo ci) {
        guiswitch.Blast.explode(packet.method_11475(), packet.method_11477(), packet.method_11478(), packet.method_11476(),
                class_7923.field_41180.method_10221(packet.method_55330().method_10295()).method_12832());
    }
}

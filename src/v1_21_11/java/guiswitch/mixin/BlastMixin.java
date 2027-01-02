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
        class_243 at = packet.comp_2883();
        guiswitch.Blast.explode(at.field_1352, at.field_1351, at.field_1350, packet.comp_4594(),
                class_7923.field_41180.method_10221(packet.comp_2885().method_10295()).method_12832());
    }
}

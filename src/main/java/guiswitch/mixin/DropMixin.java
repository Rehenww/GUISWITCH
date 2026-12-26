package guiswitch.mixin;

import guiswitch.Drops;
import net.minecraft.class_1542;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_916;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_916.class)
public abstract class DropMixin {
    @Inject(method = "method_3996(Lnet/minecraft/class_1542;FFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$drop(class_1542 entity, float yaw, float delta, class_4587 matrices, class_4597 consumers,
            int light, CallbackInfo ci) {
        if (Drops.render(entity, delta, matrices, consumers, light)) ci.cancel();
    }
}

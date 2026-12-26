package guiswitch.mixin;

import guiswitch.Drops;
import net.minecraft.*;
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
        int mode = Drops.mode();
        if (mode == 0) return;
        try {
            class_1799 stack = entity.method_6983();
            if (stack.method_7960()) return;
            class_918 renderer = class_310.method_1551().method_1480();
            class_1087 model = renderer.method_4019(stack, class_310.method_1551().field_1687, null, entity.method_5628());
            if (Drops.draw(matrices, mode, entity.method_6985() + delta, entity.method_5628(),
                    entity.method_24828() || entity.method_5799(), stack.method_7947(), model.method_4712(),
                    () -> renderer.method_23179(stack, class_811.field_4318, false, matrices, consumers, light,
                            class_4608.field_21444, model))) ci.cancel();
        } catch (Throwable t) {
            Drops.failed(t);
        }
    }
}

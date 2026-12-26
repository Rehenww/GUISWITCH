package guiswitch.mixin;

import guiswitch.Drops;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_916.class)
public abstract class DropMixin {
    /** {id, menyentuh tanah atau air, jumlah} per render state. */
    @Unique
    private final Map<class_10039, int[]> guiswitch$items = new WeakHashMap<>();

    @Inject(method = "method_62470", at = @At("TAIL"), remap = false, require = 0)
    private void guiswitch$extract(class_1542 entity, class_10039 state, float delta, CallbackInfo ci) {
        guiswitch$items.put(state, new int[] { entity.method_5628(),
                entity.method_24828() || entity.method_5799() ? 1 : 0, entity.method_6983().method_7947() });
    }

    @Inject(method = "method_3996(Lnet/minecraft/class_10039;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void guiswitch$drop(class_10039 state, class_4587 matrices, class_11659 queue, class_12075 camera,
            CallbackInfo ci) {
        int mode = Drops.mode();
        int[] item = guiswitch$items.get(state);
        if (mode == 0 || item == null || state.field_55310.method_65606()) return;
        if (Drops.draw(matrices, mode, state.field_53328, item[0], item[1] == 1, item[2],
                state.field_55310.method_65608(),
                () -> state.field_55310.method_65604(matrices, queue, state.field_61820, class_4608.field_21444,
                        state.field_61821))) ci.cancel();
    }
}

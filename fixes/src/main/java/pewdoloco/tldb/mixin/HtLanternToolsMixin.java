package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Hardcore Torches читает клиентскую настройку fuelMessage и на сервере; там её нет — берём значение по умолчанию. */
@Mixin(targets = "com.github.wolfiewaffle.hardcore_torches.util.LanternTools", remap = false)
public abstract class HtLanternToolsMixin {
    @WrapOperation(method = {"interactLantern", "interactLanternEmpty"}, remap = false,
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/ModConfigSpec$ConfigValue;get()Ljava/lang/Object;", remap = false))
    private static Object tldb$safeGet(ModConfigSpec.ConfigValue<?> value, Operation<Object> original) {
        try {
            return original.call(value);
        } catch (IllegalStateException notLoaded) {
            return value.getDefault();
        }
    }
}

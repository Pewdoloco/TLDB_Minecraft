package pewdoloco.tldb.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.UniqueLoot;

/**
 * Уникальная находка лежала на земле и исчезла непустой (лава, огонь, пустота, 5 минут без присмотра, /kill) — утеряна.
 * Подбор и слияние стопок сюда не попадают: стопка к этому моменту пуста. Выгрузка чанка идёт мимо remove().
 */
@Mixin(value = Entity.class, remap = false)
public abstract class UniqueLossEntityMixin {
    @Inject(method = "remove", at = @At("HEAD"), remap = false)
    private void tldb$uniqueLost(Entity.RemovalReason reason, CallbackInfo ci) {
        if (!((Object) this instanceof ItemEntity item) || item.level().isClientSide) return;
        String id = UniqueLoot.keyOf(item.getItem());
        if (id != null) UniqueLoot.release(id, item.level().getServer());
    }
}

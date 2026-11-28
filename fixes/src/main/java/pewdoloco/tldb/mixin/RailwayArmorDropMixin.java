package pewdoloco.tldb.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.RailwayArmor;

@Mixin(value = VehicleEntity.class, remap = false)
public abstract class RailwayArmorDropMixin {
    @Inject(method = "destroy(Lnet/minecraft/world/item/Item;)V", at = @At("HEAD"))
    private void tldb$recoverArmor(Item item, CallbackInfo ci) {
        if ((Object) this instanceof MinecartFurnace engine && engine.level() instanceof ServerLevel level
                && level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS) && RailwayArmor.installed(engine)) {
            var armor = RailwayArmor.takeArmor(engine);
            if (!armor.isEmpty()) engine.spawnAtLocation(armor);
        }
    }
}

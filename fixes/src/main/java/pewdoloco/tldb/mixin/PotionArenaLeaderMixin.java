package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import insane96mcp.enhancedai.data.EAIData;
import insane96mcp.enhancedai.module.mobs.Leaders;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.Dev;

@Mixin(value = Leaders.class, remap = false)
public abstract class PotionArenaLeaderMixin {
    @WrapOperation(method = "onEntityJoinLevel", at = @At(value = "INVOKE", ordinal = 0,
            target = "Linsane96mcp/enhancedai/data/EAIData;applyIfAbsent(Lnet/minecraft/world/entity/Mob;Ljava/lang/Object;)V"))
    private void tldb$chooseArenaLeader(EAIData<?> data, Mob mob, Object rolled, Operation<Void> original) {
        boolean leader = mob.getTags().contains("tldb.test11.potion_leader");
        boolean sample = tldb$isArenaTarget(mob);
        original.call(data, mob, sample ? leader : rolled);
        if (sample && leader) mob.setDropChance(EquipmentSlot.HEAD, 0);
    }

    @Inject(method = "onHurt", at = @At("HEAD"), cancellable = true)
    private void tldb$skipArenaReinforcements(LivingDamageEvent.Pre event, CallbackInfo ci) {
        if (tldb$isArenaTarget(event.getEntity())) ci.cancel();
    }

    @Inject(method = "onDeath", at = @At("HEAD"), cancellable = true)
    private void tldb$skipExtraArenaLoot(LivingDeathEvent event, CallbackInfo ci) {
        if (tldb$isArenaTarget(event.getEntity())) ci.cancel();
    }

    @Unique
    private static boolean tldb$isArenaTarget(LivingEntity mob) {
        return mob.getTags().contains("tldb.test11.potion_target") && mob.level() instanceof ServerLevel level
                && Dev.on(level.getServer());
    }
}

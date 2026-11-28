package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.Dev;
import pewdoloco.tldb.GameplayModules;

@Mixin(value = ThrownPotion.class, remap = false)
public abstract class PotionArenaWatchMixin {
    @WrapOperation(method = "applySplash", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/effect/MobEffect;applyInstantenousEffect(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/LivingEntity;ID)V"))
    private void tldb$reportArenaImpact(MobEffect effect, Entity direct, Entity owner, LivingEntity target,
                                        int amplifier, double intensity, Operation<Void> original) {
        if (target instanceof ServerPlayer && direct.getTags().contains("tldb.test11.potion_probe")) return;
        float before = target.getHealth();
        original.call(effect, direct, owner, target, amplifier, intensity);
        if (effect != MobEffects.HARM.value() || !(owner instanceof ServerPlayer player)
                || !target.getTags().contains("tldb.test11.potion_target") || !Dev.on(player.server)) return;
        String result = String.format(Locale.ROOT, " · %.1f → %.1f / %.1f HP · сила всплеска %.0f%% · усиление %s",
                before, target.getHealth(), target.getMaxHealth(), intensity * 100,
                GameplayModules.enabled(player.serverLevel(), "#combat_potions") ? "вкл." : "выкл.");
        player.sendSystemMessage(Component.literal("[зелья] ").append(target.getName()).append(result));
        Dev.log(player.server, "[tldb] potion test: {}{} ({})", target.getType(), result, player.getGameProfile().getName());
    }
}

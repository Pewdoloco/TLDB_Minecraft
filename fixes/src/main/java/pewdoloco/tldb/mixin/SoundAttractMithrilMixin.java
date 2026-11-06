package pewdoloco.tldb.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.MithrilSet;

/** Кольчуги серебра (2+ части, MithrilSet): мобы замечают игрока с меньшего расстояния. */
@Mixin(targets = "com.example.soundattract.event.StealthDetectionEvents", remap = false)
public abstract class SoundAttractMithrilMixin {
    @Inject(method = "getRealisticStealthDetectionRange(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Mob;Lnet/minecraft/world/level/Level;)D",
            at = @At("RETURN"), cancellable = true, remap = false)
    private static void tldb$quietSilver(Player player, Mob mob, Level level, CallbackInfoReturnable<Double> cir) {
        if (player != null && MithrilSet.active(player)) cir.setReturnValue(cir.getReturnValue() * MithrilSet.FACTOR);
    }
}

package pewdoloco.tldb.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pewdoloco.tldb.Dev;

@Mixin(value = LivingEntity.class, remap = false)
public abstract class EndermanTeleportWatchMixin {
    @Unique private Vec3 tldb$teleportFrom;
    @Unique private String tldb$teleportCaller;
    @Unique private long tldb$lastTeleportReport = Long.MIN_VALUE;

    @Inject(method = "randomTeleport", at = @At("HEAD"))
    private void tldb$watchStart(double x, double y, double z, boolean particles, CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof ServerPlayer player) || !player.getTags().contains("tldb.ender_watch")
                || !Dev.on(player.server)) return;
        tldb$teleportFrom = player.position();
        tldb$teleportCaller = StackWalker.getInstance().walk(frames -> frames
                .map(frame -> frame.getClassName() + "." + frame.getMethodName())
                .filter(name -> name.contains("enhancedai") || name.contains("luminous") || name.contains("Chorus"))
                .limit(3).reduce((a, b) -> a + " > " + b).orElse("другой источник — см. контекст теста"));
    }

    @Inject(method = "randomTeleport", at = @At("RETURN"))
    private void tldb$watchEnd(double x, double y, double z, boolean particles, CallbackInfoReturnable<Boolean> cir) {
        if (tldb$teleportFrom == null || !((Object) this instanceof ServerPlayer player)) return;
        long now = player.serverLevel().getGameTime();
        if (cir.getReturnValue() || tldb$lastTeleportReport == Long.MIN_VALUE || now - tldb$lastTeleportReport >= 20) {
            String report = "[Эндермен] перенос=" + cir.getReturnValue() + ", расстояние="
                    + Math.round(tldb$teleportFrom.distanceTo(player.position())) + ", источник=" + tldb$teleportCaller;
            player.sendSystemMessage(Component.literal(report));
            Dev.log(player.server, "{} from={} to={} requested=({}, {}, {})", report, tldb$teleportFrom,
                    player.position(), x, y, z);
            tldb$lastTeleportReport = now;
        }
        tldb$teleportFrom = null;
        tldb$teleportCaller = null;
    }
}

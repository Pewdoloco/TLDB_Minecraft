package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import pewdoloco.tldb.CombatAudit;

@Mixin(value = ServerPlayer.class, remap = false)
public abstract class CombatAuditMixin {
    @WrapMethod(method = "hurt")
    private boolean tldb$observeDamage(DamageSource source, float amount, Operation<Boolean> original) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (!CombatAudit.watched(self)) return original.call(source, amount);
        var attempt = CombatAudit.begin(self, source, amount);
        boolean returned = false;
        try {
            boolean result = original.call(source, amount);
            attempt.result = result;
            returned = true;
            return result;
        } finally {
            CombatAudit.finish(attempt, returned);
        }
    }
}

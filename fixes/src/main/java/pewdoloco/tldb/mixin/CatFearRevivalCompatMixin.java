package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.blay09.mods.hardcorerevival.api.HardcoreRevivalAPI;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** TASK-0022 / BUG-0019: a living knocked-out player is not a new CatFear victim. */
@Pseudo
@Mixin(targets = "com.blarrviv.creepersfearcats.CatFear", remap = false)
public abstract class CatFearRevivalCompatMixin {
    @WrapOperation(method = "wearsHead(Lnet/minecraft/server/level/ServerPlayer;)Z", remap = false,
            at = @At(value = "INVOKE", remap = false,
                    target = "Lnet/minecraft/server/level/ServerPlayer;isAlive()Z"), require = 1)
    private static boolean tldb$selectAwakePlayer(ServerPlayer player, Operation<Boolean> original) {
        return original.call(player) && !HardcoreRevivalAPI.isKnockedOut(player);
    }

    @WrapOperation(method = "preyValid(Lcom/blarrviv/creepersfearcats/CatFear$Attack;)Z", remap = false,
            at = @At(value = "INVOKE", remap = false,
                    target = "Lnet/minecraft/server/level/ServerPlayer;isAlive()Z"), require = 1)
    private static boolean tldb$continueWithAwakePlayer(ServerPlayer player, Operation<Boolean> original) {
        // The upstream post-torn early return and all cat/creeper checks remain unchanged.
        return original.call(player) && !HardcoreRevivalAPI.isKnockedOut(player);
    }

    @WrapOperation(method = "tearPlayer(Lcom/blarrviv/creepersfearcats/CatFear$Attack;)V", remap = false,
            at = @At(value = "INVOKE", remap = false,
                    target = "Lnet/minecraft/server/level/ServerPlayer;kill()V"), require = 1)
    private static void tldb$preserveHandledKnockout(ServerPlayer player, Operation<Void> original) {
        // Preserve the original live non-KO fallback; the initial torn hurt and release
        // sequence still belong to CatFear, and HR keeps deciding knockout versus death.
        if (!HardcoreRevivalAPI.isKnockedOut(player)) original.call(player);
    }
}

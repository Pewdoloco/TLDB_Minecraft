package pewdoloco.tldb.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ServerPlayer.class, remap = false)
public interface CombatPlayerAccess {
    @Accessor("spawnInvulnerableTime") int tldb$spawnProtection();
    /** Used only on the unspawned diagnostic fixture, never on a real player. */
    @Accessor("spawnInvulnerableTime") void tldb$setSpawnProtection(int ticks);
}

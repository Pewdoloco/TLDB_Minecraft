package pewdoloco.tldb.mixin;

import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.MinerFlag;
import pewdoloco.tldb.MinerSenses;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;

/**
 * Чутьё шахтёров ({@link MinerSenses}) тикает от самого моба: цель «копать к цели» не опрашивается,
 * пока движение держит другая цель (например «идти на звук»), а именно тогда шахтёр и должен учуять игрока за стеной.
 */
@Mixin(value = Mob.class, remap = false)
public abstract class MobMinerSensesMixin implements MinerFlag {
    @Unique private boolean tldb$miner;

    @Override
    public void tldb$markMiner() {
        tldb$miner = true;
    }

    @Override
    public boolean tldb$isMiner() {
        return tldb$miner;
    }

    @Inject(method = "serverAiStep", at = @At("HEAD"), remap = false)
    private void tldb$minerSenses(CallbackInfo ci) {
        if (tldb$miner && !((Object) this instanceof CaveDwellerEntity)) MinerSenses.observe((Mob) (Object) this);
    }
}

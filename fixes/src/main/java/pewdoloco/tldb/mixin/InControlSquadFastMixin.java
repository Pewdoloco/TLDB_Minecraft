package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mcjty.incontrol.spawner.SpawnerRule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import pewdoloco.tldb.CreepersWatch;

import java.util.List;

/** Проверка групп криперов: с /function tldb:debug/creepers_fast правило групп бросается каждую секунду. */
@Mixin(value = SpawnerRule.class, remap = false)
public abstract class InControlSquadFastMixin {
    @Shadow(remap = false)
    public abstract List<String> getScoreboardTags();

    @ModifyReturnValue(method = "getPersecond", at = @At("RETURN"), remap = false)
    private float tldb$fastSquads(float persecond) {
        return CreepersWatch.fast() && getScoreboardTags().contains(CreepersWatch.SQUAD_TAG) ? 1.0F : persecond;
    }
}

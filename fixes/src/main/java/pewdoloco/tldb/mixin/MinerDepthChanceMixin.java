package pewdoloco.tldb.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Шахтёров больше с глубиной (Верхний мир). Шанс Enhanced AI из конфига (13%) — на высоте 40 и выше; ниже растёт
 * линейно до 30% на Y −48 и глубже: Y 0 ≈ 21%, Y −32 ≈ 27%. Бросок один — когда моб появляется в мире.
 * После броска — у шахтёра обязательно кирка ({@link pewdoloco.tldb.MinerTool}).
 */
@Mixin(targets = "insane96mcp.enhancedai.module.mobs.miner.MinerMobs", remap = false)
public abstract class MinerDepthChanceMixin {
    private static final double TLDB_DEEP_CHANCE = 0.30, TLDB_TOP_Y = 40, TLDB_DEEP_Y = -48;

    @ModifyExpressionValue(method = "onEntityJoinLevel",
            at = @At(value = "FIELD", target = "Linsane96mcp/enhancedai/module/mobs/miner/MinerMobs;minerChance:Ljava/lang/Double;"),
            remap = false)
    private Double tldb$deeperMoreMiners(Double base, EntityJoinLevelEvent event) {
        if (base == null || event.getLevel().dimension() != Level.OVERWORLD) return base;
        double t = Mth.clamp((TLDB_TOP_Y - event.getEntity().getY()) / (TLDB_TOP_Y - TLDB_DEEP_Y), 0, 1);
        return Math.max(base, base + (TLDB_DEEP_CHANCE - base) * t);
    }

    @Inject(method = "onEntityJoinLevel", at = @At("RETURN"), remap = false)
    private void tldb$minerHasPickaxe(EntityJoinLevelEvent event, CallbackInfo ci) {
        if (event.getEntity() instanceof net.minecraft.world.entity.Mob m) pewdoloco.tldb.MinerTool.ensurePickaxe(m);
    }
}

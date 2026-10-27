package pewdoloco.tldb;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * «Осязание»: враждебный моб без цели (тег tldb:touch_sense) замечает игрока вплотную, даже не видя его —
 * в темноте, в присяде, за спиной, невидимого. 2,5 блока по горизонтали, 1,5 по высоте; сквозь сплошной блок
 * (и стекло) — нет. Раз в полсекунды. Цель ставится в обход отмены скрытности Attract to Sound.
 * Cave Dweller и паразиты не участвуют (у них своё), Luminous Beasts и эндермены — не в теге.
 */
public final class TouchSense {
    private static final TagKey<EntityType<?>> TOUCH =
            TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("tldb", "touch_sense"));
    private static final double RANGE = 2.5;
    private static final double DY = 1.5;
    public static final String DEBUG_TAG = "tldb.dbg_touch";

    private TouchSense() {}

    /** Из Mob.serverAiStep. */
    public static void tick(Mob mob) {
        if ((mob.tickCount + mob.getId()) % 10 != 0 || mob.getTarget() != null || mob.isNoAi()) return;
        if (!mob.getType().is(TOUCH) || mob.getTags().contains("tldb.parasite") || mob.level().isClientSide) return;
        LivingEntity best = null;
        double bestD = RANGE * RANGE;
        for (Player p : mob.level().players()) {
            if (!MinerSenses.usable(p) || Math.abs(p.getY() - mob.getY()) > DY) continue;
            double dx = p.getX() - mob.getX(), dz = p.getZ() - mob.getZ();
            double d = dx * dx + dz * dz;
            if (d <= bestD && reachable(mob, p)) { bestD = d; best = p; }
        }
        if (best == null && mob.getTags().contains("tldb.dig_log")) {
            // Отладка без игрока: цель — сущность с тегом tldb.touch_target.
            for (LivingEntity e : mob.level().getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(RANGE, DY, RANGE),
                    e -> e.getTags().contains("tldb.touch_target"))) {
                double dx = e.getX() - mob.getX(), dz = e.getZ() - mob.getZ();
                if (dx * dx + dz * dz <= RANGE * RANGE && Math.abs(e.getY() - mob.getY()) <= DY && reachable(mob, e)) {
                    best = e;
                    bestD = dx * dx + dz * dz;
                    break;
                }
            }
        }
        if (best == null) return;
        MinerSenses.forceTarget(mob, best);
        if (mob.getTarget() != best) return;
        if (mob.getTags().contains("tldb.dig_log"))
            com.mojang.logging.LogUtils.getLogger().info("[tldb touch {} t={} {} pos={}] sensed {} at {}", mob.getId(), mob.level().getGameTime(), mob.getTags(), mob.blockPosition().toShortString(),
                    best.getType().getDescriptionId(), String.format("%.1f", Math.sqrt(bestD)));
        if (best instanceof Player p && p.getTags().contains(DEBUG_TAG))
            p.sendSystemMessage(Component.literal("[осязание] ").withStyle(ChatFormatting.GOLD)
                    .append(mob.getType().getDescription())
                    .append(Component.literal(" почуял тебя вплотную (" + String.format("%.1f", Math.sqrt(bestD)) + " бл.)")
                            .withStyle(ChatFormatting.GRAY)));
    }

    /** Между ними нет сплошного блока: свободен хотя бы один луч — глаза→глаза или середина→середина. */
    private static boolean reachable(Mob mob, LivingEntity t) {
        return clear(mob, mob.getEyePosition(), t.getEyePosition())
                || clear(mob, mob.position().add(0, mob.getBbHeight() / 2, 0), t.position().add(0, t.getBbHeight() / 2, 0));
    }

    private static boolean clear(Mob mob, Vec3 from, Vec3 to) {
        return mob.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob))
                .getType() == HitResult.Type.MISS;
    }
}

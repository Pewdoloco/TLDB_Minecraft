package pewdoloco.tldb.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pt.gif.cave_dweller.entity.CaveDwellerEntity;
import pt.gif.cave_dweller.entity.goals.Roll;

/**
 * Поведение Cave Dweller поверх его «роллов» (CHASE / STARE / FLEE / STROLL), раз в секунду:
 *  • фонарь душ в 8 блоках (#tldb:ward_soul_lights) — тег tldb.ward2: полный оберег;
 *  • обычный фонарь в 8 блоках (#tldb:ward_lights) — тег tldb.ward1: не лезет к свету (не копает, не нападает первым);
 *  • игрок рядом светит фонарём из рук (#tldb:ward_items) и Cave Dweller его видит — пятится и уходит (ролл FLEE);
 *  • удар игрока: под фонарём душ — исчезает; иначе тут же бросается в погоню (ролл CHASE), оберег обычного фонаря
 *    на 15 с не действует (тег tldb.provoked).
 * Что значат теги для кирки и эффектов — решает датапак (tldb:dweller).
 */
@Mixin(value = CaveDwellerEntity.class, remap = false)
public abstract class CaveDwellerBrainMixin extends Monster {
    @Unique private static final TagKey<Block> TLDB_SOUL = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("tldb", "ward_soul_lights"));
    @Unique private static final TagKey<Block> TLDB_LIGHT = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("tldb", "ward_lights"));
    @Unique private static final TagKey<Item> TLDB_HELD = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("tldb", "ward_items"));
    @Unique private static final int TLDB_PROVOKE_TICKS = 15 * 20;
    @Unique private long tldb$provokedUntil;

    protected CaveDwellerBrainMixin(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("TAIL"), remap = false)
    private void tldb$brain(CallbackInfo ci) {
        Level level = level();
        if (level.isClientSide || tickCount % 20 != 0) return;
        CaveDwellerEntity self = (CaveDwellerEntity) (Object) this;

        // Только для отладки (/function tldb:debug/dweller): текущий ролл и есть ли цель.
        for (Roll r : Roll.values()) tldb$setTag("tldb.roll_" + r.name().toLowerCase(), self.currentRoll == r);
        tldb$setTag("tldb.has_target", getTarget() != null);

        boolean provoked = level.getGameTime() < tldb$provokedUntil;
        tldb$setTag("tldb.provoked", provoked);

        int ward = 0;
        BlockPos c = blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(c.offset(-8, -4, -8), c.offset(8, 4, 8))) {
            var state = level.getBlockState(pos);
            if (state.is(TLDB_SOUL)) { ward = 2; break; }
            if (state.is(TLDB_LIGHT)) ward = 1;
        }
        tldb$setTag("tldb.ward2", ward == 2);
        tldb$setTag("tldb.ward1", ward == 1);

        if (!provoked && self.currentRoll != Roll.FLEE) {
            for (Player p : level.players()) {
                if (p.isSpectator() || p.distanceToSqr(this) > 10 * 10 || !hasLineOfSight(p)) continue;
                if (p.getItemInHand(InteractionHand.MAIN_HAND).is(TLDB_HELD) || p.getItemInHand(InteractionHand.OFF_HAND).is(TLDB_HELD)) {
                    self.currentRoll = Roll.FLEE;
                    setTarget(p);
                    break;
                }
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide && source.getEntity() instanceof Player p && !p.isCreative() && isAlive()) {
            CaveDwellerEntity self = (CaveDwellerEntity) (Object) this;
            if (getTags().contains("tldb.ward2")) {
                self.disappear();
            } else {
                tldb$provokedUntil = level().getGameTime() + TLDB_PROVOKE_TICKS;
                self.currentRoll = Roll.CHASE;
                self.setFleeing(false);
                setTarget(p);
            }
        }
        return hurt;
    }

    @Unique
    private void tldb$setTag(String tag, boolean on) {
        if (on) addTag(tag);
        else removeTag(tag);
    }
}

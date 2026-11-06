package pewdoloco.tldb.mixin;

import com.example.soundattract.ai.AttractionGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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
    @Shadow(remap = false) @Final protected GoalSelector goalSelector;
    @Shadow(remap = false) @Final protected GoalSelector targetSelector;
    @Shadow(remap = false) @Final protected float[] handDropChances;

    /**
     * Скелеты (кроме иссушённых): в основной руке всегда лук, во второй — щит или ничего. Improved Mobs выдаёт мобам
     * мечи и щиты, подобранное с земли тоже уходит. Чужое (выданное модом) исчезает, подобранное — выпадает.
     */
    @Unique
    private void tldb$skeletonGear(Mob self) {
        self.setCanPickUpLoot(false);
        var main = self.getMainHandItem();
        if (!(main.getItem() instanceof net.minecraft.world.item.BowItem)) {
            if (!main.isEmpty() && handDropChances[0] > 1.0F) self.spawnAtLocation(main);
            self.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOW));
            handDropChances[0] = 0.085F;
        }
        var off = self.getOffhandItem();
        if (!off.isEmpty() && !(off.getItem() instanceof net.minecraft.world.item.ShieldItem)) {
            if (handDropChances[1] > 1.0F) self.spawnAtLocation(off);
            self.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, net.minecraft.world.item.ItemStack.EMPTY);
            handDropChances[1] = 0.085F;
        }
    }

    /** «Рог стража»: пока моб в страхе, цель ему не выставить (ни своим целям, ни EAI, ни Attract to Sound). */
    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$fearNoTarget(LivingEntity target, CallbackInfo ci) {
        if (target != null && pewdoloco.tldb.GuardHorn.isFeared((Mob) (Object) this)) ci.cancel();
    }

    @Shadow(remap = false)
    public abstract LivingEntity getTarget();

    @Unique private boolean tldb$miner;
    @Unique private boolean tldb$goalChecked;

    /**
     * Enhanced AI добавляет цель «копать к цели», только когда сам впервые выставляет флаг шахтёра. Если флаг уже
     * в данных моба (перезапуск сервера, выгрузка чанка, шахтёр с полигона) — цели нет, кирка есть, копать не может.
     * Возвращаем цель с тем же приоритетом 1. Cave Dweller — своя логика (CaveDwellerBrainMixin).
     */
    @Unique private static final net.minecraft.resources.ResourceLocation TLDB_MINER_HP =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tldb", "miner_health");

    /** Шахтёр крепче: +8 здоровья (4 сердца). Модификатор постоянный — сохраняется с мобом, повторно не добавляется. */
    @Unique
    private static void tldb$minerHealth(Mob self) {
        net.minecraft.world.entity.ai.attributes.AttributeInstance hp =
                self.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if (hp == null || hp.hasModifier(TLDB_MINER_HP)) return;
        hp.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(TLDB_MINER_HP, 8.0,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        self.heal(8.0F);
    }

    @Unique
    private void tldb$restoreMinerGoal(Mob self) {
        if (tldb$miner || self.level().isClientSide || self instanceof CaveDwellerEntity) return;
        net.minecraft.nbt.CompoundTag d = self.getPersistentData().getCompound("insanelib").getCompound("nbt_tags")
                .getCompound("enhancedai").getCompound("miner_mobs");
        if (!d.getBoolean("miner")) return;
        goalSelector.addGoal(1, new insane96mcp.enhancedai.module.mobs.miner.MineTowardsTargetGoal(self));
        pewdoloco.tldb.MinerTool.ensurePickaxe(self); // шахтёры, сохранённые до 1.30.1 без кирки
    }

    @Override
    public void tldb$markMiner() {
        tldb$miner = true;
    }

    @Override
    public boolean tldb$isMiner() {
        return tldb$miner;
    }

    @Override
    public String tldb$minerState() {
        boolean digging = false, digToSound = false, toSound = false;
        for (WrappedGoal w : goalSelector.getAvailableGoals()) {
            String n = w.getGoal().getClass().getName();
            if (w.isRunning() && n.endsWith(".MineTowardsTargetGoal")) digging = true;
            else if (w.isRunning() && n.endsWith(".BlockBreakerPosGoal")) digToSound = true;
            else if (w.getGoal() instanceof AttractionGoal a && a.isPursuingSound()) toSound = true;
        }
        LivingEntity t = getTarget();
        if (t != null) {
            String who = t instanceof Player p ? p.getGameProfile().getName() : t.getType().getDescription().getString();
            return (digging ? "роет к " : "преследует ") + who;
        }
        if (digToSound) return "ломает блок игрока на пути к звуку";
        int left = MinerSenses.vigilLeft((Mob) (Object) this);
        if (left > 0) return (toSound ? "идёт на звук, " : "") + "настороже " + left + " с";
        return toSound ? "идёт на звук" : "бродит";
    }

    @Inject(method = "serverAiStep", at = @At("HEAD"), remap = false)
    private void tldb$minerSenses(CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        if (!tldb$goalChecked) {
            tldb$goalChecked = true;
            // Убранные из сборки существа (тег tldb:removed), сохранённые в чанках раньше, — исчезают.
            if (self.getType().is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tldb", "removed")))) {
                self.discard();
                return;
            }
            tldb$restoreMinerGoal(self);
            if (tldb$miner && !self.level().isClientSide && !(self instanceof CaveDwellerEntity)) tldb$minerHealth(self);
        }
        // «Рог стража»: моб в страхе — без цели, бежит прочь, чутьё молчит.
        pewdoloco.tldb.GuardHorn.State fear = self.level().isClientSide ? pewdoloco.tldb.GuardHorn.State.NONE
                : pewdoloco.tldb.GuardHorn.tick(self);
        boolean feared = fear == pewdoloco.tldb.GuardHorn.State.FEARED;
        if (feared) {
            // Свои цели движения и атаки молчат — двигает только бегство (навигация тикает отдельно).
            goalSelector.disableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.MOVE);
            goalSelector.disableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.LOOK);
            targetSelector.disableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.TARGET);
        } else if (fear == pewdoloco.tldb.GuardHorn.State.ENDED) {
            goalSelector.enableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.MOVE);
            goalSelector.enableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.LOOK);
            targetSelector.enableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.TARGET);
        }
        if (self.tickCount % 20 == 7 && !self.level().isClientSide && self instanceof net.minecraft.world.entity.monster.AbstractSkeleton
                && !(self instanceof net.minecraft.world.entity.monster.WitherSkeleton)) tldb$skeletonGear(self);
        if (self.getTarget() == null && self.tickCount % 10 == 0 && self.getTags().contains("tldb.dig_log")) {
            // Отладка: цель «tldb.dig_target» сквозь стены — как будто шахтёр услышал игрока.
            for (LivingEntity e : self.level().getEntitiesOfClass(LivingEntity.class, self.getBoundingBox().inflate(32),
                    e -> e.getTags().contains("tldb.dig_target"))) {
                MinerSenses.forceTarget(self, e);
                break;
            }
        }
        if (self.tickCount % 20 == 0 && self.getTags().contains("tldb.dig_log")) {
            StringBuilder sb = new StringBuilder();
            for (WrappedGoal w : goalSelector.getAvailableGoals()) {
                String n = w.getGoal().getClass().getSimpleName();
                if (w.isRunning() || n.contains("Mine")) sb.append(' ').append(w.getPriority()).append(':').append(n)
                        .append(w.isRunning() ? "*" : "").append(w.getFlags());
            }
            LivingEntity t = getTarget();
            com.mojang.logging.LogUtils.getLogger().info("[tldb dig {} goals] miner={} target={} goals:{}", self.getId(), tldb$miner,
                    t == null ? "-" : t.getType().getDescriptionId(), sb);
        }
        if (tldb$miner && !feared && !((Object) this instanceof CaveDwellerEntity)) {
            MinerSenses.observe(self);
            MinerSenses.crowdPush(self);
        }
        if (!self.level().isClientSide && !feared) pewdoloco.tldb.TouchSense.tick(self);
    }
}

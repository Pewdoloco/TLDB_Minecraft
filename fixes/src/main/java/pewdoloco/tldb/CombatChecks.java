package pewdoloco.tldb;

import com.mojang.authlib.GameProfile;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.util.FakePlayer;
import pewdoloco.tldb.mixin.CombatPlayerAccess;

import java.util.UUID;
import java.util.function.Consumer;

/** Engine explosion damage calculation and player hurt path, without spawning or detonating anything. */
public final class CombatChecks {
    private CombatChecks() {}

    private static final class ProbePlayer extends FakePlayer {
        ProbePlayer(ServerLevel level) {
            super(level, new GameProfile(UUID.randomUUID(), "TLDBCombatProbe"));
            // Forge FakePlayer is always invulnerable. Remove that special fixture immunity only.
            getAbilities().invulnerable = false;
            setGameMode(GameType.SURVIVAL);
            ((CombatPlayerAccess) (Object) this).tldb$setSpawnProtection(0);
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
            setHealth(200);
            addTag(CombatAudit.PROBE);
            setPos(1232.5, level.getMaxBuildHeight() + 32, 1216.5);
            setYRot(0); setXRot(0);
        }

        @Override public boolean isInvulnerableTo(DamageSource source) { return false; }

        void guard(boolean ready) {
            setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            startUsingItem(InteractionHand.OFF_HAND);
            if (ready) useItemRemaining = getUseItem().getUseDuration(this) - 10;
        }
    }

    private static void require(boolean condition, String name) {
        if (!condition) throw new IllegalStateException("COMBAT FAIL: " + name);
    }

    private static void report(CommandSourceStack source, String message) {
        if (source.isSilent()) Dev.log(source.getServer(), "[TLDB CHECK] {}", message);
        source.sendSuccess(() -> Component.literal("[TLDB CHECK] " + message), false);
    }

    private static void run(CommandSourceStack source, String name, Consumer<ProbePlayer> test) {
        ServerLevel level = source.getServer().overworld();
        ProbePlayer player = new ProbePlayer(level);
        try {
            test.accept(player);
            report(source, "PASS " + name);
        } finally {
            CombatAudit.takeProbe(player);
        }
        require(!level.players().contains(player) && level.getEntity(player.getUUID()) == null, "probe removed");
    }

    private static CombatAudit.Attempt blast(ProbePlayer player, double zOffset) {
        ServerLevel level = player.serverLevel();
        var creeper = EntityType.CREEPER.create(level);
        creeper.setPos(player.getX(), player.getY() + 1, player.getZ() + zOffset);
        // Use the engine's calculation and hurt pipeline, without world entity-query/join side effects.
        var explosion = new Explosion(level, creeper, creeper.getX(), creeper.getY(), creeper.getZ(), 3,
                false, Explosion.BlockInteraction.KEEP);
        double range = explosion.radius() * 2;
        if (player.position().distanceToSqr(explosion.center()) > range * range) return null;
        float amount = new ExplosionDamageCalculator().getEntityDamageAmount(explosion, player);
        player.hurt(Explosion.getDefaultDamageSource(level, creeper), amount);
        return CombatAudit.takeProbe(player);
    }

    public static int verify(CommandSourceStack source) {
        if (!Dev.on(source.getServer())) return 0;
        if (source.getLevel().getDifficulty() == Difficulty.PEACEFUL) {
            source.sendFailure(Component.literal("Контроль урона рассчитан на сложность выше Мирной; сложность не менялась."));
            return 0;
        }
        try {
            float[] observed = {0};
            run(source, "ordinary creeper explosion damages player", p -> {
                var a = blast(p, 2);
                require(a != null && a.healthLost > 0 && a.incoming && !a.cancelled, "open explosion");
                observed[0] = a.healthLost;
            });
            run(source, "observer off preserves identical damage", p -> {
                p.removeTag(CombatAudit.PROBE);
                float before = p.getHealth();
                var a = blast(p, 2);
                require(a == null && Math.abs(before - p.getHealth() - observed[0]) < 0.001, "read-only observer");
            });
            run(source, "front shield blocks and loses durability", p -> {
                p.guard(true);
                require(p.isBlocking(), "shield ready");
                var a = blast(p, 2);
                require(a != null && a.shield && a.healthLost == 0 && a.offWear > 0, "front shield");
            });
            run(source, "rear explosion bypasses shield direction", p -> {
                p.guard(true);
                var a = blast(p, -2);
                require(a != null && !a.shield && a.healthLost > 0 && a.offWear == 0, "rear shield");
            });
            run(source, "shield has a raising delay", p -> {
                p.guard(false);
                var a = blast(p, 2);
                require(a != null && !a.shield && a.healthLost > 0 && a.offWear == 0, "newly raised shield");
            });
            run(source, "absorption can preserve red hearts", p -> {
                p.getAttribute(Attributes.MAX_ABSORPTION).setBaseValue(100);
                p.setAbsorptionAmount(100);
                var a = blast(p, 2);
                require(a != null && a.healthLost == 0 && a.absorptionLost > 0, "absorption reduction");
            });
            run(source, "equal explosions inside immunity window", p -> {
                var first = blast(p, 2);
                var second = blast(p, 2);
                require(first != null && first.healthLost > 0 && second != null
                        && second.healthLost == 0 && second.iframe > 10 && !second.result, "repeat hit immunity");
            });
            run(source, "outside blast radius changes neither HP nor shield", p -> {
                p.guard(true);
                var a = blast(p, 8);
                require(a == null && p.getHealth() == 200 && p.getOffhandItem().getDamageValue() == 0, "outside radius");
            });
            run(source, "spawn grace can protect both HP and shield", p -> {
                p.guard(true);
                ((CombatPlayerAccess) (Object) p).tldb$setSpawnProtection(60);
                var a = blast(p, 2);
                require(a != null && !a.result && !a.incoming && a.healthLost == 0 && a.offWear == 0,
                        "spawn protection precedes shield processing");
            });
            var level = source.getServer().overworld();
            var spider = EntityType.SPIDER.create(level);
            var skeleton = EntityType.SKELETON.create(level);
            try {
                require(skeleton.startRiding(spider, true), "jockey mount");
                require(skeleton.getNavigation() == spider.getNavigation(), "mounted navigation delegation");
                report(source, "PASS skeleton rider uses spider navigation (not a natural targeting test)");
            } finally { skeleton.stopRiding(); }
            report(source, "COMBAT COMPLETE");
            if (source.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)
                player.sendSystemMessage(Component.literal("[Проверка боя] COMBAT COMPLETE. Игрок, инвентарь и блоки не изменялись. Естественное поведение ИИ проверяется отдельно."));
            return 1;
        } catch (RuntimeException failure) {
            com.mojang.logging.LogUtils.getLogger().error("[TLDB CHECK] COMBAT FAILED", failure);
            if (source.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)
                player.sendSystemMessage(Component.literal("[Проверка боя] ОШИБКА: " + failure.getMessage()));
            throw failure;
        }
    }
}

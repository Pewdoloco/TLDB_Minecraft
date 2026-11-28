package pewdoloco.tldb;

import insane96mcp.enhancedai.module.mobs.Leaders;
import io.github.flemmli97.improvedmobs.api.datapack.EntityOverridesManager;
import io.github.flemmli97.improvedmobs.common.config.Config;
import io.github.flemmli97.improvedmobs.common.utils.EntityFlags;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Controlled native-mod composition and in-memory persistence; no entities are added to the world. */
@EventBusSubscriber(modid = TldbFixes.MOD_ID)
public final class MobAttributeChecks {
    private static final ResourceLocation DEPTH_HP = ResourceLocation.parse("tldb:depth_hp");
    private static final ResourceLocation DEPTH_DAMAGE = ResourceLocation.parse("tldb:depth_dmg");
    private static final net.minecraft.tags.TagKey<EntityType<?>> HOSTILES = net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.ENTITY_TYPE, ResourceLocation.parse("tldb:hostiles"));
    private static final List<Holder<Attribute>> CHECKED = List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.ARMOR);
    private static final List<EntityFlags.ServerSideAttributes> EXTRA = List.of(
            EntityFlags.ServerSideAttributes.EXPLOSION_DAMAGE_MULTIPLIER,
            EntityFlags.ServerSideAttributes.PROJECTILE_DAMAGE_MULTIPLIER,
            EntityFlags.ServerSideAttributes.MAGIC_RESISTANCE);
    private record Sample(ServerLevel level, EntityType<? extends Mob> type, int y, double difficulty, boolean leader) {}
    private static CommandSourceStack activeSource;
    private static final List<Sample> SAMPLES = new ArrayList<>();
    private static int next, failures, wounded;

    private MobAttributeChecks() {}

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    private static Map<ResourceLocation, AttributeModifier> modifiers(Mob mob, Holder<Attribute> attribute) {
        var result = new HashMap<ResourceLocation, AttributeModifier>();
        var instance = mob.getAttribute(attribute);
        if (instance != null) for (var modifier : instance.getModifiers()) result.put(modifier.id(), modifier);
        return result;
    }

    private static void report(CommandSourceStack source, String message) {
        if (source.isSilent()) Dev.log(source.getServer(), "[TLDB ATTR] {}", message);
        source.sendSuccess(() -> Component.literal("[TLDB ATTR] " + message), false);
    }

    private static void core(CommandSourceStack source, Mob mob) {
        if (mob.level().dimension() != Level.OVERWORLD) return;
        var context = source.withLevel((ServerLevel) mob.level()).withEntity(mob).withPosition(mob.position()).withSuppressedOutput();
        var illagers = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, ResourceLocation.parse("tldb:illagers"));
        if (mob.getType().is(illagers) && !mob.getTags().contains("tldb.init_ill")) {
            source.getServer().getCommands().performPrefixedCommand(context, "function tldb:illagers/init");
            require(mob.getTags().contains("tldb.init_ill"), "illager function did not complete synchronously");
            require(mob.getAttribute(Attributes.MAX_HEALTH).getBaseValue() == (mob.getType() == EntityType.RAVAGER ? 130 : 32), "illager HP macro did not execute");
        }
        if (mob.getType().is(HOSTILES) && !mob.getTags().contains("tldb.init_d")) MountainDepth.initialize(mob);
    }

    private static boolean row(CommandSourceStack source, ServerLevel level, EntityType<? extends Mob> type,
                               int y, double difficulty, boolean leader) {
        Mob mob = type.create(level);
        Mob restored = null;
        try {
            require(mob != null, "entity creation");
            // Force only this fixture's leader state through the installed mod's own API.
            Leaders.LEADER.apply(mob, leader);
            mob.setPos(0.5, y, 0.5);
            EntityOverridesManager.getInstance().applyAttributesTo(mob, Config.create(mob, difficulty));
            EntityFlags.get(mob).modifyAttributes = true;
            var join = new EntityJoinLevelEvent(mob, level);
            NeoForge.EVENT_BUS.post(join);
            require(!join.isCanceled(), "native join cancelled");
            require(Leaders.isLeader(mob) == leader, "leader state");
            var previous = new HashMap<Holder<Attribute>, Map<ResourceLocation, AttributeModifier>>();
            for (var attribute : CHECKED) previous.put(attribute, modifiers(mob, attribute));
            core(source, mob);
            int tier = level.dimension() == Level.OVERWORLD && type.is(HOSTILES)
                    ? MountainDepth.zone(level, mob.blockPosition()).tier() : 0;
            var hp = mob.getAttribute(Attributes.MAX_HEALTH);
            require(tier == 0 ? !hp.hasModifier(DEPTH_HP) : hp.getModifier(DEPTH_HP).amount() == tier * 0.4, "depth HP amount");
            var damage = mob.getAttribute(Attributes.ATTACK_DAMAGE);
            if (damage != null) require(tier == 0 ? !damage.hasModifier(DEPTH_DAMAGE)
                    : damage.getModifier(DEPTH_DAMAGE).amount() == tier * 0.2, "depth damage amount");
            for (var attribute : CHECKED) {
                var current = modifiers(mob, attribute);
                for (var before : previous.get(attribute).entrySet())
                    require(before.getValue().equals(current.get(before.getKey())), "previous modifier changed: " + before.getKey());
            }
            boolean woundedAtInitialization = mob.getHealth() + 0.01 < mob.getMaxHealth();
            require(!woundedAtInitialization, "initial HP below final maximum: " + mob.getHealth() + "/" + mob.getMaxHealth());
            float initialHealth = mob.getHealth(), maximum = mob.getMaxHealth();
            double attack = damage == null ? Double.NaN : damage.getValue();
            var expected = new HashMap<Holder<Attribute>, Map<ResourceLocation, AttributeModifier>>();
            for (var attribute : CHECKED) expected.put(attribute, modifiers(mob, attribute));
            var extra = new HashMap<EntityFlags.ServerSideAttributes, Double>();
            for (var attribute : EXTRA) extra.put(attribute, EntityFlags.get(mob).getAttribute(attribute));
            mob.setHealth(7);
            core(source, mob);
            require(mob.getHealth() == 7 && mob.getMaxHealth() == maximum, "repeat core changed HP");
            CompoundTag saved = new CompoundTag();
            mob.saveWithoutId(saved);
            restored = type.create(level);
            restored.load(saved);
            NeoForge.EVENT_BUS.post(new EntityJoinLevelEvent(restored, level, true));
            core(source, restored);
            require(restored.getHealth() == 7 && restored.getMaxHealth() == maximum, "reload healed or changed maximum");
            require(Leaders.isLeader(restored) == leader, "reload leader state");
            for (var attribute : CHECKED)
                require(expected.get(attribute).equals(modifiers(restored, attribute)), "reload changed modifiers: " + attribute);
            for (var attribute : EXTRA)
                require(Double.compare(extra.get(attribute), EntityFlags.get(restored).getAttribute(attribute)) == 0,
                        "reload changed IM extra: " + attribute);
            require(level.getEntity(mob.getUUID()) == null, "probe unexpectedly present in world");
            report(source, String.format(Locale.ROOT, "PASS type=%s world=%s y=%d IM=%.0f leader=%s depth=%d HP=%.2f/%.2f attack=%.2f wounded_initial=%s reload=stable extra=%s",
                    type.getDescriptionId(), level.dimension().location(), y, difficulty, leader, tier,
                    initialHealth, maximum, attack, woundedAtInitialization, extra));
            return woundedAtInitialization;
        } finally {
            if (mob != null) mob.discard();
            if (restored != null) restored.discard();
        }
    }

    public static int verify(CommandSourceStack source) {
        if (!Dev.on(source.getServer())) return 0;
        if (activeSource != null) {
            source.sendFailure(Component.literal("Проверка характеристик уже выполняется."));
            return 0;
        }
        SAMPLES.clear(); next = 0; failures = 0; wounded = 0;
        for (var dimension : List.of(Level.OVERWORLD, Level.NETHER, Level.END)) {
            ServerLevel level = source.getServer().getLevel(dimension);
            if (level == null) continue;
            List<EntityType<? extends Mob>> types = dimension == Level.OVERWORLD
                    ? List.of(EntityType.ZOMBIE, EntityType.SKELETON, EntityType.PILLAGER, EntityType.VINDICATOR,
                              EntityType.EVOKER, EntityType.ILLUSIONER, EntityType.RAVAGER)
                    : dimension == Level.NETHER ? List.of(EntityType.WITHER_SKELETON) : List.of(EntityType.ENDERMAN);
            int[] heights = dimension == Level.OVERWORLD ? new int[] {80, -20, -50} : new int[] {80};
            for (var type : types) for (int y : heights) for (double difficulty : new double[] {0, 125, 250}) {
                int leaderCases = type.is(Leaders.AFFECTED_ENTITY_TYPES) ? 2 : 1;
                for (int leaderCase = 0; leaderCase < leaderCases; leaderCase++) {
                    SAMPLES.add(new Sample(level, type, y, difficulty, leaderCase == 1));
                }
            }
        }
        activeSource = source;
        report(source, "ATTRIBUTES AUDIT START cases=" + SAMPLES.size());
        return 1;
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (activeSource == null || activeSource.getServer() != event.getServer()) return;
        CommandSourceStack source = activeSource;
        if (!Dev.on(event.getServer())) { clear(); return; }
        // Outside a function's command queue: nested native functions finish before HP is inspected.
        for (int count = 0; count < 2 && next < SAMPLES.size(); count++) {
            Sample sample = SAMPLES.get(next++);
            try {
                if (row(source, sample.level(), sample.type(), sample.y(), sample.difficulty(), sample.leader())) wounded++;
            } catch (RuntimeException failure) {
                failures++;
                report(source, "FAIL " + sample + ": " + failure.getMessage());
                com.mojang.logging.LogUtils.getLogger().error("[TLDB ATTR] fixture failure", failure);
            }
        }
        if (next < SAMPLES.size()) return;
        String result = "ATTRIBUTES AUDIT COMPLETE cases=" + next + " failures=" + failures + " wounded_initial=" + wounded;
        report(source, result);
        if (source.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)
            player.sendSystemMessage(Component.literal("[Проверка характеристик] " + result));
        clear();
    }

    private static void clear() {
        activeSource = null; SAMPLES.clear();
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        clear();
    }
}

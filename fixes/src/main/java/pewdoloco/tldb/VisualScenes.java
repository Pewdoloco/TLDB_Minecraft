package pewdoloco.tldb;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import java.util.UUID;

/** Reversible server conditions for the client screenshot sequence. */
@EventBusSubscriber(modid = TldbFixes.MOD_ID)
public final class VisualScenes {
    private static final String KEY = "tldb.visual_snapshot";
    private static UUID owner;

    private VisualScenes() {}

    public static int begin(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (!Dev.on(player.server)) return 0;
        if (owner != null || player.getPersistentData().contains(KEY)) {
            source.sendFailure(Component.literal("Визуальный тест уже активен. Заверши его через /tldb dev visuals end."));
            return 0;
        }
        if (player.hasEffect(MobEffects.DARKNESS) || player.hasEffect(MobEffects.NIGHT_VISION)) {
            source.sendFailure(Component.literal("Для сравнения дождись окончания Тьмы и Ночного зрения."));
            return 0;
        }
        var level = player.server.overworld();
        var rules = level.getGameRules();
        var data = (ServerLevelData) level.getLevelData();
        var snapshot = new CompoundTag();
        snapshot.putString("dimension", player.level().dimension().location().toString());
        snapshot.putDouble("x", player.getX());
        snapshot.putDouble("y", player.getY());
        snapshot.putDouble("z", player.getZ());
        snapshot.putFloat("yaw", player.getYRot());
        snapshot.putFloat("pitch", player.getXRot());
        snapshot.putInt("mode", player.gameMode.getGameModeForPlayer().getId());
        snapshot.putBoolean("flying", player.getAbilities().flying);
        if (player.getVehicle() != null) snapshot.putUUID("vehicle", player.getVehicle().getUUID());
        snapshot.putLong("time", level.getDayTime());
        snapshot.putBoolean("daylight", rules.getBoolean(GameRules.RULE_DAYLIGHT));
        snapshot.putBoolean("weather", rules.getBoolean(GameRules.RULE_WEATHER_CYCLE));
        snapshot.putBoolean("spawning", rules.getBoolean(GameRules.RULE_DOMOBSPAWNING));
        snapshot.putBoolean("rain", data.isRaining());
        snapshot.putBoolean("thunder", data.isThundering());
        snapshot.putInt("clearTime", data.getClearWeatherTime());
        snapshot.putInt("rainTime", data.getRainTime());
        snapshot.putInt("thunderTime", data.getThunderTime());
        player.getPersistentData().put(KEY, snapshot);
        player.server.getPlayerList().saveAll();
        owner = player.getUUID();
        player.addTag("tldb.visual_owner");
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, player.server);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, player.server);
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, player.server);
        level.setWeatherParameters(6000, 6000, false, false);
        player.setGameMode(GameType.SPECTATOR);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, VisualSessionPayload.INSTANCE);
        player.sendSystemMessage(Component.literal("Визуальный тест начат. Исходные место, режим, время и погода сохранены."));
        return 1;
    }

    public static int end(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return restore(source.getPlayerOrException()) ? 1 : 0;
    }

    private static boolean restore(ServerPlayer player) {
        if (!player.getPersistentData().contains(KEY)) return false;
        var snapshot = player.getPersistentData().getCompound(KEY);
        var level = player.server.overworld();
        var rules = level.getGameRules();
        var data = (ServerLevelData) level.getLevelData();
        level.setDayTime(snapshot.getLong("time"));
        rules.getRule(GameRules.RULE_DAYLIGHT).set(snapshot.getBoolean("daylight"), player.server);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(snapshot.getBoolean("weather"), player.server);
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(snapshot.getBoolean("spawning"), player.server);
        data.setRaining(snapshot.getBoolean("rain"));
        data.setThundering(snapshot.getBoolean("thunder"));
        data.setClearWeatherTime(snapshot.getInt("clearTime"));
        data.setRainTime(snapshot.getInt("rainTime"));
        data.setThunderTime(snapshot.getInt("thunderTime"));
        var destination = player.server.getLevel(ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.parse(snapshot.getString("dimension"))));
        if (destination == null) destination = level;
        player.teleportTo(destination, snapshot.getDouble("x"), snapshot.getDouble("y"), snapshot.getDouble("z"),
                snapshot.getFloat("yaw"), snapshot.getFloat("pitch"));
        player.setGameMode(GameType.byId(snapshot.getInt("mode")));
        if (player.getAbilities().mayfly) player.getAbilities().flying = snapshot.getBoolean("flying");
        player.onUpdateAbilities();
        if (snapshot.hasUUID("vehicle")) {
            var vehicle = destination.getEntity(snapshot.getUUID("vehicle"));
            if (vehicle != null && vehicle.isAlive() && vehicle.distanceToSqr(player) <= 16) player.startRiding(vehicle, true);
        }
        player.removeEffect(MobEffects.DARKNESS);
        player.removeEffect(MobEffects.NIGHT_VISION);
        player.getPersistentData().remove(KEY);
        player.removeTag("tldb.visual_owner");
        owner = null;
        player.sendSystemMessage(Component.literal("Условия до визуального теста восстановлены."));
        return true;
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) restore(player);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) restore(player);
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) restore(player);
        owner = null;
    }
}

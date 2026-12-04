package pewdoloco.tldb;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import insane96mcp.enhancedai.module.creeper.DisableFallingSwelling;
import insane96mcp.enhancedai.module.creeper.swell.CreeperSwell;
import insane96mcp.enhancedai.module.mobs.anticheese.VehicleAntiCheese;
import net.blay09.mods.hardcorerevival.api.HardcoreRevivalAPI;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.lang.reflect.Field;
import java.util.Map;

/** TASK-0022 / TEST-0031: opt-in, read-only native observations in the existing Dev Kit. */
@EventBusSubscriber(modid = TldbFixes.MOD_ID)
public final class CatsChecks {
    private static final ResourceLocation STORAGE = ResourceLocation.fromNamespaceAndPath("test0031", "native");
    private CatsChecks() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tldb").requires(s -> s.hasPermission(2))
                .then(Commands.literal("dev").then(Commands.literal("cats_probe")
                        // Function compilation uses a synthetic source with no server. Allow
                        // parsing there; execution below still requires the live Dev Kit.
                        .requires(s -> s.getServer() == null || Dev.on(s.getServer()))
                        .executes(c -> snapshot(c.getSource())))));
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        Class<?> type = owner instanceof Class<?> c ? c : owner.getClass();
        Field f = type.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(owner instanceof Class<?> ? null : owner);
    }

    private static int snapshot(CommandSourceStack source) throws CommandSyntaxException {
        if (source.getServer() == null || !Dev.on(source.getServer())) return 0;
        Entity entity = source.getEntityOrException();
        CompoundTag row = new CompoundTag();
        row.putUUID("uuid", entity.getUUID());
        row.putLong("gametime", source.getLevel().getGameTime());
        row.putBoolean("alive", entity.isAlive());
        row.putDouble("x", entity.getX()); row.putDouble("y", entity.getY()); row.putDouble("z", entity.getZ());
        row.putFloat("yaw", entity.getYRot()); row.putFloat("pitch", entity.getXRot());
        row.putBoolean("frozen", entity.getPersistentData().getBoolean("creepersfearcats_frozen"));
        if (entity.getVehicle() != null) {
            row.putUUID("vehicle", entity.getVehicle().getUUID());
            row.putString("vehicle_type", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getVehicle().getType()).toString());
        }
        if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
            row.putFloat("health", living.getHealth()); row.putFloat("max_health", living.getMaxHealth());
        }
        if (entity instanceof TamableAnimal tame) row.putBoolean("tamed", tame.isTame());
        if (entity instanceof AbstractHorse horse) row.putBoolean("tamed", horse.isTamed());
        if (entity instanceof ServerPlayer player) row.putBoolean("knocked_out", HardcoreRevivalAPI.isKnockedOut(player));
        if (entity instanceof Mob mob) {
            row.putBoolean("no_ai", mob.isNoAi());
            if (mob.getTarget() != null) row.putUUID("target", mob.getTarget().getUUID());
        }
        try {
            if (entity instanceof Creeper creeper) {
                CompoundTag flags = new CompoundTag();
                flags.putBoolean("falling", DisableFallingSwelling.DISABLE_FALLING_SWELLING.get(creeper));
                flags.putBoolean("break_vehicle", VehicleAntiCheese.BREAK_VEHICLE.get(creeper));
                flags.putBoolean("ignore_walls", CreeperSwell.IGNORE_WALLS.get(creeper));
                flags.putBoolean("walking_fuse", CreeperSwell.WALKING_FUSE.get(creeper));
                flags.putBoolean("beta_strafe", CreeperSwell.BETA_STRAFE.get(creeper));
                flags.putBoolean("angry", CreeperSwell.ANGRY.get(creeper));
                flags.putBoolean("breach", CreeperSwell.BREACH.get(creeper));
                row.put("effective", flags);
                for (var wrapped : creeper.goalSelector.getAvailableGoals()) {
                    Object goal = wrapped.getGoal();
                    if (!goal.getClass().getName().equals("insane96mcp.enhancedai.module.creeper.swell.EAICreeperSwellGoal")) continue;
                    row.putBoolean("eai_goal", true);
                    row.putBoolean("cached_walking", (Boolean) field(goal, "walkingFuse"));
                    row.putBoolean("cached_beta", field(goal, "betaStrafe") != null);
                    row.putFloat("cached_explosion", (Float) field(goal, "explosionSize"));
                }
                row.putInt("swell_dir", creeper.getSwellDir());
                row.putBoolean("ignited", creeper.isIgnited());
            }
            if (entity instanceof Cat cat) {
                Class<?> fear = Class.forName("com.blarrviv.creepersfearcats.CatFear");
                Object attack = ((Map<?, ?>) field(fear, "ATTACKS")).get(cat.getUUID());
                row.putBoolean("attack", attack != null);
                row.putBoolean("muted", ((Map<?, ?>) field(fear, "MUTED")).containsKey(cat.getUUID()));
                if (attack != null) {
                    row.putInt("phase", (Integer) field(attack, "phase"));
                    row.putInt("phase_tick", (Integer) field(attack, "t"));
                    row.putBoolean("torn", (Boolean) field(attack, "torn"));
                    row.putBoolean("gripped", (Boolean) field(attack, "gripped"));
                    row.putBoolean("freed", (Boolean) field(attack, "freed"));
                }
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            row.putString("error", error.toString());
            source.sendFailure(Component.literal("TEST-0031 native observation failed: " + error));
        }
        var storage = source.getServer().getCommandStorage();
        CompoundTag root = storage.get(STORAGE);
        root.put("latest", row);
        storage.set(STORAGE, root);
        return row.contains("error") ? 0 : 1;
    }
}

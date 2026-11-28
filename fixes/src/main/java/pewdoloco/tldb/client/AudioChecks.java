package pewdoloco.tldb.client;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import pewdoloco.tldb.TldbFixes;

@EventBusSubscriber(modid = TldbFixes.MOD_ID, value = Dist.CLIENT)
public final class AudioChecks {
    private static final String[] DIRECTIONS = {"Спереди", "Сзади", "Справа", "Слева", "Сверху", "Снизу"};
    private static boolean running;
    private static boolean original;
    private static int ticks;

    private AudioChecks() {}

    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tldb_audio")
                .then(Commands.literal("start").executes(context -> {
                    var game = Minecraft.getInstance();
                    if (running || game.player == null || !game.player.hasPermissions(2)) return 0;
                    original = game.options.directionalAudio().get();
                    ticks = 0;
                    running = true;
                    return 1;
                }))
                .then(Commands.literal("stop").executes(context -> { finish(); return 1; })));
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (!running) return;
        var game = Minecraft.getInstance();
        if (game.player == null || game.level == null) { finish(); return; }
        if (game.screen != null) return;
        int index = ticks / 50;
        if (ticks % 300 == 0) {
            game.options.directionalAudio().set(ticks >= 300);
            game.getSoundManager().reload();
        }
        if (ticks % 50 == 40 && index < 12) {
            Vec3 forward = Vec3.directionFromRotation(0, game.player.getYRot());
            Vec3 right = new Vec3(-forward.z, 0, forward.x);
            Vec3 offset = switch (index % 6) {
                case 0 -> forward.scale(8);
                case 1 -> forward.scale(-8);
                case 2 -> right.scale(8);
                case 3 -> right.scale(-8);
                case 4 -> new Vec3(0, 8, 0);
                default -> new Vec3(0, -8, 0);
            };
            Vec3 at = game.player.getEyePosition().add(offset);
            game.level.playLocalSound(at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.MASTER, 1, 1, false);
            game.level.playLocalSound(at.x, at.y, at.z, SoundEvents.CREEPER_PRIMED, SoundSource.MASTER, .7f, 1, false);
            String text = "[Тест звука] HRTF " + (index >= 6 ? "вкл. · " : "выкл. · ") + DIRECTIONS[index % 6];
            if (index == 0 || index == 6) {
                game.player.sendSystemMessage(Component.literal("[Тест звука] " + AudioDiagnostics.status));
                if (AudioDiagnostics.enabled != null && AudioDiagnostics.enabled != (index >= 6)) {
                    game.player.sendSystemMessage(Component.literal("[Тест звука] Устройство не применило запрошенный режим. Сравнение HRTF недостоверно."));
                }
            }
            game.player.sendSystemMessage(Component.literal(text));
            com.mojang.logging.LogUtils.getLogger().info("[TLDB AUDIO] {}", text);
        }
        if (++ticks >= 600) {
            com.mojang.logging.LogUtils.getLogger().info("[TLDB AUDIO] COMPLETE");
            finish();
        }
    }

    private static void finish() {
        if (!running) return;
        running = false;
        var game = Minecraft.getInstance();
        game.options.directionalAudio().set(original);
        game.getSoundManager().reload();
    }
}

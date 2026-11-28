package pewdoloco.tldb;

import com.mojang.authlib.GameProfile;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.UUID;

/** Runs native datapack commands outside the calling command context; no real player edits. */
@EventBusSubscriber(modid = TldbFixes.MOD_ID)
public final class UnderwaterLightChecks {
    private static CommandSourceStack pending;
    private record Sample(String main, String off, int dry, int wet) {}
    private static final Sample[] SAMPLES = {
        new Sample("minecraft:torch", "minecraft:air", 14, 0),
        new Sample("minecraft:soul_torch", "minecraft:air", 10, 0),
        new Sample("minecraft:redstone_torch", "minecraft:air", 7, 0),
        new Sample("hardcore_torches:lit_torch", "minecraft:air", 14, 0),
        new Sample("hardcore_torches:lit_soul_torch", "minecraft:air", 10, 0),
        new Sample("hardcore_torches:smoldering_torch", "minecraft:air", 8, 0),
        new Sample("minecraft:glowstone", "minecraft:air", 15, 0),
        new Sample("minecraft:lantern", "minecraft:air", 15, 15),
        new Sample("minecraft:air", "minecraft:soul_lantern", 10, 10),
        new Sample("hardcore_torches:lit_lantern", "minecraft:air", 15, 15),
        new Sample("minecraft:air", "hardcore_torches:lit_soul_lantern", 10, 10),
        new Sample("minecraft:torch", "minecraft:soul_lantern", 14, 10),
        new Sample("minecraft:soul_lantern", "minecraft:torch", 14, 10),
        new Sample("minecraft:lantern", "minecraft:soul_lantern", 15, 15),
        new Sample("minecraft:air", "minecraft:air", 0, 0)
    };
    private UnderwaterLightChecks() {}

    public static int start(CommandSourceStack source) {
        if (!Dev.on(source.getServer()) || pending != null) return 0;
        pending = source;
        return 1;
    }

    private static ItemStack item(String name) {
        var id = ResourceLocation.parse(name);
        if (!BuiltInRegistries.ITEM.containsKey(id)) throw new IllegalStateException("missing " + name);
        return new ItemStack(BuiltInRegistries.ITEM.get(id));
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (pending == null || pending.getServer() != event.getServer()) return;
        var source = pending; pending = null;
        var level = source.getServer().overworld();
        var center = new BlockPos(1232, level.getMaxBuildHeight() - 9, 1216);
        var cells = BlockPos.betweenClosedStream(center.offset(-1, -1, -1), center.offset(1, 1, 1))
                .map(BlockPos::immutable).toList();
        // Refuse an occupied fixture area instead of replacing a player's blocks.
        if (cells.stream().anyMatch(pos -> !level.getBlockState(pos).isAir())) {
            source.sendFailure(Component.literal("UNDERWATER LIGHT FAIL: fixture area occupied; no blocks changed")); return;
        }
        var saved = cells.stream().map(level::getBlockState).toList();
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "TLDBLightProbe"));
        var objective = level.getScoreboard().getObjective("tldb.light");
        int passed = 0;
        try {
            if (objective == null) throw new IllegalStateException("tldb.light objective missing");
            // Check every native hanging/waterlogged state, not just the datapack's hand score.
            for (String name : new String[] {"minecraft:lantern", "minecraft:soul_lantern",
                    "hardcore_torches:lit_lantern", "hardcore_torches:lit_soul_lantern",
                    "hardcore_torches:unlit_lantern", "hardcore_torches:unlit_soul_lantern"}) {
                var id = ResourceLocation.parse(name);
                if (!BuiltInRegistries.BLOCK.containsKey(id)) throw new IllegalStateException("missing block " + name);
                int expected = name.contains("unlit_") ? 0 : name.contains("soul_") ? 10 : 15;
                for (var state : BuiltInRegistries.BLOCK.get(id).getStateDefinition().getPossibleStates()) {
                    if (state.getLightEmission() != expected || state.getLightEmission(level, center) != expected)
                        throw new IllegalStateException("native light " + state + " expected=" + expected
                                + " actual=" + state.getLightEmission());
                    passed++;
                }
            }
            for (var pos : cells) level.setBlock(pos, Blocks.BARRIER.defaultBlockState(), 2);
            player.setPos(center.getX() + 0.5, center.getY() + 0.5 - player.getEyeHeight(), center.getZ() + 0.5);
            for (boolean wet : new boolean[] {false, true}) {
                level.setBlock(center, (wet ? Blocks.WATER : Blocks.AIR).defaultBlockState(), 2);
                if (UnderwaterHandLight.submerged(player) != wet) throw new IllegalStateException("head fluid mismatch");
                for (var sample : SAMPLES) {
                    player.setItemSlot(EquipmentSlot.MAINHAND, item(sample.main));
                    player.setItemSlot(EquipmentSlot.OFFHAND, item(sample.off));
                    int expected = wet ? sample.wet : sample.dry;
                    source.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack()
                            .withPermission(4).withSuppressedOutput(), "function tldb:dynlight/level");
                    int actual = level.getScoreboard().getOrCreatePlayerScore(player, objective).get();
                    if (actual != expected) throw new IllegalStateException(sample + " wet=" + wet + " actual=" + actual);
                    passed++;
                }
                var phial = new ItemStack(Items.GLASS_BOTTLE); var data = new CompoundTag();
                data.putString("tldb_unique", "phial"); phial.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
                player.setItemSlot(EquipmentSlot.MAINHAND, phial); player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                source.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack()
                        .withPermission(4).withSuppressedOutput(), "function tldb:dynlight/level");
                if (level.getScoreboard().getOrCreatePlayerScore(player, objective).get() != (wet ? 0 : 14))
                    throw new IllegalStateException("phial exception bypassed underwater filter");
                passed++;
            }
            // Waterlogged light blocks must still count as water, avoiding on/off flicker.
            level.setBlock(center, Blocks.LIGHT.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.LightBlock.WATERLOGGED, true), 2);
            player.setItemSlot(EquipmentSlot.MAINHAND, item("minecraft:torch"));
            source.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack()
                    .withPermission(4).withSuppressedOutput(), "function tldb:dynlight/level");
            if (!UnderwaterHandLight.submerged(player)
                    || level.getScoreboard().getOrCreatePlayerScore(player, objective).get() != 0)
                throw new IllegalStateException("waterlogged light flicker");
            passed++;
            int count = passed;
            source.sendSuccess(() -> Component.literal("UNDERWATER LIGHT COMPLETE cases=" + count + " failures=0"), false);
        } catch (Exception ex) {
            source.sendFailure(Component.literal("UNDERWATER LIGHT FAIL after=" + passed + ": " + ex));
        } finally {
            for (int i = 0; i < cells.size(); i++) level.setBlock(cells.get(i), saved.get(i), 2);
            if (objective != null) level.getScoreboard().resetSinglePlayerScore(player, objective);
            player.getInventory().clearContent(); player.discard();
        }
    }
}

package pewdoloco.tldb;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** TASK-0022 / BUG-0016: prepare parasite exceptions before EAI's NORMAL join callbacks. */
@EventBusSubscriber(modid = TldbFixes.MOD_ID)
public final class ParasiteEaiCompat {
    private ParasiteEaiCompat() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof Creeper creeper)
                || !creeper.getTags().contains("tldb.parasite")) return;

        // Entity persistent data is serialized as NeoForgeData. The old insanelib.nbt_tags
        // branch is not read by this EAI version. Preserve it and all unrelated saved data.
        CompoundTag eai = compound(creeper.getPersistentData(), "enhancedai");
        compound(eai, "disable_falling_swelling").putBoolean("disable_falling_swelling", false);
        compound(eai, "anti-cheese").putBoolean("break_vehicle", false);
        CompoundTag swell = compound(eai, "creeper_swell");
        swell.putBoolean("ignore_walls", false);
        swell.putBoolean("walking_fuse", false);
        swell.putBoolean("beta_strafe", false);
        swell.putBoolean("angry", false);
        swell.putBoolean("breach", false);
        // EAI's applyIfAbsent invokes its onChange even for these existing keys. Let it
        // initialize the goal fields and Angry side effects, including on saved entities.
    }

    private static CompoundTag compound(CompoundTag parent, String key) {
        if (parent.contains(key, Tag.TAG_COMPOUND)) return parent.getCompound(key);
        CompoundTag child = new CompoundTag();
        parent.put(key, child);
        return child;
    }
}

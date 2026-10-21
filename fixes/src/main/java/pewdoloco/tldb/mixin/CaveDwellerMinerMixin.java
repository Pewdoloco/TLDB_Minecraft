package pewdoloco.tldb.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cave Dweller — всегда шахтёр Enhanced AI. Флаг ставим при создании сущности: Enhanced AI выдаёт цель
 * «копать к цели» только при входе в мир, а флаг, выставленный позже (датапаком), ничего не добавляет.
 */
@Mixin(targets = "pt.gif.cave_dweller.entity.CaveDwellerEntity", remap = false)
public abstract class CaveDwellerMinerMixin {
    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void tldb$alwaysMiner(CallbackInfo ci) {
        CompoundTag tag = ((Entity) (Object) this).getPersistentData();
        for (String key : new String[]{"insanelib", "nbt_tags", "enhancedai", "miner_mobs"}) {
            tag = tldb$child(tag, key);
        }
        tag.putBoolean("miner", true);
    }

    @Unique
    private static CompoundTag tldb$child(CompoundTag parent, String key) {
        if (!parent.contains(key, 10)) parent.put(key, new CompoundTag());
        return parent.getCompound(key);
    }
}

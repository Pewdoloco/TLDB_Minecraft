package pewdoloco.tldb.mixin;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Attract to Sound ищет настройки шахтёров Enhanced AI рефлексией по неверному пакету (modules вместо module),
 * получает пустой чёрный список — и его «копание к звуку» ломает укреплённые блоки и сундуки.
 * Отдаём те же значения, что у Enhanced AI в нашей сборке.
 */
@Mixin(targets = "com.example.soundattract.integration.enhancedai.EnhancedAICompat", remap = false)
public abstract class SoundAttractEaiCompatMixin {
    @Unique
    private static final TagKey<Block> TLDB_MINER_BLACKLIST = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("enhancedai", "miner_blacklist"));

    @Inject(method = "getBlockBlacklistTag", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tldb$blacklist(CallbackInfoReturnable<TagKey<Block>> cir) {
        cir.setReturnValue(TLDB_MINER_BLACKLIST);
    }

    @Inject(method = "isBlacklistAsWhitelist", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tldb$notWhitelist(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "shouldBlacklistTileEntities", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tldb$protectTileEntities(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}

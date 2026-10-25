package pewdoloco.tldb.mixin;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Существа, убранные из сборки (тег tldb:removed — Phoenix, Bone Stalker, Shadow из Luminous Beasts и их варианты),
 * не попадают в мир никаким путём: естественное появление, яйцо, /summon, гнездо, код мода — всё идёт через addFreshEntity.
 * Уже сохранённые в чанках исчезают на первом тике (MobMinerSensesMixin).
 */
@Mixin(value = ServerLevel.class, remap = false)
public abstract class RemovedEntitiesMixin {
    @Unique
    private static final TagKey<EntityType<?>> TLDB_REMOVED =
            TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("tldb", "removed"));

    @Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true, remap = false)
    private void tldb$blockRemoved(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity.getType().is(TLDB_REMOVED)) cir.setReturnValue(false);
    }
}

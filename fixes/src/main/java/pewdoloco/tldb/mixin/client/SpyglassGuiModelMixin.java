package pewdoloco.tldb.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * В инвентаре, на земле и в рамке игра рисует подзорную трубу (и трезубец) отдельной моделью напрямую — без вариантов
 * custom_model_data. Для подзорной трубы с custom_model_data («Ухо глубин») — варианты учитываем, как в руке.
 */
@Mixin(value = ItemRenderer.class, remap = false)
public abstract class SpyglassGuiModelMixin {
    @WrapOperation(method = "render", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/model/ModelManager;getModel(Lnet/minecraft/client/resources/model/ModelResourceLocation;)Lnet/minecraft/client/resources/model/BakedModel;"))
    private BakedModel tldb$spyglassVariant(ModelManager manager, ModelResourceLocation id, Operation<BakedModel> original,
                                            ItemStack stack, ItemDisplayContext ctx, boolean leftHand, PoseStack pose,
                                            MultiBufferSource buffers, int light, int overlay, BakedModel model) {
        BakedModel m = original.call(manager, id);
        if (!stack.is(Items.SPYGLASS) || stack.get(DataComponents.CUSTOM_MODEL_DATA) == null) return m;
        BakedModel v = m.getOverrides().resolve(m, stack, null, null, 0);
        return v != null ? v : m;
    }
}

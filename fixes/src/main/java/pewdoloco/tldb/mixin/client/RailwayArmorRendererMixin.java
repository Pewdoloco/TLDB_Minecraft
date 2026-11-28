package pewdoloco.tldb.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pewdoloco.tldb.RailwayLocomotive;

@Mixin(value = MinecartRenderer.class, remap = false)
public abstract class RailwayArmorRendererMixin {
    @Shadow @Final private BlockRenderDispatcher blockRenderer;

    @Inject(method = "render(Lnet/minecraft/world/entity/vehicle/AbstractMinecart;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 1))
    private void tldb$renderArmor(AbstractMinecart cart, float yaw, float partialTick, PoseStack pose,
                                  MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (!(cart instanceof RailwayLocomotive engine) || !engine.railwayArmorVisible()) return;
        // Use the cart's rail-aligned pose, including slope and the vanilla wobble.
        var iron = Blocks.IRON_BLOCK.defaultBlockState();
        var bumper = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        tldb$drawPlate(iron, pose, buffers, light, -0.58f, -0.13f, -0.58f, 1.16f, 0.38f, 0.13f);
        tldb$drawPlate(iron, pose, buffers, light, -0.58f, -0.13f,  0.45f, 1.16f, 0.38f, 0.13f);
        tldb$drawPlate(bumper, pose, buffers, light, -0.68f, -0.14f, -0.49f, 0.12f, 0.23f, 0.98f);
        tldb$drawPlate(bumper, pose, buffers, light,  0.56f, -0.14f, -0.49f, 0.12f, 0.23f, 0.98f);
    }

    @Unique
    private void tldb$drawPlate(BlockState block, PoseStack pose, MultiBufferSource buffers, int light,
                                float x, float y, float z, float width, float height, float depth) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale(width, height, depth);
        blockRenderer.renderSingleBlock(block, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}

package dev.anvilcraft.festivals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.anvilcraft.festivals.client.extension.ILoongBoatRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoatRenderer.class)
abstract class AbstractBoatRendererMixin {
    @Inject(
        method = "render(Lnet/minecraft/client/renderer/entity/state/BoatRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V")
    )
    private void renderLoongBoatTransform(
        BoatRenderState renderState,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        CallbackInfo ci
    ) {
        if (this instanceof ILoongBoatRenderer loongBoatRenderer && loongBoatRenderer.chineseFestivals$isLoongBoat()) {
            poseStack.translate(0.0, 1.0, 0.0);
            poseStack.rotateAround(Axis.YP.rotationDegrees(90.0F), 0.0F, 0.0F, 0.0F);
        }
    }
}

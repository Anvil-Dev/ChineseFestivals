package dev.anvilcraft.festivals.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.anvilcraft.festivals.ChineseFestivals;
import dev.anvilcraft.festivals.client.ext.BoatRendererExt;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoatRenderer.class)
abstract class AbstractBoatRendererMixin implements BoatRendererExt {
    @Unique
    private static final Identifier chineseFestivals$LOONG_BOAT_TEXTURE = ChineseFestivals.of("textures/entity/loong_boat.png");

    @Inject(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/BoatRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V")
    )
    private void applyLoongBoatTransform(
        BoatRenderState state,
        PoseStack poseStack,
        SubmitNodeCollector collector,
        CameraRenderState cameraRenderState,
        CallbackInfo ci
    ) {
        if (this.chineseFestivals$isLoongBoatActive()) {
            poseStack.translate(0.0, 1.0, 0.0);
            poseStack.rotateAround(Axis.YP.rotationDegrees(90), 0.0f, 0.0f, 0.0f);
        }
    }

    @WrapOperation(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/BoatRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/Identifier;IIILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"
        )
    )
    private <S> void replaceBoatModel(
        SubmitNodeCollector instance,
        Model<? super S> model,
        S renderState,
        PoseStack poseStack,
        Identifier texture,
        int lightCoords,
        int overlayCoords,
        int outlineColor,
        ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
        Operation<Void> original
    ) {
        if (this.chineseFestivals$isLoongBoatActive()) {
            EntityModel<BoatRenderState> loongModel = this.chineseFestivals$getLoongModel();
            if (loongModel != null) {
                @SuppressWarnings("unchecked")
                Model<? super S> castModel = (Model<? super S>) loongModel;
                original.call(
                    instance,
                    castModel,
                    renderState,
                    poseStack,
                    chineseFestivals$LOONG_BOAT_TEXTURE,
                    lightCoords,
                    overlayCoords,
                    outlineColor,
                    crumblingOverlay
                );
                return;
            }
        }
        original.call(instance, model, renderState, poseStack, texture, lightCoords, overlayCoords, outlineColor, crumblingOverlay);
    }
}

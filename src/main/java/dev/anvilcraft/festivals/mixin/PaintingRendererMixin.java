package dev.anvilcraft.festivals.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.anvilcraft.festivals.ChineseFestivals;
import dev.anvilcraft.festivals.client.renderer.CustomPaintingRenderer;
import dev.anvilcraft.festivals.features.Features;
import dev.anvilcraft.festivals.features.IFeature;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.PaintingRenderer;
import net.minecraft.client.renderer.entity.state.PaintingRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

@Mixin(PaintingRenderer.class)
abstract class PaintingRendererMixin {
    @WrapOperation(
        method = "extractRenderState(Lnet/minecraft/world/entity/decoration/painting/Painting;Lnet/minecraft/client/renderer/entity/state/PaintingRenderState;F)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/decoration/painting/Painting;getVariant()Lnet/minecraft/core/Holder;")
    )
    private Holder<PaintingVariant> modifyVariant(Painting instance, Operation<Holder<PaintingVariant>> original) {
        for (Supplier<IFeature> feature : Features.FEATURES) {
            if (feature.get().isNow()) {
                PaintingVariant variant = feature.get().getPaintingReplace(instance);
                if (variant == null) continue;
                return Holder.direct(variant);
            }
        }
        return original.call(instance);
    }

    @WrapOperation(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/PaintingRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;entitySolidZOffsetForward(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"
        )
    )
    private RenderType modifyRenderType(
        Identifier location,
        Operation<RenderType> original,
        @Local(argsOnly = true) PaintingRenderState renderState
    ) {
        if (renderState.variant != null && ChineseFestivals.MOD_ID.equals(renderState.variant.assetId().getNamespace())) {
            return RenderTypes.entityCutout(location);
        }
        return original.call(location);
    }

    @Shadow
    private void vertex(
        PoseStack.Pose pose,
        VertexConsumer consumer,
        float x,
        float y,
        float u,
        float v,
        float z,
        int normalX,
        int normalY,
        int normalZ,
        int packedLight
    ) {
    }

    @Inject(method = "renderPainting", at = @At("HEAD"), cancellable = true)
    private void rewriteRenderer(
        PoseStack poseStack,
        SubmitNodeCollector nodeCollector,
        RenderType renderType,
        int[] lightCoordsPerBlock,
        int width,
        int height,
        TextureAtlasSprite frontSprite,
        TextureAtlasSprite backSprite,
        CallbackInfo ci
    ) {
        if (!ChineseFestivals.MOD_ID.equals(frontSprite.contents().name().getNamespace())) return;
        nodeCollector.submitCustomGeometry(
            poseStack,
            renderType,
            (pose, consumer) -> CustomPaintingRenderer.render(pose, consumer, lightCoordsPerBlock, width, height, frontSprite, this::vertex)
        );
        ci.cancel();
    }
}

package dev.anvilcraft.festivals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.festivals.ChineseFestivals;
import dev.anvilcraft.festivals.client.ext.BoatRendererExt;
import dev.anvilcraft.festivals.client.model.LoongBoatModel;
import dev.anvilcraft.festivals.features.Features;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.jspecify.annotations.Nullable;

@Mixin(BoatRenderer.class)
abstract class BoatRendererMixin implements BoatRendererExt {
    @Unique
    private static final Identifier chineseFestivals$LOONG_BOAT_TEXTURE = ChineseFestivals.of("textures/entity/loong_boat.png");

    @Unique
    private @Nullable EntityModel<BoatRenderState> chineseFestivals$loongModel;

    @Unique
    private Model.@Nullable Simple chineseFestivals$loongWaterPatch;

    @Unique
    private boolean chineseFestivals$hasChest;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void init(EntityRendererProvider.Context context, ModelLayerLocation modelLayerLocation, CallbackInfo ci) {
        this.chineseFestivals$hasChest = modelLayerLocation.model().getPath().contains("chest");
        if (!this.chineseFestivals$hasChest) {
            this.chineseFestivals$loongModel = new LoongBoatModel(context.bakeLayer(LoongBoatModel.LAYER_LOCATION));
            this.chineseFestivals$loongWaterPatch = new Model.Simple(
                context.bakeLayer(LoongBoatModel.WATER_PATCH_LAYER_LOCATION),
                id -> RenderTypes.waterMask()
            );
        }
    }

    @Override
    public boolean chineseFestivals$isLoongBoatActive() {
        return !this.chineseFestivals$hasChest && this.chineseFestivals$loongModel != null && Features.LOONG_BOAT.get().isNow();
    }

    @Override
    public @Nullable EntityModel<BoatRenderState> chineseFestivals$getLoongModel() {
        return this.chineseFestivals$loongModel;
    }

    @Inject(method = "submitTypeAdditions", at = @At("HEAD"), cancellable = true)
    private void submitLoongWaterPatch(
        BoatRenderState state,
        PoseStack poseStack,
        SubmitNodeCollector collector,
        int lightCoords,
        CallbackInfo ci
    ) {
        if (this.chineseFestivals$isLoongBoatActive()) {
            if (!state.isUnderWater && this.chineseFestivals$loongWaterPatch != null) {
                collector.submitModel(
                    this.chineseFestivals$loongWaterPatch,
                    Unit.INSTANCE,
                    poseStack,
                    chineseFestivals$LOONG_BOAT_TEXTURE,
                    lightCoords,
                    OverlayTexture.NO_OVERLAY,
                    state.outlineColor,
                    null
                );
            }
            ci.cancel();
        }
    }
}

package dev.anvilcraft.festivals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.festivals.ChineseFestivals;
import dev.anvilcraft.festivals.client.extension.ILoongBoatRenderer;
import dev.anvilcraft.festivals.client.model.LoongBoatModel;
import dev.anvilcraft.festivals.features.Features;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoatRenderer.class)
abstract class BoatRendererMixin implements ILoongBoatRenderer {
    @Unique
    private static final Identifier chineseFestivals$TEXTURE = ChineseFestivals.of("textures/entity/loong_boat.png");
    @Unique
    private EntityModel<BoatRenderState> chineseFestivals$loongModel;
    @Unique
    private Model.Simple chineseFestivals$loongWaterPatch;
    @Unique
    private boolean chineseFestivals$isChestBoat = false;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void init(EntityRendererProvider.@NotNull Context context, ModelLayerLocation modelLayer, CallbackInfo ci) {
        this.chineseFestivals$isChestBoat = modelLayer.model().getPath().contains("chest_boat");
        this.chineseFestivals$loongModel = new LoongBoatModel(context.bakeLayer(LoongBoatModel.LAYER_LOCATION));
        this.chineseFestivals$loongWaterPatch = new Model.Simple(
            context.bakeLayer(LoongBoatModel.WATER_PATCH_LAYER_LOCATION),
            loc -> RenderTypes.waterMask()
        );
    }

    @Override
    public boolean chineseFestivals$isLoongBoat() {
        return !this.chineseFestivals$isChestBoat && Features.LOONG_BOAT.get().isNow();
    }

    @Inject(method = "model", at = @At("HEAD"), cancellable = true)
    private void getLoongModel(CallbackInfoReturnable<EntityModel<BoatRenderState>> cir) {
        if (this.chineseFestivals$isLoongBoat()) {
            cir.setReturnValue(this.chineseFestivals$loongModel);
        }
    }

    @Inject(method = "renderType", at = @At("HEAD"), cancellable = true)
    private void getLoongRenderType(CallbackInfoReturnable<RenderType> cir) {
        if (this.chineseFestivals$isLoongBoat()) {
            cir.setReturnValue(this.chineseFestivals$loongModel.renderType(chineseFestivals$TEXTURE));
        }
    }

    @Inject(method = "submitTypeAdditions", at = @At("HEAD"), cancellable = true)
    private void submitLoongWaterPatch(
        BoatRenderState renderState,
        PoseStack poseStack,
        SubmitNodeCollector nodeCollector,
        int lightCoords,
        CallbackInfo ci
    ) {
        if (this.chineseFestivals$isLoongBoat()) {
            if (!renderState.isUnderWater) {
                nodeCollector.submitModel(
                    this.chineseFestivals$loongWaterPatch,
                    Unit.INSTANCE,
                    poseStack,
                    this.chineseFestivals$loongWaterPatch.renderType(chineseFestivals$TEXTURE),
                    lightCoords,
                    OverlayTexture.NO_OVERLAY,
                    renderState.outlineColor,
                    null
                );
            }
            ci.cancel();
        }
    }
}

package dev.anvilcraft.festivals.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.festivals.client.ext.ItemFrameRenderStateExt;
import dev.anvilcraft.festivals.client.ext.ItemModelResolverExt;
import dev.anvilcraft.festivals.features.Features;
import dev.anvilcraft.festivals.features.IFeature;
import dev.anvilcraft.festivals.features.impl.ThreeDFood;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Mixin(ItemFrameRenderer.class)
abstract class ItemFrameRenderMixin<T extends ItemFrame> {
    @Shadow
    @Final
    private ItemModelResolver itemModelResolver;

    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/decoration/ItemFrame;Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;F)V",
        at = @At("TAIL")
    )
    private void extractFestivalPlateAndFood(T entity, ItemFrameRenderState state, float partialTick, CallbackInfo ci) {
        ItemFrameRenderStateExt ext = (ItemFrameRenderStateExt) state;
        ext.chineseFestivals$setCustomPlate(false);
        ItemStack itemStack = entity.getItem();

        if (Features.PLATES.get().isNow() && entity.getXRot() == -90.0F && !itemStack.isEmpty()) {
            // 3D food model override on floor plates
            for (Supplier<IFeature> featureSupplier : Features.FEATURES) {
                IFeature feature = featureSupplier.get();
                if (!feature.isNow()) continue;
                Map<Item, Supplier<Identifier>> foodReplace = feature.get3DFoodReplace();
                for (Map.Entry<Item, Supplier<Identifier>> entry : foodReplace.entrySet()) {
                    if (!itemStack.is(entry.getKey())) continue;
                    Supplier<Identifier> value = entry.getValue();
                    if (value == null) continue;
                    Identifier modelId = value.get();
                    if (modelId != null) {
                        ((ItemModelResolverExt) this.itemModelResolver).chineseFestivals$updateWithModel(
                            state.item,
                            itemStack,
                            modelId,
                            ItemDisplayContext.FIXED,
                            entity
                        );
                        break;
                    }
                }
            }

            // Hide plate frame if item already has its own plate
            if (itemStack.is(ThreeDFood.HAS_PLATE)) {
                state.frameModel.clear();
                return;
            }
        }

        // Replace frame model with custom plate model if active
        if (!state.isInvisible) {
            for (Supplier<IFeature> featureSupplier : Features.FEATURES) {
                IFeature feature = featureSupplier.get();
                if (!feature.isNow()) continue;
                Identifier resourceLocation = feature.getItemFrameReplace(entity, itemStack);
                if (resourceLocation == null) continue;
                StandaloneModelKey<BlockStateModel> modelKey = IFeature.BLOCK_MODEL_REGISTER.get(resourceLocation);
                if (modelKey == null) continue;
                BlockStateModel model = Minecraft.getInstance().getModelManager().getStandaloneModel(modelKey);
                if (model != null) {
                    state.frameModel.clear();
                    List<BlockStateModelPart> parts = state.frameModel.setupModel(new Matrix4f(), false);
                    model.collectParts(state.frameModel.scratchRandomSource(42L), parts);
                    ext.chineseFestivals$setCustomPlate(true);
                    return;
                }
            }
        }
    }

    @WrapOperation(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/BlockModelRenderState;submitWithZOffset(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
        )
    )
    private void frameToCutout(
        BlockModelRenderState frameModel,
        PoseStack poseStack,
        SubmitNodeCollector collector,
        int lightCoords,
        int overlayCoords,
        int outlineColor,
        Operation<Void> original,
        @Local(argsOnly = true) ItemFrameRenderState state
    ) {
        if (((ItemFrameRenderStateExt) state).chineseFestivals$isCustomPlate()) {
            frameModel.submit(poseStack, collector, lightCoords, overlayCoords, outlineColor);
        } else {
            original.call(frameModel, poseStack, collector, lightCoords, overlayCoords, outlineColor);
        }
    }
}

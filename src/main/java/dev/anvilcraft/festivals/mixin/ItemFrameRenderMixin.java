package dev.anvilcraft.festivals.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.anvilcraft.festivals.client.extension.IItemFrameRenderStateExtension;
import dev.anvilcraft.festivals.features.Features;
import dev.anvilcraft.festivals.features.IFeature;
import dev.anvilcraft.festivals.features.impl.ThreeDFood;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.function.Supplier;

@Mixin(ItemFrameRenderer.class)
abstract class ItemFrameRenderMixin<T extends ItemFrame> {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/decoration/ItemFrame;Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;F)V",
        at = @At("TAIL")
    )
    private void extractFestivalState(T itemFrame, ItemFrameRenderState state, float partialTick, CallbackInfo ci) {
        ItemStack itemStack = itemFrame.getItem();
        StandaloneModelKey<BlockStateModel> frameModel = null;
        for (Supplier<IFeature> featureSupplier : Features.FEATURES) {
            IFeature feature = featureSupplier.get();
            if (feature.isNow()) {
                Identifier resourceLocation = feature.getItemFrameReplace(itemFrame, itemStack);
                StandaloneModelKey<BlockStateModel> replace = IFeature.BLOCK_MODEL_REGISTER.get(resourceLocation);
                if (replace != null) {
                    frameModel = replace;
                }
            }
        }
        ((IItemFrameRenderStateExtension) state).chineseFestivals$setFrameModel(frameModel);
        if (Features.PLATES.get().isNow() && itemFrame.getXRot() == -90.0F && itemStack.is(ThreeDFood.HAS_PLATE)) {
            state.isInvisible = true;
        }
    }

    @WrapOperation(
        method = "extractRenderState(Lnet/minecraft/world/entity/decoration/ItemFrame;Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;F)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemModelResolver;updateForNonLiving(Lnet/minecraft/client/renderer/item/ItemStackRenderState;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/world/entity/Entity;)V"
        )
    )
    private void extract3DFood(
        ItemModelResolver instance,
        ItemStackRenderState renderState,
        ItemStack itemStack,
        ItemDisplayContext displayContext,
        Entity entity,
        Operation<Void> original,
        @Local(argsOnly = true) T itemFrame
    ) {
        if (!Features.PLATES.get().isNow() || itemFrame.getXRot() != -90.0F || itemStack.isEmpty()) {
            original.call(instance, renderState, itemStack, displayContext, entity);
            return;
        }
        for (Supplier<IFeature> featureSupplier : Features.FEATURES) {
            IFeature feature = featureSupplier.get();
            if (!feature.isNow()) continue;
            Map<Item, Supplier<Identifier>> foodReplace = feature.get3DFoodReplace();
            for (Map.Entry<Item, Supplier<Identifier>> entry : foodReplace.entrySet()) {
                if (!itemStack.is(entry.getKey())) continue;
                Supplier<Identifier> value = entry.getValue();
                if (value == null) continue;
                Identifier resourceLocation = value.get();
                Identifier modelLocation = IFeature.ITEM_MODEL_REGISTER.get(resourceLocation);
                if (modelLocation != null) {
                    ItemStack displayStack = itemStack.copy();
                    displayStack.set(DataComponents.ITEM_MODEL, modelLocation);
                    original.call(instance, renderState, displayStack, ItemDisplayContext.FIXED, entity);
                    return;
                }
            }
        }
        original.call(instance, renderState, itemStack, displayContext, entity);
    }

    @WrapOperation(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;entitySolidZOffsetForward(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"
        )
    )
    private RenderType frameToCutout(
        Identifier location,
        Operation<RenderType> original,
        @Local(argsOnly = true) ItemFrameRenderState state
    ) {
        if (((IItemFrameRenderStateExtension) state).chineseFestivals$getFrameModel() != null) {
            return Sheets.cutoutBlockSheet();
        }
        return original.call(location);
    }

    @WrapOperation(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/BlockRenderDispatcher;getBlockModel(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/block/model/BlockStateModel;"
        )
    )
    private BlockStateModel replaceFrameModel(
        BlockRenderDispatcher instance,
        BlockState blockState,
        Operation<BlockStateModel> original,
        @Local(argsOnly = true) ItemFrameRenderState state
    ) {
        StandaloneModelKey<BlockStateModel> customModel = ((IItemFrameRenderStateExtension) state).chineseFestivals$getFrameModel();
        if (customModel != null) {
            BlockStateModel model = instance.getBlockModelShaper().getModelManager().getStandaloneModel(customModel);
            if (model != null) {
                return model;
            }
        }
        return original.call(instance, blockState);
    }
}

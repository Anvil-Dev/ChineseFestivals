package dev.anvilcraft.festivals.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.anvilcraft.festivals.client.ext.ItemModelResolverExt;
import dev.anvilcraft.festivals.features.Features;
import dev.anvilcraft.festivals.features.IFeature;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Supplier;

@Mixin(ItemModelResolver.class)
public abstract class ItemModelResolverMixin implements ItemModelResolverExt {
    @Unique
    private static final ThreadLocal<@Nullable Identifier> chineseFestivals$overrideModel = new ThreadLocal<>();

    @Shadow
    public abstract void updateForNonLiving(
        ItemStackRenderState renderState,
        ItemStack stack,
        ItemDisplayContext displayContext,
        Entity entity
    );

    @WrapOperation(
        method = "appendItemLayers",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"
        )
    )
    private Object replaceItemModel(ItemStack stack, DataComponentType<?> type, Operation<Object> original) {
        if (type == DataComponents.ITEM_MODEL) {
            Identifier override = chineseFestivals$overrideModel.get();
            if (override != null) {
                return override;
            }
            for (Supplier<IFeature> featureSupplier : Features.FEATURES) {
                IFeature feature = featureSupplier.get();
                if (feature.isNow()) {
                    Supplier<Identifier> locationSupplier = feature.getItemReplace().get(stack.getItem());
                    if (locationSupplier != null) {
                        Identifier location = locationSupplier.get();
                        if (location != null) {
                            return location;
                        }
                    }
                }
            }
        }
        return original.call(stack, type);
    }

    @Override
    public void chineseFestivals$updateWithModel(
        ItemStackRenderState renderState,
        ItemStack stack,
        Identifier modelId,
        ItemDisplayContext displayContext,
        Entity entity
    ) {
        Identifier prev = chineseFestivals$overrideModel.get();
        chineseFestivals$overrideModel.set(modelId);
        try {
            this.updateForNonLiving(renderState, stack, displayContext, entity);
        } finally {
            if (prev == null) {
                chineseFestivals$overrideModel.remove();
            } else {
                chineseFestivals$overrideModel.set(prev);
            }
        }
    }
}

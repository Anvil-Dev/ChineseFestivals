package dev.anvilcraft.festivals.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.anvilcraft.festivals.ChineseFestivals;
import dev.anvilcraft.festivals.features.Features;
import dev.anvilcraft.festivals.features.IFeature;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Function;
import java.util.function.Supplier;

@Mixin(ItemModelResolver.class)
public abstract class ItemModelResolverMixin {
    @WrapOperation(
        method = "appendItemLayers",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;"
        )
    )
    private Object replaceItemModel(
        Function<ResourceLocation, ItemModel> instance,
        Object originalLocation,
        Operation<Object> original,
        @Local(argsOnly = true) ItemStack stack
    ) {
        if (originalLocation instanceof ResourceLocation rl && ChineseFestivals.MOD_ID.equals(rl.getNamespace())) {
            return original.call(instance, originalLocation);
        }
        for (Supplier<IFeature> featureSupplier : Features.FEATURES) {
            IFeature feature = featureSupplier.get();
            if (feature.isNow()) {
                Supplier<ResourceLocation> locationSupplier = feature.getItemReplace().get(stack.getItem());
                if (locationSupplier != null) {
                    ResourceLocation location = locationSupplier.get();
                    ResourceLocation modelLocation = IFeature.ITEM_MODEL_REGISTER.get(location);
                    if (modelLocation != null) {
                        return original.call(instance, modelLocation);
                    }
                }
            }
        }
        return original.call(instance, originalLocation);
    }
}

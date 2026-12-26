package dev.anvilcraft.festivals.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.anvilcraft.festivals.ChineseFestivals;
import dev.anvilcraft.festivals.features.Features;
import dev.anvilcraft.festivals.features.IFeature;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Supplier;
import javax.annotation.Nullable;

@Mixin(ItemModelResolver.class)
public abstract class ItemModelResolverMixin {
    @ModifyVariable(method = "appendItemLayers", at = @At("STORE"))
    private @Nullable ResourceLocation replaceItemModel(
        @Nullable ResourceLocation originalLocation,
        @Local(argsOnly = true) ItemStack stack
    ) {
        if (originalLocation == null || ChineseFestivals.MOD_ID.equals(originalLocation.getNamespace())) {
            return originalLocation;
        }
        for (Supplier<IFeature> featureSupplier : Features.FEATURES) {
            IFeature feature = featureSupplier.get();
            if (feature.isNow()) {
                Supplier<ResourceLocation> locationSupplier = feature.getItemReplace().get(stack.getItem());
                if (locationSupplier != null) {
                    ResourceLocation location = locationSupplier.get();
                    ResourceLocation modelLocation = IFeature.ITEM_MODEL_REGISTER.get(location);
                    if (modelLocation != null) {
                        return modelLocation;
                    }
                }
            }
        }
        return originalLocation;
    }
}

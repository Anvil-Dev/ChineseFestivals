package dev.anvilcraft.festivals.mixin;

import dev.anvilcraft.festivals.features.Features;
import dev.anvilcraft.festivals.features.IFeature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@Mixin(BlockStateModelSet.class)
public abstract class BlockStateModelSetMixin {
    @Inject(method = "get", at = @At("RETURN"), cancellable = true)
    private void getBlockModel(BlockState blockState, CallbackInfoReturnable<BlockStateModel> cir) {
        for (Supplier<IFeature> featureSupplier : Features.FEATURES) {
            IFeature feature = featureSupplier.get();
            if (feature.isNow()) {
                Identifier resourceLocation = feature.getBlockReplace(blockState);
                if (resourceLocation == null) continue;
                StandaloneModelKey<BlockStateModel> modelKey = IFeature.BLOCK_MODEL_REGISTER.get(resourceLocation);
                if (modelKey == null) continue;
                BlockStateModel model = Minecraft.getInstance().getModelManager().getStandaloneModel(modelKey);
                if (model != null) {
                    cir.setReturnValue(model);
                    return;
                }
            }
        }
    }
}

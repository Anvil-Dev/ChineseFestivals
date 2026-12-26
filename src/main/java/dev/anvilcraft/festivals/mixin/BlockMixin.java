package dev.anvilcraft.festivals.mixin;

import dev.anvilcraft.festivals.features.Features;
import dev.anvilcraft.festivals.features.IFeature;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@Mixin(BlockBehaviour.class)
abstract class BlockMixin {
    @Inject(method = "getDescriptionId", at = @At("HEAD"), cancellable = true)
    private void modifyTranslate(CallbackInfoReturnable<String> cir) {
        if (!((Object) this instanceof Block block)) return;
        for (Supplier<IFeature> feature : Features.FEATURES) {
            if (feature.get().isNow()) {
                String translate = feature.get().getBlockTranslateReplace(block);
                if (translate == null) continue;
                cir.setReturnValue(translate);
                return;
            }
        }
    }
}

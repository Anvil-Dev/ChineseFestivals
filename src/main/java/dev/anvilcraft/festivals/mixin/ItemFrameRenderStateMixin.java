package dev.anvilcraft.festivals.mixin;

import dev.anvilcraft.festivals.client.extension.IItemFrameRenderStateExtension;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import org.jspecify.annotations.Nullable;

@Mixin(ItemFrameRenderState.class)
public abstract class ItemFrameRenderStateMixin implements IItemFrameRenderStateExtension {
    @Unique
    private @Nullable StandaloneModelKey<BlockStateModel> chineseFestivals$frameModel = null;

    @Override
    public @Nullable StandaloneModelKey<BlockStateModel> chineseFestivals$getFrameModel() {
        return this.chineseFestivals$frameModel;
    }

    @Override
    public void chineseFestivals$setFrameModel(@Nullable StandaloneModelKey<BlockStateModel> frameModel) {
        this.chineseFestivals$frameModel = frameModel;
    }
}

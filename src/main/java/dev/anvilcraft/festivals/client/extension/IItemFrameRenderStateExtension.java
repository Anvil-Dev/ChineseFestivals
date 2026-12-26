package dev.anvilcraft.festivals.client.extension;

import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

import javax.annotation.Nullable;

public interface IItemFrameRenderStateExtension {
    @Nullable
    StandaloneModelKey<BlockStateModel> chineseFestivals$getFrameModel();

    void chineseFestivals$setFrameModel(@Nullable StandaloneModelKey<BlockStateModel> frameModel);
}

package dev.anvilcraft.festivals.client.extension;

import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

public interface IItemFrameRenderStateExtension {
    @Nullable
    ResourceLocation chineseFestivals$getFrameModel();

    void chineseFestivals$setFrameModel(@Nullable ResourceLocation frameModel);
}

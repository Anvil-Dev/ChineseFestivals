package dev.anvilcraft.festivals.mixin;

import dev.anvilcraft.festivals.client.extension.IItemFrameRenderStateExtension;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import javax.annotation.Nullable;

@Mixin(ItemFrameRenderState.class)
public abstract class ItemFrameRenderStateMixin implements IItemFrameRenderStateExtension {
    @Unique
    private @Nullable ResourceLocation chineseFestivals$frameModel = null;

    @Override
    public @Nullable ResourceLocation chineseFestivals$getFrameModel() {
        return this.chineseFestivals$frameModel;
    }

    @Override
    public void chineseFestivals$setFrameModel(@Nullable ResourceLocation frameModel) {
        this.chineseFestivals$frameModel = frameModel;
    }
}

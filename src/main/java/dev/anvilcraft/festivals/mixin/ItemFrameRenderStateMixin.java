package dev.anvilcraft.festivals.mixin;

import dev.anvilcraft.festivals.client.ext.ItemFrameRenderStateExt;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemFrameRenderState.class)
public abstract class ItemFrameRenderStateMixin implements ItemFrameRenderStateExt {
    @Unique
    private boolean chineseFestivals$isCustomPlate;

    @Override
    public boolean chineseFestivals$isCustomPlate() {
        return this.chineseFestivals$isCustomPlate;
    }

    @Override
    public void chineseFestivals$setCustomPlate(boolean customPlate) {
        this.chineseFestivals$isCustomPlate = customPlate;
    }
}

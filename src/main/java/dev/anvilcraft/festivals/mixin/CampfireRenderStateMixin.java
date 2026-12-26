package dev.anvilcraft.festivals.mixin;

import dev.anvilcraft.festivals.client.ext.CampfireRenderStateExt;
import net.minecraft.client.renderer.blockentity.state.CampfireRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(CampfireRenderState.class)
public abstract class CampfireRenderStateMixin implements CampfireRenderStateExt {
    @Unique
    private long chineseFestivals$gameTime;

    @Unique
    private float chineseFestivals$partialTick;

    @Unique
    private boolean chineseFestivals$lit;

    @Override
    public long chineseFestivals$getGameTime() {
        return this.chineseFestivals$gameTime;
    }

    @Override
    public void chineseFestivals$setGameTime(long gameTime) {
        this.chineseFestivals$gameTime = gameTime;
    }

    @Override
    public float chineseFestivals$getPartialTick() {
        return this.chineseFestivals$partialTick;
    }

    @Override
    public void chineseFestivals$setPartialTick(float partialTick) {
        this.chineseFestivals$partialTick = partialTick;
    }

    @Override
    public boolean chineseFestivals$isLit() {
        return this.chineseFestivals$lit;
    }

    @Override
    public void chineseFestivals$setLit(boolean lit) {
        this.chineseFestivals$lit = lit;
    }
}

package dev.anvilcraft.festivals.mixin;

import dev.anvilcraft.festivals.client.extension.ICampfireRenderStateExtension;
import net.minecraft.client.renderer.blockentity.state.CampfireRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(CampfireRenderState.class)
public abstract class CampfireRenderStateMixin implements ICampfireRenderStateExtension {
    @Unique
    private boolean chineseFestivals$isLit = false;
    @Unique
    private long chineseFestivals$gameTime = 0L;
    @Unique
    private float chineseFestivals$partialTick = 0.0F;
    @Unique
    private long chineseFestivals$posLong = 0L;

    @Override
    public boolean chineseFestivals$isLit() {
        return this.chineseFestivals$isLit;
    }

    @Override
    public void chineseFestivals$setLit(boolean lit) {
        this.chineseFestivals$isLit = lit;
    }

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
    public long chineseFestivals$getPosLong() {
        return this.chineseFestivals$posLong;
    }

    @Override
    public void chineseFestivals$setPosLong(long posLong) {
        this.chineseFestivals$posLong = posLong;
    }
}

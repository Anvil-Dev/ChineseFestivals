package dev.anvilcraft.festivals.client.extension;

public interface ICampfireRenderStateExtension {
    boolean chineseFestivals$isLit();

    void chineseFestivals$setLit(boolean lit);

    long chineseFestivals$getGameTime();

    void chineseFestivals$setGameTime(long gameTime);

    float chineseFestivals$getPartialTick();

    void chineseFestivals$setPartialTick(float partialTick);

    long chineseFestivals$getPosLong();

    void chineseFestivals$setPosLong(long posLong);
}

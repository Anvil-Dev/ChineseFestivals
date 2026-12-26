package dev.anvilcraft.festivals.client.ext;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import org.jspecify.annotations.Nullable;

public interface BoatRendererExt {
    default boolean chineseFestivals$isLoongBoatActive() {
        return false;
    }

    default @Nullable EntityModel<BoatRenderState> chineseFestivals$getLoongModel() {
        return null;
    }
}

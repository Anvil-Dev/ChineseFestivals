package dev.anvilcraft.festivals.client.ext;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public interface ItemModelResolverExt {
    void chineseFestivals$updateWithModel(
        ItemStackRenderState renderState,
        ItemStack stack,
        Identifier modelId,
        ItemDisplayContext displayContext,
        Entity entity
    );
}

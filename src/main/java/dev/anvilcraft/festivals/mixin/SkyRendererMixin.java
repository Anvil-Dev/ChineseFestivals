package dev.anvilcraft.festivals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.anvilcraft.festivals.ChineseFestivals;
import dev.anvilcraft.festivals.festivals.Festivals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
    @Unique
    private static final ResourceLocation chineseFestivals$MOON_LOCATION = ChineseFestivals.of("textures/environment/moon_phases.png");

    @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
    private void renderCustomMoon(
        int phase,
        float alpha,
        MultiBufferSource bufferSource,
        PoseStack poseStack,
        CallbackInfo ci
    ) {
        if (!Festivals.MOON_FESTIVAL.isNow()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        int dayTime = (int) (minecraft.level.getDayTime() % 24000);
        int col = phase % 4;
        int row = phase / 4 % 2;
        float x1 = (float) col / 4.0F;
        float y1 = (float) row / 2.0F;
        float x2 = (float) (col + 1) / 4.0F;
        float y2 = (float) (row + 1) / 2.0F;
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.celestial(chineseFestivals$MOON_LOCATION));
        int color = ARGB.white(alpha);
        Matrix4f matrix4f = poseStack.last().pose();
        float l = 25.0F;
        if (dayTime <= 18000) {
            vertexConsumer.addVertex(matrix4f, -l, -100.0F, l).setUv(x2, y2).setColor(color);
            vertexConsumer.addVertex(matrix4f, l, -100.0F, l).setUv(x1, y2).setColor(color);
            vertexConsumer.addVertex(matrix4f, l, -100.0F, -l).setUv(x1, y1).setColor(color);
            vertexConsumer.addVertex(matrix4f, -l, -100.0F, -l).setUv(x2, y1).setColor(color);
        } else {
            vertexConsumer.addVertex(matrix4f, l, -100.0F, -l).setUv(x2, y2).setColor(color);
            vertexConsumer.addVertex(matrix4f, -l, -100.0F, -l).setUv(x1, y2).setColor(color);
            vertexConsumer.addVertex(matrix4f, -l, -100.0F, l).setUv(x1, y1).setColor(color);
            vertexConsumer.addVertex(matrix4f, l, -100.0F, l).setUv(x2, y1).setColor(color);
        }
        ci.cancel();
    }
}

package dev.anvilcraft.festivals.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.anvilcraft.festivals.commands.DebugCommands;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class CustomPaintingRenderer {
    public static void render(
        PoseStack poseStack,
        SubmitNodeCollector collector,
        RenderType renderType,
        int[] lightCoordsPerBlock,
        int width,
        int height,
        TextureAtlasSprite frontSprite
    ) {
        collector.submitCustomGeometry(poseStack, renderType, (pose, vertexConsumer) -> {
            float offsetX = (float) (-width) / 2.0F;
            float offsetY = (float) (-height) / 2.0F;
            float z = -0.03125F + DebugCommands.test;
            double dU = 1.0 / (double) width;
            double dV = 1.0 / (double) height;

            for (int x = 0; x < width; ++x) {
                for (int y = 0; y < height; ++y) {
                    float x1 = offsetX + (float) (x + 1);
                    float x0 = offsetX + (float) x;
                    float y1 = offsetY + (float) (y + 1);
                    float y0 = offsetY + (float) y;
                    int light = lightCoordsPerBlock[x + y * width];
                    float u0 = frontSprite.getU((float) (dU * (double) (width - x)));
                    float u1 = frontSprite.getU((float) (dU * (double) (width - (x + 1))));
                    float v0 = frontSprite.getV((float) (dV * (double) (height - y)));
                    float v1 = frontSprite.getV((float) (dV * (double) (height - (y + 1))));
                    vertex(pose, vertexConsumer, x1, y0, u1, v0, z, 0, 0, -1, light);
                    vertex(pose, vertexConsumer, x0, y0, u0, v0, z, 0, 0, -1, light);
                    vertex(pose, vertexConsumer, x0, y1, u0, v1, z, 0, 0, -1, light);
                    vertex(pose, vertexConsumer, x1, y1, u1, v1, z, 0, 0, -1, light);
                }
            }
        });
    }

    private static void vertex(
        PoseStack.Pose pose,
        VertexConsumer consumer,
        float x,
        float y,
        float u,
        float v,
        float z,
        int normalX,
        int normalY,
        int normalZ,
        int packedLight
    ) {
        consumer.addVertex(pose, x, y, z)
            .setColor(-1)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(packedLight)
            .setNormal(pose, normalX, normalY, normalZ);
    }
}

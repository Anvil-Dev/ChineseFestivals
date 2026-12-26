package dev.anvilcraft.festivals.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.anvilcraft.festivals.commands.DebugCommands;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class CustomPaintingRenderer {
    public static void render(
        PoseStack poseStack,
        VertexConsumer vertexConsumer,
        int[] lightCoords,
        int width,
        int height,
        TextureAtlasSprite frontSprite,
        Vertex vertex
    ) {
        PoseStack.Pose pose = poseStack.last();
        float f = (float) (-width) / 2.0F;
        float g = (float) (-height) / 2.0F;
        double d = 1.0 / (double) width;
        double e = 1.0 / (double) height;

        for (int x = 0; x < width; ++x) {
            for (int y = 0; y < height; ++y) {
                float x1 = f + (float) (x + 1);
                float x0 = f + (float) x;
                float y1 = g + (float) (y + 1);
                float y0 = g + (float) y;
                int light = lightCoords[x + y * width];
                float u0 = frontSprite.getU((float) (d * (double) (width - x)));
                float u1 = frontSprite.getU((float) (d * (double) (width - (x + 1))));
                float v0 = frontSprite.getV((float) (e * (double) (height - y)));
                float v1 = frontSprite.getV((float) (e * (double) (height - (y + 1))));
                vertex.run(pose, vertexConsumer, x1, y0, u1, v0, DebugCommands.test, 0, 0, -1, light);
                vertex.run(pose, vertexConsumer, x0, y0, u0, v0, DebugCommands.test, 0, 0, -1, light);
                vertex.run(pose, vertexConsumer, x0, y1, u0, v1, DebugCommands.test, 0, 0, -1, light);
                vertex.run(pose, vertexConsumer, x1, y1, u1, v1, DebugCommands.test, 0, 0, -1, light);
            }
        }
    }

    @FunctionalInterface
    public interface Vertex {
        void run(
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
        );
    }
}

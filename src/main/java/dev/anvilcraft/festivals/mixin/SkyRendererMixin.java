package dev.anvilcraft.festivals.mixin;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.anvilcraft.festivals.ChineseFestivals;
import dev.anvilcraft.festivals.festivals.Festivals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.AtlasManager;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.MoonPhase;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.OptionalDouble;
import java.util.OptionalInt;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
    @Unique
    private static final Identifier chineseFestivals$MOON_LOCATION = ChineseFestivals.of("textures/environment/moon_phases.png");

    @Shadow
    @Final
    private RenderSystem.AutoStorageIndexBuffer quadIndices;

    @Unique
    private AbstractTexture chineseFestivals$moonTexture;
    @Unique
    private GpuBuffer chineseFestivals$moonBuffer;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void initCustomMoon(TextureManager textureManager, AtlasManager atlasManager, CallbackInfo ci) {
        this.chineseFestivals$moonTexture = textureManager.getTexture(chineseFestivals$MOON_LOCATION);
        this.chineseFestivals$moonBuffer = chineseFestivals$buildCustomMoonPhases();
    }

    @Unique
    private static GpuBuffer chineseFestivals$buildCustomMoonPhases() {
        VertexFormat vertexFormat = DefaultVertexFormat.POSITION_TEX;
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(16 * 4 * vertexFormat.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, vertexFormat);
            // Phases 0..7: normal orientation (dayTime <= 18000)
            for (int phase = 0; phase < 8; phase++) {
                int col = phase % 4;
                int row = phase / 4 % 2;
                float u0 = (float) col / 4.0F;
                float v0 = (float) row / 2.0F;
                float u1 = (float) (col + 1) / 4.0F;
                float v1 = (float) (row + 1) / 2.0F;
                bufferBuilder.addVertex(-1.0F, 0.0F, -1.0F).setUv(u1, v1);
                bufferBuilder.addVertex(1.0F, 0.0F, -1.0F).setUv(u0, v1);
                bufferBuilder.addVertex(1.0F, 0.0F, 1.0F).setUv(u0, v0);
                bufferBuilder.addVertex(-1.0F, 0.0F, 1.0F).setUv(u1, v0);
            }
            // Phases 8..15: rotated 180 degrees (dayTime > 18000)
            for (int phase = 0; phase < 8; phase++) {
                int col = phase % 4;
                int row = phase / 4 % 2;
                float u0 = (float) col / 4.0F;
                float v0 = (float) row / 2.0F;
                float u1 = (float) (col + 1) / 4.0F;
                float v1 = (float) (row + 1) / 2.0F;
                bufferBuilder.addVertex(1.0F, 0.0F, 1.0F).setUv(u1, v1);
                bufferBuilder.addVertex(-1.0F, 0.0F, 1.0F).setUv(u0, v1);
                bufferBuilder.addVertex(-1.0F, 0.0F, -1.0F).setUv(u0, v0);
                bufferBuilder.addVertex(1.0F, 0.0F, -1.0F).setUv(u1, v0);
            }
            try (MeshData meshData = bufferBuilder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(() -> "ChineseFestivals custom moon phases", 32, meshData.vertexBuffer());
            }
        }
    }

    @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
    private void renderCustomMoon(MoonPhase moonPhase, float rainBrightness, PoseStack poseStack, CallbackInfo ci) {
        if (!Festivals.MOON_FESTIVAL.isNow()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        int dayTime = (int) (minecraft.level.getDayTime() % 24000);
        int baseVertex = (moonPhase.index() + (dayTime > 18000 ? 8 : 0)) * 4;
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.mul(poseStack.last().pose());
        matrix4fStack.translate(0.0F, 100.0F, 0.0F);
        matrix4fStack.scale(25.0F, 1.0F, 25.0F);
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms()
            .writeTransform(matrix4fStack, new Vector4f(1.0F, 1.0F, 1.0F, rainBrightness), new Vector3f(), new Matrix4f());
        GpuTextureView colorTextureView = minecraft.getMainRenderTarget().getColorTextureView();
        GpuTextureView depthTextureView = minecraft.getMainRenderTarget().getDepthTextureView();
        GpuBuffer indexBuffer = this.quadIndices.getBuffer(6);

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "ChineseFestivals custom sky moon", colorTextureView, OptionalInt.empty(), depthTextureView, OptionalDouble.empty())) {
            renderPass.setPipeline(RenderPipelines.CELESTIAL);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", dynamicTransforms);
            renderPass.bindTexture("Sampler0", this.chineseFestivals$moonTexture.getTextureView(), this.chineseFestivals$moonTexture.getSampler());
            renderPass.setVertexBuffer(0, this.chineseFestivals$moonBuffer);
            renderPass.setIndexBuffer(indexBuffer, this.quadIndices.type());
            renderPass.drawIndexed(baseVertex, 0, 6, 1);
        }

        matrix4fStack.popMatrix();
        ci.cancel();
    }

    @Inject(method = "close", at = @At("TAIL"))
    private void closeCustomMoon(CallbackInfo ci) {
        if (this.chineseFestivals$moonBuffer != null) {
            this.chineseFestivals$moonBuffer.close();
        }
    }
}

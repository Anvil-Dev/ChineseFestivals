package dev.anvilcraft.festivals.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import dev.anvilcraft.festivals.ChineseFestivals;
import dev.anvilcraft.festivals.festivals.Festivals;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.MoonPhase;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
    @Unique
    private static final Identifier chineseFestivals$MOON_LOCATION = ChineseFestivals.of("textures/environment/moon_phases.png");

    @Shadow
    @Final
    private RenderSystem.AutoStorageIndexBuffer quadIndices;

    @Shadow
    protected abstract TextureHandle getTexture(TextureManager textureManager, Identifier location);

    @Shadow
    protected abstract Matrix4f applyCelestialBodyTransform(PoseStack poseStack, float height, float size);

    @Unique
    private TextureHandle chineseFestivals$moonTexture;

    @Unique
    private GpuBuffer chineseFestivals$moonBuffer;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void initCustomMoon(TextureManager textureManager, AtlasManager atlasManager, CallbackInfo ci) {
        this.chineseFestivals$moonTexture = this.getTexture(textureManager, chineseFestivals$MOON_LOCATION);
        this.chineseFestivals$moonBuffer = chineseFestivals$buildCustomMoonPhases();
    }

    @Unique
    private static GpuBuffer chineseFestivals$buildCustomMoonPhases() {
        MoonPhase[] phases = MoonPhase.values();
        VertexFormat format = DefaultVertexFormat.POSITION_TEX;
        try (ByteBufferBuilder byteBuffer = ByteBufferBuilder.exactlySized(phases.length * 4 * format.getVertexSize())) {
            BufferBuilder builder = new BufferBuilder(byteBuffer, PrimitiveTopology.QUADS, format);
            for (MoonPhase phase : phases) {
                int idx = phase.index();
                int col = idx % 4;
                int row = (idx / 4) % 2;
                float u0 = (float) col / 4.0F;
                float u1 = (float) (col + 1) / 4.0F;
                float v0 = (float) row / 2.0F;
                float v1 = (float) (row + 1) / 2.0F;
                builder.addVertex(-1.0F, 0.0F, -1.0F).setUv(u1, v1);
                builder.addVertex(1.0F, 0.0F, -1.0F).setUv(u0, v1);
                builder.addVertex(1.0F, 0.0F, 1.0F).setUv(u0, v0);
                builder.addVertex(-1.0F, 0.0F, 1.0F).setUv(u1, v0);
            }
            try (MeshData meshData = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                    () -> "ChineseFestivals moon phases",
                    GpuBuffer.USAGE_VERTEX,
                    meshData.vertexBuffer()
                );
            }
        }
    }

    @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
    private void renderCustomMoon(RenderPass renderPass, MoonPhase moonPhase, float alpha, PoseStack poseStack, CallbackInfo ci) {
        if (!Festivals.MOON_FESTIVAL.isNow()) return;

        int baseVertex = moonPhase.index() * 4;
        Matrix4f matrix = this.applyCelestialBodyTransform(poseStack, 100.0F, 25.0F);
        GpuBufferSlice transform = RenderSystem.getDynamicUniforms().writeTransform(
            matrix,
            new Vector4f(1.0F, 1.0F, 1.0F, alpha)
        );
        renderPass.pushDebugGroup(() -> "ChineseFestivals moon");
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(
            RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyRenderer.SkyElement.CELESTIAL)),
            renderPass.activeSubpass()
        ));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", transform);
        renderPass.setUniform(
            "Sampler0",
            this.chineseFestivals$moonTexture.textureView(),
            this.chineseFestivals$moonTexture.sampler()
        );
        renderPass.setVertexBuffer(0, this.chineseFestivals$moonBuffer.slice());
        renderPass.setIndexBuffer(this.quadIndices.getBuffer(6), this.quadIndices.type());
        renderPass.drawIndexed(6, 1, 0, baseVertex, 0);
        renderPass.popDebugGroup();
        ci.cancel();
    }

    @Inject(method = "close", at = @At("TAIL"))
    private void closeCustomMoon(CallbackInfo ci) {
        if (this.chineseFestivals$moonBuffer != null) {
            this.chineseFestivals$moonBuffer.close();
        }
    }
}

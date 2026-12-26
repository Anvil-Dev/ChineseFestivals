package dev.anvilcraft.festivals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.anvilcraft.festivals.client.ext.CampfireRenderStateExt;
import dev.anvilcraft.festivals.festivals.Festivals;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.CampfireRenderer;
import net.minecraft.client.renderer.blockentity.state.CampfireRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(CampfireRenderer.class)
abstract class CampfireRendererMixin {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/level/block/entity/CampfireBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/CampfireRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
        at = @At("TAIL")
    )
    private void extractHotpotTime(
        CampfireBlockEntity campfireBlockEntity,
        CampfireRenderState state,
        float partialTick,
        Vec3 cameraPos,
        ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
        CallbackInfo ci
    ) {
        CampfireRenderStateExt ext = (CampfireRenderStateExt) state;
        long gameTime = campfireBlockEntity.getLevel() != null ? campfireBlockEntity.getLevel().getGameTime() : 0L;
        ext.chineseFestivals$setGameTime(gameTime + campfireBlockEntity.getBlockPos().asLong());
        ext.chineseFestivals$setPartialTick(partialTick);
        ext.chineseFestivals$setLit(
            campfireBlockEntity.getBlockState().hasProperty(CampfireBlock.LIT)
                && campfireBlockEntity.getBlockState().getValue(CampfireBlock.LIT)
        );
    }

    @Inject(
        method = "submit(Lnet/minecraft/client/renderer/blockentity/state/CampfireRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void submitHotpotItems(
        CampfireRenderState state,
        PoseStack poseStack,
        SubmitNodeCollector collector,
        CameraRenderState cameraRenderState,
        CallbackInfo ci
    ) {
        CampfireRenderStateExt ext = (CampfireRenderStateExt) state;
        if (Festivals.DONG_ZHI_FESTIVAL.isNow() && ext.chineseFestivals$isLit()) {
            Direction direction = state.facing;
            List<ItemStackRenderState> items = state.items;
            long gameTime = ext.chineseFestivals$getGameTime();
            float partialTick = ext.chineseFestivals$getPartialTick();

            for (int l = 0; l < items.size(); ++l) {
                ItemStackRenderState itemState = items.get(l);
                if (itemState.isEmpty()) continue;
                double time = Math.floorMod(gameTime + l, 6) + partialTick;
                double n = Math.sin(time);
                poseStack.pushPose();
                poseStack.translate(0.5F, 0.33921875F + n * 0.018F, 0.5F);
                Direction direction2 = Direction.from2DDataValue((l + direction.get2DDataValue()) % 4);
                float g = -direction2.toYRot();
                poseStack.mulPose(Axis.YP.rotationDegrees(g));
                poseStack.mulPose(Axis.XP.rotationDegrees((float) (90.0F + 2.5F * n)));
                poseStack.mulPose(Axis.ZP.rotationDegrees((float) (2.5F * n)));
                poseStack.translate(-0.2625F, -0.2625F, 0.0F);
                poseStack.scale(0.375F, 0.375F, 0.375F);
                itemState.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                poseStack.popPose();
            }
            ci.cancel();
        }
    }
}

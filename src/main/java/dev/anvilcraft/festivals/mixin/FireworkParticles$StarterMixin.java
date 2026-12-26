package dev.anvilcraft.festivals.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.anvilcraft.festivals.features.IFeature;
import dev.anvilcraft.festivals.util.ParticleUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FireworkParticles;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FireworkParticles.Starter.class)
public abstract class FireworkParticles$StarterMixin extends Particle {
    @Shadow
    public abstract void createParticle(
        double x,
        double y,
        double z,
        double xSpeed,
        double ySpeed,
        double zSpeed,
        int[] colors,
        int[] fadeColors,
        boolean trail,
        boolean twinkle
    );

    protected FireworkParticles$StarterMixin(ClientLevel clientLevel, double x, double y, double z) {
        super(clientLevel, x, y, z);
    }

    @WrapOperation(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/particle/FireworkParticles$Starter;createParticleShape(D[[D[I[IZZZ)V"
        )
    )
    public void modifyParticle(
        FireworkParticles.Starter instance,
        double speed,
        double[][] oldParticles,
        int[] colors,
        int[] fadeColors,
        boolean trail,
        boolean flicker,
        boolean isCreeper,
        Operation<Void> original
    ) {
        double[][] particles = isCreeper ? IFeature.execute(IFeature::getFireworkParticle) : null;
        if (particles == null) {
            original.call(
                instance,
                speed,
                oldParticles,
                colors,
                fadeColors,
                trail,
                flicker,
                isCreeper
            );
        } else {
            ParticleUtil.createParticleSingleShape(
                this.x,
                this.y,
                this.z,
                this.random,
                this::createParticle,
                particles,
                colors,
                fadeColors,
                trail,
                flicker
            );
        }
    }
}

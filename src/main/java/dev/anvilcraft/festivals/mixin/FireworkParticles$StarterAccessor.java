package dev.anvilcraft.festivals.mixin;

import net.minecraft.client.particle.FireworkParticles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FireworkParticles.Starter.class)
public interface FireworkParticles$StarterAccessor {
    @Invoker("createParticleShape")
    void invokeCreateParticleShape(double speed, double[][] coords, int[] colors, int[] fadeColors, boolean trail, boolean twinkle, boolean isCreeper);
}

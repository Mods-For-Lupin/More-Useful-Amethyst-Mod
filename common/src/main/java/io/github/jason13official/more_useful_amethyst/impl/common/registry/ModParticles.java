package io.github.jason13official.more_useful_amethyst.impl.common.registry;

import io.github.jason13official.more_useful_amethyst.MoreUsefulAmethyst;
import java.util.function.BiConsumer;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;

public class ModParticles {

  /// purple spark that travels from an emitter to the block that heard it
  /// @see io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceEffects
  public static SimpleParticleType RESONANCE_PULSE;

  public static void register(BiConsumer<ParticleType<?>, ResourceLocation> consumer) {

    // like vanilla's long-distance particles
    RESONANCE_PULSE = new SimpleParticleType(true) {};
    consumer.accept(RESONANCE_PULSE, MoreUsefulAmethyst.identifier("resonance_pulse"));
  }
}

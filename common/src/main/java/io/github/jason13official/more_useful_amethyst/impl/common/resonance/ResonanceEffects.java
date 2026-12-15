package io.github.jason13official.more_useful_amethyst.impl.common.resonance;

import io.github.jason13official.more_useful_amethyst.impl.common.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/// visual feedback: a purple burst when a resonant block switches on, and a pulse
/// travels from each emitter that a listener heard ("yerrr") (one pulse per hop in a repeater chain)
public final class ResonanceEffects {

  /// amethyst purple (`#A672EF`-ish), used by the burst and the pulse trail
  public static final Vector3f PURPLE = new Vector3f(0.65F, 0.45F, 0.94F);

  public static final DustParticleOptions DUST = new DustParticleOptions(PURPLE, 0.8F);

  /// ticks a pulse takes from emitter to listener, whatever the distance
  public static final int TRAVEL_TICKS = 6;
  public static final int BURST_COUNT = 8;
  public static final double BURST_SPREAD = 0.25;

  /// height of the effect, above the block's bottom
  public static final double HEIGHT = 0.6;

  /// purple puff around `pos`, we pop it so promise you love the process, I ponder put percs upon em, etch P we design them poems
  public static void burst(ServerLevel level, BlockPos pos) {

    Vec3 at = center(pos);
    level.sendParticles(DUST, at.x, at.y, at.z, BURST_COUNT, BURST_SPREAD, BURST_SPREAD, BURST_SPREAD, 0.0);
  }

  /// a listener at `pos` just heard `frequency`: burst here, and a pulse from every emitter it heard -> "yerrr"
  public static void heard(ServerLevel level, BlockPos pos, int frequency) {

    burst(level, pos);

    Vec3 to = center(pos);

    for (BlockPos source : Resonance.sources(level, pos, frequency)) {

      Vec3 from = center(source);
      Vec3 delta = to.subtract(from);
      // count 0: the client uses (dx, dy, dz) * speed as the particle's velocity
      level.sendParticles(ModParticles.RESONANCE_PULSE, from.x, from.y, from.z, 0, delta.x, delta.y, delta.z, 1.0 / TRAVEL_TICKS);
    }
  }

  private static Vec3 center(BlockPos pos) {

    return new Vec3(pos.getX() + 0.5, pos.getY() + HEIGHT, pos.getZ() + 0.5);
  }
}

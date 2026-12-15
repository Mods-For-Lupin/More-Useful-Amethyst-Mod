package io.github.jason13official.more_useful_amethyst.impl.common.resonance;

import net.minecraft.world.level.block.state.BlockState;

/// a block that drives a resonance channel; call `Resonance.onEmitterPlaced` / `onEmitterRemoved` so listeners hear changes
public interface ResonanceEmitter {

  boolean isEmitting(BlockState state);

  default int getFrequency(BlockState state) {

    return state.getValue(Resonance.FREQUENCY);
  }

  /// cube radius; must not exceed `Resonance.RANGE`
  default int getRange(BlockState state) {

    return Resonance.RANGE;
  }

  /// relay depth: 0 for sources, repeaters store theirs in `Resonance.HOP`
  default int getHop(BlockState state) {

    return state.hasProperty(Resonance.HOP) ? state.getValue(Resonance.HOP) : 0;
  }
}

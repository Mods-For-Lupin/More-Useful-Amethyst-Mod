package io.github.jason13official.more_useful_amethyst.impl.common.resonance;

import net.minecraft.world.level.block.state.BlockState;

/// a block that drives a resonance channel; call `Resonance.broadcast` whenever `isEmitting` or the frequency changes
public interface ResonanceEmitter {

  boolean isEmitting(BlockState state);

  default int getFrequency(BlockState state) {

    return state.getValue(Resonance.FREQUENCY);
  }

  /// cube radius; must not exceed `Resonance.RANGE`
  default int getRange(BlockState state) {

    return Resonance.RANGE;
  }
}

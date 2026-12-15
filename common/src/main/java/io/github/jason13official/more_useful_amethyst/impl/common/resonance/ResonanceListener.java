package io.github.jason13official.more_useful_amethyst.impl.common.resonance;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/// a block that reacts to resonance channels; usually schedules a tick and rescans via `Resonance.isChannelActive`
public interface ResonanceListener {

  void onResonanceChanged(ServerLevel level, BlockPos pos, BlockState state);
}

package io.github.jason13official.more_useful_amethyst.impl.common.block;

import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/// expose vanilla's protected `StairBlock` constructor without using access transformers/wideners
public class AmethystStairBlock extends StairBlock {

  public AmethystStairBlock(BlockState baseState, Properties properties) {

    super(baseState, properties);
  }
}

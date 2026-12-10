package io.github.jason13official.more_useful_amethyst.impl.common.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.StairBlock;

/// expose vanilla's protected `StairBlock` constructor without access transformers/wideners; chimes like amethyst when hit by a projectile
public class AmethystStairBlock extends StairBlock {

  public static final MapCodec<AmethystStairBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
      BlockState.CODEC.fieldOf("base_state").forGetter(block -> block.baseState), propertiesCodec()).apply(instance, AmethystStairBlock::new));

  public AmethystStairBlock(BlockState baseState, Properties properties) {

    super(baseState, properties);
  }

  @Override
  public MapCodec<? extends StairBlock> codec() {

    return CODEC;
  }

  @Override
  protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {

    AmethystChime.onProjectileHit(level, hit);
  }
}

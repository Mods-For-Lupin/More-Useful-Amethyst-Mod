package io.github.jason13official.more_useful_amethyst.impl.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.RotatedPillarBlock;

/// `RotatedPillarBlock` that chimes like amethyst when hit by a projectile
public class AmethystPillarBlock extends RotatedPillarBlock {

  public static final MapCodec<AmethystPillarBlock> CODEC = simpleCodec(AmethystPillarBlock::new);

  public AmethystPillarBlock(Properties properties) {

    super(properties);
  }

  @Override
  public MapCodec<? extends RotatedPillarBlock> codec() {

    return CODEC;
  }

  @Override
  protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {

    AmethystChime.onProjectileHit(level, hit);
  }
}

package io.github.jason13official.more_useful_amethyst.impl.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/// vanilla redstone lamp; chimes on projectile hit
public class AmethystLampBlock extends RedstoneLampBlock {

  public static final MapCodec<RedstoneLampBlock> CODEC = simpleCodec(AmethystLampBlock::new);

  /// "soft" chime: quieter than a projectile hit, higher pitch when turning on
  public static final float TOGGLE_VOLUME = 0.5F;
  public static final float PITCH_ON = 1.2F;
  public static final float PITCH_OFF = 0.8F;

  public AmethystLampBlock(Properties properties) {

    super(properties);
  }

  @Override
  public MapCodec<RedstoneLampBlock> codec() {

    return CODEC;
  }

  // region chime

  /// vanilla turns on in neighborChanged and off in a scheduled tick; chime after either if LIT actually changed
  @Override
  protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {

    super.neighborChanged(state, level, pos, block, fromPos, isMoving);
    chimeIfToggled(state, level, pos);
  }

  @Override
  protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {

    super.tick(state, level, pos, random);
    chimeIfToggled(state, level, pos);
  }

  // endregion chime

  @Override
  protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {

    AmethystChime.onProjectileHit(level, hit);
  }

  private void chimeIfToggled(BlockState before, Level level, BlockPos pos) {

    if (level.isClientSide()) {

      return;
    }

    BlockState after = level.getBlockState(pos);

    if (!after.is(this) || after.getValue(LIT) == before.getValue(LIT)) {

      return;
    }

    level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, TOGGLE_VOLUME, after.getValue(LIT) ? PITCH_ON : PITCH_OFF);
  }
}

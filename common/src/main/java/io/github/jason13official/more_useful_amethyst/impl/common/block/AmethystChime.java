package io.github.jason13official.more_useful_amethyst.impl.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/// same projectile chime as vanilla `AmethystBlock#onProjectileHit`
public final class AmethystChime {

  public static void onProjectileHit(Level level, BlockHitResult hit) {

    if (level.isClientSide()) {

      return;
    }

    BlockPos pos = hit.getBlockPos();
    level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.BLOCKS, 1.0F, 0.5F + level.random.nextFloat() * 1.2F);
    level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 0.5F + level.random.nextFloat() * 1.2F);
  }
}

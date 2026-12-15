package io.github.jason13official.more_useful_amethyst.impl.common.block;

import com.mojang.serialization.MapCodec;
import io.github.jason13official.more_useful_amethyst.impl.common.ModConfig;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.Resonance;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceEmitter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.BlockHitResult;

/// stone-type plate (mobs and players) that emits its frequency while pressed; vanilla redstone only if `controls_emit_redstone`
public class ResonantPressurePlateBlock extends PressurePlateBlock implements ResonanceEmitter {

  public static final MapCodec<ResonantPressurePlateBlock> CODEC = simpleCodec(ResonantPressurePlateBlock::new);

  public ResonantPressurePlateBlock(Properties properties) {
    super(BlockSetType.STONE, properties);

    registerDefaultState(defaultBlockState().setValue(Resonance.FREQUENCY, Resonance.MIN_FREQUENCY));
  }

  /// vanilla returns `MapCodec<PressurePlateBlock>`, so ours needs the cast
  @Override
  @SuppressWarnings("unchecked")
  public MapCodec<PressurePlateBlock> codec() {

    return (MapCodec<PressurePlateBlock>) (MapCodec<?>) CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {

    super.createBlockStateDefinition(builder);
    builder.add(Resonance.FREQUENCY);
  }

  @Override
  public boolean isEmitting(BlockState state) {

    return state.getValue(POWERED);
  }

  // region redstone

  @Override
  protected boolean isSignalSource(BlockState state) {

    return ModConfig.controlsEmitRedstone();
  }

  @Override
  protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {

    return ModConfig.controlsEmitRedstone() ? super.getSignal(state, level, pos, direction) : 0;
  }

  @Override
  protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {

    return ModConfig.controlsEmitRedstone() ? super.getDirectSignal(state, level, pos, direction) : 0;
  }

  // endregion redstone

  @Override
  protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {

    super.onPlace(state, level, pos, oldState, isMoving);
    Resonance.onEmitterPlaced(level, pos, state, oldState);
  }

  @Override
  protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {

    super.onRemove(state, level, pos, newState, isMoving);
    Resonance.onEmitterRemoved(level, pos, state, newState);
  }

  @Override
  protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {

    AmethystChime.onProjectileHit(level, hit);
  }
}

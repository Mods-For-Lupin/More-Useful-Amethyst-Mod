package io.github.jason13official.more_useful_amethyst.impl.common.block;

import com.mojang.serialization.MapCodec;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.Resonance;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceEmitter;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/// redstone from any side -> emits its frequency
public class ResonantTransmitterBlock extends Block implements ResonanceEmitter {

  public static final MapCodec<ResonantTransmitterBlock> CODEC = simpleCodec(ResonantTransmitterBlock::new);
  public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

  public ResonantTransmitterBlock(Properties properties) {
    super(properties);

    registerDefaultState(stateDefinition.any().setValue(Resonance.FREQUENCY, Resonance.MIN_FREQUENCY).setValue(POWERED, false));
  }

  @Override
  protected MapCodec<? extends Block> codec() {

    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {

    builder.add(Resonance.FREQUENCY, POWERED);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {

    return defaultBlockState().setValue(POWERED, shouldEmit(context.getLevel(), context.getClickedPos()));
  }

  @Override
  public boolean isEmitting(BlockState state) {

    return state.getValue(POWERED);
  }

  @Override
  protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {

    if (level.isClientSide()) {

      return;
    }

    boolean emit = shouldEmit(level, pos);

    if (emit == state.getValue(POWERED)) {

      return;
    }

    level.setBlock(pos, state.setValue(POWERED, emit), Block.UPDATE_CLIENTS);
  }

  /// covers placement, power changes and retuning
  @Override
  protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {

    if (!(level instanceof ServerLevel server)) {

      return;
    }

    boolean wasEmitting = oldState.is(this) && isEmitting(oldState);

    if (!wasEmitting && !isEmitting(state)) {

      return;
    }

    if (wasEmitting && isEmitting(state) && getFrequency(oldState) == getFrequency(state)) {

      return;
    }

    Resonance.broadcast(server, pos);
  }

  @Override
  protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {

    super.onRemove(state, level, pos, newState, isMoving);

    if (newState.is(this) || !isEmitting(state) || !(level instanceof ServerLevel server)) {

      return;
    }

    Resonance.broadcast(server, pos);
  }

  @Override
  protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {

    AmethystChime.onProjectileHit(level, hit);
  }

  private static boolean shouldEmit(Level level, BlockPos pos) {

    return level.hasNeighborSignal(pos) && !Resonance.isTouching(level, pos, ResonantReceiverBlock.class);
  }
}

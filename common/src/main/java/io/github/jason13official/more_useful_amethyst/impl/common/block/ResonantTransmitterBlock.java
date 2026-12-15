package io.github.jason13official.more_useful_amethyst.impl.common.block;

import com.mojang.serialization.MapCodec;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.Resonance;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceEmitter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/// redstone from any side -> emits its frequency
public class ResonantTransmitterBlock extends Block implements ResonanceEmitter {

  public static final MapCodec<ResonantTransmitterBlock> CODEC = simpleCodec(ResonantTransmitterBlock::new);

  public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

  private static final VoxelShape SHAPE = ResonantDevice.shape(1.0, 16.0);

  public ResonantTransmitterBlock(Properties properties) {
    super(properties);

    registerDefaultState(stateDefinition.any()
        .setValue(ResonantDevice.FACING, Direction.NORTH)
        .setValue(Resonance.FREQUENCY, Resonance.MIN_FREQUENCY)
        .setValue(POWERED, false));
  }

  @Override
  protected MapCodec<? extends Block> codec() {

    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {

    builder.add(ResonantDevice.FACING, Resonance.FREQUENCY, POWERED);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {

    return ResonantDevice.facePlayer(defaultBlockState(), context).setValue(POWERED, shouldEmit(context.getLevel(), context.getClickedPos()));
  }

  @Override
  protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {

    return SHAPE;
  }

  @Override
  protected BlockState rotate(BlockState state, Rotation rotation) {

    return ResonantDevice.rotate(state, rotation);
  }

  @Override
  protected BlockState mirror(BlockState state, Mirror mirror) {

    return ResonantDevice.mirror(state, mirror);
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

  private static boolean shouldEmit(Level level, BlockPos pos) {

    return level.hasNeighborSignal(pos) && !Resonance.isTouching(level, pos, ResonantReceiverBlock.class);
  }
}

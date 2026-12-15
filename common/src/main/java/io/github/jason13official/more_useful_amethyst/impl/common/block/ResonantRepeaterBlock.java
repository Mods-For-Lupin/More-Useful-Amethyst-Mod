package io.github.jason13official.more_useful_amethyst.impl.common.block;

import com.mojang.serialization.MapCodec;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.Resonance;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceEffects;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceEmitter;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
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

/// hears its frequency and re-emits it from here, one hop further from the source
///
/// re-emits at `lowest heard hop + 1` and stops past `Resonance.MAX_HOP`, so repeaters that
/// only hear each other count up and switch off once the real source stops
public class ResonantRepeaterBlock extends Block implements ResonanceEmitter, ResonanceListener {

  public static final MapCodec<ResonantRepeaterBlock> CODEC = simpleCodec(ResonantRepeaterBlock::new);

  public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
  /// delay between hearing a change and relaying it (matches the receiver)
  public static final int RESPONSE_TICKS = 1;
  private static final VoxelShape SHAPE = ResonantDevice.shape(2.0, 16.0);

  public ResonantRepeaterBlock(Properties properties) {
    super(properties);

    registerDefaultState(stateDefinition.any()
        .setValue(ResonantDevice.FACING, Direction.NORTH)
        .setValue(Resonance.FREQUENCY, Resonance.MIN_FREQUENCY)
        .setValue(Resonance.HOP, 0)
        .setValue(POWERED, false));
  }

  @Override
  protected MapCodec<? extends Block> codec() {

    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {

    builder.add(ResonantDevice.FACING, Resonance.FREQUENCY, Resonance.HOP, POWERED);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {

    return ResonantDevice.facePlayer(defaultBlockState(), context);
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
  public void onResonanceChanged(ServerLevel level, BlockPos pos, BlockState state) {

    level.scheduleTick(pos, this, RESPONSE_TICKS);
  }

  @Override
  protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {

    int heard = Resonance.lowestHop(level, pos, state.getValue(Resonance.FREQUENCY));
    boolean relay = heard >= 0 && heard < Resonance.MAX_HOP;
    BlockState updated = state.setValue(POWERED, relay).setValue(Resonance.HOP, relay ? heard + 1 : 0);

    if (updated == state) {

      return;
    }

    if (relay && !state.getValue(POWERED)) {

      ResonanceEffects.heard(level, pos, state.getValue(Resonance.FREQUENCY));
    }

    level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
  }

  /// covers placement, relay changes and retuning
  @Override
  protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {

    Resonance.onEmitterPlaced(level, pos, state, oldState);

    if (level.isClientSide() || (oldState.is(this) && oldState.getValue(Resonance.FREQUENCY).equals(state.getValue(Resonance.FREQUENCY)))) {

      return;
    }

    level.scheduleTick(pos, this, RESPONSE_TICKS);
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

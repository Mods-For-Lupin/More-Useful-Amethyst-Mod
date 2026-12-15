package io.github.jason13official.more_useful_amethyst.impl.common.block;

import com.mojang.serialization.MapCodec;
import io.github.jason13official.more_useful_amethyst.impl.common.block.entity.ResonantTransducerBlockEntity;
import io.github.jason13official.more_useful_amethyst.impl.common.registry.ModTiles;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.Resonance;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceEmitter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/// hears vibrations like a sculk sensor (8 blocks) and emits its frequency for a short pulse
public class ResonantTransducerBlock extends BaseEntityBlock implements ResonanceEmitter {

  public static final MapCodec<ResonantTransducerBlock> CODEC = simpleCodec(ResonantTransducerBlock::new);

  public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
  /// pulse length; it hears nothing until the pulse ends (like the sculk sensor's cooldown)
  public static final int PULSE_TICKS = 10;

  private static final VoxelShape SHAPE = ResonantDevice.shape(2.0, 14.0);

  public ResonantTransducerBlock(Properties properties) {
    super(properties);

    registerDefaultState(stateDefinition.any()
        .setValue(ResonantDevice.FACING, Direction.NORTH)
        .setValue(Resonance.FREQUENCY, Resonance.MIN_FREQUENCY)
        .setValue(POWERED, false));
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {

    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {

    builder.add(ResonantDevice.FACING, Resonance.FREQUENCY, POWERED);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {

    return ResonantDevice.facePlayer(defaultBlockState(), context);
  }

  @Override
  protected RenderShape getRenderShape(BlockState state) {

    return RenderShape.MODEL;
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

  /// true while it can hear (not mid-pulse)
  public static boolean canActivate(BlockState state) {

    return !state.getValue(POWERED);
  }

  /// called by the block entity when a vibration arrives
  public void activate(ServerLevel level, BlockPos pos, BlockState state) {

    level.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_CLIENTS);
    level.scheduleTick(pos, this, PULSE_TICKS);
    level.playSound(null, pos, SoundEvents.SCULK_CLICKING, SoundSource.BLOCKS, 1.0F, Resonance.pitch(state.getValue(Resonance.FREQUENCY)));
  }

  @Override
  protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {

    if (!state.getValue(POWERED)) {

      return;
    }

    level.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_CLIENTS);
  }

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
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {

    return new ResonantTransducerBlockEntity(pos, state);
  }

  /// same server ticker as vanilla `SculkSensorBlock`
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {

    if (level.isClientSide()) {

      return null;
    }

    return createTickerHelper(type, ModTiles.RESONANT_TRANSDUCER, (tickLevel, pos, tickState, entity) -> VibrationSystem.Ticker.tick(tickLevel, entity.getVibrationData(), entity.getVibrationUser()));
  }

  @Override
  protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {

    AmethystChime.onProjectileHit(level, hit);
  }
}

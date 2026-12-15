package io.github.jason13official.more_useful_amethyst.impl.common.block;

import com.mojang.serialization.MapCodec;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.Resonance;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceEmitter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/// emits a short frequency pulse on a timer; a redstone signal pauses it (like a locked repeater)
public class ResonantOscillatorBlock extends Block implements ResonanceEmitter {

  public static final MapCodec<ResonantOscillatorBlock> CODEC = simpleCodec(ResonantOscillatorBlock::new);

  /// pulse output
  public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
  /// paused by redstone
  public static final BooleanProperty LOCKED = BlockStateProperties.LOCKED;
  /// timer step; empty-hand click cycles it
  public static final IntegerProperty PERIOD = IntegerProperty.create("period", 1, 8);

  /// pulse length (2 redstone ticks, like the receiver's pulse mode)
  public static final int PULSE_TICKS = 4;
  /// ticks per period step: 1 -> 0.5 s ... 8 -> 4 s
  public static final int TICKS_PER_STEP = 10;

  private static final VoxelShape SHAPE = ResonantDevice.shape(3.0, 16.0);

  public ResonantOscillatorBlock(Properties properties) {
    super(properties);

    registerDefaultState(stateDefinition.any()
        .setValue(ResonantDevice.FACING, Direction.NORTH)
        .setValue(Resonance.FREQUENCY, Resonance.MIN_FREQUENCY)
        .setValue(PERIOD, 2)
        .setValue(LOCKED, false)
        .setValue(POWERED, false));
  }

  /// full cycle length in ticks (pulse included)
  public static int periodTicks(BlockState state) {

    return state.getValue(PERIOD) * TICKS_PER_STEP;
  }

  @Override
  protected MapCodec<? extends Block> codec() {

    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {

    builder.add(ResonantDevice.FACING, Resonance.FREQUENCY, PERIOD, LOCKED, POWERED);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {

    return ResonantDevice.facePlayer(defaultBlockState(), context).setValue(LOCKED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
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

  /// any held item skips `useWithoutItem`, so the item (e.g. the tuning fork) handles the click
  @Override
  protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {

    if (stack.isEmpty()) {

      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
  }

  /// empty hand: cycle the period (like a repeater's delay)
  @Override
  protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {

    if (level.isClientSide()) {

      return InteractionResult.SUCCESS;
    }

    BlockState cycled = state.cycle(PERIOD);
    level.setBlock(pos, cycled, Block.UPDATE_ALL);
    level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, Resonance.pitch(cycled.getValue(Resonance.FREQUENCY)));
    Resonance.showReadout(player, cycled);
    return InteractionResult.CONSUME;
  }

  @Override
  protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {

    if (level.isClientSide()) {

      return;
    }

    boolean locked = level.hasNeighborSignal(pos);

    if (locked == state.getValue(LOCKED)) {

      return;
    }

    level.setBlock(pos, state.setValue(LOCKED, locked).setValue(POWERED, false), Block.UPDATE_CLIENTS);

    if (locked) {

      return;
    }

    level.scheduleTick(pos, this, periodTicks(state) - PULSE_TICKS);
  }

  /// alternates pulse on (`PULSE_TICKS`) and off (rest of the period); stops while locked
  @Override
  protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {

    if (state.getValue(LOCKED)) {

      return;
    }

    boolean pulse = !state.getValue(POWERED);
    level.setBlock(pos, state.setValue(POWERED, pulse), Block.UPDATE_CLIENTS);
    level.scheduleTick(pos, this, pulse ? PULSE_TICKS : periodTicks(state) - PULSE_TICKS);
  }

  /// starts the timer on placement; broadcasts pulses and retuning
  @Override
  protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {

    Resonance.onEmitterPlaced(level, pos, state, oldState);

    if (level.isClientSide() || oldState.is(this) || state.getValue(LOCKED)) {

      return;
    }

    level.scheduleTick(pos, this, periodTicks(state) - PULSE_TICKS);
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

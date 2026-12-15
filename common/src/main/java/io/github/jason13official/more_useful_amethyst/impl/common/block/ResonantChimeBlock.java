package io.github.jason13official.more_useful_amethyst.impl.common.block;

import com.mojang.serialization.MapCodec;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.Resonance;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceEffects;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/// rings (amethyst chime, pitched by frequency) when its frequency switches on; floor, wall or ceiling
public class ResonantChimeBlock extends FaceAttachedHorizontalDirectionalBlock implements ResonanceListener {

  public static final MapCodec<ResonantChimeBlock> CODEC = simpleCodec(ResonantChimeBlock::new);

  /// channel state seen at the last update, for edge detection
  public static final BooleanProperty RESONATING = ResonantReceiverBlock.RESONATING;

  /// delay between a channel change and the chime reacting (matches the receiver)
  public static final int RESPONSE_TICKS = 1;

  private static final VoxelShape FLOOR = ResonantDevice.shape(1.0, 15.0);
  private static final VoxelShape CEILING = Block.box(2.0, 6.0, 2.0, 14.0, 16.0, 14.0);
  private static final VoxelShape WALL_NORTH = Block.box(3.0, 4.0, 2.0, 13.0, 14.0, 16.0);
  private static final VoxelShape WALL_SOUTH = Block.box(3.0, 4.0, 0.0, 13.0, 14.0, 14.0);
  private static final VoxelShape WALL_EAST = Block.box(0.0, 4.0, 3.0, 14.0, 14.0, 13.0);
  private static final VoxelShape WALL_WEST = Block.box(2.0, 4.0, 3.0, 16.0, 14.0, 13.0);

  public ResonantChimeBlock(Properties properties) {
    super(properties);

    registerDefaultState(stateDefinition.any()
        .setValue(FACING, Direction.NORTH)
        .setValue(FACE, AttachFace.FLOOR)
        .setValue(Resonance.FREQUENCY, Resonance.MIN_FREQUENCY)
        .setValue(RESONATING, false));
  }

  @Override
  protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {

    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {

    builder.add(FACING, FACE, Resonance.FREQUENCY, RESONATING);
  }

  /// wall models hang on the wall behind `facing` (vanilla ladder/button convention)
  @Override
  protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {

    return switch (state.getValue(FACE)) {

      case FLOOR -> FLOOR;
      case CEILING -> CEILING;
      case WALL -> switch (state.getValue(FACING)) {

        case SOUTH -> WALL_SOUTH;
        case EAST -> WALL_EAST;
        case WEST -> WALL_WEST;
        default -> WALL_NORTH;
      };
    };
  }

  @Override
  public void onResonanceChanged(ServerLevel level, BlockPos pos, BlockState state) {

    level.scheduleTick(pos, this, RESPONSE_TICKS);
  }

  @Override
  protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {

    if (level.isClientSide() || (oldState.is(this) && oldState.getValue(Resonance.FREQUENCY).equals(state.getValue(Resonance.FREQUENCY)))) {

      return;
    }

    level.scheduleTick(pos, this, RESPONSE_TICKS);
  }

  /// rings on the rising edge only
  @Override
  protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {

    int frequency = state.getValue(Resonance.FREQUENCY);
    boolean resonating = Resonance.isChannelActive(level, pos, frequency);

    if (resonating == state.getValue(RESONATING)) {

      return;
    }

    level.setBlock(pos, state.setValue(RESONATING, resonating), Block.UPDATE_CLIENTS);

    if (!resonating) {

      return;
    }

    ResonanceEffects.heard(level, pos, frequency);
    level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 2.0F, Resonance.pitch(frequency));
    level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, Resonance.pitch(frequency));
  }

  @Override
  protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {

    AmethystChime.onProjectileHit(level, hit);
  }
}

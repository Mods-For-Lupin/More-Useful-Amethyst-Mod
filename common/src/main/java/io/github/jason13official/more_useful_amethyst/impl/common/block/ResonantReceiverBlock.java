package io.github.jason13official.more_useful_amethyst.impl.common.block;

import com.mojang.serialization.MapCodec;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ReceiverMode;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.Resonance;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/// frequency -> redstone 15 on all sides
public class ResonantReceiverBlock extends Block implements ResonanceListener {

  public static final MapCodec<ResonantReceiverBlock> CODEC = simpleCodec(ResonantReceiverBlock::new);
  public static final EnumProperty<ReceiverMode> MODE = EnumProperty.create("mode", ReceiverMode.class);
  /// channel state seen at the last update (input)
  public static final BooleanProperty RESONATING = BooleanProperty.create("resonating");
  /// redstone output
  public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

  /// pulse mode output length (2 redstone ticks)
  public static final int PULSE_TICKS = 4;
  /// delay between a channel change and the receiver reacting
  public static final int RESPONSE_TICKS = 1;

  public ResonantReceiverBlock(Properties properties) {
    super(properties);
    
    registerDefaultState(stateDefinition.any()
        .setValue(Resonance.FREQUENCY, Resonance.MIN_FREQUENCY)
        .setValue(MODE, ReceiverMode.DIRECT)
        .setValue(RESONATING, false)
        .setValue(POWERED, false));
  }

  @Override
  protected MapCodec<? extends Block> codec() {

    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {

    builder.add(Resonance.FREQUENCY, MODE, RESONATING, POWERED);
  }

  // region redstone

  @Override
  protected boolean isSignalSource(BlockState state) {

    return true;
  }

  @Override
  protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {

    return state.getValue(POWERED) ? Resonance.SIGNAL : 0;
  }

  // endregion redstone

  /// any held item skips `useWithoutItem`, so the item (e.g. the tuning fork) handles the click
  @Override
  protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {

    if (stack.isEmpty()) {

      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
  }

  /// empty hand: cycle mode (like a comparator)
  @Override
  protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {

    if (level.isClientSide()) {

      return InteractionResult.SUCCESS;
    }

    BlockState cycled = state.cycle(MODE);
    level.setBlock(pos, cycled, Block.UPDATE_ALL);
    level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, Resonance.pitch(cycled.getValue(Resonance.FREQUENCY)));
    Resonance.showReadout(player, cycled);
    return InteractionResult.CONSUME;
  }

  @Override
  public void onResonanceChanged(ServerLevel level, BlockPos pos, BlockState state) {

    level.scheduleTick(pos, this, RESPONSE_TICKS);
  }

  /// a transmitter may have been placed or removed next to it
  @Override
  protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {

    if (level.isClientSide()) {

      return;
    }

    level.scheduleTick(pos, this, RESPONSE_TICKS);
  }

  /// covers placement, retuning and mode changes
  @Override
  protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {

    if (level.isClientSide()) {

      return;
    }

    if (oldState.is(this) && oldState.getValue(Resonance.FREQUENCY).equals(state.getValue(Resonance.FREQUENCY)) && oldState.getValue(MODE) == state.getValue(MODE)) {

      return;
    }

    level.scheduleTick(pos, this, RESPONSE_TICKS);
  }

  @Override
  protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {

    boolean resonating = Resonance.isChannelActive(level, pos, state.getValue(Resonance.FREQUENCY));
    boolean rising = resonating && !state.getValue(RESONATING);
    boolean powered = switch (state.getValue(MODE)) {

      case DIRECT -> resonating;
      case PULSE -> rising;
      case TOGGLE -> rising != state.getValue(POWERED);
    };

    if (Resonance.isTouching(level, pos, ResonantTransmitterBlock.class)) {

      powered = false;
    }

    if (rising && powered && state.getValue(MODE) == ReceiverMode.PULSE) {

      level.scheduleTick(pos, this, PULSE_TICKS);
    }

    BlockState updated = state.setValue(RESONATING, resonating).setValue(POWERED, powered);

    if (updated == state) {

      return;
    }

    level.setBlock(pos, updated, Block.UPDATE_ALL);
  }

  @Override
  protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {

    AmethystChime.onProjectileHit(level, hit);
  }
}

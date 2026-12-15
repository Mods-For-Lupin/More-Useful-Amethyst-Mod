package io.github.jason13official.more_useful_amethyst.impl.common.block.entity;

import io.github.jason13official.more_useful_amethyst.Constants;
import io.github.jason13official.more_useful_amethyst.impl.common.block.ResonantTransducerBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.registry.ModTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;

/// vibration listener for the transducer; mirrors vanilla `SculkSensorBlockEntity` (minus the vibration frequency)
public class ResonantTransducerBlockEntity extends BlockEntity implements GameEventListener.Provider<VibrationSystem.Listener>, VibrationSystem {

  /// same as the sculk sensor
  public static final int LISTENER_RANGE = 8;

  private VibrationSystem.Data vibrationData = new VibrationSystem.Data();
  private final VibrationSystem.Listener vibrationListener = new VibrationSystem.Listener(this);
  private final VibrationSystem.User vibrationUser;

  public ResonantTransducerBlockEntity(BlockPos pos, BlockState state) {
    super(ModTiles.RESONANT_TRANSDUCER, pos, state);

    vibrationUser = new User(pos);
  }

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {

    super.loadAdditional(tag, registries);

    if (!tag.contains("listener", Tag.TAG_COMPOUND)) {

      return;
    }

    RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
    VibrationSystem.Data.CODEC.parse(ops, tag.getCompound("listener"))
        .resultOrPartial(error -> Constants.LOG.error("Failed to parse vibration listener for Resonant Transducer: '{}'", error))
        .ifPresent(data -> vibrationData = data);
  }

  @Override
  protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {

    super.saveAdditional(tag, registries);

    RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
    VibrationSystem.Data.CODEC.encodeStart(ops, vibrationData)
        .resultOrPartial(error -> Constants.LOG.error("Failed to encode vibration listener for Resonant Transducer: '{}'", error))
        .ifPresent(listener -> tag.put("listener", listener));
  }

  @Override
  public VibrationSystem.Data getVibrationData() {

    return vibrationData;
  }

  @Override
  public VibrationSystem.User getVibrationUser() {

    return vibrationUser;
  }

  @Override
  public VibrationSystem.Listener getListener() {

    return vibrationListener;
  }

  private class User implements VibrationSystem.User {

    private final BlockPos blockPos;
    private final PositionSource positionSource;

    User(BlockPos pos) {

      blockPos = pos;
      positionSource = new BlockPositionSource(pos);
    }

    @Override
    public int getListenerRadius() {

      return LISTENER_RANGE;
    }

    @Override
    public PositionSource getPositionSource() {

      return positionSource;
    }

    @Override
    public boolean canTriggerAvoidVibration() {

      return true;
    }

    /// same filter as the sculk sensor: ignore its own placement/removal, and anything mid-pulse
    @Override
    public boolean canReceiveVibration(ServerLevel level, BlockPos pos, Holder<GameEvent> gameEvent, GameEvent.Context context) {

      if (pos.equals(blockPos) && (gameEvent.is(GameEvent.BLOCK_DESTROY) || gameEvent.is(GameEvent.BLOCK_PLACE))) {

        return false;
      }

      return ResonantTransducerBlock.canActivate(getBlockState());
    }

    @Override
    public void onReceiveVibration(ServerLevel level, BlockPos pos, Holder<GameEvent> gameEvent, Entity entity, Entity playerEntity, float distance) {

      BlockState state = getBlockState();

      if (!ResonantTransducerBlock.canActivate(state) || !(state.getBlock() instanceof ResonantTransducerBlock transducer)) {

        return;
      }

      transducer.activate(level, blockPos, state);
    }

    @Override
    public void onDataChanged() {

      setChanged();
    }

    @Override
    public boolean requiresAdjacentChunksToBeTicking() {

      return true;
    }
  }
}

package io.github.jason13official.more_useful_amethyst.impl.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;

public class AmethystPoweredRailBlock extends PoweredRailBlock {

  public static final MapCodec<PoweredRailBlock> CODEC = simpleCodec(AmethystPoweredRailBlock::new);

  /// in blocks/tick, vanilla is at 0.4 (which is 8 blocks/second)
  public static final double MAX_SPEED = 0.8;

  /// additional acceleration per tick on top of the vanilla powered rail boost (which is 0.06)
  public static final double EXTRA_BOOST = 0.06;

  public AmethystPoweredRailBlock(Properties properties) {
    super(properties);
  }

  @Override
  public MapCodec<PoweredRailBlock> codec() {

    return CODEC;
  }

  /// actually overrides NeoForge's `IBaseRailBlockExtension#getRailMaxSpeed`. Fabric handles this with a mixin `FabricAbstractMinecartMixin`
  @SuppressWarnings("unused")
  public float getRailMaxSpeed(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {

    return (float) MAX_SPEED;
  }
}

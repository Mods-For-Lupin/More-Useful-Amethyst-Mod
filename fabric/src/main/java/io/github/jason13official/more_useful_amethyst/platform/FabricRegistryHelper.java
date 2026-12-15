package io.github.jason13official.more_useful_amethyst.platform;

import io.github.jason13official.more_useful_amethyst.platform.services.IRegistryHelper;
import java.util.Objects;
import java.util.function.BiFunction;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class FabricRegistryHelper implements IRegistryHelper {

  public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BiFunction<BlockPos, BlockState, T> blockEntityConstructor, Block... validBlocks) {
    Objects.requireNonNull(blockEntityConstructor);
    return BlockEntityType.Builder.of(blockEntityConstructor::apply, validBlocks).build();
  }
}

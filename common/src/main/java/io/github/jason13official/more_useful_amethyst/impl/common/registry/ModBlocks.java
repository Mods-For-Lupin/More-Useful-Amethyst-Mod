package io.github.jason13official.more_useful_amethyst.impl.common.registry;

import io.github.jason13official.more_useful_amethyst.MoreUsefulAmethyst;
import io.github.jason13official.more_useful_amethyst.impl.common.block.AmethystPoweredRailBlock;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModBlocks {

  public static Block AMETHYST_POWERED_RAIL;

  public static void register(BiConsumer<Block, ResourceLocation> consumer) {

    AMETHYST_POWERED_RAIL = new AmethystPoweredRailBlock(BlockBehaviour.Properties.of().noCollission().strength(0.7F).sound(SoundType.AMETHYST));
    consumer.accept(AMETHYST_POWERED_RAIL, MoreUsefulAmethyst.identifier("amethyst_powered_rail"));
  }
}

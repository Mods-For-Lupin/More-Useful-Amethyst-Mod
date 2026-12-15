package io.github.jason13official.more_useful_amethyst.impl.common.registry;

import io.github.jason13official.more_useful_amethyst.MoreUsefulAmethyst;
import io.github.jason13official.more_useful_amethyst.impl.common.block.entity.ResonantTransducerBlockEntity;
import io.github.jason13official.more_useful_amethyst.platform.Services;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModTiles {

  public static BlockEntityType<ResonantTransducerBlockEntity> RESONANT_TRANSDUCER;

  public static void register(BiConsumer<BlockEntityType<?>, ResourceLocation> consumer) {

    RESONANT_TRANSDUCER = Services.registry().createBlockEntityType(ResonantTransducerBlockEntity::new, ModBlocks.RESONANT_TRANSDUCER);
    consumer.accept(RESONANT_TRANSDUCER, MoreUsefulAmethyst.identifier("resonant_transducer"));
  }
}

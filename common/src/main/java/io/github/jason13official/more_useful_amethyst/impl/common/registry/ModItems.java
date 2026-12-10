package io.github.jason13official.more_useful_amethyst.impl.common.registry;

import io.github.jason13official.more_useful_amethyst.MoreUsefulAmethyst;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public class ModItems {

  public static Item AMETHYST_POWERED_RAIL;

  public static void register(BiConsumer<Item, ResourceLocation> consumer) {

    AMETHYST_POWERED_RAIL = new BlockItem(ModBlocks.AMETHYST_POWERED_RAIL, new Item.Properties());
    consumer.accept(AMETHYST_POWERED_RAIL, MoreUsefulAmethyst.identifier("amethyst_powered_rail"));
  }
}

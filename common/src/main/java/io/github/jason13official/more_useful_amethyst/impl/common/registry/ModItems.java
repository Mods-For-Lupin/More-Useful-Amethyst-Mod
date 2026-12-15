package io.github.jason13official.more_useful_amethyst.impl.common.registry;

import io.github.jason13official.more_useful_amethyst.MoreUsefulAmethyst;
import io.github.jason13official.more_useful_amethyst.impl.common.item.TuningForkItem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public class ModItems {

  /// block items for `ModBlocks.BUILDING_BLOCKS`, in creative tab order
  public static final List<Item> BUILDING_BLOCK_ITEMS = new ArrayList<>();

  public static Item AMETHYST_POWERED_RAIL;
  public static Item TUNING_FORK;

  public static void register(BiConsumer<Item, ResourceLocation> consumer) {

    TUNING_FORK = new TuningForkItem(new Item.Properties().stacksTo(1));
    consumer.accept(TUNING_FORK, MoreUsefulAmethyst.identifier("tuning_fork"));

    AMETHYST_POWERED_RAIL = new BlockItem(ModBlocks.AMETHYST_POWERED_RAIL, new Item.Properties());
    consumer.accept(AMETHYST_POWERED_RAIL, MoreUsefulAmethyst.identifier("amethyst_powered_rail"));

    ModBlocks.BUILDING_BLOCKS.forEach((id, block) -> {

      Item item = new BlockItem(block, new Item.Properties());
      consumer.accept(item, id);
      BUILDING_BLOCK_ITEMS.add(item);
    });
  }
}

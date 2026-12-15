package io.github.jason13official.more_useful_amethyst.impl.common.registry;

import io.github.jason13official.monolib.platform.Services;
import io.github.jason13official.more_useful_amethyst.Constants;
import io.github.jason13official.more_useful_amethyst.MoreUsefulAmethyst;
import java.util.function.BiConsumer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModTabs {

  public static CreativeModeTab MORE_USEFUL_AMETHYST;

  public static void register(BiConsumer<CreativeModeTab, ResourceLocation> consumer) {

    MORE_USEFUL_AMETHYST = Services.registry().tabBuilder()
        .title(Component.translatable("itemGroup.moreUsefulAmethyst"))
        .icon(() -> new ItemStack(ModItems.AMETHYST_POWERED_RAIL))
        .displayItems((parameters, output) -> {

          output.accept(ModItems.TUNING_FORK);
          output.accept(ModItems.AMETHYST_POWERED_RAIL);
          ModItems.BUILDING_BLOCK_ITEMS.forEach(output::accept);
        })
        .build();

    consumer.accept(MORE_USEFUL_AMETHYST, MoreUsefulAmethyst.identifier(Constants.MOD_ID));
  }
}

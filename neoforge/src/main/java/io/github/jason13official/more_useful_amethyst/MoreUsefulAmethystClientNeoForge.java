package io.github.jason13official.more_useful_amethyst;

import java.util.function.Consumer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

public class MoreUsefulAmethystClientNeoForge {

  public MoreUsefulAmethystClientNeoForge(final IEventBus modEventBus) {

    modEventBus.addListener((Consumer<FMLClientSetupEvent>) event -> MoreUsefulAmethystClient.init());
  }
}

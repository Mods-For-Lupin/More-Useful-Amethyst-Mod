package io.github.jason13official.more_useful_amethyst;

import io.github.jason13official.more_useful_amethyst.impl.client.FrequencyOverlay;
import io.github.jason13official.more_useful_amethyst.impl.client.ResonantColours;
import java.util.function.Consumer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public class MoreUsefulAmethystClientNeoForge {

  public MoreUsefulAmethystClientNeoForge(final IEventBus modEventBus) {

    modEventBus.addListener((Consumer<FMLClientSetupEvent>) event -> MoreUsefulAmethystClient.init());
    modEventBus.addListener((Consumer<RegisterColorHandlersEvent.Block>) event -> event.register(ResonantColours.PIP, ResonantColours.pipBlocks()));

    // cutout comes from each model's render_type. vanilla's model-view matrix still holds the camera rotation here
    NeoForge.EVENT_BUS.addListener((Consumer<RenderLevelStageEvent>) event -> {

      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {

        return;
      }

      FrequencyOverlay.render(event.getCamera());
    });
  }
}

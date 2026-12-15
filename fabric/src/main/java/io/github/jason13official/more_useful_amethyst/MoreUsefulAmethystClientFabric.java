package io.github.jason13official.more_useful_amethyst;

import io.github.jason13official.more_useful_amethyst.impl.client.FrequencyOverlay;
import io.github.jason13official.more_useful_amethyst.impl.client.ResonancePulseParticle;
import io.github.jason13official.more_useful_amethyst.impl.client.ResonantColours;
import io.github.jason13official.more_useful_amethyst.impl.common.registry.ModBlocks;
import io.github.jason13official.more_useful_amethyst.impl.common.registry.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.renderer.RenderType;

public class MoreUsefulAmethystClientFabric implements ClientModInitializer {

  @Override
  public void onInitializeClient() {

    MoreUsefulAmethystClient.init();

    BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.AMETHYST_POWERED_RAIL, RenderType.cutout());
    BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CRYSTAL_LANTERN, RenderType.cutout());
    BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), ResonantColours.cutoutBlocks());

    ParticleFactoryRegistry.getInstance().register(ModParticles.RESONANCE_PULSE, ResonancePulseParticle.Provider::new);

    ColorProviderRegistry.BLOCK.register(ResonantColours.PIP, ResonantColours.pipBlocks());

    // vanilla's model-view matrix still holds the camera rotation here
    WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> FrequencyOverlay.render(context.camera()));
  }
}

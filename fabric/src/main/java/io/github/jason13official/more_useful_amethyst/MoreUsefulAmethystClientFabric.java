package io.github.jason13official.more_useful_amethyst;

import io.github.jason13official.more_useful_amethyst.impl.common.registry.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

public class MoreUsefulAmethystClientFabric implements ClientModInitializer {

  @Override
  public void onInitializeClient() {

    MoreUsefulAmethystClient.init();

    BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.AMETHYST_POWERED_RAIL, RenderType.cutout());
    BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CRYSTAL_LANTERN, RenderType.cutout());
  }
}

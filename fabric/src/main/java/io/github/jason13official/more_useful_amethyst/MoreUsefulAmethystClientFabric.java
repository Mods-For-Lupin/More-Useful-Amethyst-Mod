package io.github.jason13official.more_useful_amethyst;

import net.fabricmc.api.ClientModInitializer;

public class MoreUsefulAmethystClientFabric implements ClientModInitializer {

  @Override
  public void onInitializeClient() {

    MoreUsefulAmethystClient.init();
  }
}

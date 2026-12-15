package io.github.jason13official.more_useful_amethyst;

import io.github.jason13official.more_useful_amethyst.impl.common.ModConfig;
import io.github.jason13official.more_useful_amethyst.platform.Services;
import net.minecraft.resources.ResourceLocation;

public class MoreUsefulAmethyst {

  public static void init() {

    ModConfig.load(Services.PLATFORM.getConfigDirectory());

    // Sailing.register(Constants.MOD_ID, MonoLib.createFilename(Constants.MOD_ID, "1.21.1", "1.0.0"));
  }

  public static ResourceLocation identifier(final String path) {
    return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
  }
}
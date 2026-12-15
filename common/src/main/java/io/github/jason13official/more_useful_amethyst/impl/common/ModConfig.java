package io.github.jason13official.more_useful_amethyst.impl.common;

import io.github.jason13official.monolib.api.common.config.ConfigGetterSetter.Commented;
import io.github.jason13official.monolib.impl.common.config.ModConfigIO;
import io.github.jason13official.more_useful_amethyst.Constants;
import java.nio.file.Path;

/// common config (`config/more_useful_amethyst-common.toml`), read and written by MonoLib
public class ModConfig {

  private static final String FILENAME = Constants.MOD_ID + "-common.toml";

  private static boolean controlsEmitRedstone = true;
  public static Commented<Boolean> CONTROLS_EMIT_REDSTONE = new Commented<>(
      "controls_emit_redstone",
      () -> controlsEmitRedstone,
      value -> controlsEmitRedstone = value,
      "Whether the Resonant Lever, Button and Pressure Plate also output vanilla redstone, besides their frequency."
  );

  public static void load(Path configDirectory) {

    ModConfigIO.loadConfig(configDirectory, FILENAME, ModConfig.class);
  }

  public static boolean controlsEmitRedstone() {

    return controlsEmitRedstone;
  }
}

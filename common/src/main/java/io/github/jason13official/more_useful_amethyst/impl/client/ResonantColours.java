package io.github.jason13official.more_useful_amethyst.impl.client;

import io.github.jason13official.more_useful_amethyst.impl.common.registry.ModBlocks;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.Resonance;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.world.level.block.Block;

/// tint for the frequency pip (`tintindex 0`) on the resonant lever, button and pressure plate
public final class ResonantColours {

  public static final BlockColor PIP = (state, level, pos, tintIndex) -> {

    if (tintIndex != 0 || !state.hasProperty(Resonance.FREQUENCY)) {

      return -1;
    }

    return 0xFF000000 | Resonance.colour(state.getValue(Resonance.FREQUENCY));
  };

  public static Block[] pipBlocks() {

    return new Block[]{ModBlocks.RESONANT_LEVER, ModBlocks.RESONANT_BUTTON, ModBlocks.RESONANT_PRESSURE_PLATE};
  }

  /// every resonant block with a cutout model (planes, overlays)
  public static Block[] cutoutBlocks() {

    return new Block[]{
        ModBlocks.RESONANT_TRANSMITTER, ModBlocks.RESONANT_RECEIVER, ModBlocks.RESONANT_REPEATER, ModBlocks.RESONANT_TRANSDUCER,
        ModBlocks.RESONANT_OSCILLATOR, ModBlocks.RESONANT_CHIME, ModBlocks.RESONANT_LEVER, ModBlocks.RESONANT_BUTTON, ModBlocks.RESONANT_PRESSURE_PLATE};
  }
}

package io.github.jason13official.more_useful_amethyst.impl.common.resonance;

import net.minecraft.util.StringRepresentable;

/// how a receiver turns its channel into redstone
public enum ReceiverMode implements StringRepresentable {

  /// output follows the channel
  DIRECT("direct"),
  /// short pulse when the channel turns on
  PULSE("pulse"),
  /// output flips each time the channel turns on (t flip-flop)
  TOGGLE("toggle");

  private final String name;

  ReceiverMode(String name) {

    this.name = name;
  }

  public ReceiverMode next() {

    return values()[(ordinal() + 1) % values().length];
  }

  @Override
  public String getSerializedName() {

    return name;
  }
}

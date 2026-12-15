package io.github.jason13official.more_useful_amethyst.impl.common.resonance;

import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import io.github.jason13official.more_useful_amethyst.impl.common.block.ResonantReceiverBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/// resonance core: frequencies, range scans, tuning
///
/// channels live entirely in blockstates, so nothing is saved and nothing ticks.
/// emitters call `broadcast` when their output changes; listeners then rescan
public final class Resonance {

  public static final int MIN_FREQUENCY = 1;
  public static final int MAX_FREQUENCY = 15;
  public static final IntegerProperty FREQUENCY = IntegerProperty.create("frequency", MIN_FREQUENCY, MAX_FREQUENCY);

  /// default emitter range (cube radius); also the scan radius, so no emitter may exceed it
  public static final int RANGE = 8;

  /// redstone output of anything driven by resonance
  public static final int SIGNAL = 15;

  /// true if any emitter on `frequency` reaches `pos`
  public static boolean isChannelActive(ServerLevel level, BlockPos pos, int frequency) {

    boolean[] active = {false}; // ugly, ugly, UGLLYYY - BioShock

    scan(level, pos, (state, at) -> state.getBlock() instanceof ResonanceEmitter, (state, at) -> {

      if (active[0]) {

        return;
      }

      ResonanceEmitter emitter = (ResonanceEmitter) state.getBlock();

      if (!emitter.isEmitting(state) || emitter.getFrequency(state) != frequency) {

        return;
      }

      active[0] = reaches(at, pos, emitter.getRange(state));
    });

    return active[0];
  }

  /// tell every listener within range of `pos` that a channel may have changed
  public static void broadcast(ServerLevel level, BlockPos pos) {

    scan(level, pos, (state, at) -> state.getBlock() instanceof ResonanceListener, (state, at) -> ((ResonanceListener) state.getBlock()).onResonanceChanged(level, at, state));
  }

  /// true if a block of `type` touches `pos` face-to-face
  public static boolean isTouching(Level level, BlockPos pos, Class<?> type) {

    for (Direction direction : Direction.values()) {

      if (type.isInstance(level.getBlockState(pos.relative(direction)).getBlock())) {

        return true;
      }
    }

    return false;
  }

  /// Chebyshev (cube) distance check [Chebyshev](https://en.wikipedia.org/wiki/Chebyshev_distance)
  public static boolean reaches(BlockPos from, BlockPos to, int range) {

    return Math.abs(from.getX() - to.getX()) <= range && Math.abs(from.getY() - to.getY()) <= range && Math.abs(from.getZ() - to.getZ()) <= range;
  }

  /// step a frequency by `delta`, wrapping within 1..15
  public static int step(int frequency, int delta) {

    int span = MAX_FREQUENCY - MIN_FREQUENCY + 1;
    return Math.floorMod(frequency - MIN_FREQUENCY + delta, span) + MIN_FREQUENCY;
  }

  /// retune a block that has `FREQUENCY`; returns false if it has none
  public static boolean tune(Level level, BlockPos pos, BlockState state, Player player, int delta) {

    if (!state.hasProperty(FREQUENCY)) {

      return false;
    }

    if (level.isClientSide()) {

      return true;
    }

    int frequency = step(state.getValue(FREQUENCY), delta);
    level.setBlock(pos, state.setValue(FREQUENCY, frequency), Block.UPDATE_ALL);
    level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, pitch(frequency));
    showReadout(player, level.getBlockState(pos));
    return true;
  }

  /// action bar: frequency, range (emitters) and mode (receivers) TODO rough/temp only, not sure if I like this. might do a more custom HUD display when holding tuning fork / "picking" resonant blocks
  public static void showReadout(Player player, BlockState state) {

    if (player == null || !state.hasProperty(FREQUENCY)) {

      return;
    }

    MutableComponent text = Component.translatable("message.more_useful_amethyst.frequency", state.getValue(FREQUENCY));

    if (state.getBlock() instanceof ResonanceEmitter emitter) {

      text.append(" · ").append(Component.translatable("message.more_useful_amethyst.range", emitter.getRange(state)));
    }

    if (state.hasProperty(ResonantReceiverBlock.MODE)) {

      text.append(" · ").append(Component.translatable("message.more_useful_amethyst.mode." + state.getValue(ResonantReceiverBlock.MODE).getSerializedName()));
    }

    player.displayClientMessage(text, true);
  }

  /// chime pitch for a frequency: 1 -> 0.5, 8 -> 1.0, 15 -> 2.0
  public static float pitch(int frequency) {

    return (float) Math.pow(2.0, (frequency - 8) / 7.0);
  }

  /// visit loaded blocks within `RANGE` of `center` that match `filter`; never loads chunks TODO there's gotta be a better way...
  private static void scan(ServerLevel level, BlockPos center, BiPredicate<BlockState, BlockPos> filter, BiConsumer<BlockState, BlockPos> visitor) {

    int minX = center.getX() - RANGE;
    int minY = Math.max(center.getY() - RANGE, level.getMinBuildHeight());
    int minZ = center.getZ() - RANGE;
    int maxX = center.getX() + RANGE;
    int maxY = Math.min(center.getY() + RANGE, level.getMaxBuildHeight() - 1);
    int maxZ = center.getZ() + RANGE;
    BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

    for (int cx = SectionPos.blockToSectionCoord(minX); cx <= SectionPos.blockToSectionCoord(maxX); cx++) {

      for (int cz = SectionPos.blockToSectionCoord(minZ); cz <= SectionPos.blockToSectionCoord(maxZ); cz++) {

        LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);

        if (chunk == null) {

          continue;
        }

        for (int sy = SectionPos.blockToSectionCoord(minY); sy <= SectionPos.blockToSectionCoord(maxY); sy++) {

          LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(sy));

          if (section.hasOnlyAir() || !section.maybeHas(state -> state.getBlock() instanceof ResonanceEmitter || state.getBlock() instanceof ResonanceListener)) {

            continue;
          }

          int x0 = Math.max(minX, SectionPos.sectionToBlockCoord(cx));
          int x1 = Math.min(maxX, SectionPos.sectionToBlockCoord(cx) + 15);
          int y0 = Math.max(minY, SectionPos.sectionToBlockCoord(sy));
          int y1 = Math.min(maxY, SectionPos.sectionToBlockCoord(sy) + 15);
          int z0 = Math.max(minZ, SectionPos.sectionToBlockCoord(cz));
          int z1 = Math.min(maxZ, SectionPos.sectionToBlockCoord(cz) + 15);

          for (int x = x0; x <= x1; x++) {

            for (int y = y0; y <= y1; y++) {

              for (int z = z0; z <= z1; z++) {

                BlockState state = section.getBlockState(x & 15, y & 15, z & 15);
                at.set(x, y, z);

                if (filter.test(state, at)) {

                  visitor.accept(state, at.immutable());
                }
              }
            }
          }
        }
      }
    }
  }
}

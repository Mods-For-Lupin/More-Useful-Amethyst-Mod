package io.github.jason13official.more_useful_amethyst.impl.common.registry;

import io.github.jason13official.more_useful_amethyst.MoreUsefulAmethyst;
import io.github.jason13official.more_useful_amethyst.impl.common.block.AmethystPoweredRailBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.AmethystLampBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.AmethystPillarBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.AmethystSlabBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.AmethystStairBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.AmethystWallBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.ResonantButtonBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.ResonantChimeBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.ResonantLeverBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.ResonantOscillatorBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.ResonantPressurePlateBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.ResonantReceiverBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.ResonantRepeaterBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.ResonantTransducerBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.ResonantTransmitterBlock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {

  /// blocks that get a plain `BlockItem`, in creative tab order
  public static final Map<ResourceLocation, Block> BUILDING_BLOCKS = new LinkedHashMap<>();

  public static Block AMETHYST_POWERED_RAIL;

  public static Block SMOOTH_AMETHYST;
  public static Block SMOOTH_AMETHYST_STAIRS;
  public static Block SMOOTH_AMETHYST_SLAB;

  public static Block POLISHED_AMETHYST;
  public static Block POLISHED_AMETHYST_STAIRS;
  public static Block POLISHED_AMETHYST_SLAB;
  public static Block POLISHED_AMETHYST_WALL;

  public static Block AMETHYST_BRICKS;
  public static Block AMETHYST_BRICK_STAIRS;
  public static Block AMETHYST_BRICK_SLAB;
  public static Block AMETHYST_BRICK_WALL;
  public static Block CRACKED_AMETHYST_BRICKS;

  public static Block AMETHYST_TILES;
  public static Block AMETHYST_TILE_STAIRS;
  public static Block AMETHYST_TILE_SLAB;
  public static Block AMETHYST_TILE_WALL;
  public static Block CRACKED_AMETHYST_TILES;

  public static Block RESONANT_TRANSMITTER;
  public static Block RESONANT_RECEIVER;
  public static Block RESONANT_REPEATER;
  public static Block RESONANT_TRANSDUCER;
  public static Block RESONANT_OSCILLATOR;
  public static Block RESONANT_CHIME;
  public static Block RESONANT_LEVER;
  public static Block RESONANT_BUTTON;
  public static Block RESONANT_PRESSURE_PLATE;

  public static Block AMETHYST_LAMP;
  public static Block CRYSTAL_LANTERN;

  public static Block CHISELED_AMETHYST;
  public static Block AMETHYST_PILLAR;

  public static void register(BiConsumer<Block, ResourceLocation> consumer) {

    AMETHYST_POWERED_RAIL = new AmethystPoweredRailBlock(BlockBehaviour.Properties.of().noCollission().strength(0.7F).sound(SoundType.AMETHYST));
    consumer.accept(AMETHYST_POWERED_RAIL, MoreUsefulAmethyst.identifier("amethyst_powered_rail"));

    // same properties (and projectile chime) as vanilla amethyst_block; families mirror vanilla deepslate (legacy copies, walls force solid)
    SMOOTH_AMETHYST = building(consumer, "smooth_amethyst", new AmethystBlock(amethyst()));
    SMOOTH_AMETHYST_STAIRS = building(consumer, "smooth_amethyst_stairs", stairs(SMOOTH_AMETHYST));
    SMOOTH_AMETHYST_SLAB = building(consumer, "smooth_amethyst_slab", new AmethystSlabBlock(Properties.ofLegacyCopy(SMOOTH_AMETHYST)));

    POLISHED_AMETHYST = building(consumer, "polished_amethyst", new AmethystBlock(amethyst()));
    POLISHED_AMETHYST_STAIRS = building(consumer, "polished_amethyst_stairs", stairs(POLISHED_AMETHYST));
    POLISHED_AMETHYST_SLAB = building(consumer, "polished_amethyst_slab", new AmethystSlabBlock(Properties.ofLegacyCopy(POLISHED_AMETHYST)));
    POLISHED_AMETHYST_WALL = building(consumer, "polished_amethyst_wall", new AmethystWallBlock(Properties.ofLegacyCopy(POLISHED_AMETHYST).forceSolidOn()));

    AMETHYST_BRICKS = building(consumer, "amethyst_bricks", new AmethystBlock(amethyst()));
    AMETHYST_BRICK_STAIRS = building(consumer, "amethyst_brick_stairs", stairs(AMETHYST_BRICKS));
    AMETHYST_BRICK_SLAB = building(consumer, "amethyst_brick_slab", new AmethystSlabBlock(Properties.ofLegacyCopy(AMETHYST_BRICKS)));
    AMETHYST_BRICK_WALL = building(consumer, "amethyst_brick_wall", new AmethystWallBlock(Properties.ofLegacyCopy(AMETHYST_BRICKS).forceSolidOn()));
    CRACKED_AMETHYST_BRICKS = building(consumer, "cracked_amethyst_bricks", new AmethystBlock(Properties.ofLegacyCopy(AMETHYST_BRICKS)));

    AMETHYST_TILES = building(consumer, "amethyst_tiles", new AmethystBlock(amethyst()));
    AMETHYST_TILE_STAIRS = building(consumer, "amethyst_tile_stairs", stairs(AMETHYST_TILES));
    AMETHYST_TILE_SLAB = building(consumer, "amethyst_tile_slab", new AmethystSlabBlock(Properties.ofLegacyCopy(AMETHYST_TILES)));
    AMETHYST_TILE_WALL = building(consumer, "amethyst_tile_wall", new AmethystWallBlock(Properties.ofLegacyCopy(AMETHYST_TILES).forceSolidOn()));
    CRACKED_AMETHYST_TILES = building(consumer, "cracked_amethyst_tiles", new AmethystBlock(Properties.ofLegacyCopy(AMETHYST_TILES)));

    CHISELED_AMETHYST = building(consumer, "chiseled_amethyst", new AmethystBlock(amethyst()));
    AMETHYST_PILLAR = building(consumer, "amethyst_pillar", new AmethystPillarBlock(amethyst()));


    RESONANT_TRANSMITTER = building(consumer, "resonant_transmitter", new ResonantTransmitterBlock(device()));
    RESONANT_RECEIVER = building(consumer, "resonant_receiver", new ResonantReceiverBlock(device()));
    RESONANT_REPEATER = building(consumer, "resonant_repeater", new ResonantRepeaterBlock(device()));
    RESONANT_TRANSDUCER = building(consumer, "resonant_transducer", new ResonantTransducerBlock(device()));
    RESONANT_OSCILLATOR = building(consumer, "resonant_oscillator", new ResonantOscillatorBlock(device()));
    RESONANT_CHIME = building(consumer, "resonant_chime", new ResonantChimeBlock(device()));
    RESONANT_LEVER = building(consumer, "resonant_lever", new ResonantLeverBlock(Properties.ofFullCopy(Blocks.LEVER).sound(SoundType.AMETHYST)));
    RESONANT_BUTTON = building(consumer, "resonant_button", new ResonantButtonBlock(Properties.ofFullCopy(Blocks.STONE_BUTTON).sound(SoundType.AMETHYST)));
    RESONANT_PRESSURE_PLATE = building(consumer, "resonant_pressure_plate", new ResonantPressurePlateBlock(Properties.ofFullCopy(Blocks.STONE_PRESSURE_PLATE).mapColor(MapColor.COLOR_PURPLE).sound(SoundType.AMETHYST)));

    AMETHYST_LAMP = building(consumer, "amethyst_lamp", new AmethystLampBlock(Properties.ofFullCopy(Blocks.REDSTONE_LAMP)));
    CRYSTAL_LANTERN = building(consumer, "crystal_lantern", new LanternBlock(Properties.ofFullCopy(Blocks.SOUL_LANTERN)));
  }

  /// vanilla `amethyst_block` properties
  private static Properties amethyst() {

    return Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.5F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops();
  }

  /// resonant devices: amethyst, but shaped (not a full cube)
  private static Properties device() {

    return amethyst().noOcclusion();
  }

  /// same as vanilla `Blocks.legacyStair`
  private static Block stairs(Block base) {

    return new AmethystStairBlock(base.defaultBlockState(), Properties.ofLegacyCopy(base));
  }

  private static Block building(BiConsumer<Block, ResourceLocation> consumer, String name, Block block) {

    ResourceLocation id = MoreUsefulAmethyst.identifier(name);
    consumer.accept(block, id);
    BUILDING_BLOCKS.put(id, block);
    return block;
  }
}

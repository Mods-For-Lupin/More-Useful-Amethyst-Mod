package io.github.jason13official.more_useful_amethyst.impl.common.registry;

import io.github.jason13official.more_useful_amethyst.MoreUsefulAmethyst;
import io.github.jason13official.more_useful_amethyst.impl.common.block.AmethystPoweredRailBlock;
import io.github.jason13official.more_useful_amethyst.impl.common.block.AmethystStairBlock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {

  /// building blocks that get a plain `BlockItem`, in creative tab order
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

  public static Block CHISELED_AMETHYST;
  public static Block AMETHYST_PILLAR;

  public static void register(BiConsumer<Block, ResourceLocation> consumer) {

    AMETHYST_POWERED_RAIL = new AmethystPoweredRailBlock(BlockBehaviour.Properties.of().noCollission().strength(0.7F).sound(SoundType.AMETHYST));
    consumer.accept(AMETHYST_POWERED_RAIL, MoreUsefulAmethyst.identifier("amethyst_powered_rail"));

    // same properties as vanilla amethyst_block; families mirror vanilla deepslate (legacy copies, walls force solid)
    SMOOTH_AMETHYST = building(consumer, "smooth_amethyst", new Block(amethyst()));
    SMOOTH_AMETHYST_STAIRS = building(consumer, "smooth_amethyst_stairs", stairs(SMOOTH_AMETHYST));
    SMOOTH_AMETHYST_SLAB = building(consumer, "smooth_amethyst_slab", new SlabBlock(Properties.ofLegacyCopy(SMOOTH_AMETHYST)));

    POLISHED_AMETHYST = building(consumer, "polished_amethyst", new Block(amethyst()));
    POLISHED_AMETHYST_STAIRS = building(consumer, "polished_amethyst_stairs", stairs(POLISHED_AMETHYST));
    POLISHED_AMETHYST_SLAB = building(consumer, "polished_amethyst_slab", new SlabBlock(Properties.ofLegacyCopy(POLISHED_AMETHYST)));
    POLISHED_AMETHYST_WALL = building(consumer, "polished_amethyst_wall", new WallBlock(Properties.ofLegacyCopy(POLISHED_AMETHYST).forceSolidOn()));

    AMETHYST_BRICKS = building(consumer, "amethyst_bricks", new Block(amethyst()));
    AMETHYST_BRICK_STAIRS = building(consumer, "amethyst_brick_stairs", stairs(AMETHYST_BRICKS));
    AMETHYST_BRICK_SLAB = building(consumer, "amethyst_brick_slab", new SlabBlock(Properties.ofLegacyCopy(AMETHYST_BRICKS)));
    AMETHYST_BRICK_WALL = building(consumer, "amethyst_brick_wall", new WallBlock(Properties.ofLegacyCopy(AMETHYST_BRICKS).forceSolidOn()));
    CRACKED_AMETHYST_BRICKS = building(consumer, "cracked_amethyst_bricks", new Block(Properties.ofLegacyCopy(AMETHYST_BRICKS)));

    AMETHYST_TILES = building(consumer, "amethyst_tiles", new Block(amethyst()));
    AMETHYST_TILE_STAIRS = building(consumer, "amethyst_tile_stairs", stairs(AMETHYST_TILES));
    AMETHYST_TILE_SLAB = building(consumer, "amethyst_tile_slab", new SlabBlock(Properties.ofLegacyCopy(AMETHYST_TILES)));
    AMETHYST_TILE_WALL = building(consumer, "amethyst_tile_wall", new WallBlock(Properties.ofLegacyCopy(AMETHYST_TILES).forceSolidOn()));
    CRACKED_AMETHYST_TILES = building(consumer, "cracked_amethyst_tiles", new Block(Properties.ofLegacyCopy(AMETHYST_TILES)));

    CHISELED_AMETHYST = building(consumer, "chiseled_amethyst", new Block(amethyst()));
    AMETHYST_PILLAR = building(consumer, "amethyst_pillar", new RotatedPillarBlock(amethyst()));
  }

  /// vanilla `amethyst_block` properties
  private static Properties amethyst() {

    return Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.5F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops();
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

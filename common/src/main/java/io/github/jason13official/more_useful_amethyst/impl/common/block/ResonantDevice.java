package io.github.jason13official.more_useful_amethyst.impl.common.block;

import io.github.jason13official.more_useful_amethyst.impl.common.registry.ModItems;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/// shared bits of the resonant device family (4 px base, display window on the front)
public final class ResonantDevice {

  public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

  /// the shared 4 px base every device stands on
  public static final VoxelShape BASE = Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0);

  /// base plus a centred body; bodies stay inside x/z 1..15 so one shape fits every facing
  public static VoxelShape shape(double inset, double top) {

    return Shapes.or(BASE, Block.box(inset, 4.0, inset, 16.0 - inset, top, 16.0 - inset));
  }

  /// display window faces the player, like a furnace
  public static BlockState facePlayer(BlockState state, BlockPlaceContext context) {

    return state.setValue(FACING, context.getHorizontalDirection().getOpposite());
  }

  public static BlockState rotate(BlockState state, Rotation rotation) {

    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  public static BlockState mirror(BlockState state, Mirror mirror) {

    return state.rotate(mirror.getRotation(state.getValue(FACING)));
  }

  /// the tuning fork is handled by the item, never by the block
  public static boolean isTuningFork(ItemStack stack) {

    return stack.is(ModItems.TUNING_FORK);
  }

  /// `useItemOn` result that hands tuning fork clicks to the item
  public static ItemInteractionResult forkPassthrough(ItemStack stack, ItemInteractionResult otherwise) {

    if (isTuningFork(stack)) {

      return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    return otherwise;
  }
}

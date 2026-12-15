package io.github.jason13official.more_useful_amethyst.impl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.jason13official.more_useful_amethyst.impl.common.registry.ModItems;
import io.github.jason13official.more_useful_amethyst.impl.common.resonance.Resonance;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/// frequency cards (white number on a gray square) fixed to the side of the block nearest the player
///
/// - the resonant block under the crosshair ("picked") gets a card
/// - holding the tuning fork shows cards on every resonant block within `Resonance.RANGE` TODO i'm a failure it's not working anymore (I think?)
///
/// read the frequency straight from the blockstate; no block entities or packets.
/// 
/// loaders call `render` from a world-render hook that runs while vanilla's model-view
/// matrix still holds the camera rotation (fabric `AFTER_TRANSLUCENT`, neoforge `AFTER_PARTICLES`)
public final class FrequencyOverlay {

  /// gray square behind the number (argb)
  public static final int BACKGROUND = 0xC0404048;
  public static final int TEXT = 0xFFFFFFFF;

  /// world units per font pixel (name tags use 0.025)
  public static final float SCALE = 0.02F;

  /// gap between the card and the block's shape (avoids z-fighting)
  public static final double GAP = 0.01;

  /// number's offset in front of the square, in font pixels (0.01 blocks)
  public static final float TEXT_LIFT = 0.5F;

  /// lowest card centre, for flat blocks like the pressure plate
  public static final double MIN_HEIGHT = 0.15;

  /// game ticks between rescans of nearby blocks
  public static final int RESCAN_TICKS = 5;

  private static final List<BlockPos> NEARBY = new ArrayList<>();
  private static long lastScan = Long.MIN_VALUE;

  public static void render(Camera camera) {

    Minecraft minecraft = Minecraft.getInstance();
    ClientLevel level = minecraft.level;
    LocalPlayer player = minecraft.player;

    if (level == null || player == null || minecraft.options.hideGui) {

      return;
    }

    MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
    Vec3 eye = camera.getPosition();
    BlockPos aimed = aimedResonantBlock(minecraft, level);

    if (aimed != null) {

      drawCard(camera, buffers, level, aimed);
    }

    if (isHoldingFork(player)) {

      rescan(level, player.blockPosition());

      for (BlockPos pos : NEARBY) {

        if (pos.equals(aimed) || !level.getBlockState(pos).hasProperty(Resonance.FREQUENCY)) {

          continue;
        }

        drawCard(camera, buffers, level, pos);
      }
    }

    buffers.endBatch();
  }

  private static BlockPos aimedResonantBlock(Minecraft minecraft, ClientLevel level) {

    if (!(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {

      return null;
    }

    if (!level.getBlockState(hit.getBlockPos()).hasProperty(Resonance.FREQUENCY)) {

      return null;
    }

    return hit.getBlockPos();
  }

  private static boolean isHoldingFork(LocalPlayer player) {

    return player.getMainHandItem().is(ModItems.TUNING_FORK) || player.getOffhandItem().is(ModItems.TUNING_FORK);
  }

  /// collects resonant blocks around `center`; cheap enough every few ticks (17^3 lookups)
  private static void rescan(ClientLevel level, BlockPos center) {

    long now = level.getGameTime();

    if (now - lastScan < RESCAN_TICKS && now >= lastScan) {

      return;
    }

    lastScan = now;
    NEARBY.clear();

    for (BlockPos pos : BlockPos.betweenClosed(center.offset(-Resonance.RANGE, -Resonance.RANGE, -Resonance.RANGE), center.offset(Resonance.RANGE, Resonance.RANGE, Resonance.RANGE))) {

      if (!level.getBlockState(pos).hasProperty(Resonance.FREQUENCY)) {

        continue;
      }

      NEARBY.add(pos.immutable());
    }
  }

  /// flat card on the block's side nearest the camera, just outside its shape, half way up
  private static void drawCard(Camera camera, MultiBufferSource buffers, ClientLevel level, BlockPos pos) {

    BlockState state = level.getBlockState(pos);
    VoxelShape shape = state.getShape(level, pos);

    if (shape.isEmpty()) {

      return;
    }

    AABB box = shape.bounds();
    Vec3 eye = camera.getPosition();
    Direction side = nearestSide(pos, eye);
    double x = side.getAxis() == Direction.Axis.X ? (side.getStepX() > 0 ? box.maxX : box.minX) + side.getStepX() * GAP : (box.minX + box.maxX) / 2.0;
    double z = side.getAxis() == Direction.Axis.Z ? (side.getStepZ() > 0 ? box.maxZ : box.minZ) + side.getStepZ() * GAP : (box.minZ + box.maxZ) / 2.0;
    double y = Math.max(box.maxY / 2.0, MIN_HEIGHT);

    Font font = Minecraft.getInstance().font;
    String text = Integer.toString(state.getValue(Resonance.FREQUENCY));
    PoseStack pose = new PoseStack();

    pose.translate(pos.getX() + x - eye.x, pos.getY() + y - eye.y, pos.getZ() + z - eye.z);
    // unrotated text reads from +z (south); turn it to face `side`
    pose.mulPose(Axis.YP.rotationDegrees(-side.toYRot()));
    pose.scale(SCALE, -SCALE, SCALE);

    float textX = -font.width(text) / 2.0F;
    float textY = -font.lineHeight / 2.0F;
    // the font's own background quad sits in front of the text (+z here) and hides it up close,
    // so draw the square first, then the number again slightly towards the viewer
    font.drawInBatch(text, textX, textY, 0, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, BACKGROUND, LightTexture.FULL_BRIGHT);
    pose.translate(0.0F, 0.0F, TEXT_LIFT);
    font.drawInBatch(text, textX, textY, TEXT, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
  }

  /// horizontal side of `pos` facing `eye` (largest horizontal offset wins)
  private static Direction nearestSide(BlockPos pos, Vec3 eye) {

    double dx = eye.x - (pos.getX() + 0.5);
    double dz = eye.z - (pos.getZ() + 0.5);

    if (Math.abs(dx) > Math.abs(dz)) {

      return dx > 0 ? Direction.EAST : Direction.WEST;
    }

    return dz > 0 ? Direction.SOUTH : Direction.NORTH;
  }
}

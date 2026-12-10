package io.github.jason13official.more_useful_amethyst.mixin;

import io.github.jason13official.more_useful_amethyst.impl.common.block.AmethystPoweredRailBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/// vanilla only recognises `Blocks.POWERED_RAIL` by identity and ignores per-rail max speed; NeoForge patches both.
/// this replicates the NeoForge behavior on Fabric for our powered rail: braking when unpowered, the base boost / kickstart when powered, and our higher max speed
@Mixin(AbstractMinecart.class)
public abstract class FabricAbstractMinecartMixin {

  @Unique
  private boolean more_useful_amethyst$onAmethystRail = false;

  @Inject(method = "moveAlongTrack", at = @At("HEAD"))
  private void more_useful_amethyst$moveAlongTrackHead(BlockPos pos, BlockState state, CallbackInfo ci) {

    more_useful_amethyst$onAmethystRail = state.getBlock() instanceof AmethystPoweredRailBlock;

    if (!more_useful_amethyst$onAmethystRail || state.getValue(PoweredRailBlock.POWERED)) {

      return;
    }

    AbstractMinecart self = (AbstractMinecart) (Object) this;

    // vanilla brakes after adding the slope nudge, so we predict the nudge and brake the nudged motion
    Vec3 nudge = more_useful_amethyst$slopeNudge(state.getValue(PoweredRailBlock.SHAPE), self.isInWater());
    Vec3 motion = self.getDeltaMovement();
    Vec3 nudged = motion.add(nudge);

    // vanilla skips braking while a riding player pushes a (nearly) stopped cart
    Entity passenger = self.getFirstPassenger();
    if (passenger instanceof Player && passenger.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4 && nudged.horizontalDistanceSqr() < 0.01) {
      
      return;
    }

    // subtract the nudge again, vanilla re-adds it right after this injection
    // vertical motion is zeroed in both cases, same as vanilla (`Vec3.ZERO` / `multiply(0.5, 0.0, 0.5)`)
    if (nudged.horizontalDistance() < 0.03) {
      self.setDeltaMovement(-nudge.x, 0.0, -nudge.z);
    } else {
      self.setDeltaMovement(nudged.x * 0.5 - nudge.x, 0.0, nudged.z * 0.5 - nudge.z);
    }
  }

  @Inject(method = "moveAlongTrack", at = @At("TAIL"))
  private void more_useful_amethyst$moveAlongTrackTail(BlockPos pos, BlockState state, CallbackInfo ci) {

    // clear the flag before any early return, so getMaxSpeed outside moveAlongTrack stays vanilla
    boolean onAmethystRail = more_useful_amethyst$onAmethystRail;
    more_useful_amethyst$onAmethystRail = false;

    if (!onAmethystRail || !state.getValue(PoweredRailBlock.POWERED)) {

      return;
    }

    AbstractMinecart self = (AbstractMinecart) (Object) this;

    Vec3 motion = self.getDeltaMovement();
    double speed = motion.horizontalDistance();

    if (speed > 0.01) {

      self.setDeltaMovement(motion.add(motion.x / speed * 0.06, 0.0, motion.z / speed * 0.06));
      return;
    }

    // kickstart off an adjacent solid block, same as vanilla
    Level level = self.level();
    RailShape shape = state.getValue(PoweredRailBlock.SHAPE);
    double x = motion.x;
    double z = motion.z;

    if (shape == RailShape.EAST_WEST) {

      if (more_useful_amethyst$isConductor(level, pos.west())) {
        x = 0.02;
      } else if (more_useful_amethyst$isConductor(level, pos.east())) {
        x = -0.02;
      }
    } else if (shape == RailShape.NORTH_SOUTH) {

      if (more_useful_amethyst$isConductor(level, pos.north())) {
        z = 0.02;
      } else if (more_useful_amethyst$isConductor(level, pos.south())) {
        z = -0.02;
      }
    }

    self.setDeltaMovement(x, motion.y, z);
  }

  @Inject(method = "getMaxSpeed", at = @At("RETURN"), cancellable = true)
  private void more_useful_amethyst$amethystRailMaxSpeed(CallbackInfoReturnable<Double> cir) {

    if (!more_useful_amethyst$onAmethystRail) {

      return;
    }

    AbstractMinecart self = (AbstractMinecart) (Object) this;
    cir.setReturnValue(self.isInWater() ? AmethystPoweredRailBlock.MAX_SPEED / 2.0 : AmethystPoweredRailBlock.MAX_SPEED);
  }

  /// the downhill push vanilla `moveAlongTrack` adds on ascending rails
  @Unique
  private static Vec3 more_useful_amethyst$slopeNudge(RailShape shape, boolean inWater) {

    double d = inWater ? 0.0078125 * 0.2 : 0.0078125;

    return switch (shape) {
      case ASCENDING_EAST -> new Vec3(-d, 0.0, 0.0);
      case ASCENDING_WEST -> new Vec3(d, 0.0, 0.0);
      case ASCENDING_NORTH -> new Vec3(0.0, 0.0, d);
      case ASCENDING_SOUTH -> new Vec3(0.0, 0.0, -d);
      default -> Vec3.ZERO;
    };
  }

  @Unique
  private static boolean more_useful_amethyst$isConductor(Level level, BlockPos pos) {

    return level.getBlockState(pos).isRedstoneConductor(level, pos);
  }
}

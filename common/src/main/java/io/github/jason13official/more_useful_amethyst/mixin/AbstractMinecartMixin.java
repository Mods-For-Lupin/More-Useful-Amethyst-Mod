package io.github.jason13official.more_useful_amethyst.mixin;

import io.github.jason13official.more_useful_amethyst.impl.common.block.AmethystPoweredRailBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/// actually apply the extra acceleration of our powered rail, on top of regular boost
@Mixin(AbstractMinecart.class)
public abstract class AbstractMinecartMixin {

  @Inject(method = "moveAlongTrack", at = @At("TAIL"))
  private void more_useful_amethyst$amethystRailBoost(BlockPos pos, BlockState state, CallbackInfo ci) {


    if (!(state.getBlock() instanceof AmethystPoweredRailBlock) && !(state.getValue(PoweredRailBlock.POWERED))) {

      return;
    }

    AbstractMinecart self = (AbstractMinecart) (Object) this;

    Vec3 motion = self.getDeltaMovement();
    double speed = motion.horizontalDistance();

    if (speed <= 0.01) {

      return;
    }

    double boost = AmethystPoweredRailBlock.EXTRA_BOOST;
    self.setDeltaMovement(motion.add(motion.x / speed * boost, 0.0, motion.z / speed * boost));
  }
}

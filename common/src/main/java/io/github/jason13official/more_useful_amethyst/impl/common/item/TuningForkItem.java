package io.github.jason13official.more_useful_amethyst.impl.common.item;

import io.github.jason13official.more_useful_amethyst.impl.common.resonance.Resonance;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/// click a resonant block: frequency +1. sneak-click: -1.
public class TuningForkItem extends Item {

  public TuningForkItem(Properties properties) {

    super(properties);
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {

    Level level = context.getLevel();
    Player player = context.getPlayer();
    int delta = player != null && player.isSecondaryUseActive() ? -1 : 1;

    if (!Resonance.tune(level, context.getClickedPos(), level.getBlockState(context.getClickedPos()), player, delta)) {

      return InteractionResult.PASS;
    }

    return InteractionResult.sidedSuccess(level.isClientSide());
  }
}

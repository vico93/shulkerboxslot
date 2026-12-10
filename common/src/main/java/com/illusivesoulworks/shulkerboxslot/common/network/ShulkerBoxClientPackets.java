package com.illusivesoulworks.shulkerboxslot.common.network;

import com.illusivesoulworks.shulkerboxslot.AnimProgressComponent;
import com.illusivesoulworks.shulkerboxslot.ShulkerBoxSlotCommonMod;
import com.illusivesoulworks.shulkerboxslot.platform.Services;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity.AnimationStatus;

public class ShulkerBoxClientPackets {

  public static void handle(SPayloadSyncAnimation payload) {
    ClientLevel world = Minecraft.getInstance().level;

    if (world == null) {
      return;
    }
    Entity entity = world.getEntity(payload.entityId());

    if (!(entity instanceof LivingEntity livingEntity)) {
      return;
    }
    TrinketSlotAccess slot = TrinketsApi.getAttachment(livingEntity).getSlotAccess(payload.slot());
    if (slot == null) {
      return;
    }
    ItemStack stack = slot.get();
    if (ShulkerBoxSlotCommonMod.isShulkerBox(stack.getItem())) {
      AnimationStatus status = payload.isClosing() ? AnimationStatus.CLOSING : AnimationStatus.OPENING;
      stack.update(Services.INSTANCE.getAnimationComponent(), AnimProgressComponent.CLOSED,
          animation -> animation.withStatus(status));
    }
  }
}

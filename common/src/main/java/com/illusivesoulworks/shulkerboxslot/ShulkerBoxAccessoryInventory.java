/*
 * Copyright (C) 2019-2022 Illusive Soulworks
 *
 * Shulker Box Slot is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * any later version.
 *
 * Shulker Box Slot is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Shulker Box Slot.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.illusivesoulworks.shulkerboxslot;

import com.illusivesoulworks.shulkerboxslot.common.network.SPayloadSyncAnimation;
import com.illusivesoulworks.shulkerboxslot.platform.Services;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketSlotReference;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.SeededContainerLoot;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity.AnimationStatus;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public class ShulkerBoxAccessoryInventory extends SimpleContainer implements MenuProvider {

  public static final int SIZE = 27;
  private final ItemStack box;
  private final TrinketSlotReference slot;
  private boolean open;

  public ShulkerBoxAccessoryInventory(TrinketSlotAccess slot) {
    super(SIZE);
    this.box = slot.get();
    this.slot = slot.reference();
  }

  @Override
  public void startOpen(ContainerUser user) {
    if (!(user instanceof ServerPlayer player) || player.isSpectator()) {
      return;
    }
    SeededContainerLoot loot = box.get(DataComponents.CONTAINER_LOOT);
    if (loot == null) {
      box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(getItems());
    } else {
      var level = player.level();
      var table = level.getServer().reloadableRegistries().getLootTable(loot.lootTable());
      CriteriaTriggers.GENERATE_LOOT.trigger(player, loot.lootTable());
      var params = new LootParams.Builder(level)
          .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(player.blockPosition()))
          .withParameter(LootContextParams.THIS_ENTITY, player).withLuck(player.getLuck());
      table.fill(this, params.create(LootContextParamSets.CHEST), loot.seed());
      box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItems()));
      box.remove(DataComponents.CONTAINER_LOOT);
    }
    open = true;
    animate(player, false);
  }

  @Override
  public void setChanged() {
    if (open) {
      box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItems()));
    }
  }

  @Override
  public void stopOpen(ContainerUser user) {
    if (open && user instanceof ServerPlayer player) {
      setChanged();
      open = false;
      animate(player, true);
    }
  }

  private void animate(ServerPlayer player, boolean closing) {
    box.update(Services.INSTANCE.getAnimationComponent(), AnimProgressComponent.CLOSED,
        animation -> animation.withStatus(closing ? AnimationStatus.CLOSING : AnimationStatus.OPENING));
    if (stillValid(player)) {
      Services.INSTANCE.sendSyncPacket(new SPayloadSyncAnimation(player.getId(), slot, closing), player);
    }
    player.level().playSound(null, player.blockPosition(),
        closing ? SoundEvents.SHULKER_BOX_CLOSE : SoundEvents.SHULKER_BOX_OPEN,
        SoundSource.BLOCKS, 0.5F, player.getRandom().nextFloat() * 0.1F + 0.9F);
  }

  @Override
  public boolean stillValid(Player player) {
    TrinketSlotAccess equipped = TrinketsApi.getAttachment(player).getSlotAccess(slot);
    return equipped != null && equipped.get() == box && box.getCount() == 1;
  }

  @Override
  public boolean canPlaceItem(int index, ItemStack stack) {
    return stack.getItem().canFitInsideContainerItems();
  }

  @Override
  public Component getDisplayName() {
    return box.getHoverName();
  }

  @Override
  public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
    return new ShulkerBoxMenu(id, inventory, this);
  }
}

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
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Shulker Box Slot.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.illusivesoulworks.shulkerboxslot;

import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;

public class ShulkerBoxSlotCommonMod {

  public static boolean isShulkerBox(Item item) {
    Block block = Block.byItem(item);
    return block instanceof ShulkerBoxBlock;
  }

  public static void forEachShulkerBox(Consumer<Item> action) {
    action.accept(Items.SHULKER_BOX);
    Items.DYED_SHULKER_BOX.forEach(action);
  }

  public static Optional<TrinketSlotAccess> findEquippedBox(LivingEntity entity) {
    return TrinketsApi.getAttachment(entity).findFirst(stack -> stack.getCount() == 1
        && isShulkerBox(stack.getItem())
        && stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).size()
            <= ShulkerBoxAccessoryInventory.SIZE, true);
  }
}

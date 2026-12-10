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

package com.illusivesoulworks.shulkerboxslot.common;

import com.illusivesoulworks.shulkerboxslot.AnimProgressComponent;
import com.illusivesoulworks.shulkerboxslot.platform.Services;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class TrinketShulkerBox implements TrinketCallback {

  @Override
  public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
    var type = Services.INSTANCE.getAnimationComponent();
    AnimProgressComponent animation = stack.get(type);
    if (animation != null) {
      AnimProgressComponent next = animation.tick();
      if (next != animation) {
        stack.set(type, next);
      }
    }
  }

  @Override
  public boolean canEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
    return stack.getCount() == 1;
  }
}

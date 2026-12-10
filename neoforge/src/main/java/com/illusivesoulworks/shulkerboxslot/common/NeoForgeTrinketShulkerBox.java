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

import eu.pb4.trinkets.api.TrinketSlotAccess;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class NeoForgeTrinketShulkerBox extends TrinketShulkerBox {

  @Override
  public Optional<Holder<SoundEvent>> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
    return Optional.of(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SHULKER_BOX_CLOSE));
  }

  @Override
  public boolean canEquipFromUse(ItemStack stack, LivingEntity entity) {
    return stack.getCount() == 1;
  }
}

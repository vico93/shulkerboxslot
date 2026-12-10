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

package com.illusivesoulworks.shulkerboxslot.platform;

import com.illusivesoulworks.shulkerboxslot.AnimProgressComponent;
import com.illusivesoulworks.shulkerboxslot.ShulkerBoxSlotFabricMod;
import com.illusivesoulworks.shulkerboxslot.common.network.SPayloadSyncAnimation;
import com.illusivesoulworks.shulkerboxslot.platform.services.ICommonPlatform;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerPlayer;

public class FabricCommonPlatform implements ICommonPlatform {
  @Override
  public DataComponentType<AnimProgressComponent> getAnimationComponent() {
    return ShulkerBoxSlotFabricMod.ANIM_PROGRESS;
  }

  @Override
  public void sendSyncPacket(SPayloadSyncAnimation packet, ServerPlayer player) {
    ServerPlayNetworking.send(player, packet);
    PlayerLookup.tracking(player).forEach(viewer -> ServerPlayNetworking.send(viewer, packet));
  }
}

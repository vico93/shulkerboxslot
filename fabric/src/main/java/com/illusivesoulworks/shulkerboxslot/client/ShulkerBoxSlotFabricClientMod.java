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

package com.illusivesoulworks.shulkerboxslot.client;

import com.illusivesoulworks.shulkerboxslot.ShulkerBoxSlotConstants;
import com.illusivesoulworks.shulkerboxslot.common.network.SPayloadSyncAnimation;
import com.illusivesoulworks.shulkerboxslot.common.network.ShulkerBoxClientPackets;
import fuzs.forgeconfigapiport.fabric.api.v6.client.ConfigScreenFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

public class ShulkerBoxSlotFabricClientMod implements ClientModInitializer {

  @Override
  public void onInitializeClient() {
    ShulkerBoxSlotKeyRegistry.setup(KeyMapping.Category.register(ShulkerBoxSlotKeyRegistry.CATEGORY_ID));
    KeyMappingHelper.registerKeyMapping(ShulkerBoxSlotKeyRegistry.openShulkerBox, KeyMappingContext.IN_GAME);
    ClientTickEvents.END_CLIENT_TICK.register(client -> ShulkerBoxSlotClientEvents.clientTick());
    ClientPlayNetworking.registerGlobalReceiver(SPayloadSyncAnimation.TYPE,
        (payload, context) -> ShulkerBoxClientPackets.handle(payload));
    ConfigScreenFactoryRegistry.INSTANCE.register(ShulkerBoxSlotConstants.MOD_ID);
    TrinketShulkerBoxRenderer.register();
  }
}

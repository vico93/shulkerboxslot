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

import com.illusivesoulworks.shulkerboxslot.client.TrinketShulkerBoxRenderer;
import com.illusivesoulworks.shulkerboxslot.client.ShulkerBoxSlotClientEvents;
import com.illusivesoulworks.shulkerboxslot.client.ShulkerBoxSlotKeyRegistry;
import com.illusivesoulworks.shulkerboxslot.common.network.SPayloadSyncAnimation;
import com.illusivesoulworks.shulkerboxslot.common.network.ShulkerBoxClientPackets;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = ShulkerBoxSlotConstants.MOD_ID, dist = Dist.CLIENT)
public class ShulkerBoxSlotNeoForgeClientMod {

  public ShulkerBoxSlotNeoForgeClientMod(IEventBus eventBus, ModContainer container) {
    eventBus.addListener(this::registerKeys);
    eventBus.addListener(this::clientSetup);
    eventBus.addListener(this::registerClientPackets);
    container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    NeoForge.EVENT_BUS.addListener(this::clientTick);
  }

  private void registerKeys(final RegisterKeyMappingsEvent evt) {
    var category = new KeyMapping.Category(ShulkerBoxSlotKeyRegistry.CATEGORY_ID);
    evt.registerCategory(category);
    ShulkerBoxSlotKeyRegistry.setup(category);
    ShulkerBoxSlotKeyRegistry.openShulkerBox.setKeyConflictContext(new IKeyConflictContext() {
      @Override
      public boolean isActive() {
        var player = Minecraft.getInstance().player;
        return player != null && player.containerMenu == player.inventoryMenu
            && ShulkerBoxSlotCommonMod.findEquippedBox(player).isPresent();
      }

      @Override
      public boolean conflicts(IKeyConflictContext other) {
        return false;
      }
    });
    evt.register(ShulkerBoxSlotKeyRegistry.openShulkerBox);
  }

  private void clientTick(ClientTickEvent.Post evt) {
    ShulkerBoxSlotClientEvents.clientTick();
  }

  private void clientSetup(final FMLClientSetupEvent evt) {
    evt.enqueueWork(TrinketShulkerBoxRenderer::register);
  }

  private void registerClientPackets(RegisterClientPayloadHandlersEvent evt) {
    evt.register(SPayloadSyncAnimation.TYPE, (payload, context) -> ShulkerBoxClientPackets.handle(payload));
  }
}

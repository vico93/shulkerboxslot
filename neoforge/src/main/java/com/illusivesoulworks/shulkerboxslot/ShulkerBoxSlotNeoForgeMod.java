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

import com.illusivesoulworks.shulkerboxslot.common.NeoForgeTrinketShulkerBox;
import com.illusivesoulworks.shulkerboxslot.common.network.CPayloadOpenShulkerBox;
import com.illusivesoulworks.shulkerboxslot.common.network.SPayloadSyncAnimation;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(ShulkerBoxSlotConstants.MOD_ID)
public class ShulkerBoxSlotNeoForgeMod {

  public static final DeferredRegister.DataComponents DATA_COMPONENTS =
      DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ShulkerBoxSlotConstants.MOD_ID);
  public static final DeferredHolder<DataComponentType<?>, DataComponentType<AnimProgressComponent>>
      ANIM_PROGRESS = DATA_COMPONENTS.registerComponentType(
      "animation_progress",
      builder -> builder
          .persistent(AnimProgressComponent.CODEC)
          .networkSynchronized(AnimProgressComponent.STREAM_CODEC)
  );

  public ShulkerBoxSlotNeoForgeMod(IEventBus eventBus, ModContainer container) {
    DATA_COMPONENTS.register(eventBus);
    eventBus.addListener(this::setup);
    eventBus.addListener(this::registerPayloadHandler);
    container.registerConfig(ModConfig.Type.SYNCED, ShulkerBoxSlotConfig.SERVER_SPEC, ShulkerBoxSlotConfig.FILE_NAME);
  }

  private void setup(final FMLCommonSetupEvent evt) {
    evt.enqueueWork(() -> {
      var callback = new NeoForgeTrinketShulkerBox();
      ShulkerBoxSlotCommonMod.forEachShulkerBox(item -> TrinketCallback.setCallback(item, callback));
    });
  }

  private void registerPayloadHandler(final RegisterPayloadHandlersEvent evt) {
    evt.registrar("2")
        .playToClient(SPayloadSyncAnimation.TYPE, SPayloadSyncAnimation.STREAM_CODEC)
        .playToServer(CPayloadOpenShulkerBox.TYPE, CPayloadOpenShulkerBox.STREAM_CODEC, (payload, context) -> {
          if (context.player() instanceof ServerPlayer player) {
            CPayloadOpenShulkerBox.handle(player);
          }
        });
  }
}

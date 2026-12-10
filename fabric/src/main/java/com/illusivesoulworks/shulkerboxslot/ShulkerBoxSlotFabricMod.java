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

import com.illusivesoulworks.shulkerboxslot.common.TrinketShulkerBox;
import com.illusivesoulworks.shulkerboxslot.common.network.CPayloadOpenShulkerBox;
import com.illusivesoulworks.shulkerboxslot.common.network.SPayloadSyncAnimation;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import fuzs.forgeconfigapiport.fabric.api.v6.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class ShulkerBoxSlotFabricMod implements ModInitializer {

  public static final DataComponentType<AnimProgressComponent> ANIM_PROGRESS =
      Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
          Identifier.fromNamespaceAndPath(ShulkerBoxSlotConstants.MOD_ID,
              "animation_progress"),
          DataComponentType.<AnimProgressComponent>builder().persistent(AnimProgressComponent.CODEC)
              .networkSynchronized(AnimProgressComponent.STREAM_CODEC).build()
      );

  @Override
  public void onInitialize() {
    ConfigRegistry.INSTANCE.register(ShulkerBoxSlotConstants.MOD_ID, ModConfig.Type.SYNCED,
        ShulkerBoxSlotConfig.SERVER_SPEC, ShulkerBoxSlotConfig.FILE_NAME);
    var callback = new TrinketShulkerBox();
    ShulkerBoxSlotCommonMod.forEachShulkerBox(item -> TrinketCallback.setCallback(item, callback));
    PayloadTypeRegistry.serverboundPlay()
        .register(CPayloadOpenShulkerBox.TYPE, CPayloadOpenShulkerBox.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPayloadSyncAnimation.TYPE, SPayloadSyncAnimation.STREAM_CODEC);
    ServerPlayNetworking.registerGlobalReceiver(CPayloadOpenShulkerBox.TYPE,
        (payload, context) -> CPayloadOpenShulkerBox.handle(context.player()));
  }
}

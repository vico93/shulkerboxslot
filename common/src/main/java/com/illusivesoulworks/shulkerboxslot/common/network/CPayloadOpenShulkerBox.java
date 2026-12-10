package com.illusivesoulworks.shulkerboxslot.common.network;

import com.illusivesoulworks.shulkerboxslot.ShulkerBoxAccessoryInventory;
import com.illusivesoulworks.shulkerboxslot.ShulkerBoxSlotCommonMod;
import com.illusivesoulworks.shulkerboxslot.ShulkerBoxSlotConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;

public record CPayloadOpenShulkerBox() implements CustomPacketPayload {

  public static final CustomPacketPayload.Type<CPayloadOpenShulkerBox> TYPE =
      new CustomPacketPayload.Type<>(
          Identifier.fromNamespaceAndPath(ShulkerBoxSlotConstants.MOD_ID,
              "open_shulker_box"));

  public static final CPayloadOpenShulkerBox INSTANCE = new CPayloadOpenShulkerBox();

  public static final StreamCodec<FriendlyByteBuf, CPayloadOpenShulkerBox> STREAM_CODEC =
      StreamCodec.unit(INSTANCE);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(ServerPlayer player) {
    if (player.isSpectator() || !player.isAlive() || player.containerMenu != player.inventoryMenu) {
      return;
    }
    ShulkerBoxSlotCommonMod.findEquippedBox(player).ifPresent(slot -> {
      if (player.openMenu(new ShulkerBoxAccessoryInventory(slot)).isPresent()) {
        player.awardStat(Stats.OPEN_SHULKER_BOX);
      }
    });
  }
}

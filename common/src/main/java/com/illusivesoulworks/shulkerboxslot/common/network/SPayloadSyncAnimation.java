package com.illusivesoulworks.shulkerboxslot.common.network;

import com.illusivesoulworks.shulkerboxslot.ShulkerBoxSlotConstants;
import eu.pb4.trinkets.api.TrinketSlotReference;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SPayloadSyncAnimation(int entityId, TrinketSlotReference slot,
                                    boolean isClosing) implements CustomPacketPayload {

  public static final CustomPacketPayload.Type<SPayloadSyncAnimation> TYPE =
      new CustomPacketPayload.Type<>(
          Identifier.fromNamespaceAndPath(ShulkerBoxSlotConstants.MOD_ID, "sync_animation"));

  public static final StreamCodec<FriendlyByteBuf, SPayloadSyncAnimation> STREAM_CODEC =
      StreamCodec.composite(
          ByteBufCodecs.VAR_INT,
          SPayloadSyncAnimation::entityId,
          TrinketSlotReference.STREAM_CODEC,
          SPayloadSyncAnimation::slot,
          ByteBufCodecs.BOOL,
          SPayloadSyncAnimation::isClosing,
          SPayloadSyncAnimation::new);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}

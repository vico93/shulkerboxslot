package com.illusivesoulworks.shulkerboxslot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity.AnimationStatus;

public record AnimProgressComponent(AnimationStatus status, float progress, float oldProgress) {

  public static final AnimProgressComponent CLOSED =
      new AnimProgressComponent(AnimationStatus.CLOSED, 0.0F, 0.0F);
  private static final Codec<AnimationStatus> STATUS_CODEC =
      Codec.intRange(0, AnimationStatus.values().length - 1)
          .xmap(id -> AnimationStatus.values()[id], AnimationStatus::ordinal);
  public static final Codec<AnimProgressComponent> CODEC = RecordCodecBuilder.create(instance ->
      instance.group(
          STATUS_CODEC.fieldOf("status").forGetter(AnimProgressComponent::status),
          Codec.FLOAT.fieldOf("progress").forGetter(AnimProgressComponent::progress),
          Codec.FLOAT.fieldOf("oldProgress").forGetter(AnimProgressComponent::oldProgress)
      ).apply(instance, AnimProgressComponent::new));
  public static final StreamCodec<ByteBuf, AnimProgressComponent> STREAM_CODEC =
      StreamCodec.composite(ByteBufCodecs.INT.map(id -> AnimationStatus.values()[id],
              AnimationStatus::ordinal), AnimProgressComponent::status,
          ByteBufCodecs.FLOAT, AnimProgressComponent::progress,
          ByteBufCodecs.FLOAT, AnimProgressComponent::oldProgress, AnimProgressComponent::new);

  public float getProgress(float partialTicks) {
    return Mth.lerp(partialTicks, oldProgress, progress);
  }

  public AnimProgressComponent withStatus(AnimationStatus status) {
    return new AnimProgressComponent(status, progress, oldProgress);
  }

  public AnimProgressComponent tick() {
    float next = switch (status) {
      case OPENING -> Math.min(1.0F, progress + 0.1F);
      case CLOSING -> Math.max(0.0F, progress - 0.1F);
      case OPENED -> 1.0F;
      case CLOSED -> 0.0F;
    };
    if (next == progress && oldProgress == progress
        && (status == AnimationStatus.OPENED || status == AnimationStatus.CLOSED)) {
      return this;
    }
    AnimationStatus nextStatus = status;
    if (next == 1.0F) {
      nextStatus = AnimationStatus.OPENED;
    } else if (next == 0.0F) {
      nextStatus = AnimationStatus.CLOSED;
    }
    return new AnimProgressComponent(nextStatus, next, progress);
  }
}

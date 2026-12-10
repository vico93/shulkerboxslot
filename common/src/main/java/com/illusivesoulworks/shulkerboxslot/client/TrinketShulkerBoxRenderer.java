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

package com.illusivesoulworks.shulkerboxslot.client;

import com.illusivesoulworks.shulkerboxslot.AnimProgressComponent;
import com.illusivesoulworks.shulkerboxslot.ShulkerBoxSlotCommonMod;
import com.illusivesoulworks.shulkerboxslot.ShulkerBoxSlotConfig;
import com.illusivesoulworks.shulkerboxslot.platform.Services;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.client.TrinketRenderer;
import eu.pb4.trinkets.api.client.TrinketRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.joml.Matrix4f;

public class TrinketShulkerBoxRenderer implements TrinketRenderer {
  private static final Transformation ON_BACK = new Transformation(new Matrix4f()
      .translation(0.5F, 0.5F, 0.5F).scale(0.45F).rotate(Direction.SOUTH.getRotation())
      .scale(1.0F, -1.0F, -1.0F).translate(-1.1125F, -0.675F, -0.5F));
  private final ShulkerBoxRenderer renderer;

  private TrinketShulkerBoxRenderer(EntityRendererProvider.Context context) {
    renderer = new ShulkerBoxRenderer(context.getModelSet(), context.getSprites());
  }

  public static void register() {
    // All colors use the same model; rebake it when Minecraft replaces the render context.
    var renderer = Util.singleKeyCache(TrinketShulkerBoxRenderer::new);
    ShulkerBoxSlotCommonMod.forEachShulkerBox(item ->
        TrinketRendererRegistry.registerRenderer(item, renderer::getValue));
  }

  @Override
  public void submit(ItemStack stack, TrinketSlotAccess slot, EntityModel<? extends LivingEntityRenderState> model,
                     PoseStack poses, SubmitNodeCollector collector, int light, LivingEntityRenderState state,
                     float limbAngle, float limbDistance) {
    if (!ShulkerBoxSlotConfig.SERVER.renderShulkerBox.get()
        || !(Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock box)) {
      return;
    }
    if (!ShulkerBoxSlotConfig.SERVER.renderWithElytraAndCapes.get()) {
      boolean hasCape = state instanceof AvatarRenderState avatar && avatar.showCape && avatar.skin.cape() != null;
      boolean hasWings = state instanceof HumanoidRenderState humanoid && humanoid.chestEquipment.has(DataComponents.GLIDER);
      if (hasCape || hasWings) {
        return;
      }
    }
    var color = box.getColor();
    var sprite = color == null ? Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION : Sheets.getShulkerBoxSprite(color);
    var animation = stack.getOrDefault(Services.INSTANCE.getAnimationComponent(), AnimProgressComponent.CLOSED);
    float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
    poses.pushPose();
    if (model instanceof HumanoidModel<?> humanoid) {
      humanoid.root().translateAndRotate(poses);
      humanoid.body.translateAndRotate(poses);
    }
    poses.mulPose(ON_BACK);
    renderer.submit(poses, collector, light, OverlayTexture.NO_OVERLAY, animation.getProgress(partialTick),
        null, sprite, state.outlineColor);
    poses.popPose();
  }
}

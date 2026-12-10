package com.illusivesoulworks.shulkerboxslot;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class ShulkerBoxSlotConfig {

  public static final String FILE_NAME = ShulkerBoxSlotConstants.MOD_ID + "-server.toml";
  public static final ModConfigSpec SERVER_SPEC;
  public static final Server SERVER;
  private static final String CONFIG_PREFIX = "gui." + ShulkerBoxSlotConstants.MOD_ID + ".config.";

  static {
    final Pair<Server, ModConfigSpec> specPairServer = new ModConfigSpec.Builder()
        .configure(Server::new);
    SERVER_SPEC = specPairServer.getRight();
    SERVER = specPairServer.getLeft();
  }

  public static class Server {

    public final ModConfigSpec.BooleanValue renderShulkerBox;
    public final ModConfigSpec.BooleanValue renderWithElytraAndCapes;

    public Server(ModConfigSpec.Builder builder) {
      renderShulkerBox = builder.comment("If enabled, renders the equipped shulker box on players.")
          .translation(CONFIG_PREFIX + "renderShulkerBox")
          .define("renderShulkerBox", true);

      renderWithElytraAndCapes = builder.comment(
              "If enabled and renderShulkerBox is true, renders the equipped shulker box on players if they are wearing an elytra or cape.")
          .translation(CONFIG_PREFIX + "renderWithElytraAndCapes")
          .define("renderWithElytraAndCapes", true);
    }
  }
}

package de.randymc.enchantsearch.feature;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;

public class CoordinatesHud {

    public static void register() {
        HudRenderCallback.EVENT.register(CoordinatesHud::render);
    }

    private static void render(DrawContext ctx, RenderTickCounter ticker) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.inGameHud.getDebugHud().shouldShowDebugHud()) return;
        if (client.currentScreen != null) return;

        PlayerEntity player = client.player;
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        String facing = getFacing(player.getYaw());

        String line = String.format("§7X §f%.0f  §7Y §f%.0f  §7Z §f%.0f  §7[§f%s§7]", x, y, z, facing);
        ctx.drawTextWithShadow(client.textRenderer, line, 2, 2, 0xFFFFFFFF);
    }

    private static String getFacing(float yaw) {
        yaw = ((yaw % 360) + 360) % 360;
        if (yaw < 22.5f || yaw >= 337.5f) return "S";
        if (yaw < 67.5f)  return "SW";
        if (yaw < 112.5f) return "W";
        if (yaw < 157.5f) return "NW";
        if (yaw < 202.5f) return "N";
        if (yaw < 247.5f) return "NO";
        if (yaw < 292.5f) return "O";
        return "SO";
    }
}

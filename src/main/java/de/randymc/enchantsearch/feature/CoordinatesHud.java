package de.randymc.enchantsearch.feature;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public class CoordinatesHud {

    public static void register() {
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.BOSS_BAR,
            Identifier.fromNamespaceAndPath("randymc", "coordshud"),
            CoordinatesHud::render
        );
    }

    private static void render(GuiGraphicsExtractor ctx, DeltaTracker ticker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        Player player = client.player;
        int x = (int) player.getX();
        int y = (int) player.getY();
        int z = (int) player.getZ();
        String facing = getFacing(player.getYRot());

        String line = "X " + x + "  Y " + y + "  Z " + z + "  [" + facing + "]";
        ctx.drawString(client.font, Component.literal(line).getVisualOrderText(), 2, 2, 0xFFFFFF);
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

package de.randymc.enchantsearch.feature;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

public class ArmorHud {

    public static void register() {
        HudRenderCallback.EVENT.register(ArmorHud::render);
    }

    private static void render(DrawContext ctx, RenderTickCounter ticker) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.inGameHud.getDebugHud().shouldShowDebugHud()) return;
        if (client.currentScreen != null) return;

        // Collect non-empty armor pieces (head → feet order)
        List<ItemStack> pieces = new ArrayList<>();
        for (ItemStack stack : client.player.getArmorItems()) {
            if (!stack.isEmpty()) pieces.add(0, stack); // reverse: head first
        }

        // Also show offhand if it has durability (shield, etc.)
        ItemStack offhand = client.player.getOffHandStack();
        if (!offhand.isEmpty() && offhand.getMaxDamage() > 0) pieces.add(offhand);

        if (pieces.isEmpty()) return;

        int screenWidth = client.getWindow().getScaledWidth();
        int x = screenWidth - 20;
        int y = 2;

        for (ItemStack stack : pieces) {
            ctx.drawItem(stack, x, y);
            if (stack.isDamageable()) {
                int cur = stack.getMaxDamage() - stack.getDamage();
                int max = stack.getMaxDamage();
                float ratio = (float) cur / max;
                int color = ratio > 0.5f ? 0xFF55FF55 : ratio > 0.25f ? 0xFFFFAA00 : 0xFFFF5555;
                String durStr = cur + "";
                ctx.drawTextWithShadow(client.textRenderer, durStr,
                    x - client.textRenderer.getWidth(durStr) - 2,
                    y + 4, color);
            }
            y += 18;
        }
    }
}

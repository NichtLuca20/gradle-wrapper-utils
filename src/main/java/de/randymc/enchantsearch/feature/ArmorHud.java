package de.randymc.enchantsearch.feature;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ArmorHud {

    public static void register() {
        // attachElementAfter inherits vanilla render condition (hidden when GUI open or debug overlay active)
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.BOSS_BAR,
            Identifier.fromNamespaceAndPath("randymc", "armorhud"),
            ArmorHud::render
        );
    }

    private static void render(GuiGraphicsExtractor ctx, DeltaTracker ticker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        int screenWidth = client.getWindow().getGuiScaledWidth();
        int y = 2;

        // Render head → feet, offset from right edge
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = client.player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            ctx.renderItem(client.font, stack, screenWidth - 18, y);
            if (stack.isDamageableItem()) {
                int cur = stack.getMaxDamage() - stack.getDamageValue();
                int max = stack.getMaxDamage();
                float ratio = (float) cur / max;
                int color = ratio > 0.5f ? 0xFF55FF55 : ratio > 0.25f ? 0xFFFFAA00 : 0xFFFF5555;
                String durStr = cur + "";
                ctx.drawString(client.font, durStr,
                    screenWidth - 20 - client.font.width(durStr),
                    y + 4, color);
            }
            y += 18;
        }

        // Show offhand if it has durability (shield, etc.)
        ItemStack offhand = client.player.getOffhandItem();
        if (!offhand.isEmpty() && offhand.getMaxDamage() > 0) {
            ctx.renderItem(client.font, offhand, screenWidth - 18, y);
            int cur = offhand.getMaxDamage() - offhand.getDamageValue();
            int max = offhand.getMaxDamage();
            float ratio = (float) cur / max;
            int color = ratio > 0.5f ? 0xFF55FF55 : ratio > 0.25f ? 0xFFFFAA00 : 0xFFFF5555;
            String durStr = cur + "";
            ctx.drawString(client.font, durStr,
                screenWidth - 20 - client.font.width(durStr),
                y + 4, color);
        }
    }
}

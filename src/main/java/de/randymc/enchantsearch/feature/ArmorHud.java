package de.randymc.enchantsearch.feature;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ArmorHud {

    public static void register() {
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

        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = client.player.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;

            int cur = stack.getMaxDamage() - stack.getDamageValue();
            int max = stack.getMaxDamage();
            float ratio = (float) cur / max;
            int color = ratio > 0.5f ? 0x55FF55 : ratio > 0.25f ? 0xFFAA00 : 0xFF5555;

            String prefix = switch (slot) {
                case HEAD  -> "H: ";
                case CHEST -> "C: ";
                case LEGS  -> "L: ";
                case FEET  -> "F: ";
                default    -> "?: ";
            };
            String text = prefix + cur + "/" + max;
            int textX = screenWidth - 2 - client.font.width(text);
            ctx.drawString(client.font, Component.literal(text).getVisualOrderText(), textX, y, color);
            y += 10;
        }

        ItemStack offhand = client.player.getOffhandItem();
        if (!offhand.isEmpty() && offhand.isDamageableItem()) {
            int cur = offhand.getMaxDamage() - offhand.getDamageValue();
            int max = offhand.getMaxDamage();
            float ratio = (float) cur / max;
            int color = ratio > 0.5f ? 0x55FF55 : ratio > 0.25f ? 0xFFAA00 : 0xFF5555;
            String text = "O: " + cur + "/" + max;
            int textX = screenWidth - 2 - client.font.width(text);
            ctx.drawString(client.font, Component.literal(text).getVisualOrderText(), textX, y, color);
        }
    }
}

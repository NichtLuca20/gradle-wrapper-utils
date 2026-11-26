package de.randymc.enchantsearch.feature;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ArmorHud {

    public static void register() {
        HudElementRegistry.addLast(
            Identifier.of("randymc", "armorhud"),
            ArmorHud::render
        );
    }

    private static void render(GuiGraphicsExtractor ctx, DeltaTracker ticker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.renderDebug()) return;
        if (client.getScreen() != null) return;

        // Collect non-empty armor pieces (head → feet order, reversed to head-first)
        List<ItemStack> pieces = new ArrayList<>();
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.FEET, EquipmentSlot.LEGS,
                EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
            ItemStack stack = client.player.getItemBySlot(slot);
            if (!stack.isEmpty()) pieces.add(stack);
        }

        // Also show offhand if it has durability (shield, etc.)
        ItemStack offhand = client.player.getOffhandItem();
        if (!offhand.isEmpty() && offhand.getMaxDamage() > 0) pieces.add(offhand);

        if (pieces.isEmpty()) return;

        int screenWidth = client.getWindow().getGuiScaledWidth();
        int x = screenWidth - 20;
        int y = 2;

        for (ItemStack stack : pieces) {
            ctx.renderItem(stack, x, y);
            if (stack.isDamageableItem()) {
                int cur = stack.getMaxDamage() - stack.getDamageValue();
                int max = stack.getMaxDamage();
                float ratio = (float) cur / max;
                int color = ratio > 0.5f ? 0xFF55FF55 : ratio > 0.25f ? 0xFFFFAA00 : 0xFFFF5555;
                String durStr = cur + "";
                ctx.drawString(client.font, durStr,
                    x - client.font.width(durStr) - 2,
                    y + 4, color, true);
            }
            y += 18;
        }
    }
}

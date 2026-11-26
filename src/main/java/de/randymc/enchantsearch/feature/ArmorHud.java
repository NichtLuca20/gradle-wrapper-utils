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
            if (stack.isEmpty()) continue;

            // Item icon + vanilla decorations (durability bar)
            ctx.item(stack, screenWidth - 18, y);
            ctx.itemDecorations(client.font, stack, screenWidth - 18, y);

            // Durability number to the left of the icon
            if (stack.isDamageableItem()) {
                int cur = stack.getMaxDamage() - stack.getDamageValue();
                int max = stack.getMaxDamage();
                float ratio = (float) cur / max;
                int color = ratio > 0.5f ? 0x55FF55 : ratio > 0.25f ? 0xFFAA00 : 0xFF5555;
                String durStr = cur + "";
                ctx.text(client.font, durStr,
                    screenWidth - 22 - client.font.width(durStr),
                    y + 4, color);
            }
            y += 18;
        }

        // Offhand (shield etc.)
        ItemStack offhand = client.player.getOffhandItem();
        if (!offhand.isEmpty() && offhand.isDamageableItem()) {
            ctx.item(offhand, screenWidth - 18, y);
            ctx.itemDecorations(client.font, offhand, screenWidth - 18, y);
            int cur = offhand.getMaxDamage() - offhand.getDamageValue();
            int max = offhand.getMaxDamage();
            float ratio = (float) cur / max;
            int color = ratio > 0.5f ? 0x55FF55 : ratio > 0.25f ? 0xFFAA00 : 0xFF5555;
            String durStr = cur + "";
            ctx.text(client.font, durStr,
                screenWidth - 22 - client.font.width(durStr),
                y + 4, color);
        }
    }
}

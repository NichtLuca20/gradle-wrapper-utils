package de.randymc.enchantsearch;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public class ItemMatcher {

    public static boolean matches(ItemStack stack, String query) {
        if (query == null || query.isBlank()) return true;
        if (stack == null || stack.isEmpty()) return false;

        String q = query.trim();
        String qLower = stripFormatting(q).toLowerCase(Locale.ROOT);

        // Prefix filters: lore:<text>, name:<text>, ench:<text>
        if (qLower.startsWith("lore:")) {
            String sub = qLower.substring(5);
            return matchesLore(stack, sub);
        }
        if (qLower.startsWith("name:")) {
            String sub = qLower.substring(5);
            return matchesName(stack, sub);
        }
        if (qLower.startsWith("ench:")) {
            String sub = qLower.substring(5);
            return matchesEnchantments(stack, sub);
        }

        // No prefix: search everything
        if (matchesName(stack, qLower)) return true;
        if (matchesLore(stack, qLower)) return true;
        if (matchesEnchantments(stack, qLower)) return true;
        return false;
    }

    private static boolean matchesName(ItemStack stack, String q) {
        if (containsCI(stripFormatting(stack.getHoverName().getString()), q)) return true;
        Component customName = stack.get(DataComponents.CUSTOM_NAME);
        return customName != null && containsCI(stripFormatting(customName.getString()), q);
    }

    private static boolean matchesLore(ItemStack stack, String q) {
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null) return false;
        for (Component line : lore.lines()) {
            if (containsCI(stripFormatting(line.getString()), q)) return true;
        }
        return false;
    }

    private static boolean matchesEnchantments(ItemStack stack, String q) {
        var storedEnchants = stack.get(DataComponents.STORED_ENCHANTMENTS);
        if (storedEnchants != null) {
            for (Holder<Enchantment> entry : storedEnchants.keySet()) {
                if (containsCI(stripFormatting(entry.value().description().getString()), q)) return true;
            }
        }
        var enchants = stack.get(DataComponents.ENCHANTMENTS);
        if (enchants != null) {
            for (Holder<Enchantment> entry : enchants.keySet()) {
                if (containsCI(stripFormatting(entry.value().description().getString()), q)) return true;
            }
        }
        return false;
    }

    private static String stripFormatting(String text) {
        if (text == null) return "";
        return text.replaceAll("§[0-9a-fk-or]", "");
    }

    private static boolean containsCI(String text, String query) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(query);
    }
}

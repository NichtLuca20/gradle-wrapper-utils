package de.randymc.enchantsearch;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemEnchantments;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public class ItemMatcher {

    public static boolean matches(ItemStack stack, String query) {
        if (query == null || query.isBlank()) return true;
        if (stack == null || stack.isEmpty()) return false;

        String q = stripFormatting(query).toLowerCase(Locale.ROOT);

        // Item display name (custom name or translated default name)
        if (containsCI(stripFormatting(stack.getHoverName().getString()), q)) return true;

        // Custom name component
        Component customName = stack.get(DataComponents.CUSTOM_NAME);
        if (customName != null && containsCI(stripFormatting(customName.getString()), q)) return true;

        // Lore lines — custom server enchantments are usually stored here
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore != null) {
            for (Component line : lore.lines()) {
                if (containsCI(stripFormatting(line.getString()), q)) return true;
            }
        }

        // Standard stored enchantments (enchanted books)
        ItemEnchantments storedEnchants = stack.get(DataComponents.STORED_ENCHANTMENTS);
        if (storedEnchants != null) {
            for (Holder<Enchantment> entry : storedEnchants.keySet()) {
                String name = entry.value().description().getString();
                if (containsCI(stripFormatting(name), q)) return true;
            }
        }

        // Regular enchantments on equipment
        ItemEnchantments enchants = stack.get(DataComponents.ENCHANTMENTS);
        if (enchants != null) {
            for (Holder<Enchantment> entry : enchants.keySet()) {
                String name = entry.value().description().getString();
                if (containsCI(stripFormatting(name), q)) return true;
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

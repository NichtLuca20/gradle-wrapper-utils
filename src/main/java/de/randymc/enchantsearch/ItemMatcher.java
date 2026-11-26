package de.randymc.enchantsearch;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.text.Text;

import java.util.Locale;

public class ItemMatcher {

    public static boolean matches(ItemStack stack, String query) {
        if (query == null || query.isBlank()) return true;
        if (stack == null || stack.isEmpty()) return false;

        String q = stripFormatting(query).toLowerCase(Locale.ROOT);

        // Item display name (custom name or translated default name)
        if (containsCI(stripFormatting(stack.getName().getString()), q)) return true;

        // Custom name component
        Text customName = stack.get(DataComponentTypes.CUSTOM_NAME);
        if (customName != null && containsCI(stripFormatting(customName.getString()), q)) return true;

        // Lore lines — custom server enchantments are usually stored here
        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore != null) {
            for (Text line : lore.lines()) {
                if (containsCI(stripFormatting(line.getString()), q)) return true;
            }
        }

        // Standard stored enchantments (enchanted books)
        ItemEnchantmentsComponent storedEnchants = stack.get(DataComponentTypes.STORED_ENCHANTMENTS);
        if (storedEnchants != null) {
            for (RegistryEntry<Enchantment> entry : storedEnchants.getEnchantments()) {
                String name = entry.value().description().getString();
                if (containsCI(stripFormatting(name), q)) return true;
            }
        }

        // Regular enchantments on equipment
        ItemEnchantmentsComponent enchants = stack.get(DataComponentTypes.ENCHANTMENTS);
        if (enchants != null) {
            for (RegistryEntry<Enchantment> entry : enchants.getEnchantments()) {
                String name = entry.value().description().getString();
                if (containsCI(stripFormatting(name), q)) return true;
            }
        }

        return false;
    }

    // Strip Minecraft §-color codes so searches like "Schild" match "§5Obsidian-Schild I"
    private static String stripFormatting(String text) {
        if (text == null) return "";
        return text.replaceAll("§[0-9a-fk-or]", "");
    }

    private static boolean containsCI(String text, String query) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(query);
    }
}

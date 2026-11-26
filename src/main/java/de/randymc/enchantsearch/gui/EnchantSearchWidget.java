package de.randymc.enchantsearch.gui;

import de.randymc.enchantsearch.ItemMatcher;
import de.randymc.enchantsearch.SearchState;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

import java.util.List;

public class EnchantSearchWidget extends TextFieldWidget {

    // Colors matching the dark-purple RandyMC enchant aesthetic
    private static final int COLOR_BG         = 0xFF160022;
    private static final int COLOR_BORDER      = 0xFF7700CC;
    private static final int COLOR_BORDER_FOCUS= 0xFFAA33FF;
    private static final int COLOR_MATCH_COUNT = 0xFF55FF55;
    private static final int COLOR_NO_MATCH    = 0xFFFF5555;
    private static final int COLOR_HINT        = 0xFF996699;
    private static final int COLOR_DIM_SLOT    = 0xBB000000;

    // TextFieldWidget.textRenderer is private in 1.21.1 -> keep our own reference
    private final TextRenderer font;
    private List<Slot> containerSlots = List.of();
    private int matchCount = 0;
    private int totalCount = 0;

    public EnchantSearchWidget(TextRenderer textRenderer, int x, int y, int width, int height) {
        super(textRenderer, x, y, width, height, Text.empty());
        this.font = textRenderer;
        this.setMaxLength(64);
        this.setDrawsBackground(false);
        this.setChangedListener(this::onQueryChanged);
    }

    public void setContainerSlots(List<Slot> slots) {
        this.containerSlots = slots;
        recalcMatches();
    }

    private void onQueryChanged(String newQuery) {
        SearchState.query = newQuery;
        recalcMatches();
    }

    private void recalcMatches() {
        String q = SearchState.query;
        if (q.isBlank()) {
            matchCount = 0;
            totalCount = 0;
            return;
        }
        int total = 0, matched = 0;
        for (Slot slot : containerSlots) {
            if (slot.getStack().isEmpty()) continue;
            total++;
            if (ItemMatcher.matches(slot.getStack(), q)) matched++;
        }
        matchCount = matched;
        totalCount = total;
    }

    @Override
    public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = this.getX();
        int y = this.getY();
        int w = this.getWidth();
        int h = this.getHeight();

        // Outer border
        int border = isFocused() ? COLOR_BORDER_FOCUS : COLOR_BORDER;
        context.fill(x - 1, y - 1, x + w + 1, y + h + 1, border);

        // Background
        context.fill(x, y, x + w, y + h, COLOR_BG);

        // Placeholder text when empty and unfocused
        if (getText().isEmpty() && !isFocused()) {
            context.drawTextWithShadow(
                this.font,
                Text.literal("§7Enchant suchen... (Strg+F)"),
                x + 3, y + (h - 8) / 2,
                COLOR_HINT
            );
        } else {
            super.renderWidget(context, mouseX, mouseY, delta);
        }

        // Match counter on the right side of the bar
        if (!getText().isEmpty()) {
            String countText = matchCount + "/" + totalCount;
            int countColor = matchCount > 0 ? COLOR_MATCH_COUNT : COLOR_NO_MATCH;
            int textX = x + w - this.font.getWidth(countText) - 3;
            context.drawTextWithShadow(this.font, countText, textX, y + (h - 8) / 2, countColor);
        }

        // "Enchant Search" label above the bar
        context.drawTextWithShadow(
            this.font,
            Text.literal("§5§lEnchant-Suche"),
            x, y - 11,
            0xFFFFFFFF
        );
    }

    // Called by ContainerScreenMixin after all items are rendered to dim non-matching slots.
    public void renderSlotDimming(DrawContext context, int guiX, int guiY) {
        if (getText().isBlank()) return;
        for (Slot slot : containerSlots) {
            if (slot.getStack().isEmpty()) continue;
            if (!ItemMatcher.matches(slot.getStack(), getText())) {
                context.fill(
                    guiX + slot.x,
                    guiY + slot.y,
                    guiX + slot.x + 16,
                    guiY + slot.y + 16,
                    COLOR_DIM_SLOT
                );
            }
        }
    }

    public void clearSearch() {
        this.setText("");
        SearchState.clear();
        recalcMatches();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Escape clears the search
        if (keyCode == 256 && !getText().isEmpty()) {
            clearSearch();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}

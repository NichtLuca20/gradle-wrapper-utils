package de.randymc.enchantsearch.gui;

import de.randymc.enchantsearch.ItemMatcher;
import de.randymc.enchantsearch.SearchState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;

import java.util.List;

public class EnchantSearchWidget extends EditBox {

    private static final int COLOR_BG          = 0xFF160022;
    private static final int COLOR_BORDER       = 0xFF7700CC;
    private static final int COLOR_BORDER_FOCUS = 0xFFAA33FF;
    private static final int COLOR_MATCH_COUNT  = 0x55FF55;
    private static final int COLOR_NO_MATCH     = 0xFF5555;
    private static final int COLOR_HINT         = 0x996699;
    private static final int COLOR_DIM_SLOT     = 0xBB000000;

    private final Font font;
    private List<Slot> containerSlots = List.of();
    private int matchCount = 0;
    private int totalCount = 0;
    private int guiX = 0;
    private int guiY = 0;

    public EnchantSearchWidget(Font textRenderer, int x, int y, int width, int height) {
        super(textRenderer, x, y, width, height, Component.empty());
        this.font = textRenderer;
        this.setMaxLength(64);
        this.setBordered(false);
        this.setResponder(this::onQueryChanged);
    }

    public void setGuiPosition(int x, int y) {
        this.guiX = x;
        this.guiY = y;
    }

    public void setContainerSlots(List<Slot> slots) {
        this.containerSlots = slots;
        recalcMatches();
    }

    public void setText(String text) { this.setValue(text); }
    public String getText()          { return this.getValue(); }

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
            if (slot.getItem().isEmpty()) continue;
            total++;
            if (ItemMatcher.matches(slot.getItem(), q)) matched++;
        }
        matchCount = matched;
        totalCount = total;
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        int x = this.getX();
        int y = this.getY();
        int w = this.getWidth();
        int h = this.getHeight();

        // Border
        int border = isFocused() ? COLOR_BORDER_FOCUS : COLOR_BORDER;
        context.fill(x - 1, y - 1, x + w + 1, y + h + 1, border);
        // Background
        context.fill(x, y, x + w, y + h, COLOR_BG);

        if (getValue().isEmpty() && !isFocused()) {
            context.text(this.font, "Enchant suchen... (Strg+F)",
                x + 3, y + (h - 8) / 2, COLOR_HINT);
        } else {
            super.extractWidgetRenderState(context, mouseX, mouseY, delta);
        }

        if (!getValue().isEmpty()) {
            String countText = matchCount + "/" + totalCount;
            int countColor = matchCount > 0 ? COLOR_MATCH_COUNT : COLOR_NO_MATCH;
            int textX = x + w - this.font.width(countText) - 3;
            context.text(this.font, countText, textX, y + (h - 8) / 2, countColor);
        }

        context.text(this.font,
            Component.literal("Enchant-Suche").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD),
            x, y - 11, 0xFFFFFF);

        // Dim non-matching chest slots (called here so it's always in the widget render pipeline)
        if (!getValue().isBlank() && guiX > 0) {
            renderSlotDimming(context, guiX, guiY);
        }
    }

    public void renderSlotDimming(GuiGraphicsExtractor context, int guiX, int guiY) {
        if (getValue().isBlank()) return;
        // Only dim chest slots — skip the last 36 (player inventory + hotbar)
        int chestCount = Math.max(0, containerSlots.size() - 36);
        for (int i = 0; i < chestCount; i++) {
            Slot slot = containerSlots.get(i);
            if (slot.getItem().isEmpty()) continue;
            if (!ItemMatcher.matches(slot.getItem(), getValue())) {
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
        this.setValue("");
        SearchState.clear();
        recalcMatches();
    }
}

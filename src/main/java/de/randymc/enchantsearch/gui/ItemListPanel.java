package de.randymc.enchantsearch.gui;

import de.randymc.enchantsearch.ItemMatcher;
import de.randymc.enchantsearch.SearchState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ItemListPanel extends AbstractWidget {

    private final Font font;
    private List<Slot> chestSlots = List.of();

    public ItemListPanel(Font font, int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
        this.font = font;
    }

    /** Pass only the chest slots (not player inventory) */
    public void setSlots(List<Slot> chestSlots) {
        this.chestSlots = chestSlots;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();

        // Panel background + border
        ctx.fill(x, y, x + w, y + h, 0xDD000020);
        ctx.fill(x, y, x + w, y + 1, 0xFF7700CC);         // top border
        ctx.fill(x, y + h - 1, x + w, y + h, 0xFF7700CC); // bottom border
        ctx.fill(x, y, x + 1, y + h, 0xFF7700CC);         // left border
        ctx.fill(x + w - 1, y, x + w, y + h, 0xFF7700CC); // right border

        String q = SearchState.query;

        if (q.isBlank()) {
            ctx.text(font, Component.literal("Tippe in die Suchleiste").withStyle(ChatFormatting.GRAY),
                x + 4, y + 4, 0xAAAAAA);
            return;
        }

        // Header
        ctx.text(font,
            Component.literal("Gefilterte Items").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD),
            x + 4, y + 4, 0xFFFFFF);

        // Count total matching stacks (grouped by name)
        Map<String, Integer> groups = new LinkedHashMap<>();
        for (Slot slot : chestSlots) {
            ItemStack stack = slot.getItem();
            if (stack.isEmpty() || !ItemMatcher.matches(stack, q)) continue;
            String key = stack.getHoverName().getString().replaceAll("§[0-9a-fk-or]", "");
            groups.merge(key, stack.getCount(), Integer::sum);
        }

        if (groups.isEmpty()) {
            ctx.text(font, Component.literal("Keine Treffer").withStyle(ChatFormatting.RED),
                x + 4, y + 18, 0xFF5555);
            return;
        }

        int textY = y + 18;
        for (Map.Entry<String, Integer> e : groups.entrySet()) {
            if (textY + 10 > y + h - 2) break;
            int count = e.getValue();
            String countStr = count + "x";
            int countColor = count >= 128 ? 0x55FF55 : count >= 32 ? 0xFFAA00 : 0xFFFFFF;
            ctx.text(font, Component.literal(countStr).withStyle(ChatFormatting.WHITE), x + 4, textY, countColor);
            ctx.text(font, Component.literal(" " + e.getKey()), x + 4 + font.width(countStr), textY, 0xDDDDDD);
            textY += 11;
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration) {}
}

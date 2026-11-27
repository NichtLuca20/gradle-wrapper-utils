package de.randymc.enchantsearch.gui;

import de.randymc.enchantsearch.ItemMatcher;
import de.randymc.enchantsearch.SearchState;
import net.minecraft.client.Minecraft;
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

    private List<Slot> chestSlots = List.of();

    public ItemListPanel(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
        this.setAlpha(1.0F);
        this.visible = true;
    }

    public void setSlots(List<Slot> chestSlots) {
        this.chestSlots = chestSlots;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        Font font = Minecraft.getInstance().font; // always use live MC font

        // Panel background + borders
        ctx.fill(x, y, x + w, y + h, 0xDD000020);
        ctx.fill(x, y,         x + w, y + 1,     0xFF7700CC); // top
        ctx.fill(x, y + h - 1, x + w, y + h,     0xFF7700CC); // bottom
        ctx.fill(x, y,         x + 1, y + h,     0xFF7700CC); // left
        ctx.fill(x + w - 1, y, x + w, y + h,     0xFF7700CC); // right

        String q = SearchState.query;

        // Always show placeholder so we know the widget is alive
        if (q.isBlank()) {
            ctx.text(font, "Suche eingeben...", x + 4, y + 6, 0x888888);
            return;
        }

        // Header (plain string, purple color)
        ctx.text(font, "Gefilterte Items:", x + 4, y + 6, 0xCC66FF);

        // Group matching items by display name
        Map<String, Integer> groups = new LinkedHashMap<>();
        for (Slot slot : chestSlots) {
            ItemStack stack = slot.getItem();
            if (stack.isEmpty() || !ItemMatcher.matches(stack, q)) continue;
            String key = stack.getHoverName().getString().replaceAll("§[0-9a-fk-or]", "");
            groups.merge(key, stack.getCount(), Integer::sum);
        }

        if (groups.isEmpty()) {
            ctx.text(font, "Keine Treffer", x + 4, y + 20, 0xFF5555);
            return;
        }

        int textY = y + 20;
        for (Map.Entry<String, Integer> e : groups.entrySet()) {
            if (textY + 10 > y + h - 2) break;
            int count = e.getValue();
            String line = count + "x " + e.getKey();
            int color = count >= 128 ? 0x55FF55 : count >= 32 ? 0xFFAA00 : 0xFFFFFF;
            ctx.text(font, line, x + 4, textY, color);
            textY += 11;
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration) {}
}

package de.randymc.enchantsearch.mixin;

import de.randymc.enchantsearch.ItemMatcher;
import de.randymc.enchantsearch.SearchState;
import de.randymc.enchantsearch.gui.EnchantSearchWidget;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashMap;
import java.util.Map;

@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenMixin<T extends AbstractContainerMenu> extends Screen {

    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected final int imageWidth = 0;
    @Shadow protected final int imageHeight = 0;
    @Shadow @Final protected T menu;
    @Shadow protected abstract void slotClicked(Slot slot, int slotId, int mouseButton, ContainerInput containerInput);

    @Unique private EnchantSearchWidget es_search;
    @Unique private Button es_extractBtn;

    protected ContainerScreenMixin(Component title) { super(title); }

    @Unique
    private boolean es_isChest() {
        return (Object) this instanceof ContainerScreen;
    }

    // ── Init ─────────────────────────────────────────────────────────────────

    @Inject(method = "init", at = @At("TAIL"))
    private void es_onInit(CallbackInfo ci) {
        if (!es_isChest()) return;

        int barW = Math.min(170, imageWidth - 8);
        int barX = leftPos + (imageWidth - barW) / 2;
        int barY = topPos - 26;

        es_search = new EnchantSearchWidget(this.font, barX, barY, barW, 14);
        es_search.setText(SearchState.query);
        es_search.setContainerSlots(this.menu.slots);
        this.addRenderableWidget(es_search);

        es_extractBtn = Button.builder(
            Component.literal("Rausnehmen"),
            btn -> es_extractFiltered()
        ).bounds(barX + barW + 4, barY, 90, 14).build();
        this.addRenderableWidget(es_extractBtn);
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void es_onRemoved(CallbackInfo ci) {
        if (es_search == null) return;
        SearchState.clear();
        es_search = null;
        es_extractBtn = null;
    }

    // ── Key / Char handling ──────────────────────────────────────────────────

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void es_keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        // Ctrl+F: focus search bar
        if (es_search != null && !es_search.isFocused()
                && event.key() == 70 && (event.modifiers() & 2) != 0) {
            es_search.setFocused(true);
            cir.setReturnValue(true);
            return;
        }

        if (es_search == null || !es_search.isFocused()) return;

        if (event.key() == 256) {
            // Escape: unfocus search bar, don't close inventory
            es_search.setFocused(false);
            cir.setReturnValue(true);
        } else {
            // All other keys: let EditBox process (backspace, arrows, Ctrl+A…)
            // then consume so the container doesn't react (e.g. E closing inventory)
            es_search.keyPressed(event);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void es_charTyped(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (es_search == null || !es_search.isFocused()) return;
        if (es_search.charTyped(event)) cir.setReturnValue(true);
    }

    // ── Rendering: slot dimming + right-side item list ────────────────────────

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void es_extractExtra(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (es_search == null || !es_isChest()) return;
        String q = SearchState.query;

        // Dim non-matching slots
        if (!q.isBlank()) {
            es_search.renderSlotDimming(ctx, leftPos, topPos);
        }

        // Right-side item list
        es_renderItemList(ctx, q);
    }

    @Unique
    private void es_renderItemList(GuiGraphicsExtractor ctx, String q) {
        int listX = leftPos + imageWidth + 6;
        int listY = topPos;
        int listW = 148;
        int listH = imageHeight;

        // Background panel
        ctx.fill(listX, listY, listX + listW, listY + listH, 0xCC000018);
        ctx.fill(listX, listY, listX + listW, listY + 1, 0xFF7700CC);
        ctx.fill(listX, listY + listH - 1, listX + listW, listY + listH, 0xFF7700CC);

        // Header
        ctx.text(this.font,
            Component.literal("Gefilterte Items").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD),
            listX + 4, listY + 4, 0xFFFFFF);

        if (q.isBlank()) {
            ctx.text(this.font, "Suche eingeben...", listX + 4, listY + 18, 0x888888);
            return;
        }

        // Group matching items by display name
        Map<String, Integer> groups = new LinkedHashMap<>();
        for (Slot slot : this.menu.slots) {
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) continue;
            if (!ItemMatcher.matches(stack, q)) continue;
            String key = es_itemName(stack);
            groups.merge(key, stack.getCount(), Integer::sum);
        }

        if (groups.isEmpty()) {
            ctx.text(this.font, "Keine Treffer", listX + 4, listY + 18, 0xFF5555);
            return;
        }

        int y = listY + 18;
        for (Map.Entry<String, Integer> e : groups.entrySet()) {
            if (y + 9 > listY + listH - 4) break;
            int countColor = e.getValue() >= 10 ? 0x55FF55 : 0xFFFFFF;
            ctx.text(this.font, e.getValue() + "x", listX + 4, y, countColor);
            ctx.text(this.font, e.getKey(), listX + 4 + this.font.width(e.getValue() + "x "), y, 0xDDDDDD);
            y += 11;
        }
    }

    @Unique
    private String es_itemName(ItemStack stack) {
        return stack.getHoverName().getString().replaceAll("§[0-9a-fk-or]", "");
    }

    // ── Auto-extract ─────────────────────────────────────────────────────────

    @Unique
    private void es_extractFiltered() {
        if (!es_isChest()) return;
        String q = SearchState.query;
        if (q.isBlank()) return;

        // Collect matching slots (snapshot to avoid ConcurrentModification)
        java.util.List<Slot> toExtract = new java.util.ArrayList<>();
        for (Slot slot : this.menu.slots) {
            if (!slot.getItem().isEmpty() && ItemMatcher.matches(slot.getItem(), q))
                toExtract.add(slot);
        }

        // Shift-click each matching slot → moves to player inventory
        for (Slot slot : toExtract) {
            slotClicked(slot, slot.index, 0, ContainerInput.QUICK_MOVE);
        }
    }
}

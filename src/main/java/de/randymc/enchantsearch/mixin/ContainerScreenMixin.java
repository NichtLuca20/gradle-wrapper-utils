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

    // @Shadow @Final (Mixin annotation) = final in target, but NOT Java-final here.
    // If we declare it as Java-final, the compiler inlines the value as 0 everywhere!
    @Shadow @Final protected int imageWidth;
    @Shadow @Final protected int imageHeight;
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow @Final protected T menu;

    @Shadow
    protected abstract void slotClicked(Slot slot, int slotId, int mouseButton, ContainerInput containerInput);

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

        // Search bar above the chest, same width as chest
        int barX = leftPos + 2;
        int barY = topPos - 20;
        int barW = imageWidth - 4;

        es_search = new EnchantSearchWidget(this.font, barX, barY, barW, 14);
        es_search.setText(SearchState.query);
        es_search.setContainerSlots(this.menu.slots);
        es_search.setGuiPosition(leftPos, topPos);
        this.addRenderableWidget(es_search);

        // Extract button to the right of the chest (inside sidebar area)
        int btnX = leftPos + imageWidth + 8;
        int btnY = topPos + imageHeight - 16;
        es_extractBtn = Button.builder(
            Component.literal("Alle rausnehmen"),
            btn -> es_extractFiltered()
        ).bounds(btnX, btnY, 130, 14).build();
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
        // Ctrl+F → focus search
        if (es_search != null && !es_search.isFocused()
                && event.key() == 70 && (event.modifiers() & 2) != 0) {
            es_search.setFocused(true);
            cir.setReturnValue(true);
            return;
        }
        if (es_search == null || !es_search.isFocused()) return;

        if (event.key() == 256) {
            // Escape → unfocus, don't close chest
            es_search.setFocused(false);
        } else {
            // All other keys: let EditBox process (backspace, arrows, Ctrl+A…),
            // then consume so the container doesn't react (e.g. E closing the chest)
            es_search.keyPressed(event);
        }
        cir.setReturnValue(true);
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void es_charTyped(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (es_search != null && es_search.isFocused()) {
            es_search.charTyped(event);
            cir.setReturnValue(true);
        }
    }

    // ── Slot dimming ─────────────────────────────────────────────────────────

    @Inject(method = "extractSlots", at = @At("TAIL"))
    private void es_onExtractSlots(GuiGraphicsExtractor ctx, int x, int y, CallbackInfo ci) {
        if (es_search == null || !es_isChest() || SearchState.query.isBlank()) return;
        es_search.renderSlotDimming(ctx, leftPos, topPos);
    }

    // ── Right sidebar: grouped item list ─────────────────────────────────────

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void es_onExtractRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (es_search == null || !es_isChest()) return;
        es_drawSidebar(ctx);
    }

    @Unique
    private void es_drawSidebar(GuiGraphicsExtractor ctx) {
        int x = leftPos + imageWidth + 6;
        int y = topPos;
        int w = 148;
        int h = imageHeight - 18; // leave room for extract button at bottom

        // Panel background
        ctx.fill(x, y, x + w, y + h, 0xCC000020);
        ctx.fill(x, y, x + w, y + 1, 0xFF7700CC);
        ctx.fill(x, y + h, x + w, y + h + 1, 0xFF7700CC);

        // Header
        ctx.text(this.font,
            Component.literal("Gefilterte Items").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD),
            x + 4, y + 4, 0xFFFFFF);

        String q = SearchState.query;
        if (q.isBlank()) {
            ctx.text(this.font, "Tippe in die Suchleiste...", x + 4, y + 18, 0x888888);
            return;
        }

        // Group matching items by display name
        Map<String, Integer> groups = new LinkedHashMap<>();
        for (Slot slot : this.menu.slots) {
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) continue;
            if (!ItemMatcher.matches(stack, q)) continue;
            String key = stack.getHoverName().getString().replaceAll("§[0-9a-fk-or]", "");
            groups.merge(key, stack.getCount(), Integer::sum);
        }

        if (groups.isEmpty()) {
            ctx.text(this.font, "Keine Treffer", x + 4, y + 18, 0xFF5555);
            return;
        }

        int textY = y + 18;
        for (Map.Entry<String, Integer> e : groups.entrySet()) {
            if (textY + 10 > y + h - 2) break;
            String count = e.getValue() + "x";
            int countColor = e.getValue() >= 64 ? 0x55FF55 : e.getValue() >= 16 ? 0xFFAA00 : 0xFFFFFF;
            ctx.text(this.font, count, x + 4, textY, countColor);
            ctx.text(this.font, e.getKey(), x + 4 + this.font.width(count + " "), textY, 0xDDDDDD);
            textY += 11;
        }
    }

    // ── Auto-extract ─────────────────────────────────────────────────────────

    @Unique
    private void es_extractFiltered() {
        if (!es_isChest() || SearchState.query.isBlank()) return;

        java.util.List<Slot> toExtract = new java.util.ArrayList<>();
        for (Slot slot : this.menu.slots) {
            if (!slot.getItem().isEmpty() && ItemMatcher.matches(slot.getItem(), SearchState.query))
                toExtract.add(slot);
        }
        for (Slot slot : toExtract) {
            slotClicked(slot, slot.index, 0, ContainerInput.QUICK_MOVE);
        }
    }
}

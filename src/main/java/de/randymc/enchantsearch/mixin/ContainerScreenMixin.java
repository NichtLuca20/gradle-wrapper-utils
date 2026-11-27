package de.randymc.enchantsearch.mixin;

import de.randymc.enchantsearch.ItemMatcher;
import de.randymc.enchantsearch.SearchState;
import de.randymc.enchantsearch.gui.EnchantSearchWidget;
import de.randymc.enchantsearch.gui.ItemListPanel;
import net.minecraft.client.Minecraft;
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
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenMixin<T extends AbstractContainerMenu> extends Screen {

    // @Shadow @Final: tells Mixin the target field is final, but NOT Java-final here.
    // Java-final would cause the compiler to inline 0 everywhere and break everything.
    @Shadow @Final protected int imageWidth;
    @Shadow @Final protected int imageHeight;
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow @Final protected T menu;

    @Unique private EnchantSearchWidget es_search;
    @Unique private ItemListPanel       es_panel;
    @Unique private Button              es_extractBtn;

    protected ContainerScreenMixin(Component title) { super(title); }

    @Unique
    private boolean es_isChest() {
        return (Object) this instanceof ContainerScreen;
    }

    // ── Init ─────────────────────────────────────────────────────────────────

    @Inject(method = "init", at = @At("TAIL"))
    private void es_onInit(CallbackInfo ci) {
        if (!es_isChest()) return;

        // Chest-only slots (skip last 36 = player inventory + hotbar)
        List<Slot> allSlots = this.menu.slots;
        int chestCount = Math.max(0, allSlots.size() - 36);
        List<Slot> chestSlots = allSlots.subList(0, chestCount);

        // ── Search bar above the chest ──
        int searchX = leftPos + 2;
        int searchY = topPos - 20;
        int searchW = imageWidth - 4;

        es_search = new EnchantSearchWidget(this.font, searchX, searchY, searchW, 14);
        es_search.setText(SearchState.query);
        es_search.setContainerSlots(allSlots);     // full list for slot dimming offset math
        es_search.setGuiPosition(leftPos, topPos);
        this.addRenderableWidget(es_search);

        // ── Item list panel to the right of chest ──
        int panelX = leftPos + imageWidth + 6;
        int panelY = topPos;
        int panelW = 148;
        int panelH = imageHeight - 18;

        es_panel = new ItemListPanel(this.font, panelX, panelY, panelW, panelH);
        es_panel.setSlots(chestSlots);
        this.addRenderableWidget(es_panel);

        // ── Extract button at bottom of panel ──
        int btnX = panelX;
        int btnY = topPos + imageHeight - 16;
        es_extractBtn = Button.builder(
            Component.literal("Alle rausnehmen"),
            btn -> es_extractFiltered(chestSlots)
        ).bounds(btnX, btnY, panelW, 14).build();
        this.addRenderableWidget(es_extractBtn);
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void es_onRemoved(CallbackInfo ci) {
        if (es_search == null) return;
        SearchState.clear();
        es_search    = null;
        es_panel     = null;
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
            // Escape: unfocus, don't close chest
            es_search.setFocused(false);
        } else {
            // All other keys: EditBox handles (backspace, arrows, Ctrl+A…)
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

    // ── Auto-extract ─────────────────────────────────────────────────────────

    @Unique
    private void es_extractFiltered(List<Slot> chestSlots) {
        String q = SearchState.query;
        if (q.isBlank()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.gameMode == null || mc.player == null) return;

        // Collect matching slots (snapshot before modifying inventory)
        List<Slot> toExtract = new ArrayList<>();
        for (Slot slot : chestSlots) {
            if (!slot.getItem().isEmpty() && ItemMatcher.matches(slot.getItem(), q))
                toExtract.add(slot);
        }

        // Shift-click each slot → moves to player inventory
        for (Slot slot : toExtract) {
            mc.gameMode.handleContainerInput(
                menu.containerId,
                slot.index,
                0,
                ContainerInput.QUICK_MOVE,
                mc.player
            );
        }
    }
}

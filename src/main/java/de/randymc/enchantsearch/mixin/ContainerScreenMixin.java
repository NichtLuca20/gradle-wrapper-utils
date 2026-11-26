package de.randymc.enchantsearch.mixin;

import de.randymc.enchantsearch.SearchState;
import de.randymc.enchantsearch.gui.EnchantSearchWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds the enchant search bar to chest-like screens.
 * <p>
 * GenericContainerScreen does not override init/keyPressed/removed itself, so the injections target
 * HandledScreen (where those methods live) and only act on GenericContainerScreen instances.
 * Slot dimming is done per slot by HandledScreenSlotMixin (drawing it here again would darken twice and
 * cover tooltips). Typed characters reach the widget through normal screen focus (ParentElement#charTyped).
 */
@Mixin(HandledScreen.class)
public abstract class ContainerScreenMixin<T extends ScreenHandler> extends Screen {

    @Shadow protected int x;
    @Shadow protected int y;
    @Shadow protected int backgroundWidth;
    @Shadow @Final protected T handler;

    @Unique
    private EnchantSearchWidget es_widget;

    protected ContainerScreenMixin(Text title) {
        super(title);
    }

    @Unique
    private boolean es_isChest() {
        return (Object) this instanceof GenericContainerScreen;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void es_onInit(CallbackInfo ci) {
        if (!es_isChest()) return;
        // Place the search bar above the chest GUI, right-aligned
        int barWidth = Math.min(160, this.backgroundWidth - 8);
        int barX = this.x + this.backgroundWidth - barWidth - 4;
        int barY = this.y - 25;

        es_widget = new EnchantSearchWidget(this.textRenderer, barX, barY, barWidth, 12);
        es_widget.setText(SearchState.query); // keep the query across re-inits (window resize)
        es_widget.setContainerSlots(this.handler.slots);
        this.addDrawableChild(es_widget);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void es_onKeyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (es_widget == null) return;
        // Ctrl+F (keyCode 70, modifier 2 = CTRL) focuses the search bar
        if (keyCode == 70 && (modifiers & 2) != 0) {
            this.setFocused(es_widget);
            cir.setReturnValue(true);
            return;
        }
        if (!es_widget.isFocused()) return;
        if (keyCode == 256) { // Escape: clear the search first, close the screen only when it is empty
            if (!es_widget.getText().isEmpty()) {
                es_widget.clearSearch();
                cir.setReturnValue(true);
            }
            return;
        }
        // Search bar focused: don't let the screen eat typing (e.g. "E" closing the inventory)
        es_widget.keyPressed(keyCode, scanCode, modifiers);
        cir.setReturnValue(true);
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void es_onRemoved(CallbackInfo ci) {
        if (es_widget == null) return;
        SearchState.clear();
        es_widget = null;
    }
}

package de.randymc.enchantsearch.mixin;

import de.randymc.enchantsearch.SearchState;
import de.randymc.enchantsearch.gui.EnchantSearchWidget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GenericContainerScreen.class)
public abstract class ContainerScreenMixin extends HandledScreen<GenericContainerScreenHandler> {

    @Shadow protected abstract <T extends Element & Drawable & Selectable> T addDrawableChild(T drawableElement);

    @Unique
    private EnchantSearchWidget es_widget;

    protected ContainerScreenMixin(GenericContainerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void es_onInit(CallbackInfo ci) {
        // Place the search bar above the chest GUI, right-aligned
        int barWidth = Math.min(160, this.backgroundWidth - 8);
        int barX = this.x + this.backgroundWidth - barWidth - 4;
        int barY = this.y - 25;

        es_widget = new EnchantSearchWidget(this.textRenderer, barX, barY, barWidth, 12);
        es_widget.setContainerSlots(this.handler.slots);
        this.addDrawableChild(es_widget);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void es_onRender(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (es_widget != null) {
            es_widget.renderSlotDimming(context, this.x, this.y);
        }
    }

    // Ctrl+F focuses the search bar
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void es_onKeyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        // Ctrl+F (keyCode 70, modifier 2 = CTRL)
        if (keyCode == 70 && (modifiers & 2) != 0 && es_widget != null) {
            es_widget.setFocused(true);
            cir.setReturnValue(true);
        }
        // If search bar is focused, don't let the screen eat typing
        if (es_widget != null && es_widget.isFocused()) {
            if (keyCode != 256) { // Escape is handled by the widget itself
                es_widget.keyPressed(keyCode, scanCode, modifiers);
                cir.setReturnValue(true);
            }
        }
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void es_onCharTyped(char chr, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (es_widget != null && es_widget.isFocused()) {
            es_widget.charTyped(chr, modifiers);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void es_onRemoved(CallbackInfo ci) {
        SearchState.clear();
        es_widget = null;
    }
}

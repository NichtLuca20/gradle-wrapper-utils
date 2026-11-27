package de.randymc.enchantsearch.mixin;

import de.randymc.enchantsearch.SearchState;
import de.randymc.enchantsearch.gui.EnchantSearchWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenMixin<T extends AbstractContainerMenu> extends Screen {

    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected int imageWidth;
    @Shadow @Final protected T menu;

    @Unique
    private EnchantSearchWidget es_widget;

    protected ContainerScreenMixin(Component title) {
        super(title);
    }

    @Unique
    private boolean es_isChest() {
        return (Object) this instanceof ContainerScreen;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void es_onInit(CallbackInfo ci) {
        if (!es_isChest()) return;
        int barWidth = Math.min(160, this.imageWidth - 8);
        int barX = this.leftPos + this.imageWidth - barWidth - 4;
        int barY = this.topPos - 25;

        es_widget = new EnchantSearchWidget(this.font, barX, barY, barWidth, 12);
        es_widget.setText(SearchState.query);
        es_widget.setContainerSlots(this.menu.slots);
        this.addRenderableWidget(es_widget);
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void es_onRemoved(CallbackInfo ci) {
        if (es_widget == null) return;
        SearchState.clear();
        es_widget = null;
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void es_keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (es_widget != null && es_widget.isFocused()) {
            // Let the search widget consume the key; prevents E/Esc closing the inventory while typing
            if (es_widget.keyPressed(event)) {
                cir.setReturnValue(true);
            }
        }
    }
}

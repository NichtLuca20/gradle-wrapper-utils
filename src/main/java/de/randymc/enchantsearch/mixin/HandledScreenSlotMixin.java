package de.randymc.enchantsearch.mixin;

import de.randymc.enchantsearch.ItemMatcher;
import de.randymc.enchantsearch.SearchState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenSlotMixin<T extends AbstractContainerMenu> {

    @Shadow protected int leftPos;
    @Shadow protected int topPos;

    @Inject(method = "renderSlot", at = @At("TAIL"))
    private void es_afterRenderSlot(GuiGraphicsExtractor context, Slot slot, CallbackInfo ci) {
        if (!SearchState.isActive()) return;
        if (slot.getItem().isEmpty()) return;
        if (!ItemMatcher.matches(slot.getItem(), SearchState.query)) {
            context.fill(
                leftPos + slot.x,
                topPos + slot.y,
                leftPos + slot.x + 16,
                topPos + slot.y + 16,
                0xBB000000
            );
        }
    }
}

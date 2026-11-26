package de.randymc.enchantsearch.mixin;

import de.randymc.enchantsearch.ItemMatcher;
import de.randymc.enchantsearch.SearchState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenSlotMixin<T extends ScreenHandler> {

    @Shadow protected int x;
    @Shadow protected int y;

    // Fallback slot dimming — also covers screens that aren't GenericContainerScreen
    // but share the same SlotMixin. The overlay is intentionally lightweight:
    // a semi-transparent black fill placed right after each slot is drawn.
    @Inject(method = "renderSlot", at = @At("TAIL"))
    private void es_afterRenderSlot(DrawContext context, Slot slot, CallbackInfo ci) {
        if (!SearchState.isActive()) return;
        if (slot.getStack().isEmpty()) return;
        if (!ItemMatcher.matches(slot.getStack(), SearchState.query)) {
            context.fill(
                x + slot.x,
                y + slot.y,
                x + slot.x + 16,
                y + slot.y + 16,
                0xBB000000
            );
        }
    }
}

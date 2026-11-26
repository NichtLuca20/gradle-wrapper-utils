package de.randymc.enchantsearch.mixin;

import de.randymc.enchantsearch.feature.AutoReconnectFeature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.screens.DisconnectedScreen")
public abstract class DisconnectedScreenMixin extends Screen {

    @Unique private int es_countdown = 10 * 20;
    @Unique private Button es_reconnectBtn;

    protected DisconnectedScreenMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"))
    private void es_addReconnectButton(CallbackInfo ci) {
        if (AutoReconnectFeature.lastServerAddress == null) return;

        es_reconnectBtn = Button.builder(
            Component.literal("§aReconnect (10s)"),
            btn -> es_doReconnect()
        ).bounds(this.width / 2 - 100, this.height / 2 + 40, 200, 20).build();

        this.addRenderableWidget(es_reconnectBtn);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void es_tickCountdown(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (es_reconnectBtn == null || AutoReconnectFeature.lastServerAddress == null) return;
        if (es_countdown > 0) {
            es_countdown--;
            int secs = Math.max(1, es_countdown / 20 + 1);
            es_reconnectBtn.setMessage(Component.literal("§aReconnect (" + secs + "s)"));
            if (es_countdown == 0) es_doReconnect();
        }
    }

    @Unique
    private void es_doReconnect() {
        Minecraft client = Minecraft.getInstance();
        String addr = AutoReconnectFeature.lastServerAddress;
        if (addr == null) return;

        ServerData info = new ServerData("RandyMC", addr, ServerData.Type.OTHER);
        client.disconnect(new JoinMultiplayerScreen(new TitleScreen()), false, false);

        client.execute(() ->
            net.minecraft.client.gui.screens.ConnectScreen.startConnecting(
                new JoinMultiplayerScreen(new TitleScreen()),
                client,
                ServerAddress.parseString(addr),
                info,
                false,
                null
            )
        );
    }
}

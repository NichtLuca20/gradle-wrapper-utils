package de.randymc.enchantsearch.mixin;

import de.randymc.enchantsearch.feature.AutoReconnectFeature;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class DisconnectedScreenMixin extends Screen {

    @Unique private int es_countdown = 10 * 20; // 10 seconds in ticks
    @Unique private ButtonWidget es_reconnectBtn;

    protected DisconnectedScreenMixin(Text title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"))
    private void es_addReconnectButton(CallbackInfo ci) {
        if (AutoReconnectFeature.lastServerAddress == null) return;

        es_reconnectBtn = ButtonWidget.builder(
            Text.literal("§aReconnect (10s)"),
            btn -> es_doReconnect()
        ).dimensions(this.width / 2 - 100, this.height / 2 + 40, 200, 20).build();

        this.addDrawableChild(es_reconnectBtn);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void es_tickCountdown(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (es_reconnectBtn == null || AutoReconnectFeature.lastServerAddress == null) return;

        if (es_countdown > 0) {
            es_countdown--;
            int secs = es_countdown / 20 + 1;
            es_reconnectBtn.setMessage(Text.literal("§aReconnect (" + secs + "s)"));
            if (es_countdown == 0) es_doReconnect();
        }
    }

    @Unique
    private void es_doReconnect() {
        MinecraftClient client = MinecraftClient.getInstance();
        String addr = AutoReconnectFeature.lastServerAddress;
        if (addr == null) return;

        ServerInfo info = new ServerInfo("RandyMC", addr, ServerInfo.ServerType.OTHER);
        client.world.disconnect();
        client.disconnect();
        ConnectScreen_connect(client, info);
    }

    @Unique
    private void ConnectScreen_connect(MinecraftClient client, ServerInfo info) {
        // Navigate back via MultiplayerScreen which handles the actual connection
        MultiplayerScreen mpScreen = new MultiplayerScreen(new TitleScreen());
        net.minecraft.client.gui.screen.ConnectScreen.connect(
            mpScreen, client, ServerAddress.parse(info.address), info, false, null
        );
    }
}

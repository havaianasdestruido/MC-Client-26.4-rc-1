package net.minecraft.client.gui.screens;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/InBedChatScreen.class */
public class InBedChatScreen extends ChatScreen {
    private Button leaveBedButton;

    public InBedChatScreen(final String initial, final boolean isDraft) {
        super(initial, isDraft, false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v3, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.ChatScreen, net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        this.leaveBedButton = Button.builder(Component.translatable("multiplayer.stopSleeping"), button -> {
            sendWakeUp();
        }).bounds((this.width / 2) - 100, this.height - 40, 200, 20).build();
        addRenderableWidget(this.leaveBedButton);
    }

    @Override // net.minecraft.client.gui.screens.ChatScreen, net.minecraft.client.gui.screens.Screen
    public void onClose() {
        sendWakeUp();
    }

    private void sendWakeUp() {
        ClientPacketListener connection = this.minecraft.player.connection;
        connection.send(new ServerboundPlayerCommandPacket(this.minecraft.player, ServerboundPlayerCommandPacket.Action.STOP_SLEEPING));
    }

    public void onPlayerWokeUp() {
        String text = this.input.getValue();
        if (this.isDraft || text.isEmpty()) {
            this.exitReason = ChatScreen.ExitReason.INTERRUPTED;
            this.minecraft.gui.setScreen(null);
            return;
        }
        this.exitReason = ChatScreen.ExitReason.DONE;
        this.minecraft.gui.setScreen(new ChatScreen(text, false));
    }
}

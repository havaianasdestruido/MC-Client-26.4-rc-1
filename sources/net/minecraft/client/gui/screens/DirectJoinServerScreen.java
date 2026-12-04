package net.minecraft.client.gui.screens;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/DirectJoinServerScreen.class */
public class DirectJoinServerScreen extends Screen {
    private static final Component ENTER_IP_LABEL = Component.translatable("manageServer.enterIp");
    private Button selectButton;
    private final ServerData serverData;
    private EditBox ipEdit;
    private final BooleanConsumer callback;
    private final Screen lastScreen;

    public DirectJoinServerScreen(final Screen lastScreen, final BooleanConsumer callback, final ServerData serverData) {
        super(Component.translatable("selectServer.direct"));
        this.lastScreen = lastScreen;
        this.serverData = serverData;
        this.callback = callback;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (this.selectButton.active && getFocused() == this.ipEdit && event.isConfirmation()) {
            onSelect();
            return true;
        }
        return super.keyPressed(event);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v15, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v4, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.ipEdit = new EditBox(this.font, (this.width / 2) - 100, 116, 200, 20, ENTER_IP_LABEL);
        this.ipEdit.setMaxLength(128);
        this.ipEdit.setValue(this.minecraft.options.lastMpIp);
        this.ipEdit.setResponder(value -> {
            updateSelectButtonStatus();
        });
        addWidget(this.ipEdit);
        this.selectButton = (Button) addRenderableWidget(Button.builder(Component.translatable("selectServer.select"), button -> {
            onSelect();
        }).bounds((this.width / 2) - 100, (this.height / 4) + 96 + 12, 200, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button2 -> {
            this.callback.accept(false);
        }).bounds((this.width / 2) - 100, (this.height / 4) + 120 + 12, 200, 20).build());
        updateSelectButtonStatus();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        setInitialFocus(this.ipEdit);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void resize(final int width, final int height) {
        String oldEdit = this.ipEdit.getValue();
        init(width, height);
        this.ipEdit.setValue(oldEdit);
    }

    private void onSelect() {
        this.serverData.ip = this.ipEdit.getValue();
        this.callback.accept(true);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        this.minecraft.options.lastMpIp = this.ipEdit.getValue();
        this.minecraft.options.save();
    }

    private void updateSelectButtonStatus() {
        this.selectButton.active = ServerAddress.isValidAddress(this.ipEdit.getValue());
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, -1);
        graphics.text(this.font, ENTER_IP_LABEL, ((this.width / 2) - 100) + 1, 100, CommonColors.LIGHT_GRAY);
        this.ipEdit.extractRenderState(graphics);
    }
}

package net.minecraft.client.gui.screens;

import java.util.Objects;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/DatapackLoadFailureScreen.class */
public class DatapackLoadFailureScreen extends Screen {
    private MultiLineLabel message;
    private final Runnable cancelCallback;
    private final Runnable safeModeCallback;

    public DatapackLoadFailureScreen(final Runnable cancelCallback, final Runnable safeModeCallback) {
        super(Component.translatable("datapackFailure.title"));
        this.message = MultiLineLabel.EMPTY;
        this.cancelCallback = cancelCallback;
        this.safeModeCallback = safeModeCallback;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v10, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v6, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        this.message = MultiLineLabel.create(this.font, getTitle(), this.width - 50);
        addRenderableWidget(Button.builder(Component.translatable("datapackFailure.safeMode"), button -> {
            this.safeModeCallback.run();
        }).bounds((this.width / 2) - 155, (this.height / 6) + 96, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, button2 -> {
            this.cancelCallback.run();
        }).bounds(((this.width / 2) - 155) + 160, (this.height / 6) + 96, 150, 20).build());
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        ActiveTextCollector textRenderer = graphics.textRenderer();
        Objects.requireNonNull(this.font);
        this.message.visitLines(TextAlignment.CENTER, this.width / 2, 70, 9, textRenderer);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }
}

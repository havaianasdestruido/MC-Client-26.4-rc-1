package net.minecraft.client.gui.screens;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonLinks;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/CreditsAndAttributionScreen.class */
public class CreditsAndAttributionScreen extends Screen {
    private static final int BUTTON_SPACING = 8;
    private static final int BUTTON_WIDTH = 210;
    private static final Component TITLE = Component.translatable("credits_and_attribution.screen.title");
    private static final Component CREDITS_BUTTON = Component.translatable("credits_and_attribution.button.credits");
    private static final Component ATTRIBUTION_BUTTON = Component.translatable("credits_and_attribution.button.attribution");
    private static final Component LICENSES_BUTTON = Component.translatable("credits_and_attribution.button.licenses");
    private final Screen lastScreen;
    private final HeaderAndFooterLayout layout;

    public CreditsAndAttributionScreen(final Screen lastScreen) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this);
        this.lastScreen = lastScreen;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v13, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v17, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v5, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v9, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(TITLE, this.font);
        LinearLayout content = ((LinearLayout) this.layout.addToContents(LinearLayout.vertical())).spacing(8);
        content.defaultCellSetting().alignHorizontallyCenter();
        content.addChild(Button.builder(CREDITS_BUTTON, button -> {
            openCreditsScreen();
        }).width(BUTTON_WIDTH).build());
        content.addChild(Button.builder(ATTRIBUTION_BUTTON, ConfirmLinkScreen.confirmLink(this, CommonLinks.ATTRIBUTION)).width(BUTTON_WIDTH).build());
        content.addChild(Button.builder(LICENSES_BUTTON, ConfirmLinkScreen.confirmLink(this, CommonLinks.LICENSES)).width(BUTTON_WIDTH).build());
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button2 -> {
            onClose();
        }).width(200).build());
        this.layout.arrangeElements();
        this.layout.visitWidgets((v1) -> {
            addRenderableWidget(v1);
        });
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    private void openCreditsScreen() {
        this.minecraft.gui.setScreen(new WinScreen(false, () -> {
            this.minecraft.gui.setScreen(this);
        }));
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }
}

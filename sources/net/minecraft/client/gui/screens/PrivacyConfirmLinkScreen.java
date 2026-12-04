package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.Blaze3D;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.net.URI;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/PrivacyConfirmLinkScreen.class */
public class PrivacyConfirmLinkScreen extends ConfirmLinkScreen {
    private static final Component TITLE = Component.translatable("gui.privacy_link.title").withStyle(style -> {
        return style.withColor(CommonColors.YELLOW).withUnderlined(true);
    });
    private static final Component MESSAGE = Component.translatable("gui.privacy_link.message");
    private final Component urlComponent;

    public PrivacyConfirmLinkScreen(final BooleanConsumer callback, final URI url) {
        super(callback, TITLE, MESSAGE, url, CommonComponents.GUI_CANCEL, true);
        this.urlComponent = Component.literal(url.toString()).withStyle(ChatFormatting.WHITE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.ConfirmScreen, net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.defaultCellSetting().alignHorizontallyCenter();
        this.layout.addChild(new MultiLineTextWidget(this.title, this.font).setMaxWidth(this.width - 50).setMaxRows(4).setCentered(true));
        this.layout.addChild(new MultiLineTextWidget(MESSAGE, this.font).setMaxWidth(this.width - 50).setMaxRows(15).setCentered(true));
        addAdditionalText();
        LinearLayout buttonLayout = (LinearLayout) this.layout.addChild(LinearLayout.horizontal().spacing(4));
        buttonLayout.defaultCellSetting().paddingTop(16);
        addButtons(buttonLayout);
        this.layout.visitWidgets((v1) -> {
            addRenderableWidget(v1);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.ConfirmLinkScreen, net.minecraft.client.gui.screens.ConfirmScreen
    protected void addAdditionalText() {
        this.layout.addChild(new StringWidget(this.urlComponent, this.font));
    }

    public static void confirmLinkNow(final Screen parentScreen, final URI uri) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.gui.setScreen(new PrivacyConfirmLinkScreen(shouldOpen -> {
            if (shouldOpen) {
                Blaze3D.openUri(uri);
            }
            minecraft.gui.setScreen(parentScreen);
        }, uri));
    }
}

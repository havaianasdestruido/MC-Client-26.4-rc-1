package com.mojang.realmsclient.gui.screens;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.task.GetServerDetailsTask;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.CommonLinks;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsTermsScreen.class */
public class RealmsTermsScreen extends RealmsScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component TITLE = Component.translatable("mco.terms.title");
    private static final Component TERMS_STATIC_TEXT = Component.translatable("mco.terms.sentence.1");
    private static final Component TERMS_LINK_TEXT = CommonComponents.space().append(Component.translatable("mco.terms.sentence.2").withStyle(Style.EMPTY.withUnderlined(true)));
    private final Screen lastScreen;
    private final RealmsServer realmsServer;
    private boolean onLink;

    public RealmsTermsScreen(final Screen lastScreen, final RealmsServer realmsServer) {
        super(TITLE);
        this.lastScreen = lastScreen;
        this.realmsServer = realmsServer;
    }

    /* JADX WARN: Type inference failed for: r1v10, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v5, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        int columnWidth = (this.width / 4) - 2;
        addRenderableWidget(Button.builder(Component.translatable("mco.terms.buttons.agree"), button -> {
            agreedToTos();
        }).bounds(this.width / 4, row(12), columnWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("mco.terms.buttons.disagree"), button2 -> {
            this.minecraft.gui.setScreen(this.lastScreen);
        }).bounds((this.width / 2) + 4, row(12), columnWidth, 20).build());
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (event.isEscape()) {
            this.minecraft.gui.setScreen(this.lastScreen);
            return true;
        }
        return super.keyPressed(event);
    }

    private void agreedToTos() {
        RealmsClient client = RealmsClient.getOrCreate();
        try {
            client.agreeToTos();
            this.minecraft.gui.setScreen(new RealmsLongRunningMcoTaskScreen(this.lastScreen, new GetServerDetailsTask(this.lastScreen, this.realmsServer)));
        } catch (RealmsServiceException e) {
            LOGGER.error("Couldn't agree to TOS", e);
        }
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (event.isLeftMouse() && this.onLink) {
            this.minecraft.keyboardHandler.setClipboard(CommonLinks.REALMS_TERMS.toString());
            Blaze3D.openUri(CommonLinks.REALMS_TERMS);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), TERMS_STATIC_TEXT).append(CommonComponents.SPACE).append(TERMS_LINK_TEXT);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 17, -1);
        graphics.text(this.font, TERMS_STATIC_TEXT, (this.width / 2) - 120, row(5), -1);
        int firstPartWidth = this.font.width(TERMS_STATIC_TEXT);
        int x1 = ((this.width / 2) - InputConstants.KEYCODE_Y) + firstPartWidth;
        int y1 = row(5);
        int x2 = x1 + this.font.width(TERMS_LINK_TEXT) + 1;
        Objects.requireNonNull(this.font);
        int y2 = y1 + 1 + 9;
        this.onLink = x1 <= graphics.mouseX() && graphics.mouseX() <= x2 && y1 <= graphics.mouseY() && graphics.mouseY() <= y2;
        graphics.text(this.font, TERMS_LINK_TEXT, ((this.width / 2) - 120) + firstPartWidth, row(5), this.onLink ? -9670204 : -13408581);
    }
}

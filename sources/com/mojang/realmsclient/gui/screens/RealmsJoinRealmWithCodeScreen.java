package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.RealmsUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.util.StringUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsJoinRealmWithCodeScreen.class */
public class RealmsJoinRealmWithCodeScreen extends AbstractRealmsCodeScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component TITLE = Component.translatable("mco.selectServer.joinCode.title");
    private static final Component JOIN_CODE_LABEL = Component.translatable("mco.selectServer.joinCode").withColor(CommonColors.LIGHT_GRAY);
    private static final Component JOIN_CODE_HINT = Component.translatable("mco.selectServer.joinCode.hint");
    private static final Component JOIN_REALM_TEXT = Component.translatable("mco.selectServer.joinCode.select");
    private static final Component VALIDATING_CODE_TEXT = Component.translatable("mco.selectServer.joinCode.validating").withColor(-1);
    private static final Component INVALID_CODE_TEXT = Component.translatable("mco.selectServer.joinCode.invalid").withColor(CommonColors.RED);
    private final Screen lastScreen;
    private final Runnable onJoin;
    private EditBox joinCode;
    private Button joinButton;
    private Component message;

    public RealmsJoinRealmWithCodeScreen(final Screen lastScreen, final Runnable onJoin) {
        super(TITLE);
        this.lastScreen = lastScreen;
        this.onJoin = onJoin;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v16, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v8, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(TITLE, this.font);
        LinearLayout content = (LinearLayout) this.layout.addToContents(LinearLayout.vertical().spacing(8));
        this.joinCode = new EditBox(this.font, 200, 20, JOIN_CODE_LABEL);
        this.joinCode.setHint(JOIN_CODE_HINT);
        content.addChild(CommonLayouts.labeledElement(this.font, this.joinCode, JOIN_CODE_LABEL));
        this.joinButton = (Button) content.addChild(Button.builder(JOIN_REALM_TEXT, button -> {
            joinRealm();
        }).width(200).build());
        this.joinButton.active = false;
        this.joinCode.setResponder(value -> {
            this.joinButton.active = !StringUtil.isBlank(value);
            this.message = null;
        });
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, button2 -> {
            onClose();
        }).width(200).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        if (this.joinCode != null) {
            setInitialFocus(this.joinCode);
        }
    }

    private void joinRealm() {
        if (this.joinCode == null || this.joinButton == null) {
            return;
        }
        String code = this.joinCode.getValue().trim();
        if (StringUtil.isBlank(code)) {
            return;
        }
        this.joinCode.setEditable(false);
        this.joinButton.active = false;
        showMessage(VALIDATING_CODE_TEXT);
        RealmsUtil.runAsync(client -> {
            client.redeemInviteCode(code);
        }, this::onJoinFailure).thenRunAsync(() -> {
            if (this.minecraft.gui.screen() == this) {
                this.onJoin.run();
            }
        }, this.screenExecutor);
    }

    private void onJoinFailure(final RealmsServiceException exception) {
        LOGGER.error("Couldn't redeem invite code", exception);
        this.screenExecutor.execute(() -> {
            if (this.minecraft.gui.screen() == this && this.joinCode != null && this.joinButton != null) {
                this.joinCode.setEditable(true);
                this.joinButton.active = !StringUtil.isBlank(this.joinCode.getValue());
                showMessage(INVALID_CODE_TEXT);
            }
        });
    }

    private void showMessage(final Component message) {
        this.message = message;
        this.minecraft.getNarrator().saySystemNow(message);
    }

    @Override // com.mojang.realmsclient.gui.screens.AbstractRealmsCodeScreen, net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (this.message != null && this.joinButton != null) {
            graphics.centeredText(this.font, this.message, this.width / 2, this.joinButton.getY() + this.joinButton.getHeight() + 8, -1);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }
}

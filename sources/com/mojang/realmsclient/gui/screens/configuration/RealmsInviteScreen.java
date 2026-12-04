package com.mojang.realmsclient.gui.screens.configuration;

import com.mojang.realmsclient.dto.RealmsServer;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.CommonColors;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsInviteScreen.class */
public class RealmsInviteScreen extends RealmsScreen {
    private static final Component TITLE = Component.translatable("mco.configure.world.buttons.invite");
    private static final Component NAME_LABEL = Component.translatable("mco.configure.world.invite.profile.name").withColor(CommonColors.LIGHT_GRAY);
    private static final Component INVITING_PLAYER_TEXT = Component.translatable("mco.configure.world.players.inviting").withColor(CommonColors.LIGHT_GRAY);
    private static final Component NO_SUCH_PLAYER_ERROR_TEXT = Component.translatable("mco.configure.world.players.error").withColor(CommonColors.RED);
    private static final Component DUPLICATE_PLAYER_TEXT = Component.translatable("mco.configure.world.players.invite.duplicate").withColor(CommonColors.RED);
    private final HeaderAndFooterLayout layout;
    private EditBox profileName;
    private Button inviteButton;
    private final RealmsServer serverData;
    private final RealmsConfigureWorldScreen configureScreen;
    private Component message;

    public RealmsInviteScreen(final RealmsConfigureWorldScreen configureScreen, final RealmsServer serverData) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this);
        this.configureScreen = configureScreen;
        this.serverData = serverData;
    }

    /* JADX WARN: Type inference failed for: r1v12, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v8, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(TITLE, this.font);
        LinearLayout content = (LinearLayout) this.layout.addToContents(LinearLayout.vertical().spacing(8));
        this.profileName = new EditBox(this.minecraft.font, 200, 20, Component.translatable("mco.configure.world.invite.profile.name"));
        content.addChild(CommonLayouts.labeledElement(this.font, this.profileName, NAME_LABEL));
        this.inviteButton = (Button) content.addChild(Button.builder(TITLE, button -> {
            onInvite();
        }).width(200).build());
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, button2 -> {
            onClose();
        }).width(200).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        if (this.profileName != null) {
            setInitialFocus(this.profileName);
        }
    }

    private void onInvite() {
        if (this.inviteButton == null || this.profileName == null) {
            return;
        }
        if (StringUtil.isBlank(this.profileName.getValue())) {
            showMessage(NO_SUCH_PLAYER_ERROR_TEXT);
        } else if (this.serverData.players.stream().anyMatch(player -> {
            return player.name.equalsIgnoreCase(this.profileName.getValue());
        })) {
            showMessage(DUPLICATE_PLAYER_TEXT);
        } else {
            long serverId = this.serverData.id;
            String name = this.profileName.getValue().trim();
            this.inviteButton.active = false;
            this.profileName.setEditable(false);
            showMessage(INVITING_PLAYER_TEXT);
            CompletableFuture.supplyAsync(() -> {
                return Boolean.valueOf(this.configureScreen.invitePlayer(serverId, name));
            }, Util.ioPool()).thenAcceptAsync(success -> {
                if (success.booleanValue()) {
                    this.minecraft.gui.setScreen(this.configureScreen);
                } else {
                    showMessage(NO_SUCH_PLAYER_ERROR_TEXT);
                }
                this.profileName.setEditable(true);
                this.inviteButton.active = true;
            }, this.screenExecutor);
        }
    }

    private void showMessage(final Component message) {
        this.message = message;
        this.minecraft.getNarrator().saySystemNow(message);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.configureScreen);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (this.message != null && this.inviteButton != null) {
            graphics.centeredText(this.font, this.message, this.width / 2, this.inviteButton.getY() + this.inviteButton.getHeight() + 8, -1);
        }
    }
}

package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.task.RealmCreationTask;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsCreateRealmScreen.class */
public class RealmsCreateRealmScreen extends RealmsScreen {
    private static final Component CREATE_REALM_TEXT = Component.translatable("mco.selectServer.create");
    private static final Component NAME_LABEL = Component.translatable("mco.configure.world.name");
    private static final Component DESCRIPTION_LABEL = Component.translatable("mco.configure.world.description");
    private static final int BUTTON_SPACING = 10;
    private static final int CONTENT_WIDTH = 210;
    private final RealmsMainScreen lastScreen;
    private final HeaderAndFooterLayout layout;
    private EditBox nameBox;
    private EditBox descriptionBox;
    private final Runnable createWorldRunnable;

    public RealmsCreateRealmScreen(final RealmsMainScreen lastScreen, final RealmsServer server, final boolean isSnapshot) {
        super(CREATE_REALM_TEXT);
        this.layout = new HeaderAndFooterLayout(this);
        this.lastScreen = lastScreen;
        this.createWorldRunnable = () -> {
            createWorld(server, isSnapshot);
        };
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(this.title, this.font);
        LinearLayout content = ((LinearLayout) this.layout.addToContents(LinearLayout.vertical())).spacing(10);
        Button createButton = Button.builder(CommonComponents.GUI_CONTINUE, button -> {
            this.createWorldRunnable.run();
        }).build();
        createButton.active = false;
        this.nameBox = new EditBox(this.font, CONTENT_WIDTH, 20, NAME_LABEL);
        this.nameBox.setResponder(value -> {
            createButton.active = !StringUtil.isBlank(value);
        });
        this.descriptionBox = new EditBox(this.font, CONTENT_WIDTH, 20, DESCRIPTION_LABEL);
        content.addChild(CommonLayouts.labeledElement(this.font, this.nameBox, NAME_LABEL));
        content.addChild(CommonLayouts.labeledElement(this.font, this.descriptionBox, DESCRIPTION_LABEL));
        LinearLayout bottomButtons = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(10));
        bottomButtons.addChild(createButton);
        bottomButtons.addChild(Button.builder(CommonComponents.GUI_BACK, button2 -> {
            onClose();
        }).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        setInitialFocus(this.nameBox);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    private void createWorld(final RealmsServer server, final boolean initializeSnapshotRealm) {
        if (!server.isSnapshotRealm() && initializeSnapshotRealm) {
            AtomicBoolean canceled = new AtomicBoolean();
            this.minecraft.gui.setScreen(new AlertScreen(() -> {
                canceled.set(true);
                this.lastScreen.resetScreen();
                this.minecraft.gui.setScreen(this.lastScreen);
            }, Component.translatable("mco.upload.preparing"), Component.empty()));
            CompletableFuture.supplyAsync(() -> {
                return createSnapshotRealm(server);
            }, Util.backgroundExecutor()).thenAcceptAsync(snapshotServer -> {
                if (!canceled.get()) {
                    showResetWorldScreen(snapshotServer);
                }
            }, (Executor) this.minecraft).exceptionallyAsync(ex -> {
                Component errorMessage;
                this.lastScreen.resetScreen();
                Throwable patt0$temp = ex.getCause();
                if (patt0$temp instanceof RealmsServiceException) {
                    RealmsServiceException realmsServiceException = (RealmsServiceException) patt0$temp;
                    errorMessage = realmsServiceException.realmsError.errorMessage();
                } else {
                    errorMessage = Component.translatable("mco.errorMessage.initialize.failed");
                }
                this.minecraft.gui.setScreen(new RealmsGenericErrorScreen(errorMessage, this.lastScreen));
                return null;
            }, this.minecraft);
            return;
        }
        showResetWorldScreen(server);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static RealmsServer createSnapshotRealm(final RealmsServer server) {
        RealmsClient client = RealmsClient.getOrCreate();
        try {
            return client.createSnapshotRealm(Long.valueOf(server.id));
        } catch (RealmsServiceException e) {
            throw new RuntimeException(e);
        }
    }

    private void showResetWorldScreen(final RealmsServer server) {
        RealmCreationTask realmCreationTask = new RealmCreationTask(server.id, this.nameBox.getValue().trim(), this.descriptionBox.getValue().trim());
        RealmsResetWorldScreen resetWorldScreen = RealmsResetWorldScreen.forNewRealm(this, server, realmCreationTask, () -> {
            this.minecraft.execute(() -> {
                RealmsMainScreen.refreshServerList();
                this.minecraft.gui.setScreen(this.lastScreen);
            });
        });
        this.minecraft.gui.setScreen(resetWorldScreen);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }
}

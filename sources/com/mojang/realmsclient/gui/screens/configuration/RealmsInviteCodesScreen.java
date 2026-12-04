package com.mojang.realmsclient.gui.screens.configuration;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.InviteCode;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.AbstractRealmsCodeScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.util.RealmsUtil;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsInviteCodesScreen.class */
public class RealmsInviteCodesScreen extends AbstractRealmsCodeScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    static final Component TITLE = Component.translatable("mco.configure.world.buttons.invite_codes");
    private static final Component LOADING_TEXT = Component.translatable("mco.configure.world.invite_codes.loading");
    private static final Component COPY_LABEL = Component.translatable("mco.configure.world.invite_codes.copy");
    private static final Component DELETE_LABEL = Component.translatable("mco.configure.world.invite_codes.delete");
    private static final Component EDIT_LABEL = Component.translatable("mco.configure.world.invite_codes.edit");
    private static final Component CREATE_LABEL = Component.translatable("mco.configure.world.invite_codes.create");
    private static final int MAX_INVITE_CODES = 5;
    private static final int SPACING = 8;
    private static final int CONTENT_WIDTH = 308;
    private static final int BOTTOM_BUTTON_WIDTH = 150;
    private static final int TOP_BUTTON_WIDTH = 97;
    private static final int FOOTER_HEIGHT = 64;
    private static final int ENTRY_HEIGHT = 28;
    private final RealmsConfigureWorldScreen configureScreen;
    private final long realmId;
    private Button copyButton;
    private Button editButton;
    private Button deleteButton;
    private Button createButton;
    private Button backButton;
    private InviteCodeSelectionList inviteCodeList;
    private List<InviteCode> inviteCodes;
    private boolean fetchedInviteCodes;

    public RealmsInviteCodesScreen(final RealmsConfigureWorldScreen configureScreen, final RealmsServer serverData) {
        super(TITLE);
        this.inviteCodes = List.of();
        this.fetchedInviteCodes = false;
        this.configureScreen = configureScreen;
        this.realmId = serverData.id;
    }

    /* JADX WARN: Type inference failed for: r2v10, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v14, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v19, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v23, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v6, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        Component title;
        this.layout.removeChildren();
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical().spacing(8));
        header.defaultCellSetting().alignHorizontallyCenter();
        if (this.fetchedInviteCodes) {
            title = Component.translatable("mco.configure.world.invite_codes.title", Integer.valueOf(this.inviteCodes.size()), 5);
        } else {
            title = getTitle();
        }
        Component headerTitle = title;
        header.addChild(new StringWidget(headerTitle, this.font));
        int headerHeight = 33;
        if (this.fetchedInviteCodes && this.inviteCodes.isEmpty()) {
            MultiLineTextWidget subtitle = (MultiLineTextWidget) header.addChild(new MultiLineTextWidget(Component.translatable("mco.configure.world.invite_codes.subtitle", 5).withColor(CommonColors.LIGHT_GRAY), this.font).setCentered(true).setMaxWidth(CONTENT_WIDTH));
            headerHeight = 33 + subtitle.getHeight();
        }
        this.layout.setHeaderHeight(headerHeight);
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.vertical().spacing(8));
        LinearLayout actionRow = (LinearLayout) footer.addChild(LinearLayout.horizontal().spacing(8));
        this.copyButton = (Button) actionRow.addChild(Button.builder(COPY_LABEL, button -> {
            onCopy();
        }).width(97).build());
        this.deleteButton = (Button) actionRow.addChild(Button.builder(DELETE_LABEL, button2 -> {
            onDelete();
        }).width(97).build());
        this.editButton = (Button) actionRow.addChild(Button.builder(EDIT_LABEL, button3 -> {
            onEdit();
        }).width(97).build());
        LinearLayout manageRow = (LinearLayout) footer.addChild(LinearLayout.horizontal().spacing(8));
        this.createButton = (Button) manageRow.addChild(Button.builder(CREATE_LABEL, button4 -> {
            onCreate();
        }).width(150).build());
        this.backButton = (Button) manageRow.addChild(Button.builder(CommonComponents.GUI_BACK, button5 -> {
            onClose();
        }).width(150).build());
        this.layout.setFooterHeight(64);
        if (this.fetchedInviteCodes) {
            this.inviteCodeList = (InviteCodeSelectionList) this.layout.addToContents(new InviteCodeSelectionList(this, this.inviteCodes));
        } else {
            this.inviteCodeList = null;
            this.layout.addToContents(new LoadingDotsWidget(this.font, LOADING_TEXT));
        }
        updateButtonStates();
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
        if (!this.fetchedInviteCodes) {
            fetchInviteCodes();
        }
    }

    private void fetchInviteCodes() {
        setControlsActive(false);
        Screen errorReturnScreen = this.fetchedInviteCodes ? this : this.configureScreen;
        RealmsUtil.supplyAsync(client -> {
            return client.inviteCodes(this.realmId);
        }, exception -> {
            handleFailure(exception, "Couldn't get invite codes", errorReturnScreen);
        }).thenAcceptAsync(result -> {
            this.inviteCodes = result.inviteCodes();
            this.fetchedInviteCodes = true;
            rebuildWidgets();
            scheduleNarration();
        }, this.screenExecutor);
    }

    private void updateButtonStates() {
        boolean hasSelection = (this.inviteCodeList == null || this.inviteCodeList.getSelectedCode() == null) ? false : true;
        if (this.copyButton != null) {
            this.copyButton.active = hasSelection;
        }
        if (this.editButton != null) {
            this.editButton.active = hasSelection;
        }
        if (this.deleteButton != null) {
            this.deleteButton.active = hasSelection;
        }
        if (this.createButton != null) {
            this.createButton.active = this.fetchedInviteCodes && this.inviteCodes.size() < 5;
        }
    }

    private void setControlsActive(final boolean controlsActive) {
        if (this.inviteCodeList != null) {
            this.inviteCodeList.active = controlsActive;
        }
        if (controlsActive) {
            updateButtonStates();
            return;
        }
        if (this.copyButton != null) {
            this.copyButton.active = false;
        }
        if (this.editButton != null) {
            this.editButton.active = false;
        }
        if (this.deleteButton != null) {
            this.deleteButton.active = false;
        }
        if (this.createButton != null) {
            this.createButton.active = false;
        }
    }

    private void handleFailure(final RealmsServiceException exception, final String message, final Screen errorReturnScreen) {
        LOGGER.error("{}", message, exception);
        this.screenExecutor.execute(() -> {
            setControlsActive(true);
            if (this.backButton != null) {
                this.backButton.active = true;
            }
            this.minecraft.gui.setScreen(new RealmsGenericErrorScreen(exception, errorReturnScreen));
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.mojang.realmsclient.gui.screens.AbstractRealmsCodeScreen, net.minecraft.client.gui.screens.Screen
    public void repositionElements() {
        super.repositionElements();
        if (this.inviteCodeList != null) {
            this.inviteCodeList.updateSize(this.width, this.layout);
        }
    }

    @Override // com.mojang.realmsclient.gui.screens.AbstractRealmsCodeScreen
    protected boolean shouldRenderListBackgroundAndSeparators() {
        return this.inviteCodeList == null;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return this.fetchedInviteCodes ? super.getNarrationMessage() : CommonComponents.joinForNarration(super.getNarrationMessage(), LOADING_TEXT);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        if (this.backButton == null || this.backButton.active) {
            this.minecraft.gui.setScreen(this.configureScreen);
        }
    }

    private void onCopy() {
        InviteCode selected;
        if (this.inviteCodeList != null && (selected = this.inviteCodeList.getSelectedCode()) != null) {
            this.minecraft.keyboardHandler.setClipboard(selected.code());
        }
    }

    private void onDelete() {
        InviteCode selected;
        if (this.inviteCodeList == null || (selected = this.inviteCodeList.getSelectedCode()) == null) {
            return;
        }
        setControlsActive(false);
        if (this.backButton != null) {
            this.backButton.active = false;
        }
        RealmsUtil.runAsync(client -> {
            client.deleteInviteCode(selected.code());
        }, exception -> {
            handleFailure(exception, "Couldn't delete invite code", this);
        }).thenRunAsync(() -> {
            if (this.backButton != null) {
                this.backButton.active = true;
            }
            refreshInviteCodes();
        }, this.screenExecutor);
    }

    private void onCreate() {
        if (!this.fetchedInviteCodes || this.inviteCodes.size() >= 5) {
            return;
        }
        setControlsActive(false);
        if (this.backButton != null) {
            this.backButton.active = false;
        }
        RealmsUtil.runAsync(client -> {
            client.createInviteCode(this.realmId, true, null);
        }, exception -> {
            handleFailure(exception, "Couldn't create invite code", this);
        }).thenRunAsync(() -> {
            if (this.backButton != null) {
                this.backButton.active = true;
            }
            refreshInviteCodes();
        }, this.screenExecutor);
    }

    private void onEdit() {
        InviteCode selected;
        if (this.inviteCodeList != null && (selected = this.inviteCodeList.getSelectedCode()) != null) {
            this.minecraft.gui.setScreen(new RealmsEditInviteCodeScreen(this, this.realmId, selected));
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void refreshInviteCodes() {
        if (this.inviteCodeList != null) {
            this.inviteCodeList.setSelected((InviteCodeSelectionList.Entry) null);
        }
        fetchInviteCodes();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsInviteCodesScreen$InviteCodeSelectionList.class */
    public class InviteCodeSelectionList extends ObjectSelectionList<Entry> {
        final /* synthetic */ RealmsInviteCodesScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public InviteCodeSelectionList(final RealmsInviteCodesScreen this$0, final List<InviteCode> inviteCodes) {
            super(Minecraft.getInstance(), this$0.width, this$0.layout.getContentHeight(), this$0.layout.getHeaderHeight(), 28);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            inviteCodes.forEach(inviteCode -> {
                addEntry(new Entry(this, inviteCode));
            });
        }

        public InviteCode getSelectedCode() {
            Entry selected = (Entry) getSelected();
            if (selected == null) {
                return null;
            }
            return selected.inviteCode;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public void setSelected(final Entry entry) {
            super.setSelected((InviteCodeSelectionList) entry);
            this.this$0.updateButtonStates();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return RealmsInviteCodesScreen.CONTENT_WIDTH;
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsInviteCodesScreen$InviteCodeSelectionList$Entry.class */
        public class Entry extends ObjectSelectionList.Entry<Entry> {
            private final InviteCode inviteCode;
            final /* synthetic */ InviteCodeSelectionList this$1;

            public Entry(final InviteCodeSelectionList this$1, final InviteCode inviteCode) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.inviteCode = inviteCode;
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
            public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
                if (event.isLeftMouse()) {
                    this.this$1.setSelected(this);
                    return true;
                }
                return false;
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                int contentYMiddle = getContentYMiddle();
                Objects.requireNonNull(this.this$1.this$0.font);
                int textY = contentYMiddle - (9 / 2);
                graphics.text(this.this$1.this$0.font, this.inviteCode.code(), getContentX() + 8, textY, -1);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return Component.translatable("narrator.select", this.inviteCode.code());
            }
        }
    }
}

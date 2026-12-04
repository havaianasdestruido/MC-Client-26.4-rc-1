package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.PendingInvite;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.realmsclient.util.RealmsUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsPendingInvitesScreen.class */
public class RealmsPendingInvitesScreen extends RealmsScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component NO_PENDING_INVITES_TEXT = Component.translatable("mco.invites.nopending");
    private final Screen lastScreen;
    private final CompletableFuture<List<PendingInvite>> pendingInvites;
    private final HeaderAndFooterLayout layout;
    private PendingInvitationSelectionList pendingInvitationSelectionList;

    public RealmsPendingInvitesScreen(final Screen lastScreen, final Component title) {
        super(title);
        this.pendingInvites = CompletableFuture.supplyAsync(() -> {
            try {
                return RealmsClient.getOrCreate().pendingInvites().pendingInvites();
            } catch (RealmsServiceException e) {
                LOGGER.error("Couldn't list invites", e);
                return List.of();
            }
        }, Util.nonCriticalIoPool());
        this.layout = new HeaderAndFooterLayout(this);
        this.lastScreen = lastScreen;
    }

    /* JADX WARN: Type inference failed for: r1v10, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        RealmsMainScreen.refreshPendingInvites();
        this.layout.addTitleHeader(this.title, this.font);
        this.pendingInvitationSelectionList = (PendingInvitationSelectionList) this.layout.addToContents(new PendingInvitationSelectionList(this, this.minecraft));
        this.pendingInvites.thenAcceptAsync(invites -> {
            List<Entry> entries = invites.stream().map(x$0 -> {
                return new Entry(this, x$0);
            }).toList();
            this.pendingInvitationSelectionList.replaceEntries(entries);
            if (entries.isEmpty()) {
                this.minecraft.getNarrator().saySystemQueued(NO_PENDING_INVITES_TEXT);
            }
        }, this.screenExecutor);
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> {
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
        if (this.pendingInvitationSelectionList != null) {
            this.pendingInvitationSelectionList.updateSize(this.width, this.layout);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (this.pendingInvites.isDone() && this.pendingInvitationSelectionList.hasPendingInvites()) {
            graphics.centeredText(this.font, NO_PENDING_INVITES_TEXT, this.width / 2, (this.height / 2) - 20, -1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsPendingInvitesScreen$PendingInvitationSelectionList.class */
    public class PendingInvitationSelectionList extends ContainerObjectSelectionList<Entry> {
        public static final int ITEM_HEIGHT = 36;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public PendingInvitationSelectionList(final RealmsPendingInvitesScreen this$0, final Minecraft minecraft) {
            super(minecraft, this$0.width, this$0.layout.getContentHeight(), this$0.layout.getHeaderHeight(), 36);
            Objects.requireNonNull(this$0);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return 280;
        }

        public boolean hasPendingInvites() {
            return getItemCount() == 0;
        }

        public void removeInvitation(final Entry entry) {
            removeEntry(entry);
        }
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsPendingInvitesScreen$Entry.class */
    private class Entry extends ContainerObjectSelectionList.Entry<Entry> {
        private static final Component ACCEPT_INVITE = Component.translatable("mco.invites.button.accept");
        private static final Component REJECT_INVITE = Component.translatable("mco.invites.button.reject");
        private static final WidgetSprites ACCEPT_SPRITE = new WidgetSprites(Identifier.withDefaultNamespace("pending_invite/accept"), Identifier.withDefaultNamespace("pending_invite/accept_highlighted"));
        private static final WidgetSprites REJECT_SPRITE = new WidgetSprites(Identifier.withDefaultNamespace("pending_invite/reject"), Identifier.withDefaultNamespace("pending_invite/reject_highlighted"));
        private static final int SPRITE_TEXTURE_SIZE = 18;
        private static final int SPRITE_SIZE = 21;
        private static final int TEXT_LEFT = 38;
        private final PendingInvite pendingInvite;
        private final List<AbstractWidget> children;
        private final SpriteIconButton acceptButton;
        private final SpriteIconButton rejectButton;
        private final StringWidget realmName;
        private final StringWidget realmOwnerName;
        private final StringWidget inviteDate;
        final /* synthetic */ RealmsPendingInvitesScreen this$0;

        /* JADX WARN: Type inference failed for: r1v15, types: [net.minecraft.client.gui.components.SpriteIconButton$Builder] */
        /* JADX WARN: Type inference failed for: r1v24, types: [net.minecraft.client.gui.components.SpriteIconButton$Builder] */
        public Entry(final RealmsPendingInvitesScreen this$0, final PendingInvite pendingInvite) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.children = new ArrayList();
            this.pendingInvite = pendingInvite;
            int maxTextWidth = ((this$0.pendingInvitationSelectionList.getRowWidth() - 32) - 32) - 42;
            this.realmName = new StringWidget(Component.literal(pendingInvite.realmName()), this$0.font).setMaxWidth(maxTextWidth);
            this.realmOwnerName = new StringWidget(Component.literal(pendingInvite.realmOwnerName()).withColor(CommonColors.LIGHT_GRAY), this$0.font).setMaxWidth(maxTextWidth);
            this.inviteDate = new StringWidget(ComponentUtils.mergeStyles(RealmsUtil.convertToAgePresentationFromInstant(pendingInvite.date()), Style.EMPTY.withColor(CommonColors.LIGHT_GRAY)), this$0.font).setMaxWidth(maxTextWidth);
            Button.CreateNarration narration = getCreateNarration(pendingInvite);
            this.acceptButton = ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) SpriteIconButton.builder(ACCEPT_INVITE, button -> {
                handleInvitation(true);
            }, false).sprite(ACCEPT_SPRITE, 18, 18).size(21, 21)).createNarration(narration)).withTootip().build();
            this.rejectButton = ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) SpriteIconButton.builder(REJECT_INVITE, button2 -> {
                handleInvitation(false);
            }, false).sprite(REJECT_SPRITE, 18, 18).size(21, 21)).createNarration(narration)).withTootip().build();
            this.children.addAll(List.of(this.acceptButton, this.rejectButton));
        }

        private Button.CreateNarration getCreateNarration(final PendingInvite pendingInvite) {
            return defaultNarrationSupplier -> {
                MutableComponent narration = CommonComponents.joinForNarration((Component) defaultNarrationSupplier.get(), Component.literal(pendingInvite.realmName()), Component.literal(pendingInvite.realmOwnerName()), RealmsUtil.convertToAgePresentationFromInstant(pendingInvite.date()));
                return Component.translatable("narrator.select", narration);
            };
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public List<? extends GuiEventListener> children() {
            return this.children;
        }

        @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
        public List<? extends NarratableEntry> narratables() {
            return this.children;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            int x = getContentX();
            int y = getContentY();
            int textX = x + 38;
            RealmsUtil.extractPlayerFace(graphics, x, y, 32, this.pendingInvite.realmOwnerUuid());
            this.realmName.setPosition(textX, y + 1);
            this.realmName.extractWidgetRenderState(graphics);
            this.realmOwnerName.setPosition(textX, y + 12);
            this.realmOwnerName.extractWidgetRenderState(graphics);
            this.inviteDate.setPosition(textX, y + 24);
            this.inviteDate.extractWidgetRenderState(graphics);
            int buttonY = (y + (getContentHeight() / 2)) - 10;
            this.acceptButton.setPosition(((x + getContentWidth()) - 16) - 42, buttonY);
            this.acceptButton.extractRenderState(graphics);
            this.rejectButton.setPosition(((x + getContentWidth()) - 8) - 21, buttonY);
            this.rejectButton.extractRenderState(graphics);
        }

        private void handleInvitation(final boolean accept) {
            String invitationId = this.pendingInvite.invitationId();
            CompletableFuture.supplyAsync(() -> {
                try {
                    RealmsClient client = RealmsClient.getOrCreate();
                    if (accept) {
                        client.acceptInvitation(invitationId);
                    } else {
                        client.rejectInvitation(invitationId);
                    }
                    return true;
                } catch (RealmsServiceException e) {
                    RealmsPendingInvitesScreen.LOGGER.error("Couldn't handle invite", e);
                    return false;
                }
            }, Util.ioPool()).thenAcceptAsync(result -> {
                if (result.booleanValue()) {
                    this.this$0.pendingInvitationSelectionList.removeInvitation(this);
                    RealmsDataFetcher dataFetcher = this.this$0.minecraft.realmsDataFetcher();
                    if (accept) {
                        dataFetcher.serverListUpdateTask.reset();
                    }
                    dataFetcher.pendingInvitesTask.reset();
                }
            }, this.this$0.screenExecutor);
        }
    }
}

package com.mojang.realmsclient.gui.screens.configuration;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.Ops;
import com.mojang.realmsclient.dto.PlayerInfo;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.gui.screens.RealmsConfirmScreen;
import com.mojang.realmsclient.util.RealmsUtil;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsPlayersTab.class */
public class RealmsPlayersTab extends GridLayoutTab implements RealmsConfigurationTab {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Component TITLE = Component.translatable("mco.configure.world.players.title");
    private static final Component QUESTION_TITLE = Component.translatable("mco.question");
    private static final int PADDING = 8;
    private final RealmsConfigureWorldScreen configurationScreen;
    private final Minecraft minecraft;
    private final Font font;
    private RealmsServer serverData;
    private final InvitedObjectSelectionList invitedList;

    public RealmsPlayersTab(final RealmsConfigureWorldScreen configurationScreen, final Minecraft minecraft, final RealmsServer serverData) {
        this.configurationScreen = configurationScreen;
        this.minecraft = minecraft;
        this.font = configurationScreen.getFont();
        this.serverData = serverData;
        GridLayout.RowHelper helper = this.layout.spacing(8).createRowHelper(1);
        this.invitedList = (InvitedObjectSelectionList) helper.addChild((GridLayout.RowHelper) new InvitedObjectSelectionList(this, configurationScreen.width, calculateListHeight()), LayoutSettings.defaults().alignVerticallyTop().alignHorizontallyCenter());
        LinearLayout actions = (LinearLayout) helper.addChild((GridLayout.RowHelper) LinearLayout.horizontal().spacing(8), LayoutSettings.defaults().alignVerticallyBottom().alignHorizontallyCenter());
        actions.addChild(Button.builder(Component.translatable("mco.configure.world.buttons.invite"), button -> {
            minecraft.gui.setScreen(new RealmsInviteScreen(configurationScreen, serverData));
        }).build());
        actions.addChild(Button.builder(RealmsInviteCodesScreen.TITLE, button2 -> {
            minecraft.gui.setScreen(new RealmsInviteCodesScreen(configurationScreen, serverData));
        }).build());
        updateData(serverData);
    }

    public int calculateListHeight() {
        return (this.configurationScreen.getContentHeight() - 20) - 16;
    }

    @Override // net.minecraft.client.gui.components.tabs.GridLayoutTab, net.minecraft.client.gui.components.tabs.Tab
    public void doLayout(final ScreenRectangle screenRectangle) {
        this.invitedList.updateSizeAndPosition(this.configurationScreen.width, calculateListHeight(), this.invitedList.getX(), this.invitedList.getY());
        super.doLayout(screenRectangle);
    }

    @Override // com.mojang.realmsclient.gui.screens.configuration.RealmsConfigurationTab
    public void updateData(final RealmsServer serverData) {
        this.serverData = serverData;
        this.invitedList.updateList(serverData);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsPlayersTab$InvitedObjectSelectionList.class */
    public class InvitedObjectSelectionList extends ContainerObjectSelectionList<Entry> {
        private static final int PLAYER_ENTRY_HEIGHT = 36;
        final /* synthetic */ RealmsPlayersTab this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public InvitedObjectSelectionList(final RealmsPlayersTab this$0, final int width, final int height) {
            super(Minecraft.getInstance(), width, height, this$0.configurationScreen.getHeaderHeight(), 36);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        private void updateList(final RealmsServer serverData) {
            clearEntries();
            populateList(serverData);
        }

        private void populateList(final RealmsServer serverData) {
            HeaderEntry entry = new HeaderEntry(this.this$0);
            Objects.requireNonNull(this.this$0.font);
            addEntry(entry, entry.height(9));
            for (PlayerEntry newChild : serverData.players.stream().map(x$0 -> {
                return new PlayerEntry(this.this$0, x$0);
            }).toList()) {
                addEntry(newChild);
            }
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        protected void extractListBackground(final GuiGraphicsExtractor graphics) {
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        protected void extractListSeparators(final GuiGraphicsExtractor graphics) {
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return 300;
        }
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsPlayersTab$Entry.class */
    private static abstract class Entry extends ContainerObjectSelectionList.Entry<Entry> {
        private Entry() {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsPlayersTab$PlayerEntry.class */
    public class PlayerEntry extends Entry {
        protected static final int SKIN_FACE_SIZE = 32;
        private static final Component NORMAL_USER_TEXT = Component.translatable("mco.configure.world.invites.normal.tooltip");
        private static final Component OP_TEXT = Component.translatable("mco.configure.world.invites.ops.tooltip");
        private static final Component REMOVE_TEXT = Component.translatable("mco.configure.world.invites.remove.tooltip");
        private static final Identifier MAKE_OP_SPRITE = Identifier.withDefaultNamespace("player_list/make_operator");
        private static final Identifier REMOVE_OP_SPRITE = Identifier.withDefaultNamespace("player_list/remove_operator");
        private static final Identifier REMOVE_PLAYER_SPRITE = Identifier.withDefaultNamespace("player_list/remove_player");
        private static final int ICON_WIDTH = 8;
        private static final int ICON_HEIGHT = 7;
        private final PlayerInfo playerInfo;
        private final Button removeButton;
        private final Button makeOpButton;
        private final Button removeOpButton;
        final /* synthetic */ RealmsPlayersTab this$0;

        /* JADX WARN: Type inference failed for: r1v14, types: [net.minecraft.client.gui.components.SpriteIconButton$Builder] */
        /* JADX WARN: Type inference failed for: r1v22, types: [net.minecraft.client.gui.components.SpriteIconButton$Builder] */
        /* JADX WARN: Type inference failed for: r1v6, types: [net.minecraft.client.gui.components.SpriteIconButton$Builder] */
        public PlayerEntry(final RealmsPlayersTab this$0, final PlayerInfo playerInfo) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.playerInfo = playerInfo;
            int index = this$0.serverData.players.indexOf(this.playerInfo);
            this.makeOpButton = ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) SpriteIconButton.builder(NORMAL_USER_TEXT, button -> {
                op(index);
            }, false).sprite(MAKE_OP_SPRITE, 8, 7).width(16 + this$0.configurationScreen.getFont().width(NORMAL_USER_TEXT))).createNarration(defaultNarrationSupplier -> {
                return CommonComponents.joinForNarration(Component.translatable("mco.invited.player.narration", playerInfo.name), (Component) defaultNarrationSupplier.get(), Component.translatable("narration.cycle_button.usage.focused", OP_TEXT));
            })).build();
            this.removeOpButton = ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) SpriteIconButton.builder(OP_TEXT, button2 -> {
                deop(index);
            }, false).sprite(REMOVE_OP_SPRITE, 8, 7).width(16 + this$0.configurationScreen.getFont().width(OP_TEXT))).createNarration(defaultNarrationSupplier2 -> {
                return CommonComponents.joinForNarration(Component.translatable("mco.invited.player.narration", playerInfo.name), (Component) defaultNarrationSupplier2.get(), Component.translatable("narration.cycle_button.usage.focused", NORMAL_USER_TEXT));
            })).build();
            this.removeButton = ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) SpriteIconButton.builder(REMOVE_TEXT, button3 -> {
                uninvite(index);
            }, false).sprite(REMOVE_PLAYER_SPRITE, 8, 7).width(16 + this$0.configurationScreen.getFont().width(REMOVE_TEXT))).createNarration(defaultNarrationSupplier3 -> {
                return CommonComponents.joinForNarration(Component.translatable("mco.invited.player.narration", playerInfo.name), (Component) defaultNarrationSupplier3.get());
            })).build();
            updateOpButtons();
        }

        private void op(final int index) {
            UUID selectedInvite = this.this$0.serverData.players.get(index).uuid;
            RealmsUtil.supplyAsync(client -> {
                return client.op(this.this$0.serverData.id, selectedInvite);
            }, e -> {
                RealmsPlayersTab.LOGGER.error("Couldn't op the user", e);
            }).thenAcceptAsync(ops -> {
                updateOps(ops);
                updateOpButtons();
                setFocused(this.removeOpButton);
            }, (Executor) this.this$0.minecraft);
        }

        private void deop(final int index) {
            UUID selectedInvite = this.this$0.serverData.players.get(index).uuid;
            RealmsUtil.supplyAsync(client -> {
                return client.deop(this.this$0.serverData.id, selectedInvite);
            }, e -> {
                RealmsPlayersTab.LOGGER.error("Couldn't deop the user", e);
            }).thenAcceptAsync(ops -> {
                updateOps(ops);
                updateOpButtons();
                setFocused(this.makeOpButton);
            }, (Executor) this.this$0.minecraft);
        }

        private void uninvite(final int index) {
            if (index >= 0 && index < this.this$0.serverData.players.size()) {
                PlayerInfo playerInfo = this.this$0.serverData.players.get(index);
                RealmsConfirmScreen confirmScreen = new RealmsConfirmScreen(result -> {
                    if (result) {
                        RealmsUtil.runAsync(client -> {
                            client.uninvite(this.this$0.serverData.id, playerInfo.uuid);
                        }, e -> {
                            RealmsPlayersTab.LOGGER.error("Couldn't uninvite user", e);
                        });
                        this.this$0.serverData.players.remove(index);
                        this.this$0.updateData(this.this$0.serverData);
                    }
                    this.this$0.minecraft.gui.setScreen(this.this$0.configurationScreen);
                }, RealmsPlayersTab.QUESTION_TITLE, Component.translatable("mco.configure.world.uninvite.player", playerInfo.name));
                this.this$0.minecraft.gui.setScreen(confirmScreen);
            }
        }

        private void updateOps(final Ops ops) {
            for (PlayerInfo playerInfo : this.this$0.serverData.players) {
                playerInfo.operator = ops.ops().contains(playerInfo.name);
            }
        }

        private void updateOpButtons() {
            this.makeOpButton.setVisible(!this.playerInfo.operator);
            this.removeOpButton.setVisible(!this.makeOpButton.isVisible());
        }

        private Button activeOpButton() {
            if (this.makeOpButton.isVisible()) {
                return this.makeOpButton;
            }
            return this.removeOpButton;
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of(activeOpButton(), this.removeButton);
        }

        @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
        public List<? extends NarratableEntry> narratables() {
            return ImmutableList.of(activeOpButton(), this.removeButton);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            int inviteColor;
            if (!this.playerInfo.accepted) {
                inviteColor = -6250336;
            } else if (this.playerInfo.online) {
                inviteColor = -16711936;
            } else {
                inviteColor = -1;
            }
            int skinYPos = getContentYMiddle() - 16;
            RealmsUtil.extractPlayerFace(graphics, getContentX(), skinYPos, 32, this.playerInfo.uuid);
            int contentYMiddle = getContentYMiddle();
            Objects.requireNonNull(this.this$0.font);
            int textYPos = contentYMiddle - (9 / 2);
            graphics.text(this.this$0.font, this.playerInfo.name, getContentX() + 8 + 32, textYPos, inviteColor);
            int iconYPos = getContentYMiddle() - 10;
            int removeButtonXPos = getContentRight() - this.removeButton.getWidth();
            this.removeButton.setPosition(removeButtonXPos, iconYPos);
            this.removeButton.extractRenderState(graphics);
            int opButtonXPos = (removeButtonXPos - activeOpButton().getWidth()) - 8;
            this.makeOpButton.setPosition(opButtonXPos, iconYPos);
            this.makeOpButton.extractRenderState(graphics);
            this.removeOpButton.setPosition(opButtonXPos, iconYPos);
            this.removeOpButton.extractRenderState(graphics);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsPlayersTab$HeaderEntry.class */
    public class HeaderEntry extends Entry {
        private String cachedNumberOfInvites;
        private final FocusableTextWidget invitedWidget;
        final /* synthetic */ RealmsPlayersTab this$0;

        public HeaderEntry(final RealmsPlayersTab this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.cachedNumberOfInvites = LocalTime.ROOT_LOCALE;
            Component invitedText = Component.translatable("mco.configure.world.invited.number", LocalTime.ROOT_LOCALE).withStyle(ChatFormatting.UNDERLINE);
            this.invitedWidget = FocusableTextWidget.builder(invitedText, this$0.font).alwaysShowBorder(false).backgroundFill(FocusableTextWidget.BackgroundFill.ON_FOCUS).build();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            String numberOfInvites = this.this$0.serverData.players != null ? Integer.toString(this.this$0.serverData.players.size()) : "0";
            if (!numberOfInvites.equals(this.cachedNumberOfInvites)) {
                this.cachedNumberOfInvites = numberOfInvites;
                Component invitedComponent = Component.translatable("mco.configure.world.invited.number", numberOfInvites).withStyle(ChatFormatting.UNDERLINE);
                this.invitedWidget.setMessage(invitedComponent);
            }
            this.invitedWidget.setPosition((this.this$0.invitedList.getRowLeft() + (this.this$0.invitedList.getRowWidth() / 2)) - (this.invitedWidget.getWidth() / 2), (getY() + (getHeight() / 2)) - (this.invitedWidget.getHeight() / 2));
            this.invitedWidget.extractRenderState(graphics);
        }

        private int height(final int lineHeight) {
            return lineHeight + (this.invitedWidget.getPadding() * 2);
        }

        @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
        public List<? extends NarratableEntry> narratables() {
            return List.of(this.invitedWidget);
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public List<? extends GuiEventListener> children() {
            return List.of(this.invitedWidget);
        }
    }
}

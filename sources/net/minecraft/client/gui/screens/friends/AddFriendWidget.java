package net.minecraft.client.gui.screens.friends;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.SpriteIconCycleButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.friends.FriendsListOrder;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/AddFriendWidget.class */
public class AddFriendWidget extends AbstractContainerWidget {
    private static final WidgetSprites ADD_SPRITE = new WidgetSprites(Identifier.withDefaultNamespace("friends/send_request"));
    private static final Component ENTER_NICKNAME = Component.translatable("gui.friends.enter_nickname");
    private static final Component SEND_REQUEST = Component.translatable("gui.friends.send_request");
    private static final Component SORT_LIST = Component.translatable("gui.friends.sort");
    private static final int INPUT_SPACING = 4;
    private static final int BUTTON_SIZE = 20;
    private final EditBox editBox;
    private final SpriteIconButton addButton;
    private final SpriteIconCycleButton<FriendsListOrder.SortBy> sortButton;
    private final Minecraft minecraft;
    private final LinearLayout layout;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/AddFriendWidget$State.class */
    public enum State {
        EMPTY_INPUT,
        READY,
        SENDING,
        DISABLED
    }

    /* JADX WARN: Type inference failed for: r1v8, types: [net.minecraft.client.gui.components.SpriteIconButton$Builder] */
    public AddFriendWidget(final FriendsListFilter filter, final FriendsListOrder order, final int width, final Runnable afterSend) {
        super(0, 0, width, 0, CommonComponents.EMPTY);
        this.minecraft = Minecraft.getInstance();
        this.editBox = new EditBox(this, this.minecraft.font, width - 48, 20, ENTER_NICKNAME) { // from class: net.minecraft.client.gui.screens.friends.AddFriendWidget.1
            final /* synthetic */ AddFriendWidget this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.client.gui.components.EditBox, net.minecraft.client.gui.components.events.GuiEventListener
            public boolean keyPressed(final KeyEvent event) {
                boolean enterPressed = event.shortcutKey() == 13 || event.shortcutKey() == 1073741912;
                boolean elementsActive = isActive() && this.this$0.addButton.active;
                if (elementsActive && isFocused() && enterPressed) {
                    this.this$0.addButton.playDownSound(this.this$0.minecraft.getSoundManager());
                    this.this$0.addButton.onPress(event);
                    return true;
                }
                return super.keyPressed(event);
            }
        };
        this.editBox.setHint(ENTER_NICKNAME);
        this.editBox.setResponder(value -> {
            String trimmedValue = value.trim();
            applyState(trimmedValue.isEmpty() ? State.EMPTY_INPUT : State.READY);
            filter.updateSearchFilter(trimmedValue);
        });
        this.addButton = ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) SpriteIconButton.builder(SEND_REQUEST, button -> {
            sendFriendRequest(afterSend);
        }, true).sprite(ADD_SPRITE, 15, 15).size(20, 20)).tooltip(SEND_REQUEST)).switchToLoadingAfterPress()).build();
        this.sortButton = SpriteIconCycleButton.builder(SORT_LIST, (v0) -> {
            return v0.getTranslation();
        }, FriendsListOrder.DEFAULT_SORTING).withValues(FriendsListOrder.SortBy.values()).sprite((v0) -> {
            return v0.getSprites();
        }).size(20, 20).withTooltip().build(abstractCycleButton, sorting -> {
            order.updateSorting(sorting);
        });
        applyState(State.EMPTY_INPUT);
        this.layout = LinearLayout.vertical();
        LinearLayout inputRow = LinearLayout.horizontal().spacing(4);
        inputRow.addChild(this.sortButton);
        inputRow.addChild(this.editBox);
        inputRow.addChild(this.addButton);
        this.layout.addChild(inputRow);
        this.layout.arrangeElements();
        setHeight(this.layout.getHeight());
    }

    private Component getInvalidInputReason(final String name) {
        PlayerSocialManager playerSocialManager = this.minecraft.getPlayerSocialManager();
        if (this.minecraft.getUser().getName().equalsIgnoreCase(name)) {
            return Component.translatable("gui.friends.validation.cannot_add_self");
        }
        if (contains(playerSocialManager.getFriends(), name)) {
            return Component.translatable("gui.friends.validation.already_friend", name);
        }
        if (contains(playerSocialManager.getOutgoingRequests(), name)) {
            return Component.translatable("gui.friends.validation.already_outgoing", name);
        }
        if (contains(playerSocialManager.getIncomingRequests(), name)) {
            return Component.translatable("gui.friends.validation.already_incoming", name);
        }
        return null;
    }

    private static boolean contains(final List<PlayerSocialManager.PlayerData> players, final String playerName) {
        for (PlayerSocialManager.PlayerData playerData : players) {
            if (playerData.name().equalsIgnoreCase(playerName)) {
                return true;
            }
        }
        return false;
    }

    public void applyState(final State newState) {
        switch (newState.ordinal()) {
            case 0:
                this.editBox.setEditable(true);
                this.editBox.active = true;
                this.addButton.setLoading(false);
                this.addButton.active = false;
                return;
            case 1:
                RemoteFriendListUpdateHandler.State friendListState = this.minecraft.getPlayerSocialManager().getFriendListState();
                boolean listReady = friendListState == RemoteFriendListUpdateHandler.State.SUCCESS;
                this.editBox.setEditable(true);
                this.editBox.active = true;
                this.addButton.setLoading(false);
                this.addButton.active = listReady;
                return;
            case 2:
                this.editBox.setEditable(false);
                this.editBox.active = false;
                this.editBox.setFocused(false);
                this.addButton.active = false;
                this.addButton.setLoading(true);
                return;
            case 3:
                this.editBox.setEditable(false);
                this.editBox.active = false;
                this.editBox.setFocused(false);
                this.addButton.active = false;
                this.addButton.setLoading(false);
                return;
            default:
                return;
        }
    }

    private void sendFriendRequest(final Runnable afterSend) {
        String name = getValue();
        if (name.isBlank()) {
            applyState(State.EMPTY_INPUT);
            return;
        }
        Component invalidInputReason = getInvalidInputReason(name);
        if (invalidInputReason != null) {
            SystemToast.addOrUpdate(this.minecraft.gui.toastManager(), SystemToast.SystemToastId.FRIEND_SYSTEM_NOTIFICATION, invalidInputReason, null);
            applyState(State.READY);
            return;
        }
        applyState(State.SENDING);
        this.minecraft.getPlayerSocialManager().sendFriendRequest(name).thenAcceptAsync(resultCode -> {
            this.editBox.setValue(LocalTime.ROOT_LOCALE);
            applyState(State.EMPTY_INPUT);
            afterSend.run();
        }, (Executor) this.minecraft);
    }

    public EditBox getEditBox() {
        return this.editBox;
    }

    public String getValue() {
        return this.editBox.getValue().trim();
    }

    public void setValue(final String value) {
        this.editBox.setValue(value);
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea
    protected int contentHeight() {
        return this.height;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.layouts.LayoutElement
    public void setX(final int x) {
        super.setX(x);
        this.layout.setX(x);
        this.layout.arrangeElements();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.layouts.LayoutElement
    public void setY(final int y) {
        super.setY(y);
        this.layout.setY(y);
        this.layout.arrangeElements();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        this.layout.visitWidgets(child -> {
            child.extractRenderState(graphics);
        });
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
    }

    @Override // net.minecraft.client.gui.narration.NarratableEntry
    public Collection<? extends NarratableEntry> getNarratables() {
        return List.of(this.sortButton, this.editBox, this.addButton);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public List<? extends GuiEventListener> children() {
        return List.of(this.sortButton, this.editBox, this.addButton);
    }
}

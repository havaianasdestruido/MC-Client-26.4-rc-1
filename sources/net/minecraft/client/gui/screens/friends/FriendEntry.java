package net.minecraft.client.gui.screens.friends;

import com.mojang.authlib.services.response.PresenceResponse;
import com.mojang.authlib.services.response.PresenceStatus;
import java.util.Comparator;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.PlayerStatus;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/FriendEntry.class */
public class FriendEntry extends AbstractFriendsEntryContainerWidget {
    private static final int NAME_RIGHT_PADDING = 2;
    private final Button profileButton;
    protected final PresenceStatusWidget statusWidget;
    private static final WidgetSprites PROFILE_SPRITE = new WidgetSprites(Identifier.withDefaultNamespace("friends/profile"), Identifier.withDefaultNamespace("friends/profile_highlighted"));
    private static final Tooltip PLAYER_OPTIONS_TOOLTIP = Tooltip.create(Component.translatable("gui.friends.player_options"));
    public static final Comparator<FriendEntry> ALPHABETICAL_COMPARATOR = Comparator.comparing((v0) -> {
        return v0.playerName();
    }, String.CASE_INSENSITIVE_ORDER);
    public static final Comparator<FriendEntry> PRESENCE_COMPARATOR = Comparator.comparingInt((v0) -> {
        return v0.presenceStatusSortOrder();
    });

    public FriendEntry(final Minecraft minecraft, final int width, final UUID playerId, final String playerName, final PlayerStatus playerStatus, final Runnable openPlayerOptions) {
        super(minecraft, width, playerId, playerName);
        this.statusWidget = new PresenceStatusWidget(playerStatus, minecraft.font);
        this.profileButton = new ImageButton(24, 24, PROFILE_SPRITE, button -> {
            openPlayerOptions.run();
        }, Component.translatable("gui.friends.narration.button.player_options", playerName));
        this.profileButton.setTooltip(PLAYER_OPTIONS_TOOLTIP);
        addChild(this.statusWidget);
        addChild(this.profileButton);
    }

    public FriendEntry(final Minecraft minecraft, final int width, final UUID playerId, final String playerName, final PresenceResponse latestPresence, final PlayerSocialManager.Visibility visibility, final Runnable openPlayerOptions) {
        this(minecraft, width, playerId, playerName, new PlayerStatus(PresenceStatus.OFFLINE, visibility), openPlayerOptions);
        applyPresence(latestPresence);
    }

    public void applyPresence(final PresenceResponse latestPresence) {
        this.statusWidget.applyPresenceForProfile(latestPresence, this.playerId);
    }

    /* renamed from: net.minecraft.client.gui.screens.friends.FriendEntry$1  reason: invalid class name */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/FriendEntry$1.class */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$mojang$authlib$services$response$PresenceStatus = new int[PresenceStatus.values().length];

        static {
            try {
                $SwitchMap$com$mojang$authlib$services$response$PresenceStatus[PresenceStatus.PLAYING_HOSTED_SERVER.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$response$PresenceStatus[PresenceStatus.PLAYING_SERVER.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$response$PresenceStatus[PresenceStatus.PLAYING_REALMS.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$response$PresenceStatus[PresenceStatus.PLAYING_OFFLINE.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$response$PresenceStatus[PresenceStatus.ONLINE.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$response$PresenceStatus[PresenceStatus.OFFLINE.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
        }
    }

    public int presenceStatusSortOrder() {
        switch (AnonymousClass1.$SwitchMap$com$mojang$authlib$services$response$PresenceStatus[this.statusWidget.status().presence().ordinal()]) {
            case 1:
                return 0;
            case 2:
                return 1;
            case 3:
                return 2;
            case 4:
                return 3;
            case 5:
                return 4;
            case 6:
                return 5;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        if (event.isLeftMouse() && !this.profileButton.isFocused()) {
            setFocused(this.profileButton);
            return true;
        }
        return false;
    }

    @Override // net.minecraft.client.gui.screens.friends.AbstractFriendsEntryContainerWidget
    public void disable() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.friends.AbstractFriendsEntryContainerWidget
    public Component getTitleNarration() {
        return CommonComponents.joinForNarration(super.getTitleNarration(), this.statusWidget.getMessage());
    }

    @Override // net.minecraft.client.gui.screens.friends.AbstractFriendsEntryContainerWidget
    protected Component getEntryNarration() {
        return Component.translatable("gui.friends.narration.entry.friend", this.playerName);
    }

    @Override // net.minecraft.client.gui.screens.friends.AbstractFriendsEntryContainerWidget
    protected int getProfileInfoHeight() {
        Objects.requireNonNull(this.minecraft.font);
        return (9 * 2) + 2;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.friends.AbstractFriendsEntryContainerWidget, net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        super.extractWidgetRenderState(graphics);
        int x = this.playerFaceWidget.getX() + 1;
        int y = this.playerFaceWidget.getY() + 1;
        this.profileButton.setPosition(x, y);
        if (isHighlighted()) {
            graphics.fill(x, y, x + this.profileButton.getWidth(), y + this.profileButton.getHeight(), -1601138544);
            this.profileButton.extractRenderState(graphics);
        }
        int statusWidgetX = this.playerFaceWidget.getRight() + 5;
        int statusWidth = (getRight() - statusWidgetX) - 2;
        this.statusWidget.setMaxWidth(statusWidth, StringWidget.TextOverflow.SCROLLING);
        this.statusWidget.setPosition(statusWidgetX, this.nameWidget.getBottom() + 2);
        this.statusWidget.extractRenderState(graphics);
        if (this.profileButton.isFocused()) {
            graphics.outline(getX() - 1, getY(), getWidth() + 1, getHeight() - 1, ARGB.white(this.alpha));
        } else if (isHovered()) {
            graphics.outline(getX() - 1, getY(), getWidth() + 1, getHeight() - 1, CommonColors.GRAY);
        }
    }
}

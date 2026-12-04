package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.RealmsAvailability;
import com.mojang.realmsclient.dto.RealmsNotification;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.realmsclient.gui.task.DataFetcher;
import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsNotificationsScreen.class */
public class RealmsNotificationsScreen extends RealmsScreen {
    private static final Identifier UNSEEN_NOTIFICATION_SPRITE = Identifier.withDefaultNamespace("icon/unseen_notification");
    private static final Identifier NEWS_SPRITE = Identifier.withDefaultNamespace("icon/news");
    private static final Identifier INVITE_SPRITE = Identifier.withDefaultNamespace("icon/invite");
    private static final Identifier TRIAL_AVAILABLE_SPRITE = Identifier.withDefaultNamespace("icon/trial_available");
    private final CompletableFuture<Boolean> validClient;
    private DataFetcher.Subscription realmsDataSubscription;
    private DataFetcherConfiguration currentConfiguration;
    private volatile int numberOfPendingInvites;
    private static boolean trialAvailable;
    private static boolean hasUnreadNews;
    private static boolean hasUnseenNotifications;
    private final DataFetcherConfiguration showAll;
    private final DataFetcherConfiguration onlyNotifications;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsNotificationsScreen$DataFetcherConfiguration.class */
    public interface DataFetcherConfiguration {
        DataFetcher.Subscription initDataFetcher(RealmsDataFetcher realmsDataFetcher);

        boolean showOldNotifications();
    }

    public RealmsNotificationsScreen() {
        super(GameNarrator.NO_TITLE);
        this.validClient = RealmsAvailability.get().thenApply(result -> {
            return Boolean.valueOf(result.type() == RealmsAvailability.Type.SUCCESS);
        });
        this.showAll = new DataFetcherConfiguration(this) { // from class: com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen.1
            final /* synthetic */ RealmsNotificationsScreen this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen.DataFetcherConfiguration
            public DataFetcher.Subscription initDataFetcher(final RealmsDataFetcher dataSource) {
                DataFetcher.Subscription result2 = dataSource.dataFetcher.createSubscription();
                this.this$0.addNewsAndInvitesSubscriptions(dataSource, result2);
                this.this$0.addNotificationsSubscriptions(dataSource, result2);
                return result2;
            }

            @Override // com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen.DataFetcherConfiguration
            public boolean showOldNotifications() {
                return true;
            }
        };
        this.onlyNotifications = new DataFetcherConfiguration(this) { // from class: com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen.2
            final /* synthetic */ RealmsNotificationsScreen this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen.DataFetcherConfiguration
            public DataFetcher.Subscription initDataFetcher(final RealmsDataFetcher dataSource) {
                DataFetcher.Subscription result2 = dataSource.dataFetcher.createSubscription();
                this.this$0.addNotificationsSubscriptions(dataSource, result2);
                return result2;
            }

            @Override // com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen.DataFetcherConfiguration
            public boolean showOldNotifications() {
                return false;
            }
        };
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        if (this.realmsDataSubscription != null) {
            this.realmsDataSubscription.forceUpdate();
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void added() {
        super.added();
        this.minecraft.realmsDataFetcher().notificationsTask.reset();
    }

    private DataFetcherConfiguration getConfiguration() {
        boolean realmsEnabled = inTitleScreen() && this.validClient.getNow(false).booleanValue();
        if (realmsEnabled) {
            return getRealmsNotificationsEnabled() ? this.showAll : this.onlyNotifications;
        }
        return null;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        DataFetcherConfiguration dataFetcherConfiguration = getConfiguration();
        if (!Objects.equals(this.currentConfiguration, dataFetcherConfiguration)) {
            this.currentConfiguration = dataFetcherConfiguration;
            if (this.currentConfiguration != null) {
                this.realmsDataSubscription = this.currentConfiguration.initDataFetcher(this.minecraft.realmsDataFetcher());
            } else {
                this.realmsDataSubscription = null;
            }
        }
        if (this.realmsDataSubscription != null) {
            this.realmsDataSubscription.tick();
        }
    }

    private boolean getRealmsNotificationsEnabled() {
        return this.minecraft.options.realmsNotifications().get().booleanValue();
    }

    private boolean inTitleScreen() {
        return this.minecraft.gui.screen() instanceof TitleScreen;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (this.validClient.getNow(false).booleanValue()) {
            extractIcons(graphics);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
    }

    private void extractIcons(final GuiGraphicsExtractor graphics) {
        int pendingInvitesCount = this.numberOfPendingInvites;
        int topPos = (this.height / 4) + 48;
        int buttonRight = (this.width / 2) + 100;
        int baseY = topPos + 48 + 2;
        int iconRight = buttonRight - 3;
        if (hasUnseenNotifications) {
            graphics.blitSprite(GuiPipeline.TEXTURED, UNSEEN_NOTIFICATION_SPRITE, iconRight - 12, baseY + 3, 10, 10);
            iconRight -= 16;
        }
        if (this.currentConfiguration != null && this.currentConfiguration.showOldNotifications()) {
            if (hasUnreadNews) {
                graphics.blitSprite(GuiPipeline.TEXTURED, NEWS_SPRITE, iconRight - 14, baseY + 1, 14, 14);
                iconRight -= 16;
            }
            if (pendingInvitesCount != 0) {
                graphics.blitSprite(GuiPipeline.TEXTURED, INVITE_SPRITE, iconRight - 14, baseY + 1, 14, 14);
                iconRight -= 16;
            }
            if (trialAvailable) {
                graphics.blitSprite(GuiPipeline.TEXTURED, TRIAL_AVAILABLE_SPRITE, iconRight - 10, baseY + 4, 8, 8);
            }
        }
    }

    private void addNewsAndInvitesSubscriptions(final RealmsDataFetcher dataSource, final DataFetcher.Subscription result) {
        result.subscribe(dataSource.pendingInvitesTask, value -> {
            this.numberOfPendingInvites = value.intValue();
        });
        result.subscribe(dataSource.trialAvailabilityTask, value2 -> {
            trialAvailable = value2.booleanValue();
        });
        result.subscribe(dataSource.newsTask, value3 -> {
            dataSource.newsManager.updateUnreadNews(value3);
            hasUnreadNews = dataSource.newsManager.hasUnreadNews();
        });
    }

    private void addNotificationsSubscriptions(final RealmsDataFetcher dataSource, final DataFetcher.Subscription result) {
        result.subscribe(dataSource.notificationsTask, notifications -> {
            hasUnseenNotifications = false;
            Iterator i$ = notifications.iterator();
            while (i$.hasNext()) {
                RealmsNotification notification = (RealmsNotification) i$.next();
                if (!notification.seen()) {
                    hasUnseenNotifications = true;
                    return;
                }
            }
        });
    }
}

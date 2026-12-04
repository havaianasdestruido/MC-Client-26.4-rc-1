package com.mojang.realmsclient.gui.screens.configuration;

import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.Subscription;
import com.mojang.realmsclient.gui.screens.RealmsPopups;
import com.mojang.realmsclient.util.RealmsUtil;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.FormatStyle;
import java.util.Objects;
import java.util.concurrent.Executor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsSubscriptionTab.class */
public class RealmsSubscriptionTab extends GridLayoutTab implements RealmsConfigurationTab {
    private static final int DEFAULT_COMPONENT_WIDTH = 200;
    private static final int EXTRA_SPACING = 2;
    private static final int DEFAULT_SPACING = 6;
    public static final Component TITLE = Component.translatable("mco.configure.world.subscription.tab");
    private static final Component SUBSCRIPTION_START_LABEL = Component.translatable("mco.configure.world.subscription.start");
    private static final Component TIME_LEFT_LABEL = Component.translatable("mco.configure.world.subscription.timeleft");
    private static final Component DAYS_LEFT_LABEL = Component.translatable("mco.configure.world.subscription.recurring.daysleft");
    private static final Component SUBSCRIPTION_EXPIRED_TEXT = Component.translatable("mco.configure.world.subscription.expired").withStyle(ChatFormatting.GRAY);
    private static final Component SUBSCRIPTION_LESS_THAN_A_DAY_TEXT = Component.translatable("mco.configure.world.subscription.less_than_a_day").withStyle(ChatFormatting.GRAY);
    private static final Component RECURRING_INFO = Component.translatable("mco.configure.world.subscription.recurring.info");
    private final RealmsConfigureWorldScreen configurationScreen;
    private final Minecraft minecraft;
    private final Button deleteButton;
    private final FocusableTextWidget subscriptionInfo;
    private final Component startDate;
    private final Component daysLeft;
    private RealmsServer serverData;

    /* JADX WARN: Type inference failed for: r1v22, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v12, types: [net.minecraft.client.gui.components.Button$Builder] */
    public RealmsSubscriptionTab(final RealmsConfigureWorldScreen configurationScreen, final Minecraft minecraft, final RealmsServer serverData, final Subscription subscription) {
        this.configurationScreen = configurationScreen;
        this.minecraft = minecraft;
        this.serverData = serverData;
        this.startDate = localPresentation(subscription.startDate());
        this.daysLeft = daysLeftPresentation(subscription.daysLeft());
        GridLayout.RowHelper helper = this.layout.rowSpacing(6).createRowHelper(1);
        Font font = configurationScreen.getFont();
        Objects.requireNonNull(font);
        helper.addChild(new StringWidget(200, 9, SUBSCRIPTION_START_LABEL, font));
        Objects.requireNonNull(font);
        helper.addChild(new StringWidget(200, 9, this.startDate, font));
        helper.addChild(SpacerElement.height(2));
        Component daysLeftLabel = subscription.type() == Subscription.SubscriptionType.RECURRING ? DAYS_LEFT_LABEL : TIME_LEFT_LABEL;
        Objects.requireNonNull(font);
        helper.addChild(new StringWidget(200, 9, daysLeftLabel, font));
        Objects.requireNonNull(font);
        helper.addChild(new StringWidget(200, 9, this.daysLeft, font));
        helper.addChild(SpacerElement.height(2));
        helper.addChild(Button.builder(Component.translatable("mco.configure.world.subscription.extend"), button -> {
            ConfirmLinkScreen.confirmLinkNow(configurationScreen, CommonLinks.extendRealms(serverData.remoteSubscriptionId, minecraft.getUser().getProfileId(), CommonLinks.ExtensionReference.NONE));
        }).bounds(0, 0, 200, 20).build());
        helper.addChild(SpacerElement.height(2));
        this.deleteButton = (Button) helper.addChild(Button.builder(Component.translatable("mco.configure.world.delete.button"), button2 -> {
            minecraft.gui.setScreen(RealmsPopups.warningPopupScreen(configurationScreen, Component.translatable("mco.configure.world.delete.question.line1"), popup -> {
                deleteRealm();
            }));
        }).bounds(0, 0, 200, 20).build());
        helper.addChild(SpacerElement.height(2));
        this.subscriptionInfo = (FocusableTextWidget) helper.addChild((GridLayout.RowHelper) FocusableTextWidget.builder(Component.empty(), font).maxWidth(200).build(), LayoutSettings.defaults().alignHorizontallyCenter());
        this.subscriptionInfo.setCentered(false);
        updateData(serverData);
    }

    private void deleteRealm() {
        RealmsUtil.RealmsIoConsumer realmsIoConsumer = client -> {
            client.deleteRealm(this.serverData.id);
        };
        RealmsConfigureWorldScreen realmsConfigureWorldScreen = this.configurationScreen;
        Objects.requireNonNull(realmsConfigureWorldScreen);
        RealmsUtil.runAsync(realmsIoConsumer, RealmsUtil.openScreenAndLogOnFailure(this::createErrorScreen, "Couldn't delete world")).thenRunAsync(() -> {
            this.minecraft.gui.setScreen(this.configurationScreen.getLastScreen());
        }, (Executor) this.minecraft);
        this.minecraft.gui.setScreen(this.configurationScreen);
    }

    private static Component localPresentation(final Instant time) {
        String formattedDate = ZonedDateTime.ofInstant(time, ZoneId.systemDefault()).format(Util.localizedDateFormatter(FormatStyle.MEDIUM));
        return Component.literal(formattedDate).withStyle(ChatFormatting.GRAY);
    }

    private Component daysLeftPresentation(final int daysLeft) {
        if (daysLeft < 0 && this.serverData.expired) {
            return SUBSCRIPTION_EXPIRED_TEXT;
        }
        if (daysLeft <= 1) {
            return SUBSCRIPTION_LESS_THAN_A_DAY_TEXT;
        }
        int months = daysLeft / 30;
        int days = daysLeft % 30;
        boolean showMonths = months > 0;
        boolean showDays = days > 0;
        if (showMonths && showDays) {
            return Component.translatable("mco.configure.world.subscription.remaining.months.days", Integer.valueOf(months), Integer.valueOf(days)).withStyle(ChatFormatting.GRAY);
        }
        if (showMonths) {
            return Component.translatable("mco.configure.world.subscription.remaining.months", Integer.valueOf(months)).withStyle(ChatFormatting.GRAY);
        }
        if (showDays) {
            return Component.translatable("mco.configure.world.subscription.remaining.days", Integer.valueOf(days)).withStyle(ChatFormatting.GRAY);
        }
        return Component.empty();
    }

    @Override // com.mojang.realmsclient.gui.screens.configuration.RealmsConfigurationTab
    public void updateData(final RealmsServer serverData) {
        this.serverData = serverData;
        boolean snapshotWorld = RealmsMainScreen.isSnapshot() && serverData.parentWorldName != null;
        this.deleteButton.active = serverData.expired;
        if (snapshotWorld) {
            this.subscriptionInfo.setMessage(Component.translatable("mco.snapshot.subscription.info", serverData.parentWorldName));
        } else {
            this.subscriptionInfo.setMessage(RECURRING_INFO);
        }
        this.layout.arrangeElements();
    }

    @Override // net.minecraft.client.gui.components.tabs.Tab
    public Component getTabExtraNarration() {
        return CommonComponents.joinLines(TITLE, SUBSCRIPTION_START_LABEL, this.startDate, TIME_LEFT_LABEL, this.daysLeft);
    }
}

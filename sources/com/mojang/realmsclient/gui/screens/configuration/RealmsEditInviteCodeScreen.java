package com.mojang.realmsclient.gui.screens.configuration;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.InviteCode;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.AbstractRealmsCodeScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.util.RealmsUtil;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Objects;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsEditInviteCodeScreen.class */
public class RealmsEditInviteCodeScreen extends AbstractRealmsCodeScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component TITLE = Component.translatable("mco.configure.world.invite_codes.edit.title");
    private static final Component ACTIVE_LABEL = Component.translatable("mco.configure.world.invite_codes.edit.active");
    private static final Component EXPIRATION_DATE_LABEL = Component.translatable("mco.configure.world.invite_codes.edit.expiration_date");
    private static final Component COPY_LABEL = Component.translatable("mco.configure.world.invite_codes.copy");
    private static final Component DELETE_LABEL = Component.translatable("mco.configure.world.invite_codes.delete");
    private static final Component NEVER_EXPIRES_LABEL = Component.translatable("mco.configure.world.invite_codes.edit.expires", InviteCodeExpiration.NEVER.getLabel()).withColor(CommonColors.LIGHT_GRAY);
    private static final DateTimeFormatter DATE_FORMAT = Util.localizedDateFormatter(FormatStyle.SHORT);
    private static final int SPACING = 8;
    private static final int ACTIVE_BUTTON_WIDTH = 100;
    private static final int CONTENT_WIDTH = 308;
    private static final int CODE_COLUMN_WIDTH = 200;
    private static final int FOOTER_HEIGHT = 64;
    private final RealmsInviteCodesScreen parentScreen;
    private final long realmId;
    private final InviteCode inviteCode;
    private boolean active;
    private InviteCodeExpiration expiration;
    private boolean expirationChanged;
    private CycleButton<Boolean> activeButton;
    private ExpirationSlider expirationSlider;
    private Button deleteButton;
    private Button saveButton;
    private Button backButton;

    public RealmsEditInviteCodeScreen(final RealmsInviteCodesScreen parentScreen, final long realmId, final InviteCode inviteCode) {
        super(TITLE);
        this.expirationChanged = false;
        this.parentScreen = parentScreen;
        this.realmId = realmId;
        this.inviteCode = inviteCode;
        this.active = inviteCode.enabled();
        this.expiration = inviteCode.expirationDate() != null ? InviteCodeExpiration.closestTo(inviteCode.expirationDate()) : InviteCodeExpiration.NEVER;
    }

    /* JADX WARN: Type inference failed for: r1v27, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v22, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v26, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v30, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(TITLE, this.font);
        LinearLayout content = (LinearLayout) this.layout.addToContents(LinearLayout.vertical().spacing(8));
        content.defaultCellSetting().alignHorizontallyLeft();
        GridLayout topRow = (GridLayout) content.addChild(new GridLayout().spacing(8));
        LinearLayout codeColumn = (LinearLayout) topRow.addChild((GridLayout) LinearLayout.vertical().spacing(4), 0, 0, topRow.newCellSettings().alignVerticallyMiddle());
        codeColumn.defaultCellSetting().alignHorizontallyLeft();
        codeColumn.addChild(new StringWidget(Component.literal(this.inviteCode.code()), this.font).setMaxWidth(200));
        codeColumn.addChild(new StringWidget(getExpiresLabel(), this.font).setMaxWidth(200));
        topRow.addChild(SpacerElement.width(200), 1, 0);
        this.activeButton = CycleButton.onOffBuilder(this.active).create(0, 0, 100, 20, ACTIVE_LABEL, abstractCycleButton, value -> {
            setActive(value.booleanValue());
        });
        topRow.addChild((GridLayout) this.activeButton, 0, 1, topRow.newCellSettings().alignVerticallyMiddle());
        this.expirationSlider = (ExpirationSlider) content.addChild(new ExpirationSlider(this, CONTENT_WIDTH));
        GridLayout footer = (GridLayout) this.layout.addToFooter(new GridLayout().spacing(8));
        footer.defaultCellSetting().alignHorizontallyCenter();
        GridLayout.RowHelper rowHelper = footer.createRowHelper(2);
        rowHelper.addChild(Button.builder(COPY_LABEL, button -> {
            onCopy();
        }).width(150).build());
        this.deleteButton = (Button) rowHelper.addChild(Button.builder(DELETE_LABEL, button2 -> {
            onDelete();
        }).width(150).build());
        this.saveButton = (Button) rowHelper.addChild(Button.builder(CommonComponents.GUI_DONE, button3 -> {
            onSave();
        }).width(150).build());
        this.backButton = (Button) rowHelper.addChild(Button.builder(CommonComponents.GUI_BACK, button4 -> {
            onClose();
        }).width(150).build());
        this.layout.setFooterHeight(64);
        setControlsActive(true);
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    private void setActive(final boolean value) {
        this.active = value;
        if (this.expirationSlider != null) {
            this.expirationSlider.active = value;
        }
    }

    private void setControlsActive(final boolean controlsActive) {
        if (this.activeButton != null) {
            this.activeButton.active = controlsActive;
        }
        if (this.expirationSlider != null) {
            this.expirationSlider.active = controlsActive && this.active;
        }
        if (this.deleteButton != null) {
            this.deleteButton.active = controlsActive;
        }
        if (this.saveButton != null) {
            this.saveButton.active = controlsActive;
        }
        if (this.backButton != null) {
            this.backButton.active = controlsActive;
        }
    }

    private Component getExpiresLabel() {
        Instant expirationDate = this.inviteCode.expirationDate();
        if (expirationDate == null) {
            return NEVER_EXPIRES_LABEL;
        }
        String formattedDate = ZonedDateTime.ofInstant(expirationDate, ZoneId.systemDefault()).format(DATE_FORMAT);
        return Component.translatable("mco.configure.world.invite_codes.edit.expires", formattedDate).withColor(CommonColors.LIGHT_GRAY);
    }

    private void onCopy() {
        this.minecraft.keyboardHandler.setClipboard(this.inviteCode.code());
    }

    private void onDelete() {
        setControlsActive(false);
        RealmsUtil.runAsync(client -> {
            client.deleteInviteCode(this.inviteCode.code());
        }, exception -> {
            handleFailure(exception, "Couldn't delete invite code");
        }).thenRunAsync(() -> {
            this.minecraft.gui.setScreen(this.parentScreen);
            this.parentScreen.refreshInviteCodes();
        }, this.screenExecutor);
    }

    private void onSave() {
        if (this.active == this.inviteCode.enabled() && !this.expirationChanged) {
            this.minecraft.gui.setScreen(this.parentScreen);
            return;
        }
        setControlsActive(false);
        Instant expirationDate = InviteCodeExpiration.resolveExpirationDate(this.inviteCode.expirationDate(), this.expiration, this.expirationChanged, Instant.now());
        RealmsUtil.runAsync(client -> {
            client.updateInviteCode(this.realmId, this.inviteCode.code(), this.active, expirationDate);
        }, exception -> {
            handleFailure(exception, "Couldn't update invite code");
        }).thenRunAsync(() -> {
            this.minecraft.gui.setScreen(this.parentScreen);
            this.parentScreen.refreshInviteCodes();
        }, this.screenExecutor);
    }

    private void handleFailure(final RealmsServiceException exception, final String message) {
        LOGGER.error("{}", message, exception);
        this.screenExecutor.execute(() -> {
            setControlsActive(true);
            this.minecraft.gui.setScreen(new RealmsGenericErrorScreen(exception, this));
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsEditInviteCodeScreen$ExpirationSlider.class */
    public class ExpirationSlider extends AbstractSliderButton {
        private final InviteCodeExpiration[] values;
        final /* synthetic */ RealmsEditInviteCodeScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private ExpirationSlider(final RealmsEditInviteCodeScreen this$0, final int width) {
            super(0, 0, width, 20, CommonComponents.EMPTY, this$0.expiration.ordinal() / (InviteCodeExpiration.values().length - 1));
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.values = InviteCodeExpiration.values();
            updateMessage();
        }

        @Override // net.minecraft.client.gui.components.AbstractSliderButton
        protected void updateMessage() {
            setMessage(CommonComponents.optionNameValue(RealmsEditInviteCodeScreen.EXPIRATION_DATE_LABEL, this.this$0.expiration.getLabel()));
        }

        @Override // net.minecraft.client.gui.components.AbstractSliderButton
        protected void applyValue() {
            int index = Math.clamp((int) Math.round(this.value * (this.values.length - 1)), 0, this.values.length - 1);
            InviteCodeExpiration selectedExpiration = this.values[index];
            this.value = sliderValue(index);
            if (selectedExpiration != this.this$0.expiration) {
                this.this$0.expiration = selectedExpiration;
                this.this$0.expirationChanged = true;
            }
        }

        @Override // net.minecraft.client.gui.components.AbstractSliderButton, net.minecraft.client.gui.components.events.GuiEventListener
        public boolean keyPressed(final KeyEvent event) {
            if (this.canChangeValue && (event.isLeft() || event.isRight())) {
                int direction = event.isLeft() ? -1 : 1;
                int index = Math.clamp(this.this$0.expiration.ordinal() + direction, 0, this.values.length - 1);
                setValue(sliderValue(index));
                return true;
            }
            return super.keyPressed(event);
        }

        private double sliderValue(final int index) {
            return index / (this.values.length - 1);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        if (this.backButton == null || this.backButton.active) {
            this.minecraft.gui.setScreen(this.parentScreen);
        }
    }
}

package net.minecraft.client.gui.screens.reporting;

import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.datafixers.util.Unit;
import com.mojang.logging.LogUtils;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.Optionull;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.GenericWaitingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.chat.report.Report;
import net.minecraft.client.multiplayer.chat.report.Report.Builder;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ThrowingComponent;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/AbstractReportScreen.class */
public abstract class AbstractReportScreen<B extends Report.Builder<?>> extends Screen {
    protected static final int BUTTON_WIDTH = 120;
    protected static final int MARGIN = 20;
    protected static final int SCREEN_WIDTH = 280;
    protected static final int SPACING = 8;
    protected final Screen lastScreen;
    protected final ReportingContext reportingContext;
    protected final LinearLayout layout;
    protected B reportBuilder;
    private Checkbox attestation;
    protected Button sendButton;
    private boolean closedIntentionally;
    private static final Component REPORT_SENT_MESSAGE = Component.translatable("gui.abuseReport.report_sent_msg");
    private static final Component REPORT_SENDING_TITLE = Component.translatable("gui.abuseReport.sending.title").withStyle(ChatFormatting.BOLD);
    private static final Component REPORT_SENT_TITLE = Component.translatable("gui.abuseReport.sent.title").withStyle(ChatFormatting.BOLD);
    private static final Component REPORT_ERROR_TITLE = Component.translatable("gui.abuseReport.error.title").withStyle(ChatFormatting.BOLD);
    private static final Component REPORT_SEND_GENERIC_ERROR = Component.translatable("gui.abuseReport.send.generic_error");
    protected static final Component SEND_REPORT = Component.translatable("gui.abuseReport.send");
    protected static final Component OBSERVED_WHAT_LABEL = Component.translatable("gui.abuseReport.observed_what");
    protected static final Component SELECT_REASON = Component.translatable("gui.abuseReport.select_reason");
    private static final Component DESCRIBE_PLACEHOLDER = Component.translatable("gui.abuseReport.describe");
    protected static final Component MORE_COMMENTS_LABEL = Component.translatable("gui.abuseReport.more_comments");
    private static final Component MORE_COMMENTS_NARRATION = Component.translatable("gui.abuseReport.comments");
    private static final Component ATTESTATION_CHECKBOX = Component.translatable("gui.abuseReport.attestation").withColor(-2039584);
    private static final Component DISCARD_TITLE = Component.translatable("gui.abuseReport.discard.title");
    private static final Component DISCARD_MESSAGE = Component.translatable("gui.abuseReport.discard.content");
    private static final Component CONTINUE_EDITING = Component.translatable("gui.abuseReport.discard.return");
    private static final Component SAVE_DRAFT = Component.translatable("gui.abuseReport.discard.draft");
    private static final Component DISCARD = Component.translatable("gui.abuseReport.discard.discard");
    private static final Tooltip OVERWRITE_DRAFT_TOOLTIP = Tooltip.create(Component.translatable("gui.abuseReport.discard.draft.overwrite"));
    private static final Logger LOGGER = LogUtils.getLogger();

    protected abstract void addContent();

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractReportScreen(final Component title, final Screen lastScreen, final ReportingContext reportingContext, final B reportBuilder) {
        super(title);
        this.layout = LinearLayout.vertical().spacing(8);
        this.lastScreen = lastScreen;
        this.reportingContext = reportingContext;
        this.reportBuilder = reportBuilder;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public MultiLineEditBox createCommentBox(final int width, final int height, final Consumer<String> valueListener) {
        AbuseReportLimits reportLimits = this.reportingContext.sender().reportLimits();
        MultiLineEditBox commentBox = MultiLineEditBox.builder().setPlaceholder(DESCRIBE_PLACEHOLDER).build(this.font, width, height, MORE_COMMENTS_NARRATION);
        commentBox.setValue(this.reportBuilder.comments());
        commentBox.setCharacterLimit(reportLimits.maxOpinionCommentsLength());
        commentBox.setValueListener(valueListener);
        return commentBox;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.defaultCellSetting().alignHorizontallyCenter();
        createHeader();
        addContent();
        createFooter();
        onReportChanged();
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    protected void createHeader() {
        this.layout.addChild(new StringWidget(this.title, this.font));
    }

    /* JADX WARN: Type inference failed for: r1v8, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v13, types: [net.minecraft.client.gui.components.Button$Builder] */
    protected void createFooter() {
        this.attestation = (Checkbox) this.layout.addChild(Checkbox.builder(ATTESTATION_CHECKBOX, this.font).selected(this.reportBuilder.attested()).maxWidth(SCREEN_WIDTH).tooltip(Tooltip.create(ATTESTATION_CHECKBOX)).onValueChange(checkbox, value -> {
            this.reportBuilder.setAttested(value);
            onReportChanged();
        }).build());
        LinearLayout buttonsLayout = (LinearLayout) this.layout.addChild(LinearLayout.horizontal().spacing(8));
        buttonsLayout.addChild(Button.builder(CommonComponents.GUI_BACK, b -> {
            onClose();
        }).width(120).build());
        this.sendButton = (Button) buttonsLayout.addChild(Button.builder(SEND_REPORT, b2 -> {
            sendReport();
        }).width(120).build());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onReportChanged() {
        Report.CannotBuildReason cannotBuildReason = this.reportBuilder.checkBuildable();
        this.sendButton.active = cannotBuildReason == null && this.attestation.selected();
        this.sendButton.setTooltip((Tooltip) Optionull.map(cannotBuildReason, (v0) -> {
            return v0.tooltip();
        }));
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
        FrameLayout.centerInRectangle(this.layout, getRectangle());
    }

    protected void sendReport() {
        this.reportBuilder.build(this.reportingContext).ifLeft(result -> {
            CompletableFuture<Unit> send = this.reportingContext.sender().send(result.id(), result.reportType(), result.report());
            this.minecraft.gui.setScreen(GenericWaitingScreen.createWaiting(REPORT_SENDING_TITLE, CommonComponents.GUI_CANCEL, () -> {
                this.minecraft.gui.setScreen(this);
                send.cancel(true);
            }));
            send.handleAsync(ok, throwable -> {
                if (throwable == null) {
                    onReportSendSuccess();
                    return null;
                } else if (throwable instanceof CancellationException) {
                    return null;
                } else {
                    onReportSendError(throwable);
                    return null;
                }
            }, (Executor) this.minecraft);
        }).ifRight(reason -> {
            displayReportSendError(reason.message());
        });
    }

    private void onReportSendSuccess() {
        clearDraft();
        this.minecraft.gui.setScreen(GenericWaitingScreen.createCompleted(REPORT_SENT_TITLE, REPORT_SENT_MESSAGE, CommonComponents.GUI_DONE, () -> {
            this.minecraft.gui.setScreen(null);
        }));
    }

    private void onReportSendError(final Throwable throwable) {
        Component message;
        LOGGER.error("Encountered error while sending abuse report", throwable);
        Throwable cause = throwable.getCause();
        if (cause instanceof ThrowingComponent) {
            ThrowingComponent error = (ThrowingComponent) cause;
            message = error.getComponent();
        } else {
            message = REPORT_SEND_GENERIC_ERROR;
        }
        displayReportSendError(message);
    }

    private void displayReportSendError(final Component message) {
        Component styledMessage = message.copy().withStyle(ChatFormatting.RED);
        this.minecraft.gui.setScreen(GenericWaitingScreen.createCompleted(REPORT_ERROR_TITLE, styledMessage, CommonComponents.GUI_BACK, () -> {
            this.minecraft.gui.setScreen(this);
        }));
    }

    private void saveDraft() {
        if (this.reportBuilder.hasContent()) {
            this.reportingContext.setReportDraft(this.reportBuilder.report().copy());
        }
    }

    private void clearDraft() {
        this.reportingContext.setReportDraft(null);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.closedIntentionally = true;
        if (!this.reportBuilder.hasContent()) {
            this.minecraft.gui.setScreen(this.lastScreen);
            return;
        }
        boolean draftIsForSomeoneElse = this.reportingContext.hasDraftReport() && !this.reportingContext.hasDraftReportFor(this.reportBuilder.reportedProfileId());
        this.minecraft.gui.setScreen(new DiscardReportWarningScreen(this, DISCARD_TITLE, DISCARD_MESSAGE, builder -> {
            builder.addButton(CONTINUE_EDITING, false, button -> {
                this.minecraft.gui.setScreen(this);
            });
            Button saveDraftButton = builder.addButton(SAVE_DRAFT, true, button2 -> {
                saveDraft();
                this.minecraft.gui.setScreen(this.lastScreen);
            });
            if (draftIsForSomeoneElse) {
                saveDraftButton.setTooltip(OVERWRITE_DRAFT_TOOLTIP);
            }
            builder.addButton(DISCARD, false, button3 -> {
                if (!draftIsForSomeoneElse) {
                    clearDraft();
                }
                this.minecraft.gui.setScreen(this.lastScreen);
            });
        }));
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void added() {
        super.added();
        this.closedIntentionally = false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        if (!this.closedIntentionally) {
            this.closedIntentionally = true;
            saveDraft();
        }
        super.removed();
    }
}

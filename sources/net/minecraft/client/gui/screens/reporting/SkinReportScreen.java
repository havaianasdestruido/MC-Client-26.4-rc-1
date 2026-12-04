package net.minecraft.client.gui.screens.reporting;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.chat.report.ReportReason;
import net.minecraft.client.multiplayer.chat.report.ReportType;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.multiplayer.chat.report.SkinReport;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerSkin;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/SkinReportScreen.class */
public class SkinReportScreen extends AbstractReportScreen<SkinReport.Builder> {
    private static final int SKIN_WIDTH = 85;
    private static final int FORM_WIDTH = 178;
    private static final Component TITLE = Component.translatable("gui.abuseReport.skin.title");
    private MultiLineEditBox commentBox;
    private Button selectReasonButton;

    private SkinReportScreen(final Screen lastScreen, final ReportingContext reportingContext, final SkinReport.Builder reportBuilder) {
        super(TITLE, lastScreen, reportingContext, reportBuilder);
    }

    public SkinReportScreen(final Screen lastScreen, final ReportingContext reportingContext, final UUID playerId, final Supplier<PlayerSkin> skinGetter) {
        this(lastScreen, reportingContext, new SkinReport.Builder(playerId, skinGetter, reportingContext.sender().reportLimits()));
    }

    public SkinReportScreen(final Screen lastScreen, final ReportingContext reportingContext, final SkinReport draft) {
        this(lastScreen, reportingContext, new SkinReport.Builder(draft, reportingContext.sender().reportLimits()));
    }

    /* JADX WARN: Type inference failed for: r1v7, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.reporting.AbstractReportScreen
    protected void addContent() {
        LinearLayout contentLayout = (LinearLayout) this.layout.addChild(LinearLayout.horizontal().spacing(8));
        contentLayout.defaultCellSetting().alignVerticallyMiddle();
        contentLayout.addChild(new PlayerSkinWidget(85, 120, this.minecraft.getEntityModels(), ((SkinReport.Builder) this.reportBuilder).report().getSkinGetter()));
        LinearLayout formLayout = (LinearLayout) contentLayout.addChild(LinearLayout.vertical().spacing(8));
        this.selectReasonButton = Button.builder(SELECT_REASON, button -> {
            this.minecraft.gui.setScreen(new ReportReasonSelectionScreen(this, ((SkinReport.Builder) this.reportBuilder).reason(), ReportType.SKIN, reason -> {
                ((SkinReport.Builder) this.reportBuilder).setReason(reason);
                onReportChanged();
            }));
        }).width(FORM_WIDTH).build();
        formLayout.addChild(CommonLayouts.labeledElement(this.font, this.selectReasonButton, OBSERVED_WHAT_LABEL));
        Objects.requireNonNull(this.font);
        this.commentBox = createCommentBox(FORM_WIDTH, 9 * 8, comments -> {
            ((SkinReport.Builder) this.reportBuilder).setComments(comments);
            onReportChanged();
        });
        formLayout.addChild(CommonLayouts.labeledElement(this.font, this.commentBox, MORE_COMMENTS_LABEL, s -> {
            s.paddingBottom(12);
        }));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.reporting.AbstractReportScreen
    public void onReportChanged() {
        ReportReason reportReason = ((SkinReport.Builder) this.reportBuilder).reason();
        if (reportReason != null) {
            this.selectReasonButton.setMessage(reportReason.title());
        } else {
            this.selectReasonButton.setMessage(SELECT_REASON);
        }
        super.onReportChanged();
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseReleased(final MouseButtonEvent event) {
        if (super.mouseReleased(event)) {
            return true;
        }
        return this.commentBox.mouseReleased(event);
    }
}

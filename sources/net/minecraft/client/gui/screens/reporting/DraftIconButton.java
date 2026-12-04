package net.minecraft.client.gui.screens.reporting;

import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ScaledWidgetSprites;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.multiplayer.chat.report.Report;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/DraftIconButton.class */
public class DraftIconButton extends SpriteIconButton {
    private static final ScaledWidgetSprites DRAFT_REPORT_SPRITE = new ScaledWidgetSprites(Identifier.withDefaultNamespace("icon/draft_report"), 15, 15);
    private final Tooltip draftTooltip;
    private final Predicate<Report> isRelevant;

    public DraftIconButton(final int x, final int y, final int width, final int height, final Component message, final Button.OnPress onPress, final Tooltip draftTooltip, final Predicate<Report> isRelevant) {
        super(x, y, width, height, message, DRAFT_REPORT_SPRITE, SpriteIconButton.DisplayState.TEXT_ONLY, onPress, null, Button.DEFAULT_NARRATION, false);
        this.isRelevant = isRelevant;
        this.draftTooltip = draftTooltip;
    }

    public DraftIconButton(final int width, final int height, final Component message, final Button.OnPress onPress, final Tooltip tooltip, final Predicate<Report> isRelevant) {
        this(0, 0, width, height, message, onPress, tooltip, isRelevant);
    }

    @Override // net.minecraft.client.gui.components.SpriteIconButton, net.minecraft.client.gui.components.LoadingButton, net.minecraft.client.gui.components.AbstractButton
    public void extractContents(final GuiGraphicsExtractor graphics) {
        Report report = Minecraft.getInstance().getReportingContext().getDraftReport();
        if (report != null && this.isRelevant.test(report)) {
            setDisplayState(SpriteIconButton.DisplayState.TEXT_AND_ICON);
            setTooltip(this.draftTooltip);
        } else {
            setDisplayState(SpriteIconButton.DisplayState.TEXT_ONLY);
            setTooltip(null);
        }
        super.extractContents(graphics);
    }
}

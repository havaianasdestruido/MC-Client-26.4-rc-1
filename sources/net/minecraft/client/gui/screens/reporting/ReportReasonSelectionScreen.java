package net.minecraft.client.gui.screens.reporting;

import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.Optionull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.chat.report.ReportReason;
import net.minecraft.client.multiplayer.chat.report.ReportType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonLinks;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/ReportReasonSelectionScreen.class */
public class ReportReasonSelectionScreen extends Screen {
    private static final Component REASON_TITLE = Component.translatable("gui.abuseReport.reason.title");
    private static final Component REASON_DESCRIPTION = Component.translatable("gui.abuseReport.reason.description");
    private static final Component READ_INFO_LABEL = Component.translatable("gui.abuseReport.read_info");
    private static final int DESCRIPTION_BOX_WIDTH = 320;
    private static final int DESCRIPTION_BOX_HEIGHT = 62;
    private static final int PADDING = 4;
    private final Screen lastScreen;
    private ReasonSelectionList reasonSelectionList;
    private ReportReason currentlySelectedReason;
    private final Consumer<ReportReason> onSelectedReason;
    private final HeaderAndFooterLayout layout;
    private final ReportType reportType;

    public ReportReasonSelectionScreen(final Screen lastScreen, final ReportReason selectedReason, final ReportType reportType, final Consumer<ReportReason> onSelectedReason) {
        super(REASON_TITLE);
        this.layout = new HeaderAndFooterLayout(this);
        this.lastScreen = lastScreen;
        this.currentlySelectedReason = selectedReason;
        this.onSelectedReason = onSelectedReason;
        this.reportType = reportType;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(REASON_TITLE, this.font);
        LinearLayout content = (LinearLayout) this.layout.addToContents(LinearLayout.vertical().spacing(4));
        this.reasonSelectionList = (ReasonSelectionList) content.addChild(new ReasonSelectionList(this, this.minecraft));
        ReportReason reportReason = this.currentlySelectedReason;
        ReasonSelectionList reasonSelectionList = this.reasonSelectionList;
        Objects.requireNonNull(reasonSelectionList);
        ReasonSelectionList.Entry selectedEntry = (ReasonSelectionList.Entry) Optionull.map(reportReason, this::findEntry);
        this.reasonSelectionList.setSelected(selectedEntry);
        content.addChild(SpacerElement.height(descriptionHeight()));
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(READ_INFO_LABEL, ConfirmLinkScreen.confirmLink(this, CommonLinks.REPORTING_HELP)).build());
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> {
            ReasonSelectionList.Entry selected = (ReasonSelectionList.Entry) this.reasonSelectionList.getSelected();
            if (selected != null) {
                this.onSelectedReason.accept(selected.getReason());
            }
            this.minecraft.gui.setScreen(this.lastScreen);
        }).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
        if (this.reasonSelectionList != null) {
            this.reasonSelectionList.updateSizeAndPosition(this.width, listHeight(), this.layout.getHeaderHeight());
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.fill(descriptionLeft(), descriptionTop(), descriptionRight(), descriptionBottom(), -16777216);
        graphics.outline(descriptionLeft(), descriptionTop(), descriptionWidth(), descriptionHeight(), -1);
        graphics.text(this.font, REASON_DESCRIPTION, descriptionLeft() + 4, descriptionTop() + 4, -1);
        ReasonSelectionList.Entry selectedEntry = (ReasonSelectionList.Entry) this.reasonSelectionList.getSelected();
        if (selectedEntry != null) {
            int textLeft = descriptionLeft() + 4 + 16;
            int textRight = descriptionRight() - 4;
            Objects.requireNonNull(this.font);
            int textTop = descriptionTop() + 4 + 9 + 2;
            int textBottom = descriptionBottom() - 4;
            int textWidth = textRight - textLeft;
            int textHeight = textBottom - textTop;
            int contentHeight = this.font.wordWrapHeight(selectedEntry.reason.description(), textWidth);
            graphics.textWithWordWrap(this.font, selectedEntry.reason.description(), textLeft, textTop + ((textHeight - contentHeight) / 2), textWidth, -1);
        }
    }

    private int descriptionLeft() {
        return (this.width - 320) / 2;
    }

    private int descriptionRight() {
        return (this.width + 320) / 2;
    }

    private int descriptionTop() {
        return descriptionBottom() - descriptionHeight();
    }

    private int descriptionBottom() {
        return (this.height - this.layout.getFooterHeight()) - 4;
    }

    private int descriptionWidth() {
        return 320;
    }

    private int descriptionHeight() {
        return 62;
    }

    private int listHeight() {
        return (this.layout.getContentHeight() - descriptionHeight()) - 8;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/ReportReasonSelectionScreen$ReasonSelectionList.class */
    public class ReasonSelectionList extends ObjectSelectionList<Entry> {
        final /* synthetic */ ReportReasonSelectionScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ReasonSelectionList(final ReportReasonSelectionScreen this$0, final Minecraft minecraft) {
            super(minecraft, this$0.width, this$0.listHeight(), this$0.layout.getHeaderHeight(), 18);
            ReportReason[] values;
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            for (ReportReason reason : ReportReason.values()) {
                if (!ReportReason.getIncompatibleCategories(this$0.reportType).contains(reason)) {
                    addEntry(new Entry(this, reason));
                }
            }
        }

        public Entry findEntry(final ReportReason reason) {
            return (Entry) children().stream().filter(entry -> {
                return entry.reason == reason;
            }).findFirst().orElse(null);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return 320;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public void setSelected(final Entry selected) {
            super.setSelected((ReasonSelectionList) selected);
            this.this$0.currentlySelectedReason = selected != null ? selected.getReason() : null;
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/ReportReasonSelectionScreen$ReasonSelectionList$Entry.class */
        public class Entry extends ObjectSelectionList.Entry<Entry> {
            private final ReportReason reason;
            final /* synthetic */ ReasonSelectionList this$1;

            public Entry(final ReasonSelectionList this$1, final ReportReason reason) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.reason = reason;
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                int textX = getContentX() + 1;
                int contentY = getContentY();
                int contentHeight = getContentHeight();
                Objects.requireNonNull(this.this$1.this$0.font);
                int textY = contentY + ((contentHeight - 9) / 2) + 1;
                graphics.text(this.this$1.this$0.font, this.reason.title(), textX, textY, -1);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return Component.translatable("gui.abuseReport.reason.narration", this.reason.title(), this.reason.description());
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
            public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
                if (event.isLeftMouse()) {
                    this.this$1.setSelected(this);
                    return true;
                }
                return false;
            }

            public ReportReason getReason() {
                return this.reason;
            }
        }
    }
}

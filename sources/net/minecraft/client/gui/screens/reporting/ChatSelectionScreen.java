package net.minecraft.client.gui.screens.reporting;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.Optionull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.reporting.ChatSelectionLogFiller;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.chat.ChatTrustLevel;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.client.multiplayer.chat.LoggedChatMessage;
import net.minecraft.client.multiplayer.chat.report.ChatReport;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerSkin;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/ChatSelectionScreen.class */
public class ChatSelectionScreen extends Screen {
    private static final Identifier CHECKMARK_SPRITE = Identifier.withDefaultNamespace("icon/checkmark");
    private static final Component TITLE = Component.translatable("gui.chatSelection.title");
    private static final Component CONTEXT_INFO = Component.translatable("gui.chatSelection.context");
    private final Screen lastScreen;
    private final ReportingContext reportingContext;
    private Button confirmSelectedButton;
    private MultiLineLabel contextInfoLabel;
    private ChatSelectionList chatSelectionList;
    private final ChatReport.Builder report;
    private final Consumer<ChatReport.Builder> onSelected;
    private ChatSelectionLogFiller chatLogFiller;

    public ChatSelectionScreen(final Screen lastScreen, final ReportingContext reportingContext, final ChatReport.Builder report, final Consumer<ChatReport.Builder> onSelected) {
        super(TITLE);
        this.lastScreen = lastScreen;
        this.reportingContext = reportingContext;
        this.report = report.copy();
        this.onSelected = onSelected;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v9, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v11, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.chatLogFiller = new ChatSelectionLogFiller(this.reportingContext, (v1) -> {
            return canReport(v1);
        });
        this.contextInfoLabel = MultiLineLabel.create(this.font, CONTEXT_INFO, this.width - 16);
        Minecraft minecraft = this.minecraft;
        Objects.requireNonNull(this.font);
        this.chatSelectionList = (ChatSelectionList) addRenderableWidget(new ChatSelectionList(this, minecraft, (this.contextInfoLabel.getLineCount() + 1) * 9));
        addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, b -> {
            onClose();
        }).bounds((this.width / 2) - 155, this.height - 32, 150, 20).build());
        this.confirmSelectedButton = (Button) addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b2 -> {
            this.onSelected.accept(this.report);
            onClose();
        }).bounds(((this.width / 2) - 155) + 160, this.height - 32, 150, 20).build());
        updateConfirmSelectedButton();
        extendLog();
        this.chatSelectionList.setScrollAmount(this.chatSelectionList.maxScrollAmount());
    }

    private boolean canReport(final LoggedChatMessage message) {
        return message.canReport(this.report.reportedProfileId());
    }

    private void extendLog() {
        int pageSize = this.chatSelectionList.getMaxVisibleEntries();
        this.chatLogFiller.fillNextPage(pageSize, this.chatSelectionList);
    }

    private void onReachedScrollTop() {
        extendLog();
    }

    private void updateConfirmSelectedButton() {
        this.confirmSelectedButton.active = !this.report.reportedMessages().isEmpty();
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        ActiveTextCollector textRenderer = graphics.textRenderer();
        graphics.centeredText(this.font, this.title, this.width / 2, 10, -1);
        AbuseReportLimits reportLimits = this.reportingContext.sender().reportLimits();
        int messageCount = this.report.reportedMessages().size();
        int maxMessageCount = reportLimits.maxReportedMessageCount();
        Component selectedText = Component.translatable("gui.chatSelection.selected", Integer.valueOf(messageCount), Integer.valueOf(maxMessageCount));
        graphics.centeredText(this.font, selectedText, this.width / 2, 26, -1);
        int topY = this.chatSelectionList.getFooterTop();
        Objects.requireNonNull(this.font);
        this.contextInfoLabel.visitLines(TextAlignment.CENTER, this.width / 2, topY, 9, textRenderer);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), CONTEXT_INFO);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/ChatSelectionScreen$ChatSelectionList.class */
    public class ChatSelectionList extends ObjectSelectionList<Entry> implements ChatSelectionLogFiller.Output {
        public static final int ITEM_HEIGHT = 16;
        private Heading previousHeading;
        final /* synthetic */ ChatSelectionScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ChatSelectionList(final ChatSelectionScreen this$0, final Minecraft minecraft, final int upperMargin) {
            super(minecraft, this$0.width, (this$0.height - upperMargin) - 80, 40, 16);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList, net.minecraft.client.gui.components.AbstractScrollArea
        public void setScrollAmount(final double scrollAmount) {
            double prevScrollAmount = scrollAmount();
            super.setScrollAmount(scrollAmount);
            if (maxScrollAmount() > 1.0E-5f && scrollAmount <= 9.999999747378752E-6d && !Mth.equal(scrollAmount, prevScrollAmount)) {
                this.this$0.onReachedScrollTop();
            }
        }

        @Override // net.minecraft.client.gui.screens.reporting.ChatSelectionLogFiller.Output
        public void acceptMessage(final int id, final LoggedChatMessage.Player message) {
            boolean canReport = message.canReport(this.this$0.report.reportedProfileId());
            ChatTrustLevel trustLevel = message.trustLevel();
            GuiMessageTag tag = trustLevel.createTag(message.message());
            addEntryToTop(new MessageEntry(this, id, message.toContentComponent(), message.toNarrationComponent(), tag, canReport, true));
            updateHeading(message, canReport);
        }

        private void updateHeading(final LoggedChatMessage.Player message, final boolean canReport) {
            MessageHeadingEntry messageHeadingEntry = new MessageHeadingEntry(this, message.profile(), message.toHeadingComponent(), canReport);
            addEntryToTop(messageHeadingEntry);
            Heading heading = new Heading(message.profileId(), messageHeadingEntry);
            if (this.previousHeading != null && this.previousHeading.canCombine(heading)) {
                removeEntryFromTop(this.previousHeading.entry());
            }
            this.previousHeading = heading;
        }

        @Override // net.minecraft.client.gui.screens.reporting.ChatSelectionLogFiller.Output
        public void acceptDivider(final Component text) {
            addEntryToTop(new PaddingEntry());
            addEntryToTop(new DividerEntry(this, text));
            addEntryToTop(new PaddingEntry());
            this.previousHeading = null;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return Math.min(350, this.width - 50);
        }

        public int getMaxVisibleEntries() {
            return Mth.positiveCeilDiv(this.height, 16);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public void extractItem(final GuiGraphicsExtractor graphics, final Entry entry) {
            if (shouldHighlightEntry(entry)) {
                boolean selected = getSelected() == entry;
                int outlineColor = (isFocused() && selected) ? -1 : CommonColors.GRAY;
                extractSelection(graphics, entry, outlineColor);
            }
            entry.extractContent(graphics, getHovered() == entry);
        }

        private boolean shouldHighlightEntry(final Entry entry) {
            if (entry.canSelect()) {
                boolean entrySelected = getSelected() == entry;
                boolean nothingSelected = getSelected() == 0;
                boolean entryHovered = getHovered() == entry;
                return entrySelected || (nothingSelected && entryHovered && entry.canReport());
            }
            return false;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public Entry nextEntry(final ScreenDirection dir) {
            return (Entry) nextEntry(dir, (v0) -> {
                return v0.canSelect();
            });
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public void setSelected(final Entry selected) {
            super.setSelected((ChatSelectionList) selected);
            Entry entry = nextEntry(ScreenDirection.UP);
            if (entry == null) {
                this.this$0.onReachedScrollTop();
            }
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener
        public boolean keyPressed(final KeyEvent event) {
            Entry selected = (Entry) getSelected();
            if (selected != null && selected.keyPressed(event)) {
                return true;
            }
            return super.keyPressed(event);
        }

        public int getFooterTop() {
            int bottom = getBottom();
            Objects.requireNonNull(this.this$0.font);
            return bottom + 9;
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/ChatSelectionScreen$ChatSelectionList$Heading.class */
        public static final class Heading extends Record {
            private final UUID sender;
            private final Entry entry;

            /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
                	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
                */
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.reporting.ChatSelectionScreen.ChatSelectionList.Heading.toString():java.lang.String
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
                	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final java.lang.String toString() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.reporting.ChatSelectionScreen.ChatSelectionList.Heading.toString():java.lang.String");
            }

            /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
                	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
                */
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.reporting.ChatSelectionScreen.ChatSelectionList.Heading.hashCode():int
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
                	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final int hashCode() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.reporting.ChatSelectionScreen.ChatSelectionList.Heading.hashCode():int");
            }

            /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
                	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
                */
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.reporting.ChatSelectionScreen.ChatSelectionList.Heading.equals(java.lang.Object):boolean
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
                	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final boolean equals(java.lang.Object r4) {
                /*
                    r3 = this;
                    r0 = r3
                    r1 = r4
                    // decode failed: Can't encode constant CLASS as encoded value
                    r2 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.reporting.ChatSelectionScreen.ChatSelectionList.Heading.equals(java.lang.Object):boolean");
            }

            private Heading(UUID sender, Entry entry) {
                this.sender = sender;
                this.entry = entry;
            }

            public UUID sender() {
                return this.sender;
            }

            public Entry entry() {
                return this.entry;
            }

            public boolean canCombine(final Heading other) {
                return other.sender.equals(this.sender);
            }
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/ChatSelectionScreen$ChatSelectionList$Entry.class */
        public static abstract class Entry extends ObjectSelectionList.Entry<Entry> {
            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return CommonComponents.EMPTY;
            }

            public boolean isSelected() {
                return false;
            }

            public boolean canSelect() {
                return false;
            }

            public boolean canReport() {
                return canSelect();
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
            public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
                return event.isLeftMouse() && canSelect();
            }
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/ChatSelectionScreen$ChatSelectionList$MessageEntry.class */
        public class MessageEntry extends Entry {
            private static final int CHECKMARK_WIDTH = 9;
            private static final int CHECKMARK_HEIGHT = 8;
            private static final int INDENT_AMOUNT = 11;
            private static final int TAG_MARGIN_LEFT = 4;
            private final int chatId;
            private final FormattedText text;
            private final Component narration;
            private final List<FormattedCharSequence> hoverText;
            private final GuiMessageTag.Icon tagIcon;
            private final List<FormattedCharSequence> tagHoverText;
            private final boolean canReport;
            private final boolean playerMessage;
            final /* synthetic */ ChatSelectionList this$1;

            public MessageEntry(final ChatSelectionList this$1, final int chatId, final Component text, final Component narration, final GuiMessageTag tag, final boolean canReport, final boolean playerMessage) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.chatId = chatId;
                this.tagIcon = (GuiMessageTag.Icon) Optionull.map(tag, (v0) -> {
                    return v0.icon();
                });
                this.tagHoverText = (tag == null || tag.text() == null) ? null : this$1.this$0.font.split(tag.text(), this$1.getRowWidth());
                this.canReport = canReport;
                this.playerMessage = playerMessage;
                FormattedText shortText = this$1.this$0.font.substrByWidth(text, getMaximumTextWidth() - this$1.this$0.font.width(CommonComponents.ELLIPSIS));
                if (text != shortText) {
                    this.text = FormattedText.composite(shortText, CommonComponents.ELLIPSIS);
                    this.hoverText = this$1.this$0.font.split(text, this$1.getRowWidth());
                } else {
                    this.text = text;
                    this.hoverText = null;
                }
                this.narration = narration;
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                if (isSelected() && this.canReport) {
                    extractSelectedCheckmark(graphics, getContentY(), getContentX(), getContentHeight());
                }
                int textX = getContentX() + getTextIndent();
                int contentHeight = getContentHeight();
                Objects.requireNonNull(this.this$1.this$0.font);
                int textY = getContentY() + 1 + ((contentHeight - 9) / 2);
                graphics.text(this.this$1.this$0.font, Language.getInstance().getVisualOrder(this.text), textX, textY, this.canReport ? -1 : -1593835521);
                if (this.hoverText != null && hovered) {
                    graphics.setTooltipForNextFrame(this.hoverText, graphics.mouseX(), graphics.mouseY());
                }
                int textWidth = this.this$1.this$0.font.width(this.text);
                extractTag(graphics, textX + textWidth + 4, getContentY(), getContentHeight());
            }

            private void extractTag(final GuiGraphicsExtractor graphics, final int iconLeft, final int rowTop, final int rowHeight) {
                if (this.tagIcon != null) {
                    int iconTop = rowTop + ((rowHeight - this.tagIcon.height) / 2);
                    this.tagIcon.extractRenderState(graphics, iconLeft, iconTop);
                    if (this.tagHoverText != null && graphics.mouseX() >= iconLeft && graphics.mouseX() <= iconLeft + this.tagIcon.width && graphics.mouseY() >= iconTop && graphics.mouseY() <= iconTop + this.tagIcon.height) {
                        graphics.setTooltipForNextFrame(this.tagHoverText, graphics.mouseX(), graphics.mouseY());
                    }
                }
            }

            private void extractSelectedCheckmark(final GuiGraphicsExtractor graphics, final int rowTop, final int rowLeft, final int rowHeight) {
                int top = rowTop + ((rowHeight - 8) / 2);
                graphics.blitSprite(GuiPipeline.TEXTURED, ChatSelectionScreen.CHECKMARK_SPRITE, rowLeft, top, 9, 8);
            }

            private int getMaximumTextWidth() {
                int tagMargin = this.tagIcon != null ? this.tagIcon.width + 4 : 0;
                return ((this.this$1.getRowWidth() - getTextIndent()) - 4) - tagMargin;
            }

            private int getTextIndent() {
                return this.playerMessage ? 11 : 0;
            }

            @Override // net.minecraft.client.gui.screens.reporting.ChatSelectionScreen.ChatSelectionList.Entry, net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return isSelected() ? Component.translatable("narrator.select", this.narration) : this.narration;
            }

            @Override // net.minecraft.client.gui.screens.reporting.ChatSelectionScreen.ChatSelectionList.Entry, net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
            public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
                if (event.isLeftMouse()) {
                    this.this$1.setSelected((Entry) null);
                    return toggleReport();
                }
                return false;
            }

            @Override // net.minecraft.client.gui.components.events.GuiEventListener
            public boolean keyPressed(final KeyEvent event) {
                if (event.isSelection()) {
                    return toggleReport();
                }
                return false;
            }

            @Override // net.minecraft.client.gui.screens.reporting.ChatSelectionScreen.ChatSelectionList.Entry
            public boolean isSelected() {
                return this.this$1.this$0.report.isReported(this.chatId);
            }

            @Override // net.minecraft.client.gui.screens.reporting.ChatSelectionScreen.ChatSelectionList.Entry
            public boolean canSelect() {
                return true;
            }

            @Override // net.minecraft.client.gui.screens.reporting.ChatSelectionScreen.ChatSelectionList.Entry
            public boolean canReport() {
                return this.canReport;
            }

            private boolean toggleReport() {
                if (this.canReport) {
                    this.this$1.this$0.report.toggleReported(this.chatId);
                    this.this$1.this$0.updateConfirmSelectedButton();
                    return true;
                }
                return false;
            }
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/ChatSelectionScreen$ChatSelectionList$MessageHeadingEntry.class */
        public class MessageHeadingEntry extends Entry {
            private static final int FACE_SIZE = 12;
            private static final int PADDING = 4;
            private final Component heading;
            private final Supplier<PlayerSkin> skin;
            private final boolean canReport;
            final /* synthetic */ ChatSelectionList this$1;

            public MessageHeadingEntry(final ChatSelectionList this$1, final GameProfile profile, final Component heading, final boolean canReport) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.heading = heading;
                this.canReport = canReport;
                this.skin = this$1.minecraft.getSkinManager().createLookup(profile, true);
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                int faceX = (getContentX() - 12) + 4;
                int faceY = getContentY() + ((getContentHeight() - 12) / 2);
                PlayerFaceExtractor.extractRenderState(graphics, this.skin.get(), faceX, faceY, 12);
                int contentHeight = getContentHeight();
                Objects.requireNonNull(this.this$1.this$0.font);
                int textY = getContentY() + 1 + ((contentHeight - 9) / 2);
                graphics.text(this.this$1.this$0.font, this.heading, faceX + 12 + 4, textY, this.canReport ? -1 : -1593835521);
            }
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/ChatSelectionScreen$ChatSelectionList$DividerEntry.class */
        public class DividerEntry extends Entry {
            private final Component text;
            final /* synthetic */ ChatSelectionList this$1;

            public DividerEntry(final ChatSelectionList this$1, final Component text) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.text = text;
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                int centerY = getContentYMiddle();
                int rowRight = getContentRight() - 8;
                int textWidth = this.this$1.this$0.font.width(this.text);
                int textLeft = ((getContentX() + rowRight) - textWidth) / 2;
                Objects.requireNonNull(this.this$1.this$0.font);
                int textTop = centerY - (9 / 2);
                graphics.text(this.this$1.this$0.font, this.text, textLeft, textTop, CommonColors.LIGHT_GRAY);
            }

            @Override // net.minecraft.client.gui.screens.reporting.ChatSelectionScreen.ChatSelectionList.Entry, net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return this.text;
            }
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/reporting/ChatSelectionScreen$ChatSelectionList$PaddingEntry.class */
        public static class PaddingEntry extends Entry {
            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            }
        }
    }
}

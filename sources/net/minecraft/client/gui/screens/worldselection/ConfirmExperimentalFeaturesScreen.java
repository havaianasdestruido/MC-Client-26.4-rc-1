package net.minecraft.client.gui.screens.worldselection;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.Collection;
import java.util.Objects;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.dialog.Dialogs;
import net.minecraft.server.packs.repository.Pack;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/ConfirmExperimentalFeaturesScreen.class */
public class ConfirmExperimentalFeaturesScreen extends Screen {
    private static final Component TITLE = Component.translatable("selectWorld.experimental.title");
    private static final Component MESSAGE = Component.translatable("selectWorld.experimental.message");
    private static final Component DETAILS_BUTTON = Component.translatable("selectWorld.experimental.details");
    private static final int COLUMN_SPACING = 10;
    private static final int DETAILS_BUTTON_WIDTH = 100;
    private final BooleanConsumer callback;
    private final Collection<Pack> enabledPacks;
    private final GridLayout layout;

    public ConfirmExperimentalFeaturesScreen(final Collection<Pack> enabledPacks, final BooleanConsumer callback) {
        super(TITLE);
        this.layout = new GridLayout().columnSpacing(10).rowSpacing(20);
        this.enabledPacks = enabledPacks;
        this.callback = callback;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), MESSAGE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v7, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        GridLayout.RowHelper helper = this.layout.createRowHelper(2);
        LayoutSettings centered = helper.newCellSettings().alignHorizontallyCenter();
        helper.addChild(new StringWidget(this.title, this.font), 2, centered);
        MultiLineTextWidget messageLabel = (MultiLineTextWidget) helper.addChild(new MultiLineTextWidget(MESSAGE, this.font).setCentered(true), 2, centered);
        messageLabel.setMaxWidth(Dialogs.BIG_BUTTON_WIDTH);
        helper.addChild(Button.builder(DETAILS_BUTTON, button -> {
            this.minecraft.gui.setScreen(new DetailsScreen(this));
        }).width(100).build(), 2, centered);
        helper.addChild(Button.builder(CommonComponents.GUI_PROCEED, button2 -> {
            this.callback.accept(true);
        }).build());
        helper.addChild(Button.builder(CommonComponents.GUI_BACK, button3 -> {
            this.callback.accept(false);
        }).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        this.layout.arrangeElements();
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        FrameLayout.alignInRectangle(this.layout, 0, 0, this.width, this.height, 0.5f, 0.5f);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.callback.accept(false);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/ConfirmExperimentalFeaturesScreen$DetailsScreen.class */
    private class DetailsScreen extends Screen {
        private static final Component TITLE = Component.translatable("selectWorld.experimental.details.title");
        private final HeaderAndFooterLayout layout;
        private PackList list;
        final /* synthetic */ ConfirmExperimentalFeaturesScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private DetailsScreen(final ConfirmExperimentalFeaturesScreen this$0) {
            super(TITLE);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.layout = new HeaderAndFooterLayout(this);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.client.gui.screens.Screen
        public void init() {
            this.layout.addTitleHeader(TITLE, this.font);
            this.list = (PackList) this.layout.addToContents(new PackList(this, this.minecraft, this.this$0.enabledPacks));
            this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, button -> {
                onClose();
            }).build());
            this.layout.visitWidgets(x$0 -> {
                this.addRenderableWidget(x$0);
            });
            repositionElements();
        }

        @Override // net.minecraft.client.gui.screens.Screen
        protected void repositionElements() {
            if (this.list != null) {
                this.list.updateSize(this.width, this.layout);
            }
            this.layout.arrangeElements();
        }

        @Override // net.minecraft.client.gui.screens.Screen
        public void onClose() {
            this.minecraft.gui.setScreen(this.this$0);
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/ConfirmExperimentalFeaturesScreen$DetailsScreen$PackList.class */
        public class PackList extends ObjectSelectionList<PackListEntry> {
            /* JADX WARN: Illegal instructions before constructor call */
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct code enable 'Show inconsistent code' option in preferences
            */
            public PackList(final net.minecraft.client.gui.screens.worldselection.ConfirmExperimentalFeaturesScreen.DetailsScreen r11, final net.minecraft.client.Minecraft r12, final java.util.Collection<net.minecraft.server.packs.repository.Pack> r13) {
                /*
                    r10 = this;
                    r0 = r11
                    r1 = r0
                    java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
                    r0 = r10
                    r1 = r12
                    r2 = r11
                    int r2 = r2.width
                    r3 = r11
                    net.minecraft.client.gui.layouts.HeaderAndFooterLayout r3 = r3.layout
                    int r3 = r3.getContentHeight()
                    r4 = r11
                    net.minecraft.client.gui.layouts.HeaderAndFooterLayout r4 = r4.layout
                    int r4 = r4.getHeaderHeight()
                    r5 = r12
                    net.minecraft.client.gui.Font r5 = r5.font
                    java.lang.Object r5 = java.util.Objects.requireNonNull(r5)
                    r5 = 9
                    r6 = 2
                    int r5 = r5 + r6
                    r6 = 3
                    int r5 = r5 * r6
                    r0.<init>(r1, r2, r3, r4, r5)
                    r0 = r13
                    java.util.Iterator r0 = r0.iterator()
                    r14 = r0
                L34:
                    r0 = r14
                    boolean r0 = r0.hasNext()
                    if (r0 == 0) goto La4
                    r0 = r14
                    java.lang.Object r0 = r0.next()
                    net.minecraft.server.packs.repository.Pack r0 = (net.minecraft.server.packs.repository.Pack) r0
                    r15 = r0
                    net.minecraft.world.flag.FeatureFlagSet r0 = net.minecraft.world.flag.FeatureFlags.VANILLA_SET
                    r1 = r15
                    net.minecraft.world.flag.FeatureFlagSet r1 = r1.getRequestedFeatures()
                    java.lang.String r0 = net.minecraft.world.flag.FeatureFlags.printMissingFlags(r0, r1)
                    r16 = r0
                    r0 = r16
                    boolean r0 = r0.isEmpty()
                    if (r0 != 0) goto La1
                    r0 = r15
                    net.minecraft.network.chat.Component r0 = r0.getTitle()
                    net.minecraft.network.chat.Style r1 = net.minecraft.network.chat.Style.EMPTY
                    r2 = 1
                    java.lang.Boolean r2 = java.lang.Boolean.valueOf(r2)
                    net.minecraft.network.chat.Style r1 = r1.withBold(r2)
                    net.minecraft.network.chat.Component r0 = net.minecraft.network.chat.ComponentUtils.mergeStyles(r0, r1)
                    r17 = r0
                    java.lang.String r0 = "selectWorld.experimental.details.entry"
                    r1 = 1
                    java.lang.Object[] r1 = new java.lang.Object[r1]
                    r2 = r1
                    r3 = 0
                    r4 = r16
                    r2[r3] = r4
                    net.minecraft.network.chat.MutableComponent r0 = net.minecraft.network.chat.Component.translatable(r0, r1)
                    r18 = r0
                    r0 = r10
                    net.minecraft.client.gui.screens.worldselection.ConfirmExperimentalFeaturesScreen$DetailsScreen$PackListEntry r1 = new net.minecraft.client.gui.screens.worldselection.ConfirmExperimentalFeaturesScreen$DetailsScreen$PackListEntry
                    r2 = r1
                    r3 = r11
                    r4 = r17
                    r5 = r18
                    r6 = r11
                    net.minecraft.client.gui.Font r6 = net.minecraft.client.gui.screens.worldselection.ConfirmExperimentalFeaturesScreen.DetailsScreen.access$000(r6)
                    r7 = r18
                    r8 = r10
                    int r8 = r8.getRowWidth()
                    net.minecraft.client.gui.components.MultiLineLabel r6 = net.minecraft.client.gui.components.MultiLineLabel.create(r6, r7, r8)
                    r2.<init>(r3, r4, r5, r6)
                    int r0 = r0.addEntry(r1)
                La1:
                    goto L34
                La4:
                    return
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.worldselection.ConfirmExperimentalFeaturesScreen.DetailsScreen.PackList.<init>(net.minecraft.client.gui.screens.worldselection.ConfirmExperimentalFeaturesScreen$DetailsScreen, net.minecraft.client.Minecraft, java.util.Collection):void");
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList
            public int getRowWidth() {
                return (this.width * 3) / 4;
            }
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/ConfirmExperimentalFeaturesScreen$DetailsScreen$PackListEntry.class */
        private class PackListEntry extends ObjectSelectionList.Entry<PackListEntry> {
            private final Component packId;
            private final Component message;
            private final MultiLineLabel splitMessage;
            final /* synthetic */ DetailsScreen this$1;

            private PackListEntry(final DetailsScreen this$1, final Component packId, final Component message, final MultiLineLabel splitMessage) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.packId = packId;
                this.message = message;
                this.splitMessage = splitMessage;
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                ActiveTextCollector textRenderer = graphics.textRenderer();
                graphics.text(this.this$1.minecraft.font, this.packId, getContentX(), getContentY(), -1);
                Objects.requireNonNull(this.this$1.font);
                this.splitMessage.visitLines(TextAlignment.LEFT, getContentX(), getContentY() + 12, 9, textRenderer);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return Component.translatable("narrator.select", CommonComponents.joinForNarration(this.packId, this.message));
            }
        }
    }
}

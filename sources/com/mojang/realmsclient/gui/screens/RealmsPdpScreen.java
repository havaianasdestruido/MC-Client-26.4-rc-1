package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.realmsclient.gui.RealmsHeader;
import com.mojang.realmsclient.gui.task.DataFetcher;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.RealmsButton;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonLinks;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsPdpScreen.class */
public class RealmsPdpScreen extends RealmsScreen {
    private static final Component TITLE = Component.translatable("mco.selectServer.purchase");
    private static final Component TRY_FOR_FREE = Component.translatable("mco.pdp.tryForFree");
    private static final Component TRIAL_TITLE = Component.translatable("mco.pdp.trial.title").withStyle(ChatFormatting.UNDERLINE);
    private static final Component TRIAL_DESCRIPTION = Component.translatable("mco.pdp.trial.description");
    private static final Component FRIENDS_TITLE = Component.translatable("mco.pdp.friends.title").withStyle(ChatFormatting.BOLD);
    private static final Component FRIENDS_DESCRIPTION = Component.translatable("mco.pdp.friends.description");
    private static final Component MINIGAMES_TITLE = Component.translatable("mco.pdp.minigames.title").withStyle(ChatFormatting.BOLD);
    private static final Component MINIGAMES_DESCRIPTION = Component.translatable("mco.pdp.minigames.description");
    private static final Component PRIVATE_SERVER_TITLE = Component.translatable("mco.pdp.private.title").withStyle(ChatFormatting.BOLD);
    private static final Component PRIVATE_SERVER_BACKUPS = Component.translatable("mco.pdp.private.backups");
    private static final Component PRIVATE_SERVER_EASY_TO_MANAGE = Component.translatable("mco.pdp.private.easyToManage");
    private static final Component PRIVATE_SERVER_WORLD_SLOTS = Component.translatable("mco.pdp.private.worldSlots");
    private static final Component PRIVATE_SERVER_SECURE = Component.translatable("mco.pdp.private.secure");
    private static final Identifier FRIENDS_IMAGE = Identifier.withDefaultNamespace("textures/gui/realms/friends.png");
    private static final Identifier MINIGAMES_IMAGE = Identifier.withDefaultNamespace("textures/gui/realms/minigames.png");
    private static final Identifier PRIVATE_SERVER_IMAGE = Identifier.withDefaultNamespace("textures/gui/realms/private_server.png");
    private static final Identifier TRIAL_AVAILABLE_SPRITE = Identifier.withDefaultNamespace("icon/trial_available");
    private static final int HEADER_HEIGHT = 44;
    private static final int ROW_WIDTH = 290;
    private static final int IMAGE_WIDTH = 80;
    private static final int IMAGE_HEIGHT = 45;
    private static final int SPACING = 16;
    private static final int TEXT_WIDTH = 182;
    private static final int HEADER_BUTTON_SPACING = 4;
    private final Screen lastScreen;
    private boolean trialAvailable;
    private final HeaderAndFooterLayout layout;
    private final RealmsHeader header;
    private final Runnable openRealmsScreenWhenAvailable;
    private PdpList pdpList;
    private DataFetcher.Subscription dataSubscription;
    private boolean realmsAvailable;
    private boolean redirectedToRealms;

    public RealmsPdpScreen(final Screen lastScreen, final boolean trialAvailable, final Runnable openJoinRealmScreen) {
        this(lastScreen, trialAvailable, openJoinRealmScreen, null);
    }

    public RealmsPdpScreen(final Screen lastScreen, final boolean trialAvailable, final Runnable openJoinRealmScreen, final Runnable openRealmsScreenWhenAvailable) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this);
        this.lastScreen = lastScreen;
        this.trialAvailable = trialAvailable;
        this.openRealmsScreenWhenAvailable = openRealmsScreenWhenAvailable;
        this.header = new RealmsHeader(this, openJoinRealmScreen);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.removeChildren();
        this.layout.setHeaderHeight(44);
        this.layout.addToHeader(this.header.createLayout(realmsLogo(), 44, 4));
        this.dataSubscription = initDataFetcher(this.minecraft.realmsDataFetcher());
        this.pdpList = (PdpList) this.layout.addToContents(new PdpList(this, this.minecraft));
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        if (this.trialAvailable) {
            footer.addChild(new RealmsButton(0, 0, 150, 20, TRY_FOR_FREE, ConfirmLinkScreen.confirmLink(this, CommonLinks.START_REALMS_TRIAL)));
        } else {
            footer.addChild(Button.builder(TITLE, ConfirmLinkScreen.confirmLink(this, CommonLinks.BUY_REALMS)).build());
        }
        footer.addChild(Button.builder(CommonComponents.GUI_BACK, button -> {
            onClose();
        }).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        super.tick();
        boolean previousTrialAvailable = this.trialAvailable;
        if (this.dataSubscription != null) {
            this.dataSubscription.tick();
        }
        if (previousTrialAvailable != this.trialAvailable && this.minecraft.gui.screen() == this) {
            rebuildWidgets();
        } else if (!this.redirectedToRealms && this.realmsAvailable && this.openRealmsScreenWhenAvailable != null && this.minecraft.gui.screen() == this) {
            this.redirectedToRealms = true;
            this.openRealmsScreenWhenAvailable.run();
        }
    }

    private DataFetcher.Subscription initDataFetcher(final RealmsDataFetcher dataSource) {
        DataFetcher.Subscription result = dataSource.dataFetcher.createSubscription();
        if (this.openRealmsScreenWhenAvailable != null) {
            result.subscribe(dataSource.serverListUpdateTask, serverListData -> {
                this.realmsAvailable = (serverListData.serverList().isEmpty() && serverListData.availableSnapshotServers().isEmpty()) ? false : true;
            });
        }
        DataFetcher.Task<Integer> task = dataSource.pendingInvitesTask;
        RealmsHeader realmsHeader = this.header;
        Objects.requireNonNull(realmsHeader);
        result.subscribe(task, (v1) -> {
            r2.setPendingInvites(v1);
        });
        result.subscribe(dataSource.trialAvailabilityTask, trialAvailable -> {
            this.trialAvailable = trialAvailable.booleanValue();
        });
        result.subscribe(dataSource.newsTask, news -> {
            dataSource.newsManager.updateUnreadNews(news);
            this.header.setNews(dataSource.newsManager.newsLink(), dataSource.newsManager.hasUnreadNews());
        });
        return result;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        if (this.pdpList != null) {
            this.pdpList.updateSize(this.width, this.layout);
        }
        this.layout.arrangeElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsPdpScreen$PdpList.class */
    public class PdpList extends ObjectSelectionList<AbstractPdpEntry> {
        final /* synthetic */ RealmsPdpScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private PdpList(final RealmsPdpScreen this$0, final Minecraft minecraft) {
            super(minecraft, this$0.width, this$0.layout.getContentHeight(), this$0.layout.getHeaderHeight(), 45);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            if (this$0.trialAvailable) {
                addHeader(RealmsPdpScreen.TRIAL_TITLE, new PdpHeaderEntry.Subtitle(RealmsPdpScreen.TRIAL_DESCRIPTION, RealmsPdpScreen.TRIAL_AVAILABLE_SPRITE));
            } else {
                addHeader(RealmsPdpScreen.TRIAL_TITLE, null);
            }
            addFeature(RealmsPdpScreen.FRIENDS_IMAGE, RealmsPdpScreen.FRIENDS_TITLE, RealmsPdpScreen.FRIENDS_DESCRIPTION);
            addFeature(RealmsPdpScreen.MINIGAMES_IMAGE, RealmsPdpScreen.MINIGAMES_TITLE, RealmsPdpScreen.MINIGAMES_DESCRIPTION);
            addFeature(RealmsPdpScreen.PRIVATE_SERVER_IMAGE, RealmsPdpScreen.PRIVATE_SERVER_TITLE, RealmsPdpScreen.PRIVATE_SERVER_BACKUPS, RealmsPdpScreen.PRIVATE_SERVER_EASY_TO_MANAGE, RealmsPdpScreen.PRIVATE_SERVER_WORLD_SLOTS, RealmsPdpScreen.PRIVATE_SERVER_SECURE);
        }

        private void addHeader(final Component title, final PdpHeaderEntry.Subtitle subTitle) {
            PdpHeaderEntry entry = new PdpHeaderEntry(this.this$0, title, subTitle);
            addEntry(entry, entry.entryHeight());
        }

        private void addFeature(final Identifier image, final Component title, final Component... descriptions) {
            PdpFeatureEntry entry = new PdpFeatureEntry(this.this$0, image, title, descriptions);
            addEntry(entry, entry.entryHeight());
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return RealmsPdpScreen.ROW_WIDTH;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsPdpScreen$AbstractPdpEntry.class */
    public static abstract class AbstractPdpEntry extends ObjectSelectionList.Entry<AbstractPdpEntry> {
        protected final Component title;

        public AbstractPdpEntry(final Component title) {
            this.title = title;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsPdpScreen$PdpHeaderEntry.class */
    public class PdpHeaderEntry extends AbstractPdpEntry {
        private static final int DESCRIPTION_ICON_SIZE = 8;
        private final Subtitle subtitle;
        final /* synthetic */ RealmsPdpScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public PdpHeaderEntry(final RealmsPdpScreen this$0, final Component title, final Subtitle subtitle) {
            super(title);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.subtitle = subtitle;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            int textY = graphics.textWithWordWrap(this.this$0.font, this.title, titleX(), getContentY() + 4, 182, -1) + 4;
            if (this.subtitle != null) {
                int iconX = (getContentXMiddle() - (Math.min(182, this.this$0.font.width(this.subtitle.subTitle)) / 2)) - 12;
                Objects.requireNonNull(this.this$0.font);
                int iconY = textY + ((9 - 8) / 2);
                graphics.blitSprite(GuiPipeline.TEXTURED, this.subtitle.icon, iconX, iconY, 8, 8);
                int subtitleX = getContentXMiddle() - (Math.min(182, this.this$0.font.width(this.subtitle.subTitle)) / 2);
                graphics.textWithWordWrap(this.this$0.font, this.subtitle.subTitle, subtitleX, textY, 182, -1);
            }
        }

        private int entryHeight() {
            return textHeight() + 16;
        }

        private int textHeight() {
            int height = this.this$0.font.wordWrapHeight(this.title, 182) + 4;
            if (this.subtitle != null) {
                height = height + 2 + this.this$0.font.wordWrapHeight(this.subtitle.subTitle, 182);
            }
            return height;
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            List<Component> lines = new ArrayList<>();
            lines.add(this.title);
            if (this.subtitle != null) {
                lines.add(this.subtitle.subTitle);
            }
            return Component.translatable("narrator.select", CommonComponents.joinLines(lines));
        }

        private int titleX() {
            return getContentXMiddle() - (Math.min(182, this.this$0.font.width(this.title)) / 2);
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsPdpScreen$PdpHeaderEntry$Subtitle.class */
        public static final class Subtitle extends Record {
            private final Component subTitle;
            private final Identifier icon;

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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.realmsclient.gui.screens.RealmsPdpScreen.PdpHeaderEntry.Subtitle.toString():java.lang.String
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
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.realmsclient.gui.screens.RealmsPdpScreen.PdpHeaderEntry.Subtitle.toString():java.lang.String");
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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.realmsclient.gui.screens.RealmsPdpScreen.PdpHeaderEntry.Subtitle.hashCode():int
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
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.realmsclient.gui.screens.RealmsPdpScreen.PdpHeaderEntry.Subtitle.hashCode():int");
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
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.realmsclient.gui.screens.RealmsPdpScreen.PdpHeaderEntry.Subtitle.equals(java.lang.Object):boolean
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
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.realmsclient.gui.screens.RealmsPdpScreen.PdpHeaderEntry.Subtitle.equals(java.lang.Object):boolean");
            }

            private Subtitle(Component subTitle, Identifier icon) {
                this.subTitle = subTitle;
                this.icon = icon;
            }

            public Component subTitle() {
                return this.subTitle;
            }

            public Identifier icon() {
                return this.icon;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsPdpScreen$PdpFeatureEntry.class */
    public class PdpFeatureEntry extends AbstractPdpEntry {
        private final Identifier image;
        private final List<Component> descriptions;
        final /* synthetic */ RealmsPdpScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private PdpFeatureEntry(final RealmsPdpScreen this$0, final Identifier image, final Component title, final Component... descriptions) {
            super(title);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.image = image;
            this.descriptions = List.of((Object[]) descriptions);
        }

        private int entryHeight() {
            return Math.max(45, textHeight()) + 16;
        }

        private int textHeight() {
            int height = this.this$0.font.wordWrapHeight(this.title, 182) + 4;
            for (Component description : this.descriptions) {
                height = height + 2 + this.this$0.font.wordWrapHeight(description, 182);
            }
            return height;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            int contentY = getContentY() + 4;
            graphics.blit(GuiPipeline.TEXTURED, this.image, getContentX() + 4, contentY, 0.0f, 0.0f, 80, 45, 80, 45);
            int textY = graphics.textWithWordWrap(this.this$0.font, this.title, titleX(), contentY, 182, -1) + 4;
            for (Component description : this.descriptions) {
                textY = graphics.textWithWordWrap(this.this$0.font, description, titleX(), textY, 182, -1) + 2;
            }
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            List<Component> lines = new ArrayList<>(this.descriptions.size() + 1);
            lines.add(this.title);
            lines.addAll(this.descriptions);
            return Component.translatable("narrator.select", CommonComponents.joinLines(lines));
        }

        private int titleX() {
            return getContentX() + 4 + 80 + 16;
        }
    }
}

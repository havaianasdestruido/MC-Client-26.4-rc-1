package com.mojang.realmsclient.gui.screens.configuration;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.Backup;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import com.mojang.realmsclient.gui.screens.RealmsPopups;
import com.mojang.realmsclient.util.RealmsUtil;
import com.mojang.realmsclient.util.task.DownloadTask;
import com.mojang.realmsclient.util.task.RestoreTask;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsBackupScreen.class */
public class RealmsBackupScreen extends RealmsScreen {
    private static final String UPLOADED_KEY = "uploaded";
    private static final int PADDING = 8;
    private final RealmsConfigureWorldScreen lastScreen;
    private List<Backup> backups;
    private BackupObjectSelectionList backupList;
    private final HeaderAndFooterLayout layout;
    private final int slotId;
    private Button downloadButton;
    private final RealmsServer serverData;
    private boolean noBackups;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component TITLE = Component.translatable("mco.configure.world.backup");
    private static final Component RESTORE_TOOLTIP = Component.translatable("mco.backup.button.restore");
    private static final Component HAS_CHANGES_TOOLTIP = Component.translatable("mco.backup.changes.tooltip");
    private static final Component NO_BACKUPS_LABEL = Component.translatable("mco.backup.nobackups");
    private static final Component DOWNLOAD_LATEST = Component.translatable("mco.backup.button.download");
    public static final DateTimeFormatter SHORT_DATE_FORMAT = Util.localizedDateFormatter(FormatStyle.SHORT);

    public RealmsBackupScreen(final RealmsConfigureWorldScreen lastScreen, final RealmsServer serverData, final int slotId) {
        super(TITLE);
        this.backups = Collections.emptyList();
        this.layout = new HeaderAndFooterLayout(this);
        this.noBackups = false;
        this.lastScreen = lastScreen;
        this.serverData = serverData;
        this.slotId = slotId;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(TITLE, this.font);
        this.backupList = (BackupObjectSelectionList) this.layout.addToContents(new BackupObjectSelectionList(this));
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        this.downloadButton = (Button) footer.addChild(Button.builder(DOWNLOAD_LATEST, button -> {
            downloadClicked();
        }).build());
        this.downloadButton.active = false;
        footer.addChild(Button.builder(CommonComponents.GUI_BACK, button2 -> {
            onClose();
        }).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
        fetchRealmsBackups();
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (this.noBackups && this.backupList != null) {
            Font font = this.font;
            Component component = NO_BACKUPS_LABEL;
            int width = (this.width / 2) - (this.font.width(NO_BACKUPS_LABEL) / 2);
            int y = this.backupList.getY() + (this.backupList.getHeight() / 2);
            Objects.requireNonNull(this.font);
            graphics.text(font, component, width, y - (9 / 2), -1);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
        if (this.backupList != null) {
            this.backupList.updateSize(this.width, this.layout);
        }
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.mojang.realmsclient.gui.screens.configuration.RealmsBackupScreen$1] */
    private void fetchRealmsBackups() {
        new Thread(this, "Realms-fetch-backups") { // from class: com.mojang.realmsclient.gui.screens.configuration.RealmsBackupScreen.1
            final /* synthetic */ RealmsBackupScreen this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                RealmsClient client = RealmsClient.getOrCreate();
                try {
                    List<Backup> backups = client.backupsFor(this.this$0.serverData.id).backups();
                    this.this$0.minecraft.execute(() -> {
                        this.this$0.backups = backups;
                        this.this$0.noBackups = this.this$0.backups.isEmpty();
                        if (!this.this$0.noBackups && this.this$0.downloadButton != null) {
                            this.this$0.downloadButton.active = true;
                        }
                        if (this.this$0.backupList != null) {
                            this.this$0.backupList.replaceEntries(this.this$0.backups.stream().map(x$0 -> {
                                return new Entry(this.this$0, x$0);
                            }).toList());
                        }
                    });
                } catch (RealmsServiceException e) {
                    RealmsBackupScreen.LOGGER.error("Couldn't request backups", e);
                }
            }
        }.start();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    private void downloadClicked() {
        this.minecraft.gui.setScreen(RealmsPopups.infoPopupScreen(this, Component.translatable("mco.configure.world.restore.download.question.line1"), popupScreen -> {
            this.minecraft.gui.setScreen(new RealmsLongRunningMcoTaskScreen(this.lastScreen.getNewScreen(), new DownloadTask(this.serverData.id, this.slotId, ((String) Objects.requireNonNullElse(this.serverData.name, LocalTime.ROOT_LOCALE)) + " (" + this.serverData.slots.get(Integer.valueOf(this.serverData.activeSlot)).options.getSlotName(this.serverData.activeSlot) + ")", this)));
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsBackupScreen$BackupObjectSelectionList.class */
    public class BackupObjectSelectionList extends ContainerObjectSelectionList<Entry> {
        private static final int ITEM_HEIGHT = 36;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BackupObjectSelectionList(final RealmsBackupScreen this$0) {
            super(Minecraft.getInstance(), this$0.width, this$0.layout.getContentHeight(), this$0.layout.getHeaderHeight(), 36);
            Objects.requireNonNull(this$0);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return 300;
        }
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsBackupScreen$Entry.class */
    private class Entry extends ContainerObjectSelectionList.Entry<Entry> {
        private static final int Y_PADDING = 2;
        private final Backup backup;
        private Button restoreButton;
        private Button changesButton;
        private final List<AbstractWidget> children;
        final /* synthetic */ RealmsBackupScreen this$0;

        /* JADX WARN: Type inference failed for: r1v13, types: [net.minecraft.client.gui.components.Button$Builder] */
        /* JADX WARN: Type inference failed for: r1v6, types: [net.minecraft.client.gui.components.Button$Builder] */
        public Entry(final RealmsBackupScreen this$0, final Backup backup) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.children = new ArrayList();
            this.backup = backup;
            populateChangeList(backup);
            if (!backup.changeList.isEmpty()) {
                this.changesButton = Button.builder(RealmsBackupScreen.HAS_CHANGES_TOOLTIP, button -> {
                    this$0.minecraft.gui.setScreen(new RealmsBackupInfoScreen(this$0, this.backup));
                }).width(8 + this$0.font.width(RealmsBackupScreen.HAS_CHANGES_TOOLTIP)).createNarration(this::narrationForBackupEntry).build();
                this.children.add(this.changesButton);
            }
            if (!this$0.serverData.expired) {
                this.restoreButton = Button.builder(RealmsBackupScreen.RESTORE_TOOLTIP, button2 -> {
                    restoreClicked();
                }).width(8 + this$0.font.width(RealmsBackupScreen.HAS_CHANGES_TOOLTIP)).createNarration(this::narrationForBackupEntry).build();
                this.children.add(this.restoreButton);
            }
        }

        private MutableComponent narrationForBackupEntry(final Supplier<MutableComponent> defaultNarrationSupplier) {
            return CommonComponents.joinForNarration(Component.translatable("mco.backup.narration", RealmsBackupScreen.SHORT_DATE_FORMAT.format(this.backup.lastModifiedDate())), defaultNarrationSupplier.get());
        }

        private void populateChangeList(final Backup backup) {
            int index = this.this$0.backups.indexOf(backup);
            if (index == this.this$0.backups.size() - 1) {
                return;
            }
            Backup olderBackup = this.this$0.backups.get(index + 1);
            for (String key : backup.metadata.keySet()) {
                if (!key.contains(RealmsBackupScreen.UPLOADED_KEY) && olderBackup.metadata.containsKey(key)) {
                    if (!backup.metadata.get(key).equals(olderBackup.metadata.get(key))) {
                        addToChangeList(key);
                    }
                } else {
                    addToChangeList(key);
                }
            }
        }

        private void addToChangeList(final String key) {
            if (key.contains(RealmsBackupScreen.UPLOADED_KEY)) {
                String uploadedTime = RealmsBackupScreen.SHORT_DATE_FORMAT.format(this.backup.lastModifiedDate());
                this.backup.changeList.put(key, uploadedTime);
                this.backup.uploadedVersion = true;
                return;
            }
            this.backup.changeList.put(key, this.backup.metadata.get(key));
        }

        private void restoreClicked() {
            Component age = RealmsUtil.convertToAgePresentationFromInstant(this.backup.lastModified);
            String lastModifiedDate = RealmsBackupScreen.SHORT_DATE_FORMAT.format(this.backup.lastModifiedDate());
            Component popupMessage = Component.translatable("mco.configure.world.restore.question.line1", lastModifiedDate, age);
            this.this$0.minecraft.gui.setScreen(RealmsPopups.warningPopupScreen(this.this$0, popupMessage, popupScreen -> {
                RealmsConfigureWorldScreen newScreen = this.this$0.lastScreen.getNewScreen();
                this.this$0.minecraft.gui.setScreen(new RealmsLongRunningMcoTaskScreen(newScreen, new RestoreTask(this.backup, this.this$0.serverData.id, newScreen)));
            }));
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public List<? extends GuiEventListener> children() {
            return this.children;
        }

        @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
        public List<? extends NarratableEntry> narratables() {
            return this.children;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            int middle = getContentYMiddle();
            Objects.requireNonNull(this.this$0.font);
            int firstLineYPos = (middle - 9) - 2;
            int secondLineYPos = middle + 2;
            int color = this.backup.uploadedVersion ? -8388737 : -1;
            graphics.text(this.this$0.font, Component.translatable("mco.backup.entry", RealmsUtil.convertToAgePresentationFromInstant(this.backup.lastModified)), getContentX(), firstLineYPos, color);
            graphics.text(this.this$0.font, RealmsBackupScreen.SHORT_DATE_FORMAT.format(this.backup.lastModifiedDate()), getContentX(), secondLineYPos, -11776948);
            int iconXOffet = 0;
            int iconYPos = getContentYMiddle() - 10;
            if (this.restoreButton != null) {
                iconXOffet = 0 + this.restoreButton.getWidth() + 8;
                this.restoreButton.setX(getContentRight() - iconXOffet);
                this.restoreButton.setY(iconYPos);
                this.restoreButton.extractRenderState(graphics);
            }
            if (this.changesButton != null) {
                this.changesButton.setX(getContentRight() - (iconXOffet + (this.changesButton.getWidth() + 8)));
                this.changesButton.setY(iconYPos);
                this.changesButton.extractRenderState(graphics);
            }
        }
    }
}

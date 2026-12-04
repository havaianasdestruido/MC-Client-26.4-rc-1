package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.SelectableEntry;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.ErrorScreen;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LoadingDotsText;
import net.minecraft.client.gui.screens.NoticeWithLinkScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageException;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.validation.ContentValidationException;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldSelectionList.class */
public class WorldSelectionList extends ObjectSelectionList<Entry> {
    public static final DateTimeFormatter DATE_FORMAT = Util.localizedDateFormatter(FormatStyle.SHORT);
    private static final Identifier ERROR_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("world_list/error_highlighted");
    private static final Identifier ERROR_SPRITE = Identifier.withDefaultNamespace("world_list/error");
    private static final Identifier MARKED_JOIN_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("world_list/marked_join_highlighted");
    private static final Identifier MARKED_JOIN_SPRITE = Identifier.withDefaultNamespace("world_list/marked_join");
    private static final Identifier WARNING_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("world_list/warning_highlighted");
    private static final Identifier WARNING_SPRITE = Identifier.withDefaultNamespace("world_list/warning");
    private static final Identifier JOIN_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("world_list/join_highlighted");
    private static final Identifier JOIN_SPRITE = Identifier.withDefaultNamespace("world_list/join");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component FROM_NEWER_TOOLTIP_1 = Component.translatable("selectWorld.tooltip.fromNewerVersion1").withStyle(ChatFormatting.RED);
    private static final Component FROM_NEWER_TOOLTIP_2 = Component.translatable("selectWorld.tooltip.fromNewerVersion2").withStyle(ChatFormatting.RED);
    private static final Component SNAPSHOT_TOOLTIP_1 = Component.translatable("selectWorld.tooltip.snapshot1").withStyle(ChatFormatting.GOLD);
    private static final Component SNAPSHOT_TOOLTIP_2 = Component.translatable("selectWorld.tooltip.snapshot2").withStyle(ChatFormatting.GOLD);
    private static final Component WORLD_LOCKED_TOOLTIP = Component.translatable("selectWorld.locked").withStyle(ChatFormatting.RED);
    private static final Component WORLD_REQUIRES_CONVERSION = Component.translatable("selectWorld.conversion.tooltip").withStyle(ChatFormatting.RED);
    private static final Component INCOMPATIBLE_VERSION_TOOLTIP = Component.translatable("selectWorld.incompatible.tooltip").withStyle(ChatFormatting.RED);
    private static final Component WORLD_EXPERIMENTAL = Component.translatable("selectWorld.experimental");
    private final Screen screen;
    private CompletableFuture<List<LevelSummary>> pendingLevels;
    private List<LevelSummary> currentlyDisplayedLevels;
    private final LoadingHeader loadingHeader;
    private final EntryType entryType;
    private String filter;
    private boolean hasPolled;
    private final Consumer<LevelSummary> onEntrySelect;
    private final Consumer<WorldListEntry> onEntryInteract;

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldSelectionList$EntryType.class */
    public enum EntryType {
        SINGLEPLAYER,
        UPLOAD_WORLD
    }

    private WorldSelectionList(final Screen screen, final Minecraft minecraft, final int width, final int height, final String filter, final WorldSelectionList oldList, final Consumer<LevelSummary> onEntrySelect, final Consumer<WorldListEntry> onEntryInteract, final EntryType entryType) {
        super(minecraft, width, height, 0, 36);
        this.screen = screen;
        this.loadingHeader = new LoadingHeader(minecraft);
        this.filter = filter;
        this.onEntrySelect = onEntrySelect;
        this.onEntryInteract = onEntryInteract;
        this.entryType = entryType;
        if (oldList != null) {
            this.pendingLevels = oldList.pendingLevels;
        } else {
            this.pendingLevels = loadLevels();
        }
        addEntry(this.loadingHeader);
        handleNewLevels(pollLevelsIgnoreErrors());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractSelectionList
    public void clearEntries() {
        children().forEach((v0) -> {
            v0.close();
        });
        super.clearEntries();
    }

    private List<LevelSummary> pollLevelsIgnoreErrors() {
        try {
            List<LevelSummary> completedLevels = this.pendingLevels.getNow(null);
            if (this.entryType == EntryType.UPLOAD_WORLD) {
                if (completedLevels != null && !this.hasPolled) {
                    this.hasPolled = true;
                    completedLevels = completedLevels.stream().filter((v0) -> {
                        return v0.canUpload();
                    }).toList();
                } else {
                    return null;
                }
            }
            return completedLevels;
        } catch (CancellationException | CompletionException e) {
            return null;
        }
    }

    public void reloadWorldList() {
        this.pendingLevels = loadLevels();
    }

    @Override // net.minecraft.client.gui.components.AbstractSelectionList, net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        List<LevelSummary> newLevels = pollLevelsIgnoreErrors();
        if (newLevels != this.currentlyDisplayedLevels) {
            handleNewLevels(newLevels);
        }
        super.extractWidgetRenderState(graphics);
    }

    private void handleNewLevels(final List<LevelSummary> levels) {
        if (levels == null) {
            return;
        }
        if (levels.isEmpty()) {
            switch (this.entryType.ordinal()) {
                case 0:
                    CreateWorldScreen.openFresh(this.minecraft, () -> {
                        this.minecraft.gui.setScreen(null);
                    });
                    return;
                case 1:
                    clearEntries();
                    addEntry(new NoWorldsEntry(Component.translatable("mco.upload.select.world.none"), this.screen.getFont()));
                    return;
                default:
                    return;
            }
        }
        fillLevels(this.filter, levels);
        this.currentlyDisplayedLevels = levels;
    }

    public void updateFilter(final String newFilter) {
        if (this.currentlyDisplayedLevels != null && !newFilter.equals(this.filter)) {
            fillLevels(newFilter, this.currentlyDisplayedLevels);
        }
        this.filter = newFilter;
    }

    private CompletableFuture<List<LevelSummary>> loadLevels() {
        try {
            LevelStorageSource.LevelCandidates levelCandidates = this.minecraft.getLevelSource().findLevelCandidates();
            return this.minecraft.getLevelSource().loadLevelSummaries(levelCandidates).exceptionally(throwable -> {
                this.minecraft.delayCrash(CrashReport.forThrowable(throwable, "Couldn't load level list"));
                return List.of();
            });
        } catch (LevelStorageException e) {
            LOGGER.error("Couldn't load level list", e);
            handleLevelLoadFailure(e.getMessageComponent());
            return CompletableFuture.failedFuture(e);
        }
    }

    private void fillLevels(final String filter, final List<LevelSummary> levels) {
        List<Entry> worldEntries = new ArrayList<>();
        Optional<WorldListEntry> selectedOpt = getSelectedOpt();
        clearEntries();
        WorldListEntry entryToSelect = null;
        for (LevelSummary level : levels.stream().filter(level2 -> {
            return filterAccepts(filter.toLowerCase(Locale.ROOT), level2);
        }).toList()) {
            WorldListEntry worldListEntry = new WorldListEntry(this, this, level);
            if (selectedOpt.isPresent() && selectedOpt.get().getLevelSummary().getLevelId().equals(worldListEntry.getLevelSummary().getLevelId())) {
                entryToSelect = worldListEntry;
            }
            worldEntries.add(worldListEntry);
        }
        worldEntries.forEach(x$0 -> {
            this.addEntry(x$0);
        });
        setSelected((Entry) entryToSelect);
        notifyListUpdated();
    }

    private boolean filterAccepts(final String filter, final LevelSummary level) {
        return level.getLevelName().toLowerCase(Locale.ROOT).contains(filter) || level.getLevelId().toLowerCase(Locale.ROOT).contains(filter);
    }

    private void notifyListUpdated() {
        refreshScrollAmount();
        this.screen.triggerImmediateNarration(true);
    }

    private void handleLevelLoadFailure(final Component message) {
        this.minecraft.gui.setScreen(new ErrorScreen(Component.translatable("selectWorld.unable_to_load"), message));
    }

    @Override // net.minecraft.client.gui.components.AbstractSelectionList
    public int getRowWidth() {
        return 270;
    }

    @Override // net.minecraft.client.gui.components.AbstractSelectionList
    public void setSelected(final Entry selected) {
        LevelSummary levelSummary;
        super.setSelected((WorldSelectionList) selected);
        if (this.onEntrySelect != null) {
            Consumer<LevelSummary> consumer = this.onEntrySelect;
            if (selected instanceof WorldListEntry) {
                WorldListEntry entry = (WorldListEntry) selected;
                levelSummary = entry.summary;
            } else {
                levelSummary = null;
            }
            consumer.accept(levelSummary);
        }
    }

    public Optional<WorldListEntry> getSelectedOpt() {
        Entry selected = (Entry) getSelected();
        if (selected instanceof WorldListEntry) {
            WorldListEntry worldEntry = (WorldListEntry) selected;
            return Optional.of(worldEntry);
        }
        return Optional.empty();
    }

    public void returnToScreen() {
        reloadWorldList();
        this.minecraft.gui.setScreen(this.screen);
    }

    public Screen getScreen() {
        return this.screen;
    }

    @Override // net.minecraft.client.gui.components.ObjectSelectionList, net.minecraft.client.gui.components.AbstractWidget
    public void updateWidgetNarration(final NarrationElementOutput output) {
        if (children().contains(this.loadingHeader)) {
            this.loadingHeader.updateNarration(output);
        } else {
            super.updateWidgetNarration(output);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldSelectionList$Entry.class */
    public static abstract class Entry extends ObjectSelectionList.Entry<Entry> implements AutoCloseable {
        @Override // java.lang.AutoCloseable
        public void close() {
        }

        public void reopen() {
        }

        public LevelSummary getLevelSummary() {
            return null;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldSelectionList$NoWorldsEntry.class */
    public static final class NoWorldsEntry extends Entry {
        private final StringWidget stringWidget;

        public NoWorldsEntry(final Component component, final Font font) {
            this.stringWidget = new StringWidget(component, font);
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            return this.stringWidget.getMessage();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            this.stringWidget.setPosition(getContentXMiddle() - (this.stringWidget.getWidth() / 2), getContentYMiddle() - (this.stringWidget.getHeight() / 2));
            this.stringWidget.extractRenderState(graphics);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldSelectionList$WorldListEntry.class */
    public final class WorldListEntry extends Entry implements SelectableEntry {
        private static final int ICON_SIZE = 32;
        private final WorldSelectionList list;
        private final Minecraft minecraft;
        private final Screen screen;
        private final LevelSummary summary;
        private FaviconTexture icon;
        private final StringWidget worldNameText;
        private final StringWidget idAndLastPlayedText;
        private final StringWidget infoText;
        private Path iconFile;
        final /* synthetic */ WorldSelectionList this$0;

        public WorldListEntry(final WorldSelectionList this$0, final WorldSelectionList list, final LevelSummary summary) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.list = list;
            this.minecraft = list.minecraft;
            this.screen = list.getScreen();
            this.summary = summary;
            this.icon = FaviconTexture.forWorld(this.minecraft.getTextureManager(), summary.getLevelId());
            int maxTextWidth = (list.getRowWidth() - getTextX()) - 2;
            Component worldNameComponent = Component.literal(summary.getLevelName());
            this.worldNameText = new StringWidget(worldNameComponent, this.minecraft.font);
            this.worldNameText.setMaxWidth(maxTextWidth);
            if (this.minecraft.font.width(worldNameComponent) > maxTextWidth) {
                this.worldNameText.setTooltip(Tooltip.create(worldNameComponent));
            }
            String levelIdAndDate = summary.getLevelId();
            long lastPlayed = summary.getLastPlayed();
            if (lastPlayed != -1) {
                ZonedDateTime lastPlayedTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(lastPlayed), ZoneId.systemDefault());
                levelIdAndDate = levelIdAndDate + " (" + WorldSelectionList.DATE_FORMAT.format(lastPlayedTime) + ")";
            }
            Component levelIdAndDateComponent = Component.literal(levelIdAndDate).withColor(CommonColors.GRAY);
            this.idAndLastPlayedText = new StringWidget(levelIdAndDateComponent, this.minecraft.font);
            this.idAndLastPlayedText.setMaxWidth(maxTextWidth);
            if (this.minecraft.font.width(levelIdAndDate) > maxTextWidth) {
                this.idAndLastPlayedText.setTooltip(Tooltip.create(levelIdAndDateComponent));
            }
            Component info = ComponentUtils.mergeStyles(summary.getInfo(), Style.EMPTY.withColor(CommonColors.GRAY));
            this.infoText = new StringWidget(info, this.minecraft.font);
            this.infoText.setMaxWidth(maxTextWidth);
            if (this.minecraft.font.width(info) > maxTextWidth) {
                this.infoText.setTooltip(Tooltip.create(info));
            }
            this.iconFile = validateIconFile(this.minecraft, summary.getIcon());
            loadIcon();
        }

        private static Path validateIconFile(final Minecraft minecraft, final Path iconFile) {
            if (iconFile == null) {
                return null;
            }
            try {
                BasicFileAttributes attributes = Files.readAttributes(iconFile, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                if (minecraft.directoryValidator().validateAndResolveLink(iconFile) != null) {
                    attributes = Files.readAttributes(iconFile, BasicFileAttributes.class, new LinkOption[0]);
                }
                if (!attributes.isRegularFile()) {
                    return null;
                }
                return iconFile;
            } catch (NoSuchFileException e) {
                return null;
            } catch (IOException e2) {
                WorldSelectionList.LOGGER.error("could not validate symlink", e2);
                return null;
            } catch (ContentValidationException e3) {
                WorldSelectionList.LOGGER.warn("{}", e3.getMessage());
                return null;
            }
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            Component entryNarration = Component.translatable("narrator.select.world_info", this.summary.getLevelName(), Component.translationArg(new Date(this.summary.getLastPlayed())), this.summary.getInfo());
            if (this.summary.isLocked()) {
                entryNarration = CommonComponents.joinForNarration(entryNarration, WorldSelectionList.WORLD_LOCKED_TOOLTIP);
            }
            if (this.summary.isExperimental()) {
                entryNarration = CommonComponents.joinForNarration(entryNarration, WorldSelectionList.WORLD_EXPERIMENTAL);
            }
            return Component.translatable("narrator.select", entryNarration);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            int textX = getTextX();
            this.worldNameText.setPosition(textX, getContentY() + 1);
            this.worldNameText.extractRenderState(graphics);
            StringWidget stringWidget = this.idAndLastPlayedText;
            int contentY = getContentY();
            Objects.requireNonNull(this.minecraft.font);
            stringWidget.setPosition(textX, contentY + 9 + 3);
            this.idAndLastPlayedText.extractRenderState(graphics);
            StringWidget stringWidget2 = this.infoText;
            int contentY2 = getContentY();
            Objects.requireNonNull(this.minecraft.font);
            Objects.requireNonNull(this.minecraft.font);
            stringWidget2.setPosition(textX, contentY2 + 9 + 9 + 3);
            this.infoText.extractRenderState(graphics);
            graphics.blit(GuiPipeline.TEXTURED, this.icon.textureLocation(), getContentX(), getContentY(), 0.0f, 0.0f, 32, 32, 32, 32);
            if (this.list.entryType == EntryType.SINGLEPLAYER && hovered) {
                graphics.fill(getContentX(), getContentY(), getContentX() + 32, getContentY() + 32, -1601138544);
                int relX = graphics.mouseX() - getContentX();
                int relY = graphics.mouseY() - getContentY();
                boolean isOverIcon = mouseOverIcon(relX, relY, 32);
                Identifier joinSprite = isOverIcon ? WorldSelectionList.JOIN_HIGHLIGHTED_SPRITE : WorldSelectionList.JOIN_SPRITE;
                Identifier warningSprite = isOverIcon ? WorldSelectionList.WARNING_HIGHLIGHTED_SPRITE : WorldSelectionList.WARNING_SPRITE;
                Identifier errorSprite = isOverIcon ? WorldSelectionList.ERROR_HIGHLIGHTED_SPRITE : WorldSelectionList.ERROR_SPRITE;
                Identifier joinWithErrorSprite = isOverIcon ? WorldSelectionList.MARKED_JOIN_HIGHLIGHTED_SPRITE : WorldSelectionList.MARKED_JOIN_SPRITE;
                if ((this.summary instanceof LevelSummary.SymlinkLevelSummary) || (this.summary instanceof LevelSummary.CorruptedLevelSummary)) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, errorSprite, getContentX(), getContentY(), 32, 32);
                    graphics.blitSprite(GuiPipeline.TEXTURED, joinWithErrorSprite, getContentX(), getContentY(), 32, 32);
                } else if (this.summary.isLocked()) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, errorSprite, getContentX(), getContentY(), 32, 32);
                    if (isOverIcon) {
                        graphics.setTooltipForNextFrame(this.minecraft.font.split(WorldSelectionList.WORLD_LOCKED_TOOLTIP, 175), graphics.mouseX(), graphics.mouseY());
                    }
                } else if (this.summary.requiresManualConversion()) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, errorSprite, getContentX(), getContentY(), 32, 32);
                    if (isOverIcon) {
                        graphics.setTooltipForNextFrame(this.minecraft.font.split(WorldSelectionList.WORLD_REQUIRES_CONVERSION, 175), graphics.mouseX(), graphics.mouseY());
                    }
                } else if (!this.summary.isCompatible()) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, errorSprite, getContentX(), getContentY(), 32, 32);
                    if (isOverIcon) {
                        graphics.setTooltipForNextFrame(this.minecraft.font.split(WorldSelectionList.INCOMPATIBLE_VERSION_TOOLTIP, 175), graphics.mouseX(), graphics.mouseY());
                    }
                } else if (this.summary.shouldBackup()) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, joinWithErrorSprite, getContentX(), getContentY(), 32, 32);
                    if (this.summary.isDowngrade()) {
                        graphics.blitSprite(GuiPipeline.TEXTURED, errorSprite, getContentX(), getContentY(), 32, 32);
                        if (isOverIcon) {
                            graphics.setTooltipForNextFrame((List<FormattedCharSequence>) ImmutableList.of(WorldSelectionList.FROM_NEWER_TOOLTIP_1.getVisualOrderText(), WorldSelectionList.FROM_NEWER_TOOLTIP_2.getVisualOrderText()), graphics.mouseX(), graphics.mouseY());
                        }
                    } else if (!SharedConstants.getCurrentVersion().stable()) {
                        graphics.blitSprite(GuiPipeline.TEXTURED, warningSprite, getContentX(), getContentY(), 32, 32);
                        if (isOverIcon) {
                            graphics.setTooltipForNextFrame((List<FormattedCharSequence>) ImmutableList.of(WorldSelectionList.SNAPSHOT_TOOLTIP_1.getVisualOrderText(), WorldSelectionList.SNAPSHOT_TOOLTIP_2.getVisualOrderText()), graphics.mouseX(), graphics.mouseY());
                        }
                    }
                    if (isOverIcon) {
                        this.this$0.handleCursor(graphics);
                    }
                } else {
                    graphics.blitSprite(GuiPipeline.TEXTURED, joinSprite, getContentX(), getContentY(), 32, 32);
                    if (isOverIcon) {
                        this.this$0.handleCursor(graphics);
                    }
                }
            }
        }

        private int getTextX() {
            return getContentX() + 32 + 3;
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
            if (event.isLeftMouse()) {
                if (canInteract()) {
                    int relX = ((int) event.x()) - getContentX();
                    int relY = ((int) event.y()) - getContentY();
                    if (doubleClick || (mouseOverIcon(relX, relY, 32) && this.list.entryType == EntryType.SINGLEPLAYER)) {
                        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
                        Consumer<WorldListEntry> onEntryInteract = this.list.onEntryInteract;
                        if (onEntryInteract != null) {
                            onEntryInteract.accept(this);
                            return true;
                        }
                        return true;
                    }
                    return true;
                }
                return true;
            }
            return false;
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener
        public boolean keyPressed(final KeyEvent event) {
            if (event.isSelection() && canInteract()) {
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
                Consumer<WorldListEntry> onEntryInteract = this.list.onEntryInteract;
                if (onEntryInteract != null) {
                    onEntryInteract.accept(this);
                    return true;
                }
            }
            return super.keyPressed(event);
        }

        public boolean canInteract() {
            return this.summary.primaryActionActive() || this.list.entryType == EntryType.UPLOAD_WORLD;
        }

        public void joinWorld() {
            if (!this.summary.primaryActionActive()) {
                return;
            }
            if (this.summary instanceof LevelSummary.SymlinkLevelSummary) {
                this.minecraft.gui.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(() -> {
                    this.minecraft.gui.setScreen(this.screen);
                }));
                return;
            }
            WorldOpenFlows createWorldOpenFlows = this.minecraft.createWorldOpenFlows();
            String levelId = this.summary.getLevelId();
            WorldSelectionList worldSelectionList = this.list;
            Objects.requireNonNull(worldSelectionList);
            createWorldOpenFlows.openWorld(levelId, this::returnToScreen);
        }

        public void deleteWorld() {
            this.minecraft.gui.setScreen(new ConfirmScreen(result -> {
                if (result) {
                    this.minecraft.gui.setScreen(new ProgressScreen(true));
                    doDeleteWorld();
                }
                this.list.returnToScreen();
            }, Component.translatable("selectWorld.deleteQuestion"), Component.translatable("selectWorld.deleteWarning", this.summary.getLevelName()), Component.translatable("selectWorld.deleteButton"), CommonComponents.GUI_CANCEL));
        }

        public void doDeleteWorld() {
            LevelStorageSource levelSource = this.minecraft.getLevelSource();
            String levelId = this.summary.getLevelId();
            try {
                LevelStorageSource.LevelStorageAccess access = levelSource.createAccess(levelId);
                access.deleteLevel();
                if (access != null) {
                    access.close();
                }
            } catch (IOException e) {
                SystemToast.onWorldDeleteFailure(this.minecraft, levelId);
                WorldSelectionList.LOGGER.error("Failed to delete world {}", levelId, e);
            }
        }

        public void editWorld() {
            queueLoadScreen();
            String levelId = this.summary.getLevelId();
            try {
                LevelStorageSource.LevelStorageAccess access = this.minecraft.getLevelSource().validateAndCreateAccess(levelId);
                try {
                    EditWorldScreen editScreen = EditWorldScreen.create(this.minecraft, access, result -> {
                        access.safeClose();
                        this.list.returnToScreen();
                    });
                    this.minecraft.gui.setScreen(editScreen);
                } catch (IOException | NbtException | ReportedNbtException e) {
                    access.safeClose();
                    SystemToast.onWorldAccessFailure(this.minecraft, levelId);
                    WorldSelectionList.LOGGER.error("Failed to load world data {}", levelId, e);
                    this.list.reloadWorldList();
                }
            } catch (IOException e2) {
                SystemToast.onWorldAccessFailure(this.minecraft, levelId);
                WorldSelectionList.LOGGER.error("Failed to access level {}", levelId, e2);
                this.list.reloadWorldList();
            } catch (ContentValidationException e3) {
                WorldSelectionList.LOGGER.warn("{}", e3.getMessage());
                this.minecraft.gui.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(() -> {
                    this.minecraft.gui.setScreen(this.screen);
                }));
            }
        }

        public void recreateWorld() {
            queueLoadScreen();
            try {
                LevelStorageSource.LevelStorageAccess access = this.minecraft.getLevelSource().validateAndCreateAccess(this.summary.getLevelId());
                try {
                    Pair<LevelSettings, WorldCreationContext> recreatedSettings = this.minecraft.createWorldOpenFlows().recreateWorldData(access);
                    LevelSettings levelSettings = (LevelSettings) recreatedSettings.getFirst();
                    WorldCreationContext creationContext = (WorldCreationContext) recreatedSettings.getSecond();
                    Path dataPackDir = CreateWorldScreen.createTempDataPackDirFromExistingWorld(access.getLevelPath(LevelResource.DATAPACK_DIR), this.minecraft);
                    creationContext.validate();
                    if (creationContext.options().isOldCustomizedWorld()) {
                        this.minecraft.gui.setScreen(new ConfirmScreen(result -> {
                            Screen screen;
                            Gui gui = this.minecraft.gui;
                            if (result) {
                                Minecraft minecraft = this.minecraft;
                                WorldSelectionList worldSelectionList = this.list;
                                Objects.requireNonNull(worldSelectionList);
                                screen = CreateWorldScreen.createFromExisting(minecraft, this::returnToScreen, levelSettings, creationContext, dataPackDir);
                            } else {
                                screen = this.screen;
                            }
                            gui.setScreen(screen);
                        }, Component.translatable("selectWorld.recreate.customized.title"), Component.translatable("selectWorld.recreate.customized.text"), CommonComponents.GUI_PROCEED, CommonComponents.GUI_CANCEL));
                    } else {
                        Gui gui = this.minecraft.gui;
                        Minecraft minecraft = this.minecraft;
                        WorldSelectionList worldSelectionList = this.list;
                        Objects.requireNonNull(worldSelectionList);
                        gui.setScreen(CreateWorldScreen.createFromExisting(minecraft, this::returnToScreen, levelSettings, creationContext, dataPackDir));
                    }
                    if (access != null) {
                        access.close();
                    }
                } catch (Throwable th) {
                    if (access != null) {
                        try {
                            access.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (ContentValidationException e) {
                WorldSelectionList.LOGGER.warn("{}", e.getMessage());
                this.minecraft.gui.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(() -> {
                    this.minecraft.gui.setScreen(this.screen);
                }));
            } catch (Exception e2) {
                WorldSelectionList.LOGGER.error("Unable to recreate world", e2);
                this.minecraft.gui.setScreen(new AlertScreen(() -> {
                    this.minecraft.gui.setScreen(this.screen);
                }, Component.translatable("selectWorld.recreate.error.title"), Component.translatable("selectWorld.recreate.error.text")));
            }
        }

        private void queueLoadScreen() {
            this.minecraft.setScreenAndShow(new GenericMessageScreen(Component.translatable("selectWorld.data_read")));
        }

        private void loadIcon() {
            boolean shouldHaveIcon = this.iconFile != null && Files.isRegularFile(this.iconFile, new LinkOption[0]);
            if (shouldHaveIcon) {
                try {
                    InputStream stream = Files.newInputStream(this.iconFile, new OpenOption[0]);
                    this.icon.upload(NativeImage.read(stream));
                    if (stream != null) {
                        stream.close();
                    }
                    return;
                } catch (Throwable t) {
                    WorldSelectionList.LOGGER.error("Invalid icon for world {}", this.summary.getLevelId(), t);
                    this.iconFile = null;
                    return;
                }
            }
            this.icon.clear();
        }

        @Override // net.minecraft.client.gui.screens.worldselection.WorldSelectionList.Entry, java.lang.AutoCloseable
        public void close() {
            if (!this.icon.isClosed()) {
                this.icon.close();
            }
        }

        @Override // net.minecraft.client.gui.screens.worldselection.WorldSelectionList.Entry
        public void reopen() {
            if (this.icon.isClosed()) {
                this.icon = FaviconTexture.forWorld(this.minecraft.getTextureManager(), this.summary.getLevelId());
                loadIcon();
            }
        }

        public String getLevelName() {
            return this.summary.getLevelName();
        }

        @Override // net.minecraft.client.gui.screens.worldselection.WorldSelectionList.Entry
        public LevelSummary getLevelSummary() {
            return this.summary;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldSelectionList$LoadingHeader.class */
    public static class LoadingHeader extends Entry {
        private static final Component LOADING_LABEL = Component.translatable("selectWorld.loading_list");
        private final Minecraft minecraft;

        public LoadingHeader(final Minecraft minecraft) {
            this.minecraft = minecraft;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            int labelX = (this.minecraft.gui.screen().width - this.minecraft.font.width(LOADING_LABEL)) / 2;
            int contentY = getContentY();
            int contentHeight = getContentHeight();
            Objects.requireNonNull(this.minecraft.font);
            int labelY = contentY + ((contentHeight - 9) / 2);
            graphics.text(this.minecraft.font, LOADING_LABEL, labelX, labelY, -1);
            String dots = LoadingDotsText.get(Util.getMillis());
            int dotsX = (this.minecraft.gui.screen().width - this.minecraft.font.width(dots)) / 2;
            Objects.requireNonNull(this.minecraft.font);
            int dotsY = labelY + 9;
            graphics.text(this.minecraft.font, dots, dotsX, dotsY, CommonColors.GRAY);
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            return LOADING_LABEL;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldSelectionList$Builder.class */
    public static class Builder {
        private final Minecraft minecraft;
        private final Screen screen;
        private int width;
        private int height;
        private String filter = LocalTime.ROOT_LOCALE;
        private EntryType type = EntryType.SINGLEPLAYER;
        private WorldSelectionList oldList = null;
        private Consumer<LevelSummary> onEntrySelect = null;
        private Consumer<WorldListEntry> onEntryInteract = null;

        public Builder(final Minecraft minecraft, final Screen screen) {
            this.minecraft = minecraft;
            this.screen = screen;
        }

        public Builder width(final int width) {
            this.width = width;
            return this;
        }

        public Builder height(final int height) {
            this.height = height;
            return this;
        }

        public Builder filter(final String filter) {
            this.filter = filter;
            return this;
        }

        public Builder oldList(final WorldSelectionList oldList) {
            this.oldList = oldList;
            return this;
        }

        public Builder onEntrySelect(final Consumer<LevelSummary> onEntrySelect) {
            this.onEntrySelect = onEntrySelect;
            return this;
        }

        public Builder onEntryInteract(final Consumer<WorldListEntry> onEntryInteract) {
            this.onEntryInteract = onEntryInteract;
            return this;
        }

        public Builder uploadWorld() {
            this.type = EntryType.UPLOAD_WORLD;
            return this;
        }

        public WorldSelectionList build() {
            return new WorldSelectionList(this.screen, this.minecraft, this.width, this.height, this.filter, this.oldList, this.onEntrySelect, this.onEntryInteract, this.type);
        }
    }
}

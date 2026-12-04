package net.minecraft.client.gui.screens.worldselection;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.GenericWaitingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FileUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/EditWorldScreen.class */
public class EditWorldScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component NAME_LABEL = Component.translatable("selectWorld.enterName").withStyle(ChatFormatting.GRAY);
    private static final Component RESET_ICON_BUTTON = Component.translatable("selectWorld.edit.resetIcon");
    private static final Component FOLDER_BUTTON = Component.translatable("selectWorld.edit.openFolder");
    private static final Component BACKUP_BUTTON = Component.translatable("selectWorld.edit.backup");
    private static final Component BACKUP_FOLDER_BUTTON = Component.translatable("selectWorld.edit.backupFolder");
    private static final Component OPTIMIZE_BUTTON = Component.translatable("selectWorld.edit.optimize");
    private static final Component OPTIMIZE_TITLE = Component.translatable("optimizeWorld.confirm.title");
    private static final Component OPTIMIZE_DESCRIPTION = Component.translatable("optimizeWorld.confirm.description");
    private static final Component OPTIMIZE_CONFIRMATION = Component.translatable("optimizeWorld.confirm.proceed");
    private static final Component SAVE_BUTTON = Component.translatable("selectWorld.edit.save");
    private static final int DEFAULT_WIDTH = 200;
    private static final int VERTICAL_SPACING = 4;
    private static final int HALF_WIDTH = 98;
    private final LinearLayout layout;
    private final BooleanConsumer callback;
    private final LevelStorageSource.LevelStorageAccess levelAccess;
    private final EditBox nameEdit;

    public static EditWorldScreen create(final Minecraft minecraft, final LevelStorageSource.LevelStorageAccess levelAccess, final BooleanConsumer callback) throws IOException {
        LevelSummary summary = levelAccess.fixAndGetSummary();
        return new EditWorldScreen(minecraft, levelAccess, summary.getLevelName(), callback);
    }

    /* JADX WARN: Type inference failed for: r1v16, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v20, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v26, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v34, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v38, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v42, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v46, types: [net.minecraft.client.gui.components.Button$Builder] */
    private EditWorldScreen(final Minecraft minecraft, final LevelStorageSource.LevelStorageAccess levelAccess, final String name, final BooleanConsumer callback) {
        super(Component.translatable("selectWorld.edit.title"));
        this.layout = LinearLayout.vertical().spacing(5);
        this.callback = callback;
        this.levelAccess = levelAccess;
        Font font = minecraft.font;
        this.layout.addChild(new SpacerElement(200, 20));
        this.layout.addChild(new StringWidget(NAME_LABEL, font));
        this.nameEdit = (EditBox) this.layout.addChild(new EditBox(font, 200, 20, NAME_LABEL));
        this.nameEdit.setValue(name);
        LinearLayout bottomButtonRow = LinearLayout.horizontal().spacing(4);
        Button renameButton = (Button) bottomButtonRow.addChild(Button.builder(SAVE_BUTTON, button -> {
            onRename(this.nameEdit.getValue());
        }).width(98).build());
        bottomButtonRow.addChild(Button.builder(CommonComponents.GUI_CANCEL, button2 -> {
            onClose();
        }).width(98).build());
        this.nameEdit.setResponder(newName -> {
            renameButton.active = !StringUtil.isBlank(newName);
        });
        ((Button) this.layout.addChild(Button.builder(RESET_ICON_BUTTON, button3 -> {
            levelAccess.getIconFile().ifPresent(p -> {
                FileUtils.deleteQuietly(p.toFile());
            });
            button3.active = false;
        }).width(200).build())).active = levelAccess.getIconFile().filter(x$0 -> {
            return Files.isRegularFile(x$0, new LinkOption[0]);
        }).isPresent();
        this.layout.addChild(Button.builder(FOLDER_BUTTON, button4 -> {
            Blaze3D.openPath(levelAccess.getLevelPath(LevelResource.ROOT));
        }).width(200).build());
        this.layout.addChild(Button.builder(BACKUP_BUTTON, button5 -> {
            makeBackupAndShowToast(levelAccess).thenAcceptAsync(success -> {
                this.callback.accept(!success.booleanValue());
            }, (Executor) minecraft);
        }).width(200).build());
        this.layout.addChild(Button.builder(BACKUP_FOLDER_BUTTON, button6 -> {
            LevelStorageSource levelSource = minecraft.getLevelSource();
            Path path = levelSource.getBackupPath();
            try {
                FileUtil.createDirectoriesSafe(path);
                Blaze3D.openPath(path);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).width(200).build());
        this.layout.addChild(Button.builder(OPTIMIZE_BUTTON, button7 -> {
            minecraft.gui.setScreen(new BackupConfirmScreen(() -> {
                minecraft.gui.setScreen(this);
            }, backup, eraseCache -> {
                conditionallyMakeBackupAndShowToast(backup, levelAccess).thenAcceptAsync(bool -> {
                    minecraft.gui.setScreen(OptimizeWorldScreen.create(minecraft, this.callback, minecraft.getFixerUpper(), levelAccess, eraseCache));
                }, (Executor) minecraft);
            }, OPTIMIZE_TITLE, OPTIMIZE_DESCRIPTION, OPTIMIZE_CONFIRMATION, true));
        }).width(200).build());
        this.layout.addChild(new SpacerElement(200, 20));
        this.layout.addChild(bottomButtonRow);
        this.layout.visitWidgets(x$02 -> {
            this.addRenderableWidget(x$02);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        setInitialFocus(this.nameEdit);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
        FrameLayout.centerInRectangle(this.layout, getRectangle());
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (this.nameEdit.isFocused() && event.isConfirmation()) {
            onRename(this.nameEdit.getValue());
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.callback.accept(false);
    }

    private void onRename(final String newName) {
        try {
            this.levelAccess.renameLevel(newName);
        } catch (IOException | NbtException | ReportedNbtException e) {
            LOGGER.error("Failed to access world '{}'", this.levelAccess.getLevelId(), e);
            SystemToast.onWorldAccessFailure(this.minecraft, this.levelAccess.getLevelId());
        }
        this.callback.accept(true);
    }

    public static CompletableFuture<Boolean> conditionallyMakeBackupAndShowToast(final boolean createBackup, final LevelStorageSource.LevelStorageAccess access) {
        if (createBackup) {
            return makeBackupAndShowToast(access);
        }
        return CompletableFuture.completedFuture(false);
    }

    public static CompletableFuture<Boolean> makeBackupAndShowToast(final LevelStorageSource.LevelStorageAccess access) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreenAndShow(GenericWaitingScreen.createWaitingWithoutButton(Component.translatable("selectWorld.waitingForBackup.title"), Component.translatable("selectWorld.waitingForBackup.message").withStyle(ChatFormatting.GRAY)));
        return CompletableFuture.supplyAsync(() -> {
            try {
                return Long.valueOf(access.makeWorldBackup());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, Util.backgroundExecutor()).thenApplyAsync(size -> {
            Component title = Component.translatable("selectWorld.edit.backupCreated", access.getLevelId());
            Component message = Component.translatable("selectWorld.edit.backupSize", Integer.valueOf(Mth.ceil(size.longValue() / 1048576.0d)));
            minecraft.gui.toastManager().addToast(new SystemToast(SystemToast.SystemToastId.WORLD_BACKUP, title, message));
            return true;
        }, (Executor) minecraft).exceptionallyAsync(exception -> {
            Component title = Component.translatable("selectWorld.edit.backupFailed");
            Component message = Component.literal(exception.getMessage());
            minecraft.gui.toastManager().addToast(new SystemToast(SystemToast.SystemToastId.WORLD_BACKUP, title, message));
            return false;
        }, minecraft);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 15, -1);
    }
}

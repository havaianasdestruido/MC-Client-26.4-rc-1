package com.mojang.realmsclient.gui.screens;

import com.google.common.util.concurrent.RateLimiter;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.Unit;
import com.mojang.realmsclient.client.UploadStatus;
import com.mojang.realmsclient.client.worldupload.RealmsUploadException;
import com.mojang.realmsclient.client.worldupload.RealmsWorldUpload;
import com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker;
import com.mojang.realmsclient.dto.RealmsSetting;
import com.mojang.realmsclient.dto.RealmsSlot;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.gui.screens.configuration.RealmsConfigureWorldScreen;
import com.mojang.realmsclient.util.task.LongRunningTask;
import com.mojang.realmsclient.util.task.RealmCreationTask;
import com.mojang.realmsclient.util.task.SwitchSlotTask;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.storage.LevelSummary;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsUploadScreen.class */
public class RealmsUploadScreen extends RealmsScreen implements RealmsWorldUploadStatusTracker {
    private static final int BAR_WIDTH = 200;
    private static final int BAR_TOP = 80;
    private static final int BAR_BOTTOM = 95;
    private static final int BAR_BORDER = 1;
    private static final String[] DOTS = {LocalTime.ROOT_LOCALE, ".", ". .", ". . ."};
    private static final Component VERIFYING_TEXT = Component.translatable("mco.upload.verifying");
    private static final Component PROCESSING_TEXT = Component.translatable("mco.upload.processing");
    private final RealmsResetWorldScreen lastScreen;
    private final LevelSummary selectedLevel;
    private final RealmCreationTask realmCreationTask;
    private final long realmId;
    private final int slotId;
    private final AtomicReference<RealmsWorldUpload> currentUpload;
    private final UploadStatus uploadStatus;
    private final RateLimiter narrationRateLimiter;
    private volatile Component[] errorMessage;
    private volatile Component status;
    private volatile String progress;
    private volatile boolean cancelled;
    private volatile boolean uploadFinished;
    private volatile boolean showDots;
    private volatile boolean showUploadProgress;
    private volatile boolean uploadStarted;
    private Button backButton;
    private Button cancelButton;
    private int tickCount;
    private final HeaderAndFooterLayout layout;

    public RealmsUploadScreen(final RealmCreationTask realmCreationTask, final long realmId, final int slotId, final RealmsResetWorldScreen lastScreen, final LevelSummary selectedLevel) {
        super(GameNarrator.NO_TITLE);
        this.currentUpload = new AtomicReference<>();
        this.status = Component.translatable("mco.upload.preparing");
        this.showDots = true;
        this.showUploadProgress = true;
        this.layout = new HeaderAndFooterLayout(this);
        this.realmCreationTask = realmCreationTask;
        this.realmId = realmId;
        this.slotId = slotId;
        this.lastScreen = lastScreen;
        this.selectedLevel = selectedLevel;
        this.uploadStatus = new UploadStatus();
        this.narrationRateLimiter = RateLimiter.create(0.10000000149011612d);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.backButton = (Button) this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, button -> {
            onBack();
        }).build());
        this.backButton.setVisible(false);
        this.cancelButton = (Button) this.layout.addToFooter(Button.builder(CommonComponents.GUI_CANCEL, button2 -> {
            onCancel();
        }).build());
        if (!this.uploadStarted) {
            if (this.lastScreen.slot == -1) {
                this.uploadStarted = true;
                upload();
            } else {
                List<LongRunningTask> tasks = new ArrayList<>();
                if (this.realmCreationTask != null) {
                    tasks.add(this.realmCreationTask);
                }
                tasks.add(new SwitchSlotTask(this.realmId, this.lastScreen.slot, () -> {
                    if (!this.uploadStarted) {
                        this.uploadStarted = true;
                        this.minecraft.execute(() -> {
                            this.minecraft.gui.setScreen(this);
                            upload();
                        });
                    }
                }));
                this.minecraft.gui.setScreen(new RealmsLongRunningMcoTaskScreen(this.lastScreen, (LongRunningTask[]) tasks.toArray(new LongRunningTask[0])));
            }
        }
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    private void onBack() {
        this.minecraft.gui.setScreen(new RealmsConfigureWorldScreen(new RealmsMainScreen(new TitleScreen()), this.realmId));
    }

    private void onCancel() {
        this.cancelled = true;
        RealmsWorldUpload realmsWorldUpload = this.currentUpload.get();
        if (realmsWorldUpload != null) {
            realmsWorldUpload.cancel();
        } else {
            this.minecraft.gui.setScreen(this.lastScreen);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (event.isEscape()) {
            if (this.showDots) {
                onCancel();
                return true;
            }
            onBack();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (this.showUploadProgress && !this.uploadFinished && this.uploadStatus.uploadStarted() && this.uploadStatus.uploadCompleted() && this.cancelButton != null) {
            this.status = VERIFYING_TEXT;
            this.cancelButton.active = false;
        }
        graphics.centeredText(this.font, this.status, this.width / 2, 50, -1);
        if (this.showDots) {
            graphics.text(this.font, DOTS[(this.tickCount / 10) % DOTS.length], (this.width / 2) + (this.font.width(this.status) / 2) + 5, 50, -1);
        }
        if (this.showUploadProgress && this.uploadStatus.uploadStarted() && !this.cancelled) {
            extractProgressBar(graphics);
            extractUploadSpeed(graphics);
        }
        Component[] errorMessages = this.errorMessage;
        if (errorMessages != null) {
            for (int i = 0; i < errorMessages.length; i++) {
                graphics.centeredText(this.font, errorMessages[i], this.width / 2, 110 + (12 * i), CommonColors.RED);
            }
        }
    }

    private void extractProgressBar(final GuiGraphicsExtractor graphics) {
        double percentage = this.uploadStatus.getPercentage();
        this.progress = String.format(Locale.ROOT, "%.1f", Double.valueOf(percentage * 100.0d));
        int left = (this.width - 200) / 2;
        int right = left + ((int) Math.round(200.0d * percentage));
        graphics.fill(left - 1, 79, right + 1, 96, -1);
        graphics.fill(left, 80, right, 95, CommonColors.GRAY);
        graphics.centeredText(this.font, Component.translatable("mco.upload.percent", this.progress), this.width / 2, 84, -1);
    }

    private void extractUploadSpeed(final GuiGraphicsExtractor graphics) {
        extractUploadSpeed0(graphics, this.uploadStatus.getBytesPerSecond());
    }

    private void extractUploadSpeed0(final GuiGraphicsExtractor graphics, final long bytesPerSecond) {
        String uploadProgress = this.progress;
        if (bytesPerSecond > 0 && uploadProgress != null) {
            int progressLength = this.font.width(uploadProgress);
            String stringPresentation = "(" + Unit.humanReadable(bytesPerSecond) + "/s)";
            graphics.text(this.font, stringPresentation, (this.width / 2) + (progressLength / 2) + 15, 84, -1);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        super.tick();
        this.tickCount++;
        this.uploadStatus.refreshBytesPerSecond();
        if (this.narrationRateLimiter.tryAcquire(1)) {
            Component message = createProgressNarrationMessage();
            this.minecraft.getNarrator().saySystemNow(message);
        }
    }

    private Component createProgressNarrationMessage() {
        List<Component> elements = new ArrayList<>();
        elements.add(this.status);
        if (this.progress != null) {
            elements.add(Component.translatable("mco.upload.percent", this.progress));
        }
        Component[] errorMessages = this.errorMessage;
        if (errorMessages != null) {
            elements.addAll(Arrays.asList(errorMessages));
        }
        return CommonComponents.joinLines(elements);
    }

    private void upload() {
        Path worldFolder = this.minecraft.gameDirectory.toPath().resolve("saves").resolve(this.selectedLevel.getLevelId());
        RealmsWorldOptions worldOptions = RealmsWorldOptions.createFromSettings(this.selectedLevel.getSettings(), this.selectedLevel.levelVersion().minecraftVersionName());
        RealmsSlot realmsSlot = new RealmsSlot(this.slotId, worldOptions, List.of(RealmsSetting.hardcoreSetting(this.selectedLevel.isHardcore())));
        RealmsWorldUpload newUpload = new RealmsWorldUpload(worldFolder, realmsSlot, this.minecraft.getUser(), this.realmId, this);
        if (!this.currentUpload.compareAndSet(null, newUpload)) {
            throw new IllegalStateException("Tried to start uploading but was already uploading");
        }
        newUpload.packAndUpload().handleAsync(result, exception -> {
            if (exception != null) {
                if (exception instanceof CompletionException) {
                    exception = ((CompletionException) exception).getCause();
                }
                if (exception instanceof RealmsUploadException) {
                    RealmsUploadException e = (RealmsUploadException) exception;
                    if (e.getStatusMessage() != null) {
                        this.status = e.getStatusMessage();
                    }
                    setErrorMessage(e.getErrorMessages());
                } else {
                    this.status = Component.translatable("mco.upload.failed", exception.getMessage());
                }
            } else {
                this.status = Component.translatable("mco.upload.done");
                if (this.backButton != null) {
                    this.backButton.setMessage(CommonComponents.GUI_DONE);
                }
            }
            this.uploadFinished = true;
            this.showDots = false;
            if (this.backButton != null) {
                this.backButton.setVisible(true);
            }
            if (this.cancelButton != null) {
                this.cancelButton.setVisible(false);
            }
            this.currentUpload.set(null);
            return null;
        }, (Executor) this.minecraft);
    }

    private void setErrorMessage(final Component... messages) {
        this.errorMessage = messages;
    }

    @Override // com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker
    public UploadStatus getUploadStatus() {
        return this.uploadStatus;
    }

    @Override // com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker
    public void setUploading() {
        this.minecraft.execute(() -> {
            this.showUploadProgress = true;
            this.status = Component.translatable("mco.upload.uploading", this.selectedLevel.getLevelName());
        });
    }

    @Override // com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker
    public void setCommitting() {
        setPostUploadStatus(VERIFYING_TEXT);
    }

    @Override // com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker
    public void setProcessing() {
        setPostUploadStatus(PROCESSING_TEXT);
    }

    private void setPostUploadStatus(final Component status) {
        this.minecraft.execute(() -> {
            if (!this.uploadFinished) {
                this.showUploadProgress = false;
                this.progress = null;
                this.status = status;
                if (this.cancelButton != null && !this.cancelled) {
                    this.cancelButton.active = true;
                }
            }
        });
    }
}

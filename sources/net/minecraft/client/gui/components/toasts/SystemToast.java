package net.minecraft.client.gui.components.toasts;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.ChunkPos;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/toasts/SystemToast.class */
public class SystemToast implements Toast {
    private static final Identifier BACKGROUND_SPRITE = Identifier.withDefaultNamespace("toast/system");
    private static final int MAX_LINE_SIZE = 200;
    private static final int LINE_SPACING = 12;
    private static final int MARGIN = 10;
    private static final int TEXT_X_START = 18;
    private final SystemToastId id;
    private List<FormattedCharSequence> titleLines;
    private List<FormattedCharSequence> messageLines;
    private long lastChanged;
    private boolean changed;
    private int width;
    private boolean forceHide;
    private Toast.Visibility wantedVisibility = Toast.Visibility.HIDE;

    public SystemToast(final SystemToastId id, final Component title, final Component message) {
        this.id = id;
        update(title, message);
    }

    private static List<FormattedCharSequence> nullToEmpty(final Component text) {
        return text == null ? ImmutableList.of() : splitToLength(text);
    }

    private static List<FormattedCharSequence> splitToLength(final Component text) {
        return Minecraft.getInstance().font.split(text, 200);
    }

    @Override // net.minecraft.client.gui.components.toasts.Toast
    public int width() {
        return this.width;
    }

    @Override // net.minecraft.client.gui.components.toasts.Toast
    public int height() {
        int titleHeight = (this.titleLines.size() - 1) * 12;
        int messageHeight = Math.max(this.messageLines.size(), 1) * 12;
        return 20 + titleHeight + messageHeight;
    }

    public void forceHide() {
        this.forceHide = true;
    }

    @Override // net.minecraft.client.gui.components.toasts.Toast
    public Toast.Visibility getWantedVisibility() {
        return this.wantedVisibility;
    }

    @Override // net.minecraft.client.gui.components.toasts.Toast
    public void update(final ToastManager manager, final long fullyVisibleForMs) {
        if (this.changed) {
            this.lastChanged = fullyVisibleForMs;
            this.changed = false;
        }
        double timeToDisplayUpdate = this.id.displayTime * manager.getNotificationDisplayTimeMultiplier();
        long timeSinceUpdate = fullyVisibleForMs - this.lastChanged;
        this.wantedVisibility = (this.forceHide || ((double) timeSinceUpdate) >= timeToDisplayUpdate) ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
    }

    @Override // net.minecraft.client.gui.components.toasts.Toast
    public void extractRenderState(final GuiGraphicsExtractor graphics, final Font font, final long fullyVisibleForMs) {
        graphics.blitSprite(GuiPipeline.TEXTURED, BACKGROUND_SPRITE, 0, 0, width(), height());
        if (this.messageLines.isEmpty()) {
            extractTextLines(graphics, font, this.titleLines, 12, CommonColors.YELLOW);
            return;
        }
        extractTextLines(graphics, font, this.titleLines, 7, CommonColors.YELLOW);
        extractTextLines(graphics, font, this.messageLines, 7 + (this.titleLines.size() * 12), -1);
    }

    private void extractTextLines(final GuiGraphicsExtractor graphics, final Font font, final List<FormattedCharSequence> textLines, final int yStart, final int textColor) {
        for (int i = 0; i < textLines.size(); i++) {
            graphics.text(font, textLines.get(i), 18, yStart + (i * 12), textColor, false);
        }
    }

    public void reset(final Component title, final Component message) {
        update(title, message);
        this.changed = true;
    }

    private void update(final Component title, final Component message) {
        this.titleLines = splitToLength(title);
        this.messageLines = nullToEmpty(message);
        recalculateWidth();
    }

    public void recalculateWidth() {
        Stream concat = Stream.concat(this.titleLines.stream(), this.messageLines.stream());
        Font font = Minecraft.getInstance().font;
        Objects.requireNonNull(font);
        int width = Math.max(160, concat.mapToInt(this::width).max().orElse(200));
        this.width = width + 30;
    }

    @Override // net.minecraft.client.gui.components.toasts.Toast
    public SystemToastId getToken() {
        return this.id;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/toasts/SystemToast$SystemToastId.class */
    public static class SystemToastId {
        public static final SystemToastId NARRATOR_TOGGLE = new SystemToastId();
        public static final SystemToastId WORLD_BACKUP = new SystemToastId();
        public static final SystemToastId PACK_LOAD_FAILURE = new SystemToastId();
        public static final SystemToastId WORLD_ACCESS_FAILURE = new SystemToastId();
        public static final SystemToastId PACK_COPY_FAILURE = new SystemToastId();
        public static final SystemToastId FILE_DROP_FAILURE = new SystemToastId();
        public static final SystemToastId PERIODIC_NOTIFICATION = new SystemToastId();
        public static final SystemToastId LOW_DISK_SPACE = new SystemToastId(10000);
        public static final SystemToastId CHUNK_LOAD_FAILURE = new SystemToastId();
        public static final SystemToastId CHUNK_SAVE_FAILURE = new SystemToastId();
        public static final SystemToastId UNSECURE_SERVER_WARNING = new SystemToastId(10000);
        public static final SystemToastId FRIEND_SYSTEM_NOTIFICATION = new SystemToastId();
        private final long displayTime;

        public SystemToastId(final long displayTime) {
            this.displayTime = displayTime;
        }

        public SystemToastId() {
            this(5000L);
        }
    }

    public static void add(final ToastManager toastManager, final SystemToastId id, final Component title, final Component message) {
        toastManager.addToast(new SystemToast(id, title, message));
    }

    public static void addOrUpdate(final ToastManager toastManager, final SystemToastId id, final Component title, final Component message) {
        SystemToast toast = (SystemToast) toastManager.getToast(SystemToast.class, id);
        if (toast == null) {
            add(toastManager, id, title, message);
        } else {
            toast.reset(title, message);
        }
    }

    public static void forceHide(final ToastManager toastManager, final SystemToastId id) {
        SystemToast toast = (SystemToast) toastManager.getToast(SystemToast.class, id);
        if (toast != null) {
            toast.forceHide();
        }
    }

    public static void onWorldAccessFailure(final Minecraft minecraft, final String levelId) {
        add(minecraft.gui.toastManager(), SystemToastId.WORLD_ACCESS_FAILURE, Component.translatable("selectWorld.access_failure"), Component.literal(levelId));
    }

    public static void onWorldDeleteFailure(final Minecraft minecraft, final String levelId) {
        add(minecraft.gui.toastManager(), SystemToastId.WORLD_ACCESS_FAILURE, Component.translatable("selectWorld.delete_failure"), Component.literal(levelId));
    }

    public static void onPackCopyFailure(final Minecraft minecraft, final String extraInfo) {
        add(minecraft.gui.toastManager(), SystemToastId.PACK_COPY_FAILURE, Component.translatable("pack.copyFailure"), Component.literal(extraInfo));
    }

    public static void onFileDropFailure(final Minecraft minecraft, final int count) {
        add(minecraft.gui.toastManager(), SystemToastId.FILE_DROP_FAILURE, Component.translatable("gui.fileDropFailure.title"), Component.translatable("gui.fileDropFailure.detail", Integer.valueOf(count)));
    }

    public static void onLowDiskSpace(final Minecraft minecraft) {
        addOrUpdate(minecraft.gui.toastManager(), SystemToastId.LOW_DISK_SPACE, Component.translatable("chunk.toast.lowDiskSpace"), Component.translatable("chunk.toast.lowDiskSpace.description"));
    }

    public static void onChunkLoadFailure(final Minecraft minecraft, final ChunkPos pos) {
        addOrUpdate(minecraft.gui.toastManager(), SystemToastId.CHUNK_LOAD_FAILURE, Component.translatable("chunk.toast.loadFailure", Component.translationArg(pos)).withStyle(ChatFormatting.RED), Component.translatable("chunk.toast.checkLog"));
    }

    public static void onChunkSaveFailure(final Minecraft minecraft, final ChunkPos pos) {
        addOrUpdate(minecraft.gui.toastManager(), SystemToastId.CHUNK_SAVE_FAILURE, Component.translatable("chunk.toast.saveFailure", Component.translationArg(pos)).withStyle(ChatFormatting.RED), Component.translatable("chunk.toast.checkLog"));
    }
}

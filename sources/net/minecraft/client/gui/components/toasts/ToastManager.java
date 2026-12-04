package net.minecraft.client.gui.components.toasts;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MusicToastDisplayState;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import org.apache.commons.lang3.mutable.MutableBoolean;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/toasts/ToastManager.class */
public class ToastManager implements Renderable {
    private static final int SLOT_COUNT = 5;
    private static final int ALL_SLOTS_OCCUPIED = -1;
    private final Minecraft minecraft;
    private final List<ToastInstance<?>> visibleToasts = new ArrayList();
    private final BitSet occupiedSlots = new BitSet(5);
    private final Deque<Toast> queued = new ArrayDeque();
    private final Set<Holder<SoundEvent>> playedToastSounds = new HashSet();
    private ToastInstance<NowPlayingToast> nowPlayingToast;

    public ToastManager(final Minecraft minecraft, final Options options) {
        this.minecraft = minecraft;
        initializeMusicToast(options.musicToast().get());
    }

    public void update() {
        MutableBoolean visibilityChangeSoundPlayed = new MutableBoolean(false);
        this.visibleToasts.removeIf(toast -> {
            Toast.Visibility previousVisibility = toast.visibility;
            toast.update();
            if (toast.visibility != previousVisibility && visibilityChangeSoundPlayed.isFalse()) {
                visibilityChangeSoundPlayed.setTrue();
                toast.visibility.playSound(this.minecraft.getSoundManager());
            }
            if (toast.hasFinishedRendering()) {
                this.occupiedSlots.clear(toast.firstSlotIndex, toast.firstSlotIndex + toast.occupiedSlotCount);
                return true;
            }
            return false;
        });
        if (!this.queued.isEmpty() && freeSlotCount() > 0) {
            this.queued.removeIf(toast2 -> {
                int occcupiedSlotCount = toast2.occcupiedSlotCount();
                int firstSlotIndex = findFreeSlotsIndex(occcupiedSlotCount);
                if (firstSlotIndex == -1) {
                    return false;
                }
                this.visibleToasts.add(new ToastInstance<>(this, toast2, firstSlotIndex, occcupiedSlotCount));
                this.occupiedSlots.set(firstSlotIndex, firstSlotIndex + occcupiedSlotCount);
                Holder<SoundEvent> toastSound = toast2.getSoundEvent();
                if (toastSound != null && this.playedToastSounds.add(toastSound)) {
                    this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(toastSound, 1.0f, 1.0f));
                    return true;
                }
                return true;
            });
        }
        this.playedToastSounds.clear();
        if (this.nowPlayingToast != null) {
            this.nowPlayingToast.update();
        }
    }

    @Override // net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        if (this.minecraft.gui.hud.isHidden()) {
            return;
        }
        int screenWidth = graphics.guiWidth();
        if (!this.visibleToasts.isEmpty()) {
            graphics.nextStratum();
        }
        for (ToastInstance<?> toast : this.visibleToasts) {
            toast.extractRenderState(graphics, screenWidth);
        }
        if (!this.minecraft.options.musicToast().get().renderToast() || this.nowPlayingToast == null) {
            return;
        }
        if (this.minecraft.gui.screen() == null || !(this.minecraft.gui.screen() instanceof PauseScreen)) {
            this.nowPlayingToast.extractRenderState(graphics, screenWidth);
        }
    }

    private int findFreeSlotsIndex(final int requiredCount) {
        if (freeSlotCount() >= requiredCount) {
            int consecutiveFreeSlotCount = 0;
            for (int i = 0; i < 5; i++) {
                if (this.occupiedSlots.get(i)) {
                    consecutiveFreeSlotCount = 0;
                } else {
                    consecutiveFreeSlotCount++;
                    if (consecutiveFreeSlotCount == requiredCount) {
                        return (i + 1) - consecutiveFreeSlotCount;
                    }
                }
            }
            return -1;
        }
        return -1;
    }

    private int freeSlotCount() {
        return 5 - this.occupiedSlots.cardinality();
    }

    /* JADX WARN: Type inference failed for: r0v26, types: [net.minecraft.client.gui.components.toasts.Toast] */
    /* JADX WARN: Type inference failed for: r1v4, types: [net.minecraft.client.gui.components.toasts.Toast] */
    public <T extends Toast> T getToast(final Class<? extends T> clazz, final Object token) {
        for (ToastInstance<?> instance : this.visibleToasts) {
            if (clazz.isAssignableFrom(instance.getToast().getClass()) && instance.getToast().getToken().equals(token)) {
                return (T) instance.getToast();
            }
        }
        Iterator<Toast> it = this.queued.iterator();
        while (it.hasNext()) {
            T t = (T) it.next();
            if (clazz.isAssignableFrom(t.getClass()) && t.getToken().equals(token)) {
                return t;
            }
        }
        return null;
    }

    public void clear() {
        this.occupiedSlots.clear();
        this.visibleToasts.clear();
        this.queued.clear();
    }

    public void addToast(final Toast toast) {
        this.queued.add(toast);
    }

    public void showNowPlayingToast() {
        if (this.nowPlayingToast != null) {
            this.nowPlayingToast.resetToast();
            this.nowPlayingToast.getToast().showToast(this.minecraft.options);
        }
    }

    public void hideNowPlayingToast() {
        if (this.nowPlayingToast != null) {
            this.nowPlayingToast.getToast().setWantedVisibility(Toast.Visibility.HIDE);
        }
    }

    public Minecraft getMinecraft() {
        return this.minecraft;
    }

    public double getNotificationDisplayTimeMultiplier() {
        return this.minecraft.options.notificationDisplayTime().get().doubleValue();
    }

    private void initializeMusicToast(final MusicToastDisplayState state) {
        switch (state) {
            case PAUSE:
            case PAUSE_AND_TOAST:
                this.nowPlayingToast = new ToastInstance<>(this, new NowPlayingToast(), 0, 0);
                return;
            default:
                return;
        }
    }

    public void setMusicToastDisplayState(final MusicToastDisplayState state) {
        switch (state) {
            case PAUSE:
                this.nowPlayingToast = new ToastInstance<>(this, new NowPlayingToast(), 0, 0);
                return;
            case PAUSE_AND_TOAST:
                this.nowPlayingToast = new ToastInstance<>(this, new NowPlayingToast(), 0, 0);
                if (this.minecraft.options.getFinalSoundSourceVolume(SoundSource.MUSIC) > 0.0f) {
                    this.nowPlayingToast.getToast().showToast(this.minecraft.options);
                    return;
                }
                return;
            case NEVER:
                this.nowPlayingToast = null;
                return;
            default:
                return;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/toasts/ToastManager$ToastInstance.class */
    public class ToastInstance<T extends Toast> {
        private static final long SLIDE_ANIMATION_DURATION_MS = 600;
        private final T toast;
        private final int firstSlotIndex;
        private final int occupiedSlotCount;
        private long animationStartTime;
        private long becameFullyVisibleAt;
        private Toast.Visibility visibility;
        private long fullyVisibleFor;
        private float visiblePortion;
        protected boolean hasFinishedRendering;
        final /* synthetic */ ToastManager this$0;

        private ToastInstance(final ToastManager this$0, final T toast, final int firstSlotIndex, final int occupiedSlotCount) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.toast = toast;
            this.firstSlotIndex = firstSlotIndex;
            this.occupiedSlotCount = occupiedSlotCount;
            resetToast();
        }

        public T getToast() {
            return this.toast;
        }

        public void resetToast() {
            this.animationStartTime = -1L;
            this.becameFullyVisibleAt = -1L;
            this.visibility = Toast.Visibility.HIDE;
            this.fullyVisibleFor = 0L;
            this.visiblePortion = 0.0f;
            this.hasFinishedRendering = false;
        }

        public boolean hasFinishedRendering() {
            return this.hasFinishedRendering;
        }

        private void calculateVisiblePortion(final long now) {
            float animationProgress = Math.clamp(((float) (now - this.animationStartTime)) / 600.0f, 0.0f, 1.0f);
            float animationProgress2 = animationProgress * animationProgress;
            if (this.visibility == Toast.Visibility.HIDE) {
                this.visiblePortion = 1.0f - animationProgress2;
            } else {
                this.visiblePortion = animationProgress2;
            }
        }

        public void update() {
            long now = Util.getMillis();
            if (this.animationStartTime == -1) {
                this.animationStartTime = now;
                this.visibility = Toast.Visibility.SHOW;
            }
            if (this.visibility == Toast.Visibility.SHOW && now - this.animationStartTime <= SLIDE_ANIMATION_DURATION_MS) {
                this.becameFullyVisibleAt = now;
            }
            this.fullyVisibleFor = now - this.becameFullyVisibleAt;
            calculateVisiblePortion(now);
            this.toast.update(this.this$0, this.fullyVisibleFor);
            Toast.Visibility wantedVisibility = this.toast.getWantedVisibility();
            if (wantedVisibility != this.visibility) {
                this.animationStartTime = now - ((int) ((1.0f - this.visiblePortion) * 600.0f));
                this.visibility = wantedVisibility;
            }
            boolean wasAlreadyFinishedRendering = this.hasFinishedRendering;
            this.hasFinishedRendering = this.visibility == Toast.Visibility.HIDE && now - this.animationStartTime > SLIDE_ANIMATION_DURATION_MS;
            if (this.hasFinishedRendering && !wasAlreadyFinishedRendering) {
                this.toast.onFinishedRendering();
            }
        }

        public void extractRenderState(final GuiGraphicsExtractor graphics, final int screenWidth) {
            if (this.hasFinishedRendering) {
                return;
            }
            graphics.pose().pushMatrix();
            graphics.pose().translate(this.toast.xPos(screenWidth, this.visiblePortion), this.toast.yPos(this.firstSlotIndex));
            this.toast.extractRenderState(graphics, this.this$0.minecraft.font, this.fullyVisibleFor);
            graphics.pose().popMatrix();
        }
    }
}

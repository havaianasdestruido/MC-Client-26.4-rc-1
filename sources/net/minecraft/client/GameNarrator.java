package net.minecraft.client;

import com.mojang.blaze3d.platform.MessageBox;
import com.mojang.logging.LogUtils;
import com.mojang.text2speech.Narrator;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.main.SilentInitException;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.DevUtil;
import net.minecraft.util.crypto.SigningCryptoUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/GameNarrator.class */
public class GameNarrator {
    public static final Component NO_TITLE = CommonComponents.EMPTY;
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Minecraft minecraft;
    private final Narrator narrator = Narrator.getNarrator();

    public GameNarrator(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void sayChatQueued(final Component message) {
        if (getStatus().shouldNarrateChat()) {
            narrateNotInterruptingMessage(message);
        }
    }

    public void saySystemChatQueued(final Component message) {
        if (getStatus().shouldNarrateSystemOrChat()) {
            narrateNotInterruptingMessage(message);
        }
    }

    public void saySystemQueued(final Component message) {
        if (getStatus().shouldNarrateSystem()) {
            narrateNotInterruptingMessage(message);
        }
    }

    private void narrateNotInterruptingMessage(final Component message) {
        String messageString = message.getString();
        if (!messageString.isEmpty()) {
            logNarratedMessage(messageString);
            narrateMessage(messageString, false);
        }
    }

    public void saySystemNow(final Component message) {
        saySystemNow(message.getString());
    }

    public void saySystemNow(final String message) {
        if (getStatus().shouldNarrateSystem() && !message.isEmpty()) {
            logNarratedMessage(message);
            if (this.narrator.active()) {
                this.narrator.clear();
                narrateMessage(message, true);
            }
        }
    }

    private void narrateMessage(final String message, final boolean interrupt) {
        this.narrator.say(message, interrupt, this.minecraft.options.getFinalSoundSourceVolume(SoundSource.VOICE));
    }

    private NarratorStatus getStatus() {
        return this.minecraft.options.narrator().get();
    }

    private void logNarratedMessage(final String message) {
        if (DevUtil.IS_RUNNING_IN_IDE) {
            LOGGER.debug("Narrating: {}", message.replaceAll(SigningCryptoUtils.MIME_LINE_SEPARATOR, "\\\\n"));
        }
    }

    public void updateNarratorStatus(final NarratorStatus status) {
        clear();
        narrateMessage(Component.translatable("options.narrator").append(" : ").append(status.getName()).getString(), true);
        ToastManager toastManager = Minecraft.getInstance().gui.toastManager();
        if (this.narrator.active()) {
            if (status == NarratorStatus.OFF) {
                SystemToast.addOrUpdate(toastManager, SystemToast.SystemToastId.NARRATOR_TOGGLE, Component.translatable("narrator.toast.disabled"), null);
                return;
            } else {
                SystemToast.addOrUpdate(toastManager, SystemToast.SystemToastId.NARRATOR_TOGGLE, Component.translatable("narrator.toast.enabled"), status.getName());
                return;
            }
        }
        SystemToast.addOrUpdate(toastManager, SystemToast.SystemToastId.NARRATOR_TOGGLE, Component.translatable("narrator.toast.disabled"), Component.translatable("options.narrator.notavailable"));
    }

    public boolean isActive() {
        return this.narrator.active();
    }

    public void clear() {
        if (getStatus() == NarratorStatus.OFF || !this.narrator.active()) {
            return;
        }
        this.narrator.clear();
    }

    public void destroy() {
        this.narrator.destroy();
    }

    public void checkStatus(final boolean requiredActive) {
        if (requiredActive && !isActive() && !MessageBox.errorWithContinue("Failed to initialize text-to-speech library. Do you want to continue?\nIf this problem persists, please report it at bugs.mojang.com")) {
            throw new NarratorInitException("Narrator library is not active");
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/GameNarrator$NarratorInitException.class */
    public static class NarratorInitException extends SilentInitException {
        public NarratorInitException(final String message) {
            super(message);
        }
    }
}

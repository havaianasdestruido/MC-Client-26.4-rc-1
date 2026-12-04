package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/task/LongRunningTask.class */
public abstract class LongRunningTask implements Runnable {
    protected static final int NUMBER_OF_RETRIES = 25;
    private static final Logger LOGGER = LogUtils.getLogger();
    private boolean aborted = false;

    public abstract Component getTitle();

    /* JADX INFO: Access modifiers changed from: protected */
    public static void pause(final long seconds) {
        try {
            Thread.sleep(seconds * 1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.error(LocalTime.ROOT_LOCALE, e);
        }
    }

    public static void setScreen(final Screen screen) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            minecraft.gui.setScreen(screen);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void error(final Component errorMessage) {
        abortTask();
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            minecraft.gui.setScreen(new RealmsGenericErrorScreen(errorMessage, new RealmsMainScreen(new TitleScreen())));
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void error(final Exception ex) {
        if (ex instanceof RealmsServiceException) {
            RealmsServiceException rsx = (RealmsServiceException) ex;
            error(rsx.realmsError.errorMessage());
            return;
        }
        error(Component.literal(ex.getMessage()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void error(final RealmsServiceException ex) {
        error(ex.realmsError.errorMessage());
    }

    public boolean aborted() {
        return this.aborted;
    }

    public void tick() {
    }

    public void init() {
    }

    public void abortTask() {
        this.aborted = true;
    }
}

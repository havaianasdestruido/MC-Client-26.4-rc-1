package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.exception.RetryCallException;
import com.mojang.realmsclient.gui.screens.RealmsDownloadLatestWorldScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/task/DownloadTask.class */
public class DownloadTask extends LongRunningTask {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component TITLE = Component.translatable("mco.download.preparing");
    private final long realmId;
    private final int slot;
    private final Screen lastScreen;
    private final String downloadName;

    public DownloadTask(final long realmId, final int slot, final String downloadName, final Screen lastScreen) {
        this.realmId = realmId;
        this.slot = slot;
        this.lastScreen = lastScreen;
        this.downloadName = downloadName;
    }

    @Override // java.lang.Runnable
    public void run() {
        RealmsClient client = RealmsClient.getOrCreate();
        for (int i = 0; i < 25; i++) {
            try {
                if (aborted()) {
                    return;
                }
                WorldDownload worldDownload = client.requestDownloadInfo(this.realmId, this.slot);
                pause(1L);
                if (aborted()) {
                    return;
                }
                setScreen(new RealmsDownloadLatestWorldScreen(this.lastScreen, worldDownload, this.downloadName, result -> {
                }));
                return;
            } catch (RetryCallException e) {
                if (aborted()) {
                    return;
                }
                pause(e.delaySeconds);
            } catch (RealmsServiceException e2) {
                if (aborted()) {
                    return;
                }
                LOGGER.error("Couldn't download world data", e2);
                setScreen(new RealmsGenericErrorScreen(e2, this.lastScreen));
                return;
            } catch (Exception e3) {
                if (aborted()) {
                    return;
                }
                LOGGER.error("Couldn't download world data", e3);
                error(e3);
                return;
            }
        }
    }

    @Override // com.mojang.realmsclient.util.task.LongRunningTask
    public Component getTitle() {
        return TITLE;
    }
}

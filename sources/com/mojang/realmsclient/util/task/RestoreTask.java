package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.Backup;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.exception.RetryCallException;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.configuration.RealmsConfigureWorldScreen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/task/RestoreTask.class */
public class RestoreTask extends LongRunningTask {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component TITLE = Component.translatable("mco.backup.restoring");
    private final Backup backup;
    private final long realmId;
    private final RealmsConfigureWorldScreen lastScreen;

    public RestoreTask(final Backup backup, final long realmId, final RealmsConfigureWorldScreen lastScreen) {
        this.backup = backup;
        this.realmId = realmId;
        this.lastScreen = lastScreen;
    }

    @Override // java.lang.Runnable
    public void run() {
        RealmsClient client = RealmsClient.getOrCreate();
        for (int i = 0; i < 25; i++) {
            try {
                if (aborted()) {
                    return;
                }
                client.restoreWorld(this.realmId, this.backup.backupId);
                pause(1L);
                if (aborted()) {
                    return;
                }
                setScreen(this.lastScreen);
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
                LOGGER.error("Couldn't restore backup", e2);
                setScreen(new RealmsGenericErrorScreen(e2, this.lastScreen));
                return;
            } catch (Exception e3) {
                if (aborted()) {
                    return;
                }
                LOGGER.error("Couldn't restore backup", e3);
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

package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RetryCallException;
import com.mojang.realmsclient.gui.screens.configuration.RealmsConfigureWorldScreen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/task/CloseServerTask.class */
public class CloseServerTask extends LongRunningTask {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component TITLE = Component.translatable("mco.configure.world.closing");
    private final RealmsServer serverData;
    private final RealmsConfigureWorldScreen configureScreen;

    public CloseServerTask(final RealmsServer realmsServer, final RealmsConfigureWorldScreen configureWorldScreen) {
        this.serverData = realmsServer;
        this.configureScreen = configureWorldScreen;
    }

    @Override // java.lang.Runnable
    public void run() {
        boolean closeResult;
        RealmsClient client = RealmsClient.getOrCreate();
        for (int i = 0; i < 25 && !aborted(); i++) {
            try {
                closeResult = client.close(this.serverData.id).booleanValue();
            } catch (RetryCallException e) {
                if (aborted()) {
                    return;
                }
                pause(e.delaySeconds);
            } catch (Exception e2) {
                if (aborted()) {
                    return;
                }
                LOGGER.error("Failed to close server", e2);
                error(e2);
            }
            if (!closeResult) {
                continue;
            } else {
                this.configureScreen.stateChanged();
                this.serverData.state = RealmsServer.State.CLOSED;
                setScreen(this.configureScreen);
                return;
            }
        }
    }

    @Override // com.mojang.realmsclient.util.task.LongRunningTask
    public Component getTitle() {
        return TITLE;
    }
}

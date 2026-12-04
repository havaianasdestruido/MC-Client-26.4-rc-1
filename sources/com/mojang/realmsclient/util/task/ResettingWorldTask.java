package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.exception.RetryCallException;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/task/ResettingWorldTask.class */
public abstract class ResettingWorldTask extends LongRunningTask {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final long serverId;
    private final Component title;
    private final Runnable callback;

    protected abstract void sendResetRequest(final RealmsClient client, final long serverId) throws RealmsServiceException;

    public ResettingWorldTask(final long serverId, final Component title, final Runnable callback) {
        this.serverId = serverId;
        this.title = title;
        this.callback = callback;
    }

    @Override // java.lang.Runnable
    public void run() {
        RealmsClient client = RealmsClient.getOrCreate();
        for (int i = 0; i < 25; i++) {
            try {
                if (aborted()) {
                    return;
                }
                sendResetRequest(client, this.serverId);
                if (aborted()) {
                    return;
                }
                this.callback.run();
                return;
            } catch (RetryCallException e) {
                if (aborted()) {
                    return;
                }
                pause(e.delaySeconds);
            } catch (Exception e2) {
                if (aborted()) {
                    return;
                }
                LOGGER.error("Couldn't reset world");
                error(e2);
                return;
            }
        }
    }

    @Override // com.mojang.realmsclient.util.task.LongRunningTask
    public Component getTitle() {
        return this.title;
    }
}

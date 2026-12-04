package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RetryCallException;
import com.mojang.realmsclient.gui.screens.configuration.RealmsConfigureWorldScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/task/OpenServerTask.class */
public class OpenServerTask extends LongRunningTask {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component TITLE = Component.translatable("mco.configure.world.opening");
    private final RealmsServer serverData;
    private final Screen returnScreen;
    private final boolean join;
    private final Minecraft minecraft;

    public OpenServerTask(final RealmsServer realmsServer, final Screen returnScreen, final boolean join, final Minecraft minecraft) {
        this.serverData = realmsServer;
        this.returnScreen = returnScreen;
        this.join = join;
        this.minecraft = minecraft;
    }

    @Override // java.lang.Runnable
    public void run() {
        boolean openResult;
        RealmsClient client = RealmsClient.getOrCreate();
        for (int i = 0; i < 25 && !aborted(); i++) {
            try {
                openResult = client.open(this.serverData.id).booleanValue();
            } catch (RetryCallException e) {
                if (aborted()) {
                    return;
                }
                pause(e.delaySeconds);
            } catch (Exception e2) {
                if (aborted()) {
                    return;
                }
                LOGGER.error("Failed to open server", e2);
                error(e2);
            }
            if (!openResult) {
                continue;
            } else {
                this.minecraft.execute(() -> {
                    Screen patt0$temp = this.returnScreen;
                    if (patt0$temp instanceof RealmsConfigureWorldScreen) {
                        RealmsConfigureWorldScreen screen = (RealmsConfigureWorldScreen) patt0$temp;
                        screen.stateChanged();
                    }
                    this.serverData.state = RealmsServer.State.OPEN;
                    if (this.join) {
                        RealmsMainScreen.play(this.serverData, this.returnScreen);
                    } else {
                        this.minecraft.gui.setScreen(this.returnScreen);
                    }
                });
                return;
            }
        }
    }

    @Override // com.mojang.realmsclient.util.task.LongRunningTask
    public Component getTitle() {
        return TITLE;
    }
}

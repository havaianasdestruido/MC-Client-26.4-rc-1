package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.exception.RetryCallException;
import com.mojang.realmsclient.gui.screens.configuration.RealmsConfigureWorldScreen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/task/SwitchMinigameTask.class */
public class SwitchMinigameTask extends LongRunningTask {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component TITLE = Component.translatable("mco.minigame.world.starting.screen.title");
    private final long realmId;
    private final WorldTemplate worldTemplate;
    private final RealmsConfigureWorldScreen nextScreen;

    public SwitchMinigameTask(final long realmId, final WorldTemplate worldTemplate, final RealmsConfigureWorldScreen nextScreen) {
        this.realmId = realmId;
        this.worldTemplate = worldTemplate;
        this.nextScreen = nextScreen;
    }

    @Override // java.lang.Runnable
    public void run() {
        RealmsClient client = RealmsClient.getOrCreate();
        for (int i = 0; i < 25; i++) {
            try {
            } catch (RetryCallException e) {
                if (aborted()) {
                    return;
                }
                pause(e.delaySeconds);
            } catch (Exception e2) {
                if (aborted()) {
                    return;
                }
                LOGGER.error("Couldn't start mini game!");
                error(e2);
            }
            if (aborted()) {
                return;
            }
            if (!client.putIntoMinigameMode(this.realmId, this.worldTemplate.id()).booleanValue()) {
                continue;
            } else {
                setScreen(this.nextScreen);
                return;
            }
        }
    }

    @Override // com.mojang.realmsclient.util.task.LongRunningTask
    public Component getTitle() {
        return TITLE;
    }
}

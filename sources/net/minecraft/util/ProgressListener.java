package net.minecraft.util;

import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/util/ProgressListener.class */
public interface ProgressListener {
    void progressStartNoAbort(Component string);

    void progressStart(Component string);

    void progressStage(Component string);

    void progressStagePercentage(int i);

    void stop();
}

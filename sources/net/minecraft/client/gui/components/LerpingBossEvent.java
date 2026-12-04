package net.minecraft.client.gui.components;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.BossEvent;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/LerpingBossEvent.class */
public class LerpingBossEvent extends BossEvent {
    private static final long LERP_MILLISECONDS = 100;
    protected float targetPercent;
    protected long setTime;

    public LerpingBossEvent(final UUID id, final Component name, final float progress, final BossEvent.BossBarColor color, final BossEvent.BossBarOverlay overlay, final boolean darkenScreen, final boolean playMusic, final boolean createWorldFog) {
        super(id, name, color, overlay);
        this.targetPercent = progress;
        this.progress = progress;
        this.setTime = Util.getMillis();
        setDarkenScreen(darkenScreen);
        setPlayBossMusic(playMusic);
        setCreateWorldFog(createWorldFog);
    }

    @Override // net.minecraft.world.BossEvent
    public void setProgress(final float progress) {
        this.progress = getProgress();
        this.targetPercent = progress;
        this.setTime = Util.getMillis();
    }

    @Override // net.minecraft.world.BossEvent
    public float getProgress() {
        long timeSinceSet = Util.getMillis() - this.setTime;
        float lerpPercent = Math.clamp(((float) timeSinceSet) / 100.0f, 0.0f, 1.0f);
        return Mth.lerp(lerpPercent, this.progress, this.targetPercent);
    }
}

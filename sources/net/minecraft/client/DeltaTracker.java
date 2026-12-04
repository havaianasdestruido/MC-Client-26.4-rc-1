package net.minecraft.client;

import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;

/* loaded from: client (1).jar:net/minecraft/client/DeltaTracker.class */
public interface DeltaTracker {
    public static final DeltaTracker ZERO = new DefaultValue(0.0f);
    public static final DeltaTracker ONE = new DefaultValue(1.0f);

    float getGameTimeDeltaTicks();

    float getGameTimeDeltaPartialTick(boolean ignoreFrozenGame);

    float getRealtimeDeltaTicks();

    /* loaded from: client (1).jar:net/minecraft/client/DeltaTracker$Timer.class */
    public static class Timer implements DeltaTracker {
        private float deltaTicks;
        private float deltaTickResidual;
        private float realtimeDeltaTicks;
        private float pausedDeltaTickResidual;
        private long lastMs;
        private long lastUiMs;
        private final float msPerTick;
        private final FloatUnaryOperator targetMsptProvider;
        private boolean paused;
        private boolean frozen;

        public Timer(final float ticksPerSecond, final long currentMs, final FloatUnaryOperator targetMsptProvider) {
            this.msPerTick = 1000.0f / ticksPerSecond;
            this.lastMs = currentMs;
            this.lastUiMs = currentMs;
            this.targetMsptProvider = targetMsptProvider;
        }

        public int advanceGameTime(final long currentMs) {
            this.deltaTicks = ((float) (currentMs - this.lastMs)) / this.targetMsptProvider.apply(this.msPerTick);
            this.lastMs = currentMs;
            this.deltaTickResidual += this.deltaTicks;
            int ticks = (int) this.deltaTickResidual;
            this.deltaTickResidual -= ticks;
            return ticks;
        }

        public void advanceRealTime(final long currentMs) {
            this.realtimeDeltaTicks = ((float) (currentMs - this.lastUiMs)) / this.msPerTick;
            this.lastUiMs = currentMs;
        }

        public void updatePauseState(final boolean pauseState) {
            if (pauseState) {
                pause();
            } else {
                unPause();
            }
        }

        private void pause() {
            if (!this.paused) {
                this.pausedDeltaTickResidual = this.deltaTickResidual;
            }
            this.paused = true;
        }

        private void unPause() {
            if (this.paused) {
                this.deltaTickResidual = this.pausedDeltaTickResidual;
            }
            this.paused = false;
        }

        public void updateFrozenState(final boolean frozen) {
            this.frozen = frozen;
        }

        @Override // net.minecraft.client.DeltaTracker
        public float getGameTimeDeltaTicks() {
            return this.deltaTicks;
        }

        @Override // net.minecraft.client.DeltaTracker
        public float getGameTimeDeltaPartialTick(final boolean ignoreFrozenGame) {
            if (ignoreFrozenGame || !this.frozen) {
                return this.paused ? this.pausedDeltaTickResidual : this.deltaTickResidual;
            }
            return 1.0f;
        }

        @Override // net.minecraft.client.DeltaTracker
        public float getRealtimeDeltaTicks() {
            if (this.realtimeDeltaTicks > 7.0f) {
                return 0.5f;
            }
            return this.realtimeDeltaTicks;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/DeltaTracker$DefaultValue.class */
    public static class DefaultValue implements DeltaTracker {
        private final float value;

        private DefaultValue(final float value) {
            this.value = value;
        }

        @Override // net.minecraft.client.DeltaTracker
        public float getGameTimeDeltaTicks() {
            return this.value;
        }

        @Override // net.minecraft.client.DeltaTracker
        public float getGameTimeDeltaPartialTick(final boolean ignored) {
            return this.value;
        }

        @Override // net.minecraft.client.DeltaTracker
        public float getRealtimeDeltaTicks() {
            return this.value;
        }
    }
}

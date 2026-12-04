package com.mojang.realmsclient.gui.task;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/task/RepeatedDelayStrategy.class */
public interface RepeatedDelayStrategy {
    public static final RepeatedDelayStrategy CONSTANT = new RepeatedDelayStrategy() { // from class: com.mojang.realmsclient.gui.task.RepeatedDelayStrategy.1
        @Override // com.mojang.realmsclient.gui.task.RepeatedDelayStrategy
        public long delayCyclesAfterSuccess() {
            return 1L;
        }

        @Override // com.mojang.realmsclient.gui.task.RepeatedDelayStrategy
        public long delayCyclesAfterFailure() {
            return 1L;
        }
    };

    long delayCyclesAfterSuccess();

    long delayCyclesAfterFailure();

    static RepeatedDelayStrategy exponentialBackoff(final int maxBackoff) {
        return new RepeatedDelayStrategy() { // from class: com.mojang.realmsclient.gui.task.RepeatedDelayStrategy.2
            private static final Logger LOGGER = LogUtils.getLogger();
            private int failureCount;

            @Override // com.mojang.realmsclient.gui.task.RepeatedDelayStrategy
            public long delayCyclesAfterSuccess() {
                this.failureCount = 0;
                return 1L;
            }

            @Override // com.mojang.realmsclient.gui.task.RepeatedDelayStrategy
            public long delayCyclesAfterFailure() {
                this.failureCount++;
                long expandedDelay = Math.min(1 << this.failureCount, maxBackoff);
                LOGGER.debug("Skipping for {} extra cycles", Long.valueOf(expandedDelay));
                return expandedDelay;
            }
        };
    }
}

package net.minecraft.gametest.framework;

import com.mojang.logging.LogUtils;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/LogTestReporter.class */
public class LogTestReporter implements TestReporter {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override // net.minecraft.gametest.framework.TestReporter
    public void onTestFailed(final GameTestInfo testInfo) {
        String testPosition = testInfo.getTestBlockPos().toShortString();
        if (testInfo.isRequired()) {
            LOGGER.error("{} failed at {}! {}", new Object[]{testInfo.id(), testPosition, Util.describeError(testInfo.getError())});
        } else {
            LOGGER.warn("(optional) {} failed at {}. {}", new Object[]{testInfo.id(), testPosition, Util.describeError(testInfo.getError())});
        }
    }

    @Override // net.minecraft.gametest.framework.TestReporter
    public void onTestSuccess(final GameTestInfo testInfo) {
    }
}

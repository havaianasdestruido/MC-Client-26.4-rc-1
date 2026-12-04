package net.minecraft.gametest.framework;

import com.google.common.base.MoreObjects;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import org.apache.commons.lang3.exception.ExceptionUtils;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/ReportGameListener.class */
public class ReportGameListener implements GameTestListener {
    private int attempts = 0;
    private int successes = 0;

    @Override // net.minecraft.gametest.framework.GameTestListener
    public void testStructureLoaded(final GameTestInfo testInfo) {
        this.attempts++;
    }

    private void handleRetry(final GameTestInfo testInfo, final GameTestRunner runner, final boolean passed) {
        RetryOptions retryOptions = testInfo.retryOptions();
        String reportAs = String.format(Locale.ROOT, "[Run: %4d, Ok: %4d, Fail: %4d", Integer.valueOf(this.attempts), Integer.valueOf(this.successes), Integer.valueOf(this.attempts - this.successes));
        if (!retryOptions.unlimitedTries()) {
            reportAs = reportAs + String.format(Locale.ROOT, ", Left: %4d", Integer.valueOf(retryOptions.numberOfTries() - this.attempts));
        }
        String reportAs2 = reportAs + "]";
        String namePart = String.valueOf(testInfo.id()) + " " + (passed ? "passed" : "failed") + "! " + testInfo.getRunTime() + "ms";
        String text = String.format(Locale.ROOT, "%-53s%s", reportAs2, namePart);
        if (passed) {
            reportPassed(testInfo, text);
        } else {
            say(testInfo.getLevel(), ChatFormatting.RED, text);
        }
        if (retryOptions.hasTriesLeft(this.attempts, this.successes)) {
            runner.rerunTest(testInfo);
        }
    }

    @Override // net.minecraft.gametest.framework.GameTestListener
    public void testPassed(final GameTestInfo testInfo, final GameTestRunner runner) {
        this.successes++;
        if (testInfo.retryOptions().hasRetries()) {
            handleRetry(testInfo, runner, true);
        } else if (!testInfo.isFlaky()) {
            String valueOf = String.valueOf(testInfo.id());
            long runTime = testInfo.getRunTime();
            testInfo.getTick();
            reportPassed(testInfo, valueOf + " passed! (" + runTime + "ms / " + testInfo + "gameticks)");
        } else if (this.successes >= testInfo.requiredSuccesses()) {
            reportPassed(testInfo, String.valueOf(testInfo) + " passed " + this.successes + " times of " + this.attempts + " attempts.");
        } else {
            say(testInfo.getLevel(), ChatFormatting.GREEN, "Flaky test " + String.valueOf(testInfo) + " succeeded, attempt: " + this.attempts + " successes: " + this.successes);
            runner.rerunTest(testInfo);
        }
    }

    @Override // net.minecraft.gametest.framework.GameTestListener
    public void testFailed(final GameTestInfo testInfo, final GameTestRunner runner) {
        if (!testInfo.isFlaky()) {
            reportFailure(testInfo, testInfo.getError());
            if (testInfo.retryOptions().hasRetries()) {
                handleRetry(testInfo, runner, false);
                return;
            }
            return;
        }
        GameTestInstance testFunction = testInfo.getTest();
        String text = "Flaky test " + String.valueOf(testInfo) + " failed, attempt: " + this.attempts + "/" + testFunction.maxAttempts();
        if (testFunction.requiredSuccesses() > 1) {
            text = text + ", successes: " + this.successes + " (" + testFunction.requiredSuccesses() + " required)";
        }
        say(testInfo.getLevel(), ChatFormatting.YELLOW, text);
        if ((testInfo.maxAttempts() - this.attempts) + this.successes >= testInfo.requiredSuccesses()) {
            runner.rerunTest(testInfo);
        } else {
            reportFailure(testInfo, new ExhaustedAttemptsException(this.attempts, this.successes, testInfo));
        }
    }

    @Override // net.minecraft.gametest.framework.GameTestListener
    public void testAddedForRerun(final GameTestInfo original, final GameTestInfo copy, final GameTestRunner runner) {
        copy.addListener(this);
    }

    public static void reportPassed(final GameTestInfo testInfo, final String text) {
        getTestInstanceBlockEntity(testInfo).ifPresent(blockEntity -> {
            blockEntity.setSuccess();
        });
        visualizePassedTest(testInfo, text);
    }

    private static void visualizePassedTest(final GameTestInfo testInfo, final String text) {
        say(testInfo.getLevel(), ChatFormatting.GREEN, text);
        GlobalTestReporter.onTestSuccess(testInfo);
    }

    protected static void reportFailure(final GameTestInfo testInfo, final Throwable error) {
        Component description;
        if (error instanceof GameTestAssertException) {
            GameTestAssertException testException = (GameTestAssertException) error;
            description = testException.getDescription();
        } else {
            description = Component.literal(Util.describeError(error));
        }
        Component component = description;
        getTestInstanceBlockEntity(testInfo).ifPresent(blockEntity -> {
            blockEntity.setErrorMessage(component);
        });
        visualizeFailedTest(testInfo, error);
    }

    protected static void visualizeFailedTest(final GameTestInfo testInfo, final Throwable error) {
        String errorMessage = error.getMessage() + (error.getCause() == null ? LocalTime.ROOT_LOCALE : " cause: " + Util.describeError(error.getCause()));
        String failureMessage = (testInfo.isRequired() ? LocalTime.ROOT_LOCALE : "(optional) ") + String.valueOf(testInfo.id()) + " failed! " + errorMessage;
        say(testInfo.getLevel(), testInfo.isRequired() ? ChatFormatting.RED : ChatFormatting.YELLOW, failureMessage);
        Throwable rootCause = (Throwable) MoreObjects.firstNonNull(ExceptionUtils.getRootCause(error), error);
        if (rootCause instanceof GameTestAssertPosException) {
            GameTestAssertPosException assertError = (GameTestAssertPosException) rootCause;
            testInfo.getTestInstanceBlockEntity().markError(assertError.getAbsolutePos(), assertError.getMessageToShowAtBlock());
        }
        GlobalTestReporter.onTestFailed(testInfo);
    }

    private static Optional<TestInstanceBlockEntity> getTestInstanceBlockEntity(final GameTestInfo testInfo) {
        ServerLevel level = testInfo.getLevel();
        Optional<BlockPos> testPos = Optional.ofNullable(testInfo.getTestBlockPos());
        Optional<TestInstanceBlockEntity> test = testPos.flatMap(pos -> {
            return level.getBlockEntity(pos, BlockEntityTypes.TEST_INSTANCE_BLOCK);
        });
        return test;
    }

    protected static void say(final ServerLevel level, final ChatFormatting format, final String text) {
        level.getServer().getPlayerList().getPlayers().forEach(player -> {
            player.sendSystemMessage(Component.literal(text).withStyle(format));
        });
    }
}

package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.util.crypto.SigningCryptoUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/ThreadingDetector.class */
public class ThreadingDetector {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final String name;
    private final Semaphore lock = new Semaphore(1);
    private final Lock stackTraceLock = new ReentrantLock();
    private volatile Thread threadThatFailedToAcquire;
    private volatile ReportedException fullException;

    public ThreadingDetector(final String name) {
        this.name = name;
    }

    public void checkAndLock() {
        boolean released = false;
        try {
            this.stackTraceLock.lock();
            if (!this.lock.tryAcquire()) {
                this.threadThatFailedToAcquire = Thread.currentThread();
                released = true;
                this.stackTraceLock.unlock();
                try {
                    this.lock.acquire();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                throw this.fullException;
            } else if (0 == 0) {
                this.stackTraceLock.unlock();
            }
        } catch (Throwable th) {
            if (!released) {
                this.stackTraceLock.unlock();
            }
            throw th;
        }
    }

    public void checkAndUnlock() {
        try {
            this.stackTraceLock.lock();
            Thread threadThatFailedToAcquire = this.threadThatFailedToAcquire;
            if (threadThatFailedToAcquire != null) {
                ReportedException fullException = makeThreadingException(this.name, threadThatFailedToAcquire);
                this.fullException = fullException;
                this.lock.release();
                throw fullException;
            }
            this.lock.release();
        } finally {
            this.stackTraceLock.unlock();
        }
    }

    public static ReportedException makeThreadingException(final String name, final Thread threadThatFailedToAcquire) {
        String threads = (String) Stream.of((Object[]) new Thread[]{Thread.currentThread(), threadThatFailedToAcquire}).filter((v0) -> {
            return Objects.nonNull(v0);
        }).map(ThreadingDetector::stackTrace).collect(Collectors.joining(SigningCryptoUtils.MIME_LINE_SEPARATOR));
        String error = "Accessing " + name + " from multiple threads";
        CrashReport report = new CrashReport(error, new IllegalStateException(error));
        CrashReportCategory category = report.addCategory("Thread dumps");
        category.setDetail("Thread dumps", threads);
        LOGGER.error("Thread dumps: \n{}", threads);
        return new ReportedException(report);
    }

    private static String stackTrace(final Thread thread) {
        return thread.getName() + ": \n\tat " + ((String) Arrays.stream(thread.getStackTrace()).map((v0) -> {
            return v0.toString();
        }).collect(Collectors.joining("\n\tat ")));
    }
}

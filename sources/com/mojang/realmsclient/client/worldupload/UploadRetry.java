package com.mojang.realmsclient.client.worldupload;

import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.Util;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/UploadRetry.class */
public final class UploadRetry {
    public static final int MAX_ATTEMPTS = 5;
    private static final Duration SLEEP_SLICE = Duration.ofMillis(100);

    public static boolean isSuccessful(final int statusCode) {
        return statusCode >= 200 && statusCode < 300;
    }

    public static boolean isTransient(final int statusCode) {
        return statusCode == 408 || statusCode == 429 || (statusCode >= 500 && statusCode < 600);
    }

    public Duration delay(final HttpResponse<?> response, final int zeroBasedAttempt) {
        return delayFromHeader(response == null ? null : (String) response.headers().firstValue("Retry-After").orElse(null), zeroBasedAttempt);
    }

    public Duration delayFromHeader(final String value, final int zeroBasedAttempt) {
        Duration retryAfter;
        if (zeroBasedAttempt < 0) {
            throw new IllegalArgumentException("Retry attempt must not be negative");
        }
        if (value != null && (retryAfter = retryAfter(value.trim())) != null) {
            return retryAfter;
        }
        long backoffMillis = Math.min(1000 << Math.min(zeroBasedAttempt, 5), 30000L);
        return Duration.ofMillis(Math.round(backoffMillis * ThreadLocalRandom.current().nextDouble(0.5d, 1.5d)));
    }

    private Duration retryAfter(final String value) {
        if (!value.isEmpty() && value.chars().allMatch(character -> {
            return character >= 48 && character <= 57;
        })) {
            try {
                return Duration.ofSeconds(Long.parseLong(value));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        try {
            Duration delay = Duration.between(Instant.now(), ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant());
            return delay.isNegative() ? Duration.ZERO : delay;
        } catch (DateTimeParseException e2) {
            return null;
        }
    }

    public void sleep(final Duration delay, final UploadCancellation cancellation) {
        cancellation.throwIfCancelled();
        if (delay.isNegative()) {
            throw new IllegalArgumentException("Retry delay must not be negative");
        }
        Duration duration = delay;
        while (true) {
            Duration remaining = duration;
            if (!remaining.isZero()) {
                Duration slice = remaining.compareTo(SLEEP_SLICE) > 0 ? SLEEP_SLICE : remaining;
                long milliseconds = (slice.toNanos() + 999999) / Util.NANOS_PER_MILLI;
                try {
                    Thread.sleep(milliseconds);
                    cancellation.throwIfCancelled();
                    duration = remaining.minus(slice);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RealmsUploadCanceledException();
                }
            } else {
                return;
            }
        }
    }
}

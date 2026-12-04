package com.mojang.realmsclient.client.worldupload;

import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.client.RealmsError;
import com.mojang.realmsclient.client.worldupload.ContentV2UploadException;
import com.mojang.realmsclient.dto.GuardedSerializer;
import com.mojang.realmsclient.dto.UploadProcessingStatusResponseDto;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.exception.RetryCallException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.TemporalAmount;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/UploadSessionClient.class */
final class UploadSessionClient {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final GuardedSerializer SERIALIZER = new GuardedSerializer();
    private static final Duration RENEWAL_WINDOW = Duration.ofMinutes(15);
    private static final Duration CANCEL_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration REQUEST_TIMEOUT = Duration.ofMinutes(15);
    private static final Duration PROCESSING_TIMEOUT = Duration.ofMinutes(15);
    private static final Duration POLL_INTERVAL = Duration.ofSeconds(5);
    private final RealmsClient realmsClient;
    private final UploadHttpClient client;
    private final boolean allowInsecureUrls;
    private final UploadRetry retry;

    /* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/UploadSessionClient$ProcessingStatus.class */
    public enum ProcessingStatus {
        QUEUED,
        PROCESSING,
        COMPLETED,
        FAILED
    }

    public UploadSessionClient(final RealmsClient realmsClient, final UploadHttpClient client) {
        this.allowInsecureUrls = RealmsClient.ENVIRONMENT == RealmsClient.Environment.LOCAL;
        this.retry = new UploadRetry();
        this.realmsClient = realmsClient;
        this.client = client;
    }

    public UploadSession createSession(final long realmId, final int slotId, final String archiveFormat, final UploadCancellation cancellation) {
        Duration delay;
        for (int attempt = 0; attempt < 5; attempt++) {
            cancellation.throwIfCancelled();
            try {
                String response = (String) cancellation.join(this.realmsClient.createContentV2UploadSession(realmId, slotId, archiveFormat), REQUEST_TIMEOUT);
                try {
                    return UploadSession.parseCreateResponse(response, this.allowInsecureUrls);
                } catch (IllegalArgumentException e) {
                    throw new ContentV2UploadException(ContentV2UploadException.Error.INVALID_SESSION_RESPONSE);
                }
            } catch (CompletionException e2) {
                Throwable failure = e2.getCause();
                if (!isTransient(failure) || attempt + 1 == 5) {
                    throw new ContentV2UploadException(ContentV2UploadException.Error.SESSION_CREATE_FAILED);
                }
                if (failure instanceof RealmsServiceException) {
                    RealmsServiceException serviceException = (RealmsServiceException) failure;
                    if (serviceException.retryAfterHeader != null) {
                        delay = this.retry.delayFromHeader(serviceException.retryAfterHeader, attempt);
                        Duration delay2 = delay;
                        this.retry.sleep(delay2, cancellation);
                    }
                }
                if (failure instanceof RetryCallException) {
                    RetryCallException retryCallException = (RetryCallException) failure;
                    delay = Duration.ofSeconds(retryCallException.delaySeconds);
                } else {
                    delay = this.retry.delay(null, attempt);
                }
                Duration delay22 = delay;
                this.retry.sleep(delay22, cancellation);
            }
        }
        throw new ContentV2UploadException(ContentV2UploadException.Error.SESSION_CREATE_FAILED);
    }

    public UploadSession renewIfRequired(final UploadSession session, final UploadCancellation cancellation) {
        cancellation.throwIfCancelled();
        if (Instant.now().isBefore(session.expiresAt().minus((TemporalAmount) RENEWAL_WINDOW))) {
            return session;
        }
        String response = sendWithRetries(session.renewUrl(), session.token(), "POST", ContentV2UploadException.Error.RENEW_FAILED, cancellation);
        try {
            return session.applyRenewalResponse(response, this.allowInsecureUrls);
        } catch (IllegalArgumentException e) {
            throw new ContentV2UploadException(ContentV2UploadException.Error.RENEW_FAILED);
        }
    }

    public ProcessingStatus complete(final UploadSession session, final UploadCancellation cancellation) {
        HttpResponse<String> response;
        try {
            response = send(session.completeUrl(), session.token(), "POST", REQUEST_TIMEOUT, ContentV2UploadException.Error.COMPLETE_FAILED, cancellation);
        } catch (CompletionException e) {
            if (!isTransient(e.getCause())) {
                throw new ContentV2UploadException(ContentV2UploadException.Error.COMPLETE_FAILED);
            }
        }
        if (UploadRetry.isSuccessful(response.statusCode())) {
            return ProcessingStatus.QUEUED;
        }
        if (!UploadRetry.isTransient(response.statusCode())) {
            throw new ContentV2UploadException(ContentV2UploadException.Error.COMPLETE_FAILED);
        }
        ProcessingStatus status = requestStatus(session, cancellation);
        if (status == ProcessingStatus.FAILED) {
            throw new ContentV2UploadException(ContentV2UploadException.Error.PROCESSING_FAILED);
        }
        return status;
    }

    public void pollUntilCompleted(final UploadSession session, final UploadCancellation cancellation) {
        Instant deadline = Instant.now().plus((TemporalAmount) PROCESSING_TIMEOUT);
        while (Instant.now().isBefore(deadline)) {
            ProcessingStatus status = requestStatus(session, cancellation);
            cancellation.throwIfCancelled();
            switch (status.ordinal()) {
                case 0:
                case 1:
                    this.retry.sleep(POLL_INTERVAL, cancellation);
                    break;
                case 2:
                    return;
                case 3:
                    throw new ContentV2UploadException(ContentV2UploadException.Error.PROCESSING_FAILED);
            }
        }
        throw new ContentV2UploadException(ContentV2UploadException.Error.PROCESSING_FAILED);
    }

    public void cancelBestEffort(final UploadSession session) {
        try {
            HttpRequest request = actionRequest(session.cancelUrl(), session.token(), "POST", CANCEL_TIMEOUT);
            CompletableFuture<HttpResponse<Void>> response = this.client.sendAsync(request, HttpResponse.BodyHandlers.discarding());
            response.copy().orTimeout(CANCEL_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS).whenComplete(result, failure -> {
                if (failure instanceof TimeoutException) {
                    response.cancel(true);
                }
                if (failure != null) {
                    LOGGER.warn("Failed to cancel Realms upload ({})", failure.getClass().getSimpleName());
                } else if (!UploadRetry.isSuccessful(result.statusCode())) {
                    LOGGER.warn("Failed to cancel Realms upload: HTTP {}", Integer.valueOf(result.statusCode()));
                }
            });
        } catch (IllegalArgumentException | IllegalStateException | RejectedExecutionException e) {
            LOGGER.warn("Failed to send Realms upload cancellation ({})", e.getClass().getSimpleName());
        }
    }

    private ProcessingStatus requestStatus(final UploadSession session, final UploadCancellation cancellation) {
        return parseStatus(sendWithRetries(session.statusUrl(), session.token(), "GET", ContentV2UploadException.Error.PROCESSING_FAILED, cancellation));
    }

    private String sendWithRetries(final URI uri, final String token, final String method, final ContentV2UploadException.Error error, final UploadCancellation cancellation) {
        Instant deadline = Instant.now().plus((TemporalAmount) REQUEST_TIMEOUT);
        for (int attempt = 0; attempt < 5; attempt++) {
            cancellation.throwIfCancelled();
            Duration remaining = remaining(deadline);
            if (remaining.isZero()) {
                break;
            }
            HttpResponse<String> response = null;
            try {
                response = send(uri, token, method, remaining, error, cancellation);
            } catch (CompletionException e) {
                if (!isTransient(e.getCause()) || attempt + 1 == 5) {
                    throw new ContentV2UploadException(error);
                }
            }
            if (response != null) {
                if (UploadRetry.isSuccessful(response.statusCode())) {
                    return (String) response.body();
                }
                if (!UploadRetry.isTransient(response.statusCode()) || attempt + 1 == 5) {
                    throw new ContentV2UploadException(error);
                }
            }
            Duration delay = this.retry.delay(response, attempt);
            Duration timeLeft = remaining(deadline);
            this.retry.sleep(delay.compareTo(timeLeft) < 0 ? delay : timeLeft, cancellation);
        }
        throw new ContentV2UploadException(error);
    }

    private HttpResponse<String> send(final URI uri, final String token, final String method, final Duration timeout, final ContentV2UploadException.Error error, final UploadCancellation cancellation) {
        cancellation.throwIfCancelled();
        try {
            HttpRequest request = actionRequest(uri, token, method, timeout);
            return (HttpResponse) cancellation.join(this.client.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)), timeout);
        } catch (IllegalArgumentException e) {
            throw new ContentV2UploadException(error);
        }
    }

    private static HttpRequest actionRequest(final URI uri, final String token, final String method, final Duration timeout) {
        return HttpRequest.newBuilder(uri).timeout(timeout).header("Authorization", "Bearer " + token).header("X-Realms-Platform", "Java").header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.noBody()).build();
    }

    private static ProcessingStatus parseStatus(final String response) {
        try {
            UploadProcessingStatusResponseDto responseDto = (UploadProcessingStatusResponseDto) SERIALIZER.fromJson(response, UploadProcessingStatusResponseDto.class);
            UploadProcessingStatusResponseDto.Result result = responseDto == null ? null : responseDto.result();
            String status = result == null ? null : result.status();
            if (status == null || status.isBlank()) {
                throw new IllegalArgumentException("Missing or empty string field: status");
            }
            boolean z = true;
            switch (status.hashCode()) {
                case -1879307469:
                    if (status.equals("Processing")) {
                        z = true;
                        break;
                    }
                    break;
                case -1864829549:
                    if (status.equals("Queued")) {
                        z = false;
                        break;
                    }
                    break;
                case 601036331:
                    if (status.equals("Completed")) {
                        z = true;
                        break;
                    }
                    break;
                case 2096857181:
                    if (status.equals("Failed")) {
                        z = true;
                        break;
                    }
                    break;
            }
            switch (z) {
                case false:
                    return ProcessingStatus.QUEUED;
                case true:
                    return ProcessingStatus.PROCESSING;
                case true:
                    return ProcessingStatus.COMPLETED;
                case true:
                    return ProcessingStatus.FAILED;
                default:
                    throw new ContentV2UploadException(ContentV2UploadException.Error.UNEXPECTED_PROCESSING_STATUS);
            }
        } catch (JsonParseException | IllegalArgumentException e) {
            throw new ContentV2UploadException(ContentV2UploadException.Error.UNEXPECTED_PROCESSING_STATUS);
        }
    }

    private Duration remaining(final Instant deadline) {
        Duration remaining = Duration.between(Instant.now(), deadline);
        return remaining.isNegative() ? Duration.ZERO : remaining;
    }

    private static boolean isTransient(final Throwable failure) {
        int errorCode;
        if ((failure instanceof IOException) || (failure instanceof RetryCallException)) {
            return true;
        }
        if (failure instanceof RealmsServiceException) {
            RealmsServiceException serviceException = (RealmsServiceException) failure;
            RealmsError error = serviceException.realmsError;
            if (error instanceof RealmsError.ErrorWithJsonPayload) {
                RealmsError.ErrorWithJsonPayload jsonError = (RealmsError.ErrorWithJsonPayload) error;
                errorCode = jsonError.httpCode();
            } else {
                errorCode = error.errorCode();
            }
            return UploadRetry.isTransient(errorCode);
        }
        return false;
    }
}

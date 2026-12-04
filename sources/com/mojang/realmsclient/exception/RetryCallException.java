package com.mojang.realmsclient.exception;

import com.mojang.realmsclient.client.RealmsError;

/* loaded from: client (1).jar:com/mojang/realmsclient/exception/RetryCallException.class */
public class RetryCallException extends RealmsServiceException {
    public static final int DEFAULT_DELAY = 5;
    public final int delaySeconds;

    public RetryCallException(final int delaySeconds, final int statusCode) {
        this(delaySeconds, statusCode, null);
    }

    public RetryCallException(final int delaySeconds, final int statusCode, final String retryAfterHeader) {
        super(RealmsError.CustomError.retry(statusCode), retryAfterHeader);
        if (delaySeconds < 0 || delaySeconds > 120) {
            this.delaySeconds = 5;
        } else {
            this.delaySeconds = delaySeconds;
        }
    }
}

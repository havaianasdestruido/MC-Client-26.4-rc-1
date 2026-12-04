package com.mojang.realmsclient.exception;

import com.mojang.realmsclient.client.RealmsError;

/* loaded from: client (1).jar:com/mojang/realmsclient/exception/RealmsServiceException.class */
public class RealmsServiceException extends Exception {
    public final RealmsError realmsError;
    public final String retryAfterHeader;

    public RealmsServiceException(final RealmsError error) {
        this(error, null);
    }

    public RealmsServiceException(final RealmsError error, final String retryAfterHeader) {
        this.realmsError = error;
        this.retryAfterHeader = retryAfterHeader;
    }

    @Override // java.lang.Throwable
    public String getMessage() {
        return this.realmsError.logMessage();
    }
}

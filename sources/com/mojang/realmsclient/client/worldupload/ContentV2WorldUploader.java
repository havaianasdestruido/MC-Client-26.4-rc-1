package com.mojang.realmsclient.client.worldupload;

import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.client.RealmsClientConfig;
import com.mojang.realmsclient.client.worldupload.UploadSessionClient;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/ContentV2WorldUploader.class */
public final class ContentV2WorldUploader implements AutoCloseable {
    private final UploadSessionClient sessionClient;
    private final RealmsWorldUploadStatusTracker statusTracker;
    private final UploadCancellation cancellation;
    private volatile UploadSession session;
    private final AtomicReference<State> state = new AtomicReference<>(State.RUNNING);
    private final AtomicBoolean serverCancellationSent = new AtomicBoolean();
    private final UploadHttpClient httpClient = UploadHttpClient.create(RealmsClientConfig.getProxy());
    private final AzureBlobUploader blobUploader = new AzureBlobUploader(this.httpClient);

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/ContentV2WorldUploader$State.class */
    public enum State {
        RUNNING,
        SUCCEEDED,
        FAILED,
        CANCELED
    }

    public ContentV2WorldUploader(final RealmsClient realmsClient, final RealmsWorldUploadStatusTracker statusTracker, final UploadCancellation cancellation) {
        this.sessionClient = new UploadSessionClient(realmsClient, this.httpClient);
        this.statusTracker = statusTracker;
        this.cancellation = cancellation;
    }

    public void upload(final Path archive, final long realmId, final int slotId, final String archiveFormat) {
        try {
            try {
                checkActive();
                UploadSession createdSession = this.sessionClient.createSession(realmId, slotId, archiveFormat, this.cancellation);
                this.session = createdSession;
                this.cancellation.throwIfCancelled();
                UploadPlan plan = UploadPlan.create(archive, archiveFormat, createdSession);
                checkActive();
                this.statusTracker.setUploading();
                this.blobUploader.upload(plan, this::renewSessionIfRequired, this.statusTracker.getUploadStatus(), this.cancellation, () -> {
                    checkActive();
                    this.statusTracker.setCommitting();
                });
                if (!plan.usesBlocks()) {
                    this.statusTracker.setCommitting();
                }
                checkActive();
                UploadSession completionSession = renewSessionIfRequired();
                UploadSessionClient.ProcessingStatus completionStatus = this.sessionClient.complete(completionSession, this.cancellation);
                if (completionStatus != UploadSessionClient.ProcessingStatus.COMPLETED) {
                    checkActive();
                    this.statusTracker.setProcessing();
                    this.sessionClient.pollUntilCompleted(completionSession, this.cancellation);
                }
                this.cancellation.throwIfCancelled();
                if (!setTerminal(State.SUCCEEDED)) {
                    throw new RealmsUploadCanceledException();
                }
            } catch (RealmsUploadException e) {
                setTerminal(((e instanceof RealmsUploadCanceledException) || this.cancellation.isCancelled()) ? State.CANCELED : State.FAILED);
                if (this.state.get() == State.CANCELED) {
                    throw new RealmsUploadCanceledException();
                }
                throw e;
            }
        } finally {
            if (this.state.get() != State.SUCCEEDED) {
                setTerminal(this.cancellation.isCancelled() ? State.CANCELED : State.FAILED);
                cancelServerBestEffort();
            }
        }
    }

    public void cancel() {
        if (setTerminal(State.CANCELED)) {
            this.cancellation.cancel();
            cancelServerBestEffort();
        }
    }

    private void checkActive() {
        this.cancellation.throwIfCancelled();
        State current = this.state.get();
        if (current == State.CANCELED) {
            throw new RealmsUploadCanceledException();
        }
        if (current != State.RUNNING) {
            throw new IllegalStateException("Upload already reached a terminal state");
        }
    }

    private boolean setTerminal(final State terminal) {
        return this.state.compareAndSet(State.RUNNING, terminal);
    }

    private synchronized UploadSession renewSessionIfRequired() {
        UploadSession current = this.session;
        if (current == null) {
            throw new IllegalStateException("Upload session has not been created");
        }
        UploadSession renewed = this.sessionClient.renewIfRequired(current, this.cancellation);
        this.session = renewed;
        return renewed;
    }

    private void cancelServerBestEffort() {
        UploadSession current = this.session;
        if (current != null && this.serverCancellationSent.compareAndSet(false, true)) {
            this.sessionClient.cancelBestEffort(current);
        }
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.httpClient.close();
    }
}

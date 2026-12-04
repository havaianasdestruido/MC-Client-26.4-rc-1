package com.mojang.realmsclient.client.worldupload;

import com.google.common.escape.Escaper;
import com.google.common.io.ByteStreams;
import com.google.common.net.UrlEscapers;
import com.mojang.realmsclient.client.UploadStatus;
import com.mojang.realmsclient.client.worldupload.ContentV2UploadException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.StringJoiner;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.LongConsumer;
import java.util.function.Supplier;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import net.minecraft.util.Util;
import org.apache.commons.io.function.IOSupplier;
import org.apache.commons.io.input.CountingInputStream;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/AzureBlobUploader.class */
final class AzureBlobUploader {
    private static final String OCTET_STREAM = "application/octet-stream";
    private static final Duration REQUEST_TIMEOUT = Duration.ofMinutes(15);
    private static final Escaper QUERY_ESCAPER = UrlEscapers.urlFormParameterEscaper();
    private final UploadHttpClient client;
    private final UploadRetry retry = new UploadRetry();

    public AzureBlobUploader(final UploadHttpClient client) {
        this.client = client;
    }

    public void upload(final UploadPlan plan, final Supplier<UploadSession> sessionSupplier, final UploadStatus progress, final UploadCancellation cancellation, final Runnable beforeBlockCommit) {
        cancellation.throwIfCancelled();
        progress.setTotalBytes(plan.fileSize());
        progress.restart();
        if (plan.usesBlocks()) {
            uploadBlocks(plan, sessionSupplier, progress, cancellation, beforeBlockCommit);
        } else {
            uploadSingle(plan, sessionSupplier, progress, cancellation);
        }
    }

    private void uploadSingle(final UploadPlan plan, final Supplier<UploadSession> sessionSupplier, final UploadStatus progress, final UploadCancellation cancellation) {
        sendWithRetry(() -> {
            Path archive = plan.archive();
            long fileSize = plan.fileSize();
            long fileSize2 = plan.fileSize();
            Objects.requireNonNull(progress);
            return openSegment(archive, 0L, fileSize, fileSize2, this::onProgress);
        }, plan.fileSize(), body -> {
            return blobRequest(((UploadSession) sessionSupplier.get()).uploadUrl(), body).header("x-ms-blob-type", "BlockBlob").build();
        }, ContentV2UploadException.Error.SINGLE_UPLOAD_FAILED, cancellation);
        progress.onWrite(plan.fileSize());
    }

    private void uploadBlocks(final UploadPlan plan, final Supplier<UploadSession> sessionSupplier, final UploadStatus progress, final UploadCancellation cancellation, final Runnable beforeBlockCommit) {
        List<Block> blocks = blocks(plan.fileSize(), plan.blockSize());
        Queue<Block> pendingBlocks = new ConcurrentLinkedQueue<>(blocks);
        AtomicLong transferredBytes = new AtomicLong();
        UploadCancellation blockCancellation = new UploadCancellation();
        CompletableFuture<?>[] workers = new CompletableFuture[(int) Math.min(plan.maxParallelPuts(), blocks.size())];
        for (int i = 0; i < workers.length; i++) {
            workers[i] = CompletableFuture.runAsync(() -> {
                try {
                    Block block = (Block) pendingBlocks.poll();
                    while (block != null) {
                        Block currentBlock = block;
                        Map<String, String> blockQuery = Map.of("comp", "block", "blockid", currentBlock.id());
                        AtomicLong blockBytesRead = new AtomicLong();
                        sendWithRetry(() -> {
                            return openSegment(plan.archive(), currentBlock.offset(), currentBlock.length(), plan.fileSize(), bytesRead -> {
                                long previousBytesRead = blockBytesRead.getAndAccumulate(bytesRead, Math::max);
                                if (bytesRead > previousBytesRead) {
                                    progress.onProgress(transferredBytes.addAndGet(bytesRead - previousBytesRead));
                                }
                            });
                        }, currentBlock.length(), body -> {
                            return blobRequest(appendQuery(((UploadSession) sessionSupplier.get()).uploadUrl(), blockQuery), body).build();
                        }, ContentV2UploadException.Error.BLOCK_UPLOAD_FAILED, blockCancellation);
                        block = (Block) pendingBlocks.poll();
                    }
                } catch (RuntimeException e) {
                    if (blockCancellation.isCancelled()) {
                        return;
                    }
                    blockCancellation.cancel();
                    throw e;
                }
            }, Util.nonCriticalIoPool());
        }
        try {
            try {
                cancellation.join(CompletableFuture.allOf(workers));
                blockCancellation.cancel();
                progress.onWrite(plan.fileSize());
                cancellation.throwIfCancelled();
                beforeBlockCommit.run();
                cancellation.throwIfCancelled();
                byte[] blockList = blockListXml(blocks).getBytes(StandardCharsets.UTF_8);
                sendWithRetry(() -> {
                    return new ByteArrayInputStream(blockList);
                }, blockList.length, body -> {
                    return HttpRequest.newBuilder(appendQuery(((UploadSession) sessionSupplier.get()).uploadUrl(), Map.of("comp", "blocklist"))).timeout(REQUEST_TIMEOUT).header("Content-Type", "application/xml").header("x-ms-blob-content-type", OCTET_STREAM).PUT(body).build();
                }, ContentV2UploadException.Error.BLOCK_LIST_FAILED, cancellation);
            } catch (CompletionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException) {
                    RuntimeException cause2 = (RuntimeException) cause;
                    throw cause2;
                }
                throw e;
            }
        } catch (Throwable th) {
            blockCancellation.cancel();
            throw th;
        }
    }

    private static HttpRequest.Builder blobRequest(final URI uri, final HttpRequest.BodyPublisher publisher) {
        return HttpRequest.newBuilder(uri).timeout(REQUEST_TIMEOUT).header("Content-Type", OCTET_STREAM).PUT(publisher);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void sendWithRetry(final IOSupplier<InputStream> bodySupplier, final long bodyLength, final Function<HttpRequest.BodyPublisher, HttpRequest> requestFactory, final ContentV2UploadException.Error error, final UploadCancellation cancellation) {
        InputStream body;
        for (int attempt = 0; attempt < 5; attempt++) {
            cancellation.throwIfCancelled();
            HttpResponse<Void> response = null;
            try {
                try {
                    body = (InputStream) bodySupplier.get();
                    try {
                        HttpRequest request = requestFactory.apply(singleUseBody(body, bodyLength));
                        cancellation.throwIfCancelled();
                        response = (HttpResponse) cancellation.join(this.client.sendAsync(request, HttpResponse.BodyHandlers.discarding()), REQUEST_TIMEOUT);
                        cancellation.throwIfCancelled();
                    } catch (Throwable th) {
                        if (body != null) {
                            try {
                                body.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                        }
                        throw th;
                    }
                } catch (IOException | IllegalArgumentException e) {
                    cancellation.throwIfCancelled();
                    throw new ContentV2UploadException(error);
                }
            } catch (CompletionException e2) {
                cancellation.throwIfCancelled();
                if (!isTransientFailure(e2)) {
                    throw new ContentV2UploadException(error);
                }
            }
            if (!UploadRetry.isSuccessful(response.statusCode())) {
                if (!UploadRetry.isTransient(response.statusCode())) {
                    throw new ContentV2UploadException(error);
                }
                if (body != null) {
                    body.close();
                }
                if (attempt + 1 == 5) {
                    throw new ContentV2UploadException(error);
                }
                this.retry.sleep(this.retry.delay(response, attempt), cancellation);
            } else if (body != null) {
                body.close();
                return;
            } else {
                return;
            }
        }
        throw new ContentV2UploadException(error);
    }

    private static HttpRequest.BodyPublisher singleUseBody(final InputStream body, final long length) {
        AtomicReference<InputStream> unread = new AtomicReference<>(body);
        return HttpRequest.BodyPublishers.fromPublisher(HttpRequest.BodyPublishers.ofInputStream(() -> {
            return (InputStream) unread.getAndSet(null);
        }), length);
    }

    private static boolean isTransientFailure(final Throwable failure) {
        boolean transportFailure = false;
        Throwable th = failure;
        while (true) {
            Throwable cause = th;
            if (cause != null) {
                if ((cause instanceof CancellationException) || (cause instanceof RealmsUploadCanceledException)) {
                    break;
                }
                if (cause instanceof IOException) {
                    transportFailure = true;
                }
                th = cause.getCause();
            } else {
                return transportFailure;
            }
        }
        throw new RealmsUploadCanceledException();
    }

    private static List<Block> blocks(final long fileSize, final long blockSize) {
        if (fileSize <= 0 || blockSize <= 0) {
            throw new IllegalArgumentException("Archive and block sizes must be positive");
        }
        long count = 1 + ((fileSize - 1) / blockSize);
        if (count > 2147483647L) {
            throw new ContentV2UploadException(ContentV2UploadException.Error.FILE_TOO_LARGE);
        }
        List<Block> blocks = new ArrayList<>((int) count);
        long offset = 0;
        long j = 1;
        while (true) {
            long blockNumber = j;
            if (blockNumber <= count) {
                long length = Math.min(blockSize, fileSize - offset);
                blocks.add(new Block(blockId(blockNumber), offset, length));
                offset += length;
                j = blockNumber + 1;
            } else {
                return List.copyOf(blocks);
            }
        }
    }

    private static String blockId(final long blockNumber) {
        if (blockNumber <= 0) {
            throw new IllegalArgumentException("Block numbers must be positive");
        }
        String text = String.format(Locale.ROOT, "block-%06d", Long.valueOf(blockNumber));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    private static String blockListXml(final List<Block> blocks) {
        try {
            StringWriter output = new StringWriter();
            XMLStreamWriter writer = XMLOutputFactory.newFactory().createXMLStreamWriter(output);
            writer.writeStartDocument("utf-8", "1.0");
            writer.writeStartElement("BlockList");
            for (Block block : blocks) {
                writer.writeStartElement("Latest");
                writer.writeCharacters(block.id());
                writer.writeEndElement();
            }
            writer.writeEndElement();
            writer.writeEndDocument();
            writer.close();
            return output.toString();
        } catch (XMLStreamException e) {
            throw new ContentV2UploadException(ContentV2UploadException.Error.BLOCK_LIST_FAILED);
        }
    }

    private static URI appendQuery(final URI base, final Map<String, String> parameters) {
        StringJoiner query = new StringJoiner("&");
        parameters.forEach(name, value -> {
            query.add(QUERY_ESCAPER.escape(name) + "=" + QUERY_ESCAPER.escape(value));
        });
        return URI.create(String.valueOf(base) + (base.getRawQuery() == null ? "?" : "&") + String.valueOf(query));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static InputStream openSegment(final Path path, final long offset, final long length, final long expectedFileSize, final LongConsumer onRead) throws IOException {
        if (offset < 0 || length <= 0 || length > expectedFileSize || offset > expectedFileSize - length) {
            throw new IllegalArgumentException("Invalid archive range");
        }
        FileChannel channel = FileChannel.open(path, StandardOpenOption.READ);
        try {
            if (channel.size() != expectedFileSize) {
                throw new IOException("Archive size changed during upload");
            }
            channel.position(offset);
            return new CountingInputStream(ByteStreams.limit(Channels.newInputStream(channel), length)) { // from class: com.mojang.realmsclient.client.worldupload.AzureBlobUploader.1
                protected void afterRead(final int count) throws IOException {
                    super.afterRead(count);
                    onRead.accept(getByteCount());
                }
            };
        } catch (IOException | Error | RuntimeException e) {
            try {
                channel.close();
            } catch (IOException cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/AzureBlobUploader$Block.class */
    public static final class Block extends Record {
        private final String id;
        private final long offset;
        private final long length;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.realmsclient.client.worldupload.AzureBlobUploader.Block.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.realmsclient.client.worldupload.AzureBlobUploader.Block.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.realmsclient.client.worldupload.AzureBlobUploader.Block.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.realmsclient.client.worldupload.AzureBlobUploader.Block.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.realmsclient.client.worldupload.AzureBlobUploader.Block.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.realmsclient.client.worldupload.AzureBlobUploader.Block.equals(java.lang.Object):boolean");
        }

        private Block(String id, long offset, long length) {
            this.id = id;
            this.offset = offset;
            this.length = length;
        }

        public String id() {
            return this.id;
        }

        public long offset() {
            return this.offset;
        }

        public long length() {
            return this.length;
        }
    }
}

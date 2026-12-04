package com.mojang.realmsclient.client.worldupload;

import com.google.gson.JsonParseException;
import com.mojang.realmsclient.dto.GuardedSerializer;
import com.mojang.realmsclient.dto.UploadSessionResponseDto;
import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Set;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/UploadSession.class */
public final class UploadSession extends Record {
    private final String token;
    private final URI uploadUrl;
    private final URI statusUrl;
    private final URI completeUrl;
    private final URI cancelUrl;
    private final URI renewUrl;
    private final Instant expiresAt;
    private final boolean supportsBlockUpload;
    private final long maxSinglePutSizeBytes;
    private final long recommendedBlockSizeBytes;
    private final long maxBlockCount;
    private final long maxUploadSizeBytes;
    private final long maxParallelPuts;
    private final Set<String> acceptedArchiveFormats;
    private static final GuardedSerializer SERIALIZER = new GuardedSerializer();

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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.realmsclient.client.worldupload.UploadSession.toString():java.lang.String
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
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.realmsclient.client.worldupload.UploadSession.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.realmsclient.client.worldupload.UploadSession.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.realmsclient.client.worldupload.UploadSession.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.realmsclient.client.worldupload.UploadSession.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.realmsclient.client.worldupload.UploadSession.equals(java.lang.Object):boolean");
    }

    public String token() {
        return this.token;
    }

    public URI uploadUrl() {
        return this.uploadUrl;
    }

    public URI statusUrl() {
        return this.statusUrl;
    }

    public URI completeUrl() {
        return this.completeUrl;
    }

    public URI cancelUrl() {
        return this.cancelUrl;
    }

    public URI renewUrl() {
        return this.renewUrl;
    }

    public Instant expiresAt() {
        return this.expiresAt;
    }

    public boolean supportsBlockUpload() {
        return this.supportsBlockUpload;
    }

    public long maxSinglePutSizeBytes() {
        return this.maxSinglePutSizeBytes;
    }

    public long recommendedBlockSizeBytes() {
        return this.recommendedBlockSizeBytes;
    }

    public long maxBlockCount() {
        return this.maxBlockCount;
    }

    public long maxUploadSizeBytes() {
        return this.maxUploadSizeBytes;
    }

    public long maxParallelPuts() {
        return this.maxParallelPuts;
    }

    public Set<String> acceptedArchiveFormats() {
        return this.acceptedArchiveFormats;
    }

    public UploadSession(String token, URI uploadUrl, URI statusUrl, URI completeUrl, URI cancelUrl, URI renewUrl, Instant expiresAt, boolean supportsBlockUpload, long maxSinglePutSizeBytes, long recommendedBlockSizeBytes, long maxBlockCount, long maxUploadSizeBytes, long maxParallelPuts, Set<String> acceptedArchiveFormats) {
        Set<String> acceptedArchiveFormats2 = Set.copyOf(acceptedArchiveFormats);
        this.token = token;
        this.uploadUrl = uploadUrl;
        this.statusUrl = statusUrl;
        this.completeUrl = completeUrl;
        this.cancelUrl = cancelUrl;
        this.renewUrl = renewUrl;
        this.expiresAt = expiresAt;
        this.supportsBlockUpload = supportsBlockUpload;
        this.maxSinglePutSizeBytes = maxSinglePutSizeBytes;
        this.recommendedBlockSizeBytes = recommendedBlockSizeBytes;
        this.maxBlockCount = maxBlockCount;
        this.maxUploadSizeBytes = maxUploadSizeBytes;
        this.maxParallelPuts = maxParallelPuts;
        this.acceptedArchiveFormats = acceptedArchiveFormats2;
    }

    public static UploadSession parseCreateResponse(final String response, final boolean allowInsecureUrls) {
        return parseCompleteSession(parseResponse(response), allowInsecureUrls);
    }

    public UploadSession applyRenewalResponse(final String response, final boolean allowInsecureUrls) {
        UploadSessionResponseDto.Result result = parseResponse(response);
        URI renewedUploadUrl = requiredUri(result.uploadUrl(), "uploadUrl", allowInsecureUrls);
        Instant renewedExpiresAt = requiredInstant(result.expiresAtUtc(), "expiresAtUtc");
        return new UploadSession(this.token, renewedUploadUrl, this.statusUrl, this.completeUrl, this.cancelUrl, this.renewUrl, renewedExpiresAt, this.supportsBlockUpload, this.maxSinglePutSizeBytes, this.recommendedBlockSizeBytes, this.maxBlockCount, this.maxUploadSizeBytes, this.maxParallelPuts, this.acceptedArchiveFormats);
    }

    private static UploadSession parseCompleteSession(final UploadSessionResponseDto.Result response, final boolean allowInsecureUrls) {
        String token = requiredString(response.token(), "token");
        URI uploadUrl = requiredUri(response.uploadUrl(), "uploadUrl", allowInsecureUrls);
        URI statusUrl = requiredUri(response.statusUrl(), "statusUrl", allowInsecureUrls);
        URI completeUrl = optionalActionUri(response.completeUrl(), "completeUrl", statusUrl, "complete", allowInsecureUrls);
        URI cancelUrl = optionalActionUri(response.cancelUrl(), "cancelUrl", statusUrl, "cancel", allowInsecureUrls);
        URI renewUrl = optionalActionUri(response.renewUrl(), "renewUrl", statusUrl, "renew", allowInsecureUrls);
        Instant expiresAt = requiredInstant(response.expiresAtUtc(), "expiresAtUtc");
        boolean supportsBlockUpload = requiredBoolean(response.supportsBlockUpload(), "supportsBlockUpload");
        long maxSinglePutSizeBytes = requiredLong(response.maxSinglePutSizeBytes(), "maxSinglePutSizeBytes");
        long recommendedBlockSizeBytes = supportsBlockUpload ? requiredPositiveLong(response.recommendedBlockSizeBytes(), "recommendedBlockSizeBytes") : 0L;
        long maxBlockCount = supportsBlockUpload ? requiredPositiveLong(response.maxBlockCount(), "maxBlockCount") : 0L;
        long maxUploadSizeBytes = requiredLong(response.maxUploadSizeBytes(), "maxUploadSizeBytes");
        long maxParallelPuts = response.maxParallelPuts() == null ? 1L : requiredPositiveLong(response.maxParallelPuts(), "maxParallelPuts");
        Set<String> acceptedArchiveFormats = requiredFormats(response.acceptedArchiveFormats());
        return new UploadSession(token, uploadUrl, statusUrl, completeUrl, cancelUrl, renewUrl, expiresAt, supportsBlockUpload, maxSinglePutSizeBytes, recommendedBlockSizeBytes, maxBlockCount, maxUploadSizeBytes, maxParallelPuts, acceptedArchiveFormats);
    }

    private static URI requiredUri(final String value, final String name, final boolean allowInsecureUrls) {
        try {
            URI uri = URI.create(requiredString(value, name));
            String scheme = uri.getScheme();
            boolean allowedScheme = "https".equalsIgnoreCase(scheme) || (allowInsecureUrls && "http".equalsIgnoreCase(scheme));
            if (uri.getHost() == null || uri.getUserInfo() != null || uri.getFragment() != null || !allowedScheme) {
                throw invalid("Invalid URL field: " + name);
            }
            return uri;
        } catch (IllegalArgumentException e) {
            throw invalid("Invalid URL field: " + name);
        }
    }

    private static URI optionalActionUri(final String value, final String name, final URI statusUrl, final String action, final boolean allowInsecureUrls) {
        if (value == null) {
            return appendPath(statusUrl, action);
        }
        return requiredUri(value, name, allowInsecureUrls);
    }

    private static URI appendPath(final URI statusUrl, final String action) {
        String separator = statusUrl.getRawPath().endsWith("/") ? LocalTime.ROOT_LOCALE : "/";
        String path = statusUrl.getRawPath() + separator + action;
        String query = statusUrl.getRawQuery();
        return URI.create(statusUrl.getScheme() + "://" + statusUrl.getRawAuthority() + path + (query == null ? LocalTime.ROOT_LOCALE : "?" + query));
    }

    private static Instant requiredInstant(final String value, final String name) {
        try {
            return Instant.parse(requiredString(value, name));
        } catch (DateTimeParseException e) {
            throw invalid("Malformed timestamp field: " + name);
        }
    }

    private static UploadSessionResponseDto.Result parseResponse(final String response) {
        try {
            UploadSessionResponseDto responseDto = (UploadSessionResponseDto) SERIALIZER.fromJson(response, UploadSessionResponseDto.class);
            if (responseDto == null || responseDto.result() == null) {
                throw invalid("Malformed upload response");
            }
            return responseDto.result();
        } catch (JsonParseException e) {
            throw invalid("Malformed upload response");
        }
    }

    private static String requiredString(final String value, final String name) {
        if (value == null || value.isBlank()) {
            throw invalid("Missing or empty string field: " + name);
        }
        return value;
    }

    private static boolean requiredBoolean(final Boolean value, final String name) {
        if (value == null) {
            throw invalid("Missing boolean field: " + name);
        }
        return value.booleanValue();
    }

    private static long requiredLong(final BigDecimal value, final String name) {
        if (value == null) {
            throw invalid("Missing integer field: " + name);
        }
        try {
            return value.longValueExact();
        } catch (ArithmeticException e) {
            throw invalid("Malformed integer field: " + name);
        }
    }

    private static long requiredPositiveLong(final BigDecimal value, final String name) {
        long result = requiredLong(value, name);
        if (result <= 0) {
            throw invalid("Field must be positive: " + name);
        }
        return result;
    }

    private static Set<String> requiredFormats(final Set<String> formats) {
        if (formats == null || formats.contains(null)) {
            throw invalid("Missing archive formats");
        }
        return formats;
    }

    private static IllegalArgumentException invalid(final String message) {
        return new IllegalArgumentException(message);
    }
}

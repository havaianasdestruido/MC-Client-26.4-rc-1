package net.minecraft.client.gui.components.debug;

import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.runtime.SwitchBootstraps;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.util.datafix.DataFixTypes;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugScreenEntryList.class */
public class DebugScreenEntryList {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int DEFAULT_DEBUG_PROFILE_VERSION = 4649;
    private final Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> allStatuses = new HashMap();
    private final List<ResourceKey<DebugScreenEntry>> currentlyEnabled = new ArrayList();
    private boolean isOverlayVisible = false;
    private DebugScreenProfile profile;
    private final File debugProfileFile;
    private long currentlyEnabledVersion;
    private final Codec<SerializedOptions> codec;

    public DebugScreenEntryList(final File workingDirectory, final DataFixer dataFixer) {
        this.debugProfileFile = new File(workingDirectory, "debug-profile.json");
        this.codec = DataFixTypes.DEBUG_PROFILE.wrapCodec(SerializedOptions.CODEC, dataFixer, DEFAULT_DEBUG_PROFILE_VERSION);
        load();
    }

    public void load() {
        try {
        } catch (IOException | JsonSyntaxException e) {
            LOGGER.error("Couldn't read debug profile file {}, resetting to default", this.debugProfileFile, e);
            resetToProfile(DebugScreenProfile.DEFAULT);
            save();
        }
        if (!this.debugProfileFile.isFile()) {
            resetToProfile(DebugScreenProfile.DEFAULT);
            rebuildCurrentList();
            return;
        }
        Dynamic<JsonElement> data = new Dynamic<>(JsonOps.INSTANCE, StrictJsonParser.parse(FileUtils.readFileToString(this.debugProfileFile, StandardCharsets.UTF_8)));
        SerializedOptions serializedOptions = (SerializedOptions) this.codec.parse(data).getOrThrow(error -> {
            return new IOException("Could not parse debug profile JSON: " + error);
        });
        if (serializedOptions.profile().isPresent()) {
            resetToProfile(serializedOptions.profile().get());
        } else {
            resetStatuses(serializedOptions.custom().orElse(Map.of()));
            this.profile = null;
        }
        rebuildCurrentList();
    }

    private void resetStatuses(final Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> newEntries) {
        this.allStatuses.clear();
        this.allStatuses.putAll(newEntries);
    }

    private void resetToProfile(final DebugScreenProfile profile) {
        this.profile = profile;
        resetStatuses(DebugScreenEntries.PROFILES.get(profile));
    }

    public void loadProfile(final DebugScreenProfile profile) {
        resetToProfile(profile);
        rebuildCurrentList();
    }

    public DebugScreenEntryStatus getStatus(final ResourceKey<DebugScreenEntry> location) {
        return this.allStatuses.getOrDefault(location, DebugScreenEntryStatus.NEVER);
    }

    public boolean isCurrentlyEnabled(final ResourceKey<DebugScreenEntry> location) {
        return this.currentlyEnabled.contains(location);
    }

    public void setStatus(final ResourceKey<DebugScreenEntry> location, final DebugScreenEntryStatus status) {
        this.profile = null;
        this.allStatuses.put(location, status);
        rebuildCurrentList();
        save();
    }

    public boolean toggleStatus(final ResourceKey<DebugScreenEntry> location) {
        DebugScreenEntryStatus status = this.allStatuses.get(location);
        switch ((int) SwitchBootstraps.enumSwitch(MethodHandles.lookup(), "enumSwitch", MethodType.methodType(Integer.TYPE, DebugScreenEntryStatus.class, Integer.TYPE), "ALWAYS_ON", "IN_OVERLAY", "NEVER").dynamicInvoker().invoke(status, 0) /* invoke-custom */) {
            case -1:
            default:
                setStatus(location, DebugScreenEntryStatus.ALWAYS_ON);
                return true;
            case 0:
                setStatus(location, DebugScreenEntryStatus.NEVER);
                return false;
            case 1:
                if (this.isOverlayVisible) {
                    setStatus(location, DebugScreenEntryStatus.NEVER);
                    return false;
                }
                setStatus(location, DebugScreenEntryStatus.ALWAYS_ON);
                return true;
            case 2:
                if (this.isOverlayVisible) {
                    setStatus(location, DebugScreenEntryStatus.IN_OVERLAY);
                    return true;
                }
                setStatus(location, DebugScreenEntryStatus.ALWAYS_ON);
                return true;
        }
    }

    public Collection<ResourceKey<DebugScreenEntry>> getCurrentlyEnabled() {
        return List.copyOf(this.currentlyEnabled);
    }

    public void toggleDebugOverlay() {
        setOverlayVisible(!this.isOverlayVisible);
    }

    public void setOverlayVisible(final boolean visible) {
        if (this.isOverlayVisible != visible) {
            this.isOverlayVisible = visible;
            rebuildCurrentList();
        }
    }

    public boolean isOverlayVisible() {
        return this.isOverlayVisible;
    }

    public void rebuildCurrentList() {
        this.currentlyEnabled.clear();
        Minecraft minecraft = Minecraft.getInstance();
        boolean isReducedDebugInfo = minecraft.showOnlyReducedInfo();
        this.allStatuses.forEach(key, value -> {
            DebugScreenEntry debug;
            if ((value == DebugScreenEntryStatus.ALWAYS_ON || (this.isOverlayVisible && value == DebugScreenEntryStatus.IN_OVERLAY)) && (debug = BuiltInClientRegistries.DEBUG_SCREEN_ENTRY.getValue(key)) != null && debug.isAllowed(isReducedDebugInfo)) {
                this.currentlyEnabled.add(key);
            }
        });
        this.currentlyEnabled.sort(Comparator.comparing((v0) -> {
            return v0.identifier();
        }, Comparator.naturalOrder()));
        this.currentlyEnabledVersion++;
    }

    public long getCurrentlyEnabledVersion() {
        return this.currentlyEnabledVersion;
    }

    public boolean isUsingProfile(final DebugScreenProfile profile) {
        return this.profile == profile;
    }

    public void save() {
        SerializedOptions serializedOptions = new SerializedOptions(Optional.ofNullable(this.profile), this.profile == null ? Optional.of(this.allStatuses) : Optional.empty());
        try {
            FileUtils.writeStringToFile(this.debugProfileFile, ((JsonElement) this.codec.encodeStart(JsonOps.INSTANCE, serializedOptions).getOrThrow()).toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("Failed to save debug profile file {}", this.debugProfileFile, e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugScreenEntryList$SerializedOptions.class */
    public static final class SerializedOptions extends Record {
        private final Optional<DebugScreenProfile> profile;
        private final Optional<Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus>> custom;
        private static final Codec<Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus>> CUSTOM_ENTRIES_CODEC = Codec.unboundedMap(ResourceKey.codec(ClientRegistries.DEBUG_SCREEN_ENTRY), DebugScreenEntryStatus.CODEC);
        public static final Codec<SerializedOptions> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(DebugScreenProfile.CODEC.optionalFieldOf("profile").forGetter((v0) -> {
                return v0.profile();
            }), CUSTOM_ENTRIES_CODEC.optionalFieldOf("custom").forGetter((v0) -> {
                return v0.custom();
            })).apply(i, SerializedOptions::new);
        });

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.debug.DebugScreenEntryList.SerializedOptions.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.debug.DebugScreenEntryList.SerializedOptions.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.debug.DebugScreenEntryList.SerializedOptions.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.debug.DebugScreenEntryList.SerializedOptions.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.debug.DebugScreenEntryList.SerializedOptions.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.debug.DebugScreenEntryList.SerializedOptions.equals(java.lang.Object):boolean");
        }

        private SerializedOptions(Optional<DebugScreenProfile> profile, Optional<Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus>> custom) {
            this.profile = profile;
            this.custom = custom;
        }

        public Optional<DebugScreenProfile> profile() {
            return this.profile;
        }

        public Optional<Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus>> custom() {
            return this.custom;
        }
    }
}

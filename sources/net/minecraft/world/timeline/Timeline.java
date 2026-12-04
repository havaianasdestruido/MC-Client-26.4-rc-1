package net.minecraft.world.timeline;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.KeyframeTrack;
import net.minecraft.util.Util;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.clock.ClockTimeMarker;
import net.minecraft.world.clock.WorldClock;

/* loaded from: client (1).jar:net/minecraft/world/timeline/Timeline.class */
public class Timeline {
    public static final Codec<Holder<Timeline>> CODEC = RegistryCodecs.holder(Registries.TIMELINE);
    private static final Codec<Map<EnvironmentAttribute<?>, AttributeTrack<?, ?>>> TRACKS_CODEC = Codec.dispatchedMap(EnvironmentAttributes.CODEC, Util.memoize(AttributeTrack::createCodec));
    public static final Codec<Timeline> DIRECT_CODEC = RecordCodecBuilder.create(i -> {
        return i.group(WorldClock.CODEC.fieldOf("clock").forGetter(t -> {
            return t.clock;
        }), ExtraCodecs.POSITIVE_INT.optionalFieldOf("period_ticks").forGetter(t2 -> {
            return t2.periodTicks;
        }), TRACKS_CODEC.optionalFieldOf("tracks", Map.of()).forGetter(t3 -> {
            return t3.tracks;
        }), Codec.unboundedMap(ClockTimeMarker.KEY_CODEC, TimeMarkerInfo.CODEC).optionalFieldOf("time_markers", Map.of()).forGetter(t4 -> {
            return t4.timeMarkers;
        })).apply(i, Timeline::new);
    }).validate(Timeline::validateInternal);
    public static final Codec<Timeline> NETWORK_CODEC = DIRECT_CODEC.xmap(Timeline::filterSyncableTracks, Timeline::filterSyncableTracks);
    private final Holder<WorldClock> clock;
    private final Optional<Integer> periodTicks;
    private final Map<EnvironmentAttribute<?>, AttributeTrack<?, ?>> tracks;
    private final Map<ResourceKey<ClockTimeMarker>, TimeMarkerInfo> timeMarkers;

    private static Timeline filterSyncableTracks(final Timeline timeline) {
        Map<EnvironmentAttribute<?>, AttributeTrack<?, ?>> syncableTracks = Map.copyOf(Maps.filterKeys(timeline.tracks, (v0) -> {
            return v0.isSyncable();
        }));
        return new Timeline(timeline.clock, timeline.periodTicks, syncableTracks, timeline.timeMarkers);
    }

    private Timeline(final Holder<WorldClock> clock, final Optional<Integer> periodTicks, final Map<EnvironmentAttribute<?>, AttributeTrack<?, ?>> tracks, final Map<ResourceKey<ClockTimeMarker>, TimeMarkerInfo> timeMarkers) {
        this.clock = clock;
        this.periodTicks = periodTicks;
        this.tracks = tracks;
        this.timeMarkers = timeMarkers;
    }

    public static void validateRegistry(final Registry<Timeline> timelines, final Map<ResourceKey<?>, Exception> loadingErrors) {
        HashMultimap create = HashMultimap.create();
        timelines.listElements().forEach(timeline -> {
            Holder<WorldClock> clock = ((Timeline) timeline.value()).clock();
            for (ResourceKey<ClockTimeMarker> timeMarker : ((Timeline) timeline.value()).timeMarkers.keySet()) {
                if (!create.put(clock, timeMarker)) {
                    loadingErrors.put(timeline.key(), new IllegalStateException(String.valueOf(timeMarker) + " was defined multiple times in " + clock.getRegisteredName()));
                }
            }
        });
    }

    /* JADX WARN: Removed duplicated region for block: B:9:0x0035  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static com.mojang.serialization.DataResult<net.minecraft.world.timeline.Timeline> validateInternal(final net.minecraft.world.timeline.Timeline r5) {
        /*
            r0 = r5
            java.util.Optional<java.lang.Integer> r0 = r0.periodTicks
            boolean r0 = r0.isEmpty()
            if (r0 == 0) goto Lf
            r0 = r5
            com.mojang.serialization.DataResult r0 = com.mojang.serialization.DataResult.success(r0)
            return r0
        Lf:
            r0 = r5
            java.util.Optional<java.lang.Integer> r0 = r0.periodTicks
            java.lang.Object r0 = r0.get()
            java.lang.Integer r0 = (java.lang.Integer) r0
            int r0 = r0.intValue()
            r6 = r0
            r0 = r5
            java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.clock.ClockTimeMarker>, net.minecraft.world.timeline.Timeline$TimeMarkerInfo> r0 = r0.timeMarkers
            java.util.Set r0 = r0.entrySet()
            java.util.Iterator r0 = r0.iterator()
            r7 = r0
        L2c:
            r0 = r7
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto L66
            r0 = r7
            java.lang.Object r0 = r0.next()
            java.util.Map$Entry r0 = (java.util.Map.Entry) r0
            r8 = r0
            r0 = r8
            java.lang.Object r0 = r0.getValue()
            net.minecraft.world.timeline.Timeline$TimeMarkerInfo r0 = (net.minecraft.world.timeline.Timeline.TimeMarkerInfo) r0
            int r0 = r0.ticks()
            r9 = r0
            r0 = r9
            if (r0 < 0) goto L58
            r0 = r9
            r1 = r6
            if (r0 < r1) goto L63
        L58:
            r0 = r8
            r1 = r6
            com.mojang.serialization.DataResult<net.minecraft.world.timeline.Timeline> r0 = () -> { // java.util.function.Supplier.get():java.lang.Object
                return lambda$validateInternal$0(r0, r1);
            }
            com.mojang.serialization.DataResult r0 = com.mojang.serialization.DataResult.error(r0)
            return r0
        L63:
            goto L2c
        L66:
            r0 = r5
            com.mojang.serialization.DataResult r0 = com.mojang.serialization.DataResult.success(r0)
            r7 = r0
            r0 = r5
            java.util.Map<net.minecraft.world.attribute.EnvironmentAttribute<?>, net.minecraft.world.timeline.AttributeTrack<?, ?>> r0 = r0.tracks
            java.util.Collection r0 = r0.values()
            java.util.Iterator r0 = r0.iterator()
            r8 = r0
        L7a:
            r0 = r8
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto La3
            r0 = r8
            java.lang.Object r0 = r0.next()
            net.minecraft.world.timeline.AttributeTrack r0 = (net.minecraft.world.timeline.AttributeTrack) r0
            r9 = r0
            r0 = r7
            com.mojang.serialization.DataResult<net.minecraft.world.timeline.Timeline> r1 = (v0, v1) -> { // java.util.function.BiFunction.apply(java.lang.Object, java.lang.Object):java.lang.Object
                return lambda$validateInternal$1(v0, v1);
            }
            r2 = r9
            r3 = r6
            com.mojang.serialization.DataResult r2 = net.minecraft.world.timeline.AttributeTrack.validatePeriod(r2, r3)
            com.mojang.serialization.DataResult r0 = r0.apply2stable(r1, r2)
            r7 = r0
            goto L7a
        La3:
            r0 = r7
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.timeline.Timeline.validateInternal(net.minecraft.world.timeline.Timeline):com.mojang.serialization.DataResult");
    }

    public static Builder builder(final Holder<WorldClock> clock) {
        return new Builder(clock);
    }

    public int getPeriodCount(final ClockManager clockManager) {
        if (this.periodTicks.isEmpty()) {
            return 0;
        }
        long totalTicks = getTotalTicks(clockManager);
        return (int) (totalTicks / this.periodTicks.get().intValue());
    }

    public long getCurrentTicks(final ClockManager clockManager) {
        long totalTicks = getTotalTicks(clockManager);
        if (this.periodTicks.isEmpty()) {
            return totalTicks;
        }
        return totalTicks % this.periodTicks.get().intValue();
    }

    public long getTotalTicks(final ClockManager clockManager) {
        return clockManager.getInstance(this.clock).totalTicks();
    }

    public Holder<WorldClock> clock() {
        return this.clock;
    }

    public Optional<Integer> periodTicks() {
        return this.periodTicks;
    }

    public void registerTimeMarkers(final BiConsumer<ResourceKey<ClockTimeMarker>, ClockTimeMarker> output) {
        for (Map.Entry<ResourceKey<ClockTimeMarker>, TimeMarkerInfo> entry : this.timeMarkers.entrySet()) {
            TimeMarkerInfo info = entry.getValue();
            output.accept(entry.getKey(), new ClockTimeMarker(this.clock, info.ticks, this.periodTicks, info.showInCommands));
        }
    }

    public Set<EnvironmentAttribute<?>> attributes() {
        return this.tracks.keySet();
    }

    public <Value> AttributeTrackSampler<Value, ?> createTrackSampler(final EnvironmentAttribute<Value> attribute, final ClockManager clockManager) {
        AttributeTrack<?, ?> attributeTrack = this.tracks.get(attribute);
        if (attributeTrack == null) {
            throw new IllegalStateException("Timeline has no track for " + String.valueOf(attribute));
        }
        return (AttributeTrackSampler<Value, ?>) attributeTrack.bakeSampler(attribute, this.clock, this.periodTicks, clockManager);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/timeline/Timeline$TimeMarkerInfo.class */
    public static final class TimeMarkerInfo extends Record {
        private final int ticks;
        private final boolean showInCommands;
        private static final Codec<TimeMarkerInfo> FULL_CODEC = RecordCodecBuilder.create(i -> {
            return i.group(ExtraCodecs.NON_NEGATIVE_INT.fieldOf("ticks").forGetter((v0) -> {
                return v0.ticks();
            }), Codec.BOOL.optionalFieldOf("show_in_commands", false).forGetter((v0) -> {
                return v0.showInCommands();
            })).apply(i, (v1, v2) -> {
                return new TimeMarkerInfo(v1, v2);
            });
        });
        public static final Codec<TimeMarkerInfo> CODEC = Codec.either(ExtraCodecs.NON_NEGATIVE_INT, FULL_CODEC).xmap(either -> {
            return (TimeMarkerInfo) either.map(t -> {
                return new TimeMarkerInfo(t.intValue(), false);
            }, t2 -> {
                return t2;
            });
        }, timeMarker -> {
            return timeMarker.showInCommands ? Either.right(timeMarker) : Either.left(Integer.valueOf(timeMarker.ticks));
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.timeline.Timeline.TimeMarkerInfo.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.timeline.Timeline.TimeMarkerInfo.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.timeline.Timeline.TimeMarkerInfo.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.timeline.Timeline.TimeMarkerInfo.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.timeline.Timeline.TimeMarkerInfo.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.timeline.Timeline.TimeMarkerInfo.equals(java.lang.Object):boolean");
        }

        private TimeMarkerInfo(int ticks, boolean showInCommands) {
            this.ticks = ticks;
            this.showInCommands = showInCommands;
        }

        public int ticks() {
            return this.ticks;
        }

        public boolean showInCommands() {
            return this.showInCommands;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/timeline/Timeline$Builder.class */
    public static class Builder {
        private final Holder<WorldClock> clock;
        private Optional<Integer> periodTicks = Optional.empty();
        private final ImmutableMap.Builder<EnvironmentAttribute<?>, AttributeTrack<?, ?>> tracks = ImmutableMap.builder();
        private final ImmutableMap.Builder<ResourceKey<ClockTimeMarker>, TimeMarkerInfo> timeMarkers = ImmutableMap.builder();

        private Builder(final Holder<WorldClock> clock) {
            this.clock = clock;
        }

        public Builder setPeriodTicks(final int periodTicks) {
            this.periodTicks = Optional.of(Integer.valueOf(periodTicks));
            return this;
        }

        /* JADX WARN: Multi-variable type inference failed */
        public <Value, Argument> Builder addModifierTrack(final EnvironmentAttribute<Value> attribute, final AttributeModifier<Value, Argument> modifier, final Consumer<KeyframeTrack.Builder<Argument>> builder) {
            attribute.type().checkAllowedModifier(modifier);
            KeyframeTrack.Builder<Argument> argumentTrack = new KeyframeTrack.Builder<>();
            builder.accept(argumentTrack);
            this.tracks.put(attribute, new AttributeTrack(modifier, argumentTrack.build()));
            return this;
        }

        public <Value> Builder addTrack(final EnvironmentAttribute<Value> attribute, final Consumer<KeyframeTrack.Builder<Value>> builder) {
            return addModifierTrack(attribute, AttributeModifier.override(), builder);
        }

        public Builder addTimeMarker(final ResourceKey<ClockTimeMarker> id, final int ticks) {
            return addTimeMarker(id, ticks, false);
        }

        public Builder addTimeMarker(final ResourceKey<ClockTimeMarker> id, final int ticks, final boolean showInCommands) {
            this.timeMarkers.put(id, new TimeMarkerInfo(ticks, showInCommands));
            return this;
        }

        public Timeline build() {
            return new Timeline(this.clock, this.periodTicks, this.tracks.build(), this.timeMarkers.build());
        }
    }
}

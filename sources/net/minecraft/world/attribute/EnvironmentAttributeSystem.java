package net.minecraft.world.attribute;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.DevUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributeLayer;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.WeatherAttributes;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.timeline.Timeline;

/* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeSystem.class */
public class EnvironmentAttributeSystem implements EnvironmentAttributeReader {
    private final Map<EnvironmentAttribute<?>, ValueSampler<?>> attributeSamplers = new Reference2ObjectOpenHashMap();

    /*  JADX ERROR: Dependency scan failed at insn: 0x000D: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x000D: INVOKE_CUSTOM, method: net.minecraft.world.attribute.EnvironmentAttributeSystem.describeModifier(net.minecraft.world.attribute.EnvironmentAttribute<Value>, net.minecraft.world.attribute.EnvironmentAttributeLayer<Value>, net.minecraft.world.phys.Vec3):java.lang.String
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
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    private static <Value> java.lang.String describeModifier(net.minecraft.world.attribute.EnvironmentAttribute<Value> r4, net.minecraft.world.attribute.EnvironmentAttributeLayer<Value> r5, net.minecraft.world.phys.Vec3 r6) {
        /*
            r0 = r5
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r7 = r0
            r0 = 0
            r8 = r0
            r0 = r7
            r1 = r8
            // decode failed: Can't encode constant CLASS as encoded value
            long r0 = r0 % r1
            r1 = -1
            r2 = r4
            r4 = r2
            r-1[r0] = r1
            r-1 = r7
            net.minecraft.world.attribute.EnvironmentAttributeSystem$ConstantLayer r-1 = (net.minecraft.world.attribute.EnvironmentAttributeSystem.ConstantLayer) r-1
            r9 = r-1
            r-1 = r4
            r-1.type()
            r0 = r9
            net.minecraft.world.attribute.EnvironmentAttributeMap$Entry r0 = r0.entry()
            net.minecraft.world.attribute.modifier.AttributeModifier r0 = r0.modifier()
            r1 = r9
            net.minecraft.world.attribute.EnvironmentAttributeMap$Entry r1 = r1.entry()
            java.lang.Object r1 = r1.argument()
            net.minecraft.world.attribute.EnvironmentAttributeDebugFormat.describeModifier(r-1, r0, r1)
            goto L83
            r0 = r7
            net.minecraft.world.timeline.AttributeTrackSampler r0 = (net.minecraft.world.timeline.AttributeTrackSampler) r0
            r10 = r0
            r0 = r4
            net.minecraft.world.attribute.AttributeType r0 = r0.type()
            r1 = r10
            net.minecraft.world.attribute.modifier.AttributeModifier r1 = r1.modifier()
            r2 = r10
            java.lang.Object r2 = r2.sampleArgument()
            java.lang.String r0 = net.minecraft.world.attribute.EnvironmentAttributeDebugFormat.describeModifier(r0, r1, r2)
            goto L83
            r1 = r7
            net.minecraft.world.attribute.EnvironmentAttributeSystem$BiomeLayer r1 = (net.minecraft.world.attribute.EnvironmentAttributeSystem.BiomeLayer) r1
            r11 = r1
            r1 = r6
            if (r1 != 0) goto L72
            r1 = 3
            r8 = r1
            goto L6
            r1 = r4
            r2 = r11
            r3 = r6
            net.minecraft.core.Holder r2 = r2.biomeAt(r3)
            java.lang.String r1 = describeBiomeModifier(r1, r2)
            goto L83
            r2 = 0
            goto L83
            return r-1
            r-1 = 1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.EnvironmentAttributeSystem.describeModifier(net.minecraft.world.attribute.EnvironmentAttribute, net.minecraft.world.attribute.EnvironmentAttributeLayer, net.minecraft.world.phys.Vec3):java.lang.String");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x000B: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x000B: INVOKE_CUSTOM, method: net.minecraft.world.attribute.EnvironmentAttributeSystem.kindName(net.minecraft.world.attribute.EnvironmentAttributeLayer<?>):java.lang.String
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
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    private static java.lang.String kindName(net.minecraft.world.attribute.EnvironmentAttributeLayer<?> r5) {
        /*
            r0 = r5
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r6 = r0
            r0 = 0
            r7 = r0
            r0 = r6
            r1 = r7
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = r7
            r3 = 1
            r2 = r2[r3]
            char r1 = r1[r2]
            r5 = r1
            r6 = r0
            r8 = r-1
            java.lang.MatchException r-1 = new java.lang.MatchException
            r0 = r-1
            r1 = 0
            r2 = 0
            r0.<init>(r1, r2)
            throw r-1
            java.lang.String r0 = "Timeline"
            goto L55
            java.lang.String r1 = "Biome"
            goto L55
            java.lang.String r2 = "Constant"
            goto L55
            java.lang.String r3 = "Time-based"
            goto L55
            java.lang.String r4 = "Positional"
            return r0
            r0 = 1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.EnvironmentAttributeSystem.kindName(net.minecraft.world.attribute.EnvironmentAttributeLayer):java.lang.String");
    }

    private EnvironmentAttributeSystem(final Map<EnvironmentAttribute<?>, List<EnvironmentAttributeLayer<?>>> layersByAttribute) {
        layersByAttribute.forEach(attribute, layers -> {
            this.attributeSamplers.put(attribute, bakeLayerSampler(attribute, layers));
        });
    }

    /* JADX WARN: Multi-variable type inference failed */
    private <Value> ValueSampler<Value> bakeLayerSampler(final EnvironmentAttribute<Value> attribute, final List<? extends EnvironmentAttributeLayer<?>> untypedLayers) {
        List<EnvironmentAttributeLayer<Value>> layers = new ArrayList<>(untypedLayers);
        Value constantBaseValue = attribute.defaultValue();
        while (!SharedConstants.DEBUG_ENABLED && !DevUtil.IS_RUNNING_IN_IDE && !layers.isEmpty()) {
            Object first = layers.getFirst();
            if (!(first instanceof EnvironmentAttributeLayer.Constant)) {
                break;
            }
            EnvironmentAttributeLayer.Constant<Value> constantLayer = (EnvironmentAttributeLayer.Constant) first;
            constantBaseValue = constantLayer.applyConstant(constantBaseValue);
            layers.removeFirst();
        }
        boolean isAffectedByPosition = layers.stream().anyMatch(layer -> {
            return layer instanceof EnvironmentAttributeLayer.Positional;
        });
        return new ValueSampler<>(attribute, constantBaseValue, List.copyOf(layers), isAffectedByPosition);
    }

    public static Builder builder() {
        return new Builder();
    }

    private static void addStaticLayers(final Builder builder, final LevelAccessor level) {
        HolderLookup.Provider registries = level.registryAccess();
        addDimensionLayer(builder, level.dimensionType());
        addBiomeLayer(builder, registries.lookupOrThrow((ResourceKey) Registries.BIOME), level);
    }

    private static void addDynamicLayers(final Builder builder, final Level level) {
        ClockManager clockManager = level.clockManager();
        level.dimensionType().timelines().forEach(timeline -> {
            builder.addTimelineLayer(timeline, clockManager);
        });
        if (level.canHaveWeather()) {
            WeatherAttributes.addBuiltinLayers(builder, WeatherAttributes.WeatherAccess.from(level));
        }
    }

    private static void addDimensionLayer(final Builder builder, final DimensionType dimensionType) {
        builder.addConstantLayer(dimensionType.attributes());
    }

    private static void addBiomeLayer(final Builder builder, final HolderLookup<Biome> biomes, final BiomeResolver biomeResolver) {
        biomes.listElements().flatMap(biome -> {
            return ((Biome) biome.value()).getAttributes().keySet().stream();
        }).distinct().forEach(attribute -> {
            addBiomeLayerForAttribute(builder, attribute, biomeResolver);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <Value> void addBiomeLayerForAttribute(final Builder builder, final EnvironmentAttribute<Value> attribute, final BiomeResolver biomeResolver) {
        builder.addPositionalLayer(attribute, new BiomeLayer(attribute, biomeResolver));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeSystem$ConstantLayer.class */
    public static final class ConstantLayer<Value> extends Record implements EnvironmentAttributeLayer.Constant<Value> {
        private final EnvironmentAttributeMap.Entry<Value, ?> entry;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.attribute.EnvironmentAttributeSystem.ConstantLayer.toString():java.lang.String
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.EnvironmentAttributeSystem.ConstantLayer.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.attribute.EnvironmentAttributeSystem.ConstantLayer.hashCode():int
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.EnvironmentAttributeSystem.ConstantLayer.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.attribute.EnvironmentAttributeSystem.ConstantLayer.equals(java.lang.Object):boolean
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
                r2 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.EnvironmentAttributeSystem.ConstantLayer.equals(java.lang.Object):boolean");
        }

        private ConstantLayer(EnvironmentAttributeMap.Entry<Value, ?> entry) {
            this.entry = entry;
        }

        public EnvironmentAttributeMap.Entry<Value, ?> entry() {
            return this.entry;
        }

        @Override // net.minecraft.world.attribute.EnvironmentAttributeLayer.Constant
        public Value applyConstant(final Value baseValue) {
            return this.entry.applyModifier(baseValue);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeSystem$BiomeLayer.class */
    public static final class BiomeLayer<Value> extends Record implements EnvironmentAttributeLayer.Positional<Value> {
        private final EnvironmentAttribute<Value> attribute;
        private final BiomeResolver biomeResolver;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.attribute.EnvironmentAttributeSystem.BiomeLayer.toString():java.lang.String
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.EnvironmentAttributeSystem.BiomeLayer.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.attribute.EnvironmentAttributeSystem.BiomeLayer.hashCode():int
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.EnvironmentAttributeSystem.BiomeLayer.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.attribute.EnvironmentAttributeSystem.BiomeLayer.equals(java.lang.Object):boolean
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
                r2 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.EnvironmentAttributeSystem.BiomeLayer.equals(java.lang.Object):boolean");
        }

        private BiomeLayer(EnvironmentAttribute<Value> attribute, BiomeResolver biomeResolver) {
            this.attribute = attribute;
            this.biomeResolver = biomeResolver;
        }

        public EnvironmentAttribute<Value> attribute() {
            return this.attribute;
        }

        public BiomeResolver biomeResolver() {
            return this.biomeResolver;
        }

        @Override // net.minecraft.world.attribute.EnvironmentAttributeLayer.Positional
        public Value applyPositional(final Value baseValue, final Vec3 pos, final SpatialAttributeInterpolator biomeWeights) {
            if (biomeWeights != null && this.attribute.isSpatiallyInterpolated()) {
                return (Value) biomeWeights.applyAttributeLayer(this.attribute, baseValue);
            }
            return (Value) biomeAt(pos).value().getAttributes().applyModifier(this.attribute, baseValue);
        }

        private Holder<Biome> biomeAt(final Vec3 pos) {
            return this.biomeResolver.getBiome(Mth.floor(pos.x), Mth.floor(pos.y), Mth.floor(pos.z));
        }
    }

    public void invalidateTickCache() {
        this.attributeSamplers.values().forEach((v0) -> {
            v0.invalidateTickCache();
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setLayerDisabled(final EnvironmentAttribute<?> attribute, final int layerIndex, final boolean disabled) {
        ValueSampler<?> sampler = getValueSampler(attribute);
        if (sampler != null) {
            sampler.setLayerDisabled(layerIndex, disabled);
        }
    }

    private <Value> ValueSampler<Value> getValueSampler(final EnvironmentAttribute<Value> attribute) {
        return (ValueSampler<Value>) this.attributeSamplers.get(attribute);
    }

    @Override // net.minecraft.world.attribute.EnvironmentAttributeReader
    public <Value> Value getDimensionValue(final EnvironmentAttribute<Value> attribute) {
        if (DevUtil.IS_RUNNING_IN_IDE && attribute.isPositional()) {
            throw new IllegalStateException("Position must always be provided for positional attribute " + String.valueOf(attribute));
        }
        ValueSampler<Value> sampler = getValueSampler(attribute);
        if (sampler == null) {
            return attribute.defaultValue();
        }
        return sampler.getDimensionValue();
    }

    @Override // net.minecraft.world.attribute.EnvironmentAttributeReader
    public <Value> Value getValue(final EnvironmentAttribute<Value> attribute, final Vec3 pos, final SpatialAttributeInterpolator biomeInterpolator) {
        ValueSampler<Value> sampler = getValueSampler(attribute);
        if (sampler == null) {
            return attribute.defaultValue();
        }
        return sampler.getValue(pos, biomeInterpolator);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public <Value> EnvironmentAttributeLayerValues getValuePerLayer(final EnvironmentAttribute<Value> attribute, final Vec3 pos, final SpatialAttributeInterpolator biomeInterpolator) {
        ValueSampler<Value> sampler = getValueSampler(attribute);
        if (sampler == null) {
            return new EnvironmentAttributeLayerValues(List.of(), attribute.defaultValue());
        }
        return sampler.getValuePerLayer(attribute.isPositional() ? pos : null, biomeInterpolator);
    }

    @VisibleForTesting
    <Value> Value getConstantBaseValue(final EnvironmentAttribute<Value> attribute) {
        ValueSampler<Value> sampler = getValueSampler(attribute);
        return sampler != null ? ((ValueSampler) sampler).baseValue : attribute.defaultValue();
    }

    @VisibleForTesting
    boolean isAffectedByPosition(final EnvironmentAttribute<?> attribute) {
        ValueSampler<?> sampler = getValueSampler(attribute);
        return sampler != null && ((ValueSampler) sampler).isAffectedByPosition;
    }

    /* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeSystem$Builder.class */
    public static class Builder {
        private final Map<EnvironmentAttribute<?>, List<EnvironmentAttributeLayer<?>>> layersByAttribute = new HashMap();

        private Builder() {
        }

        public Builder addDefaultLayers(final Level level) {
            addStaticLayers(level);
            addDynamicLayers(level);
            return this;
        }

        public Builder addStaticLayers(final LevelAccessor level) {
            EnvironmentAttributeSystem.addStaticLayers(this, level);
            return this;
        }

        public Builder addDynamicLayers(final Level level) {
            EnvironmentAttributeSystem.addDynamicLayers(this, level);
            return this;
        }

        public Builder addConstantLayer(final EnvironmentAttributeMap attributeMap) {
            for (EnvironmentAttribute<?> attribute : attributeMap.keySet()) {
                addConstantEntry(attribute, attributeMap);
            }
            return this;
        }

        private <Value> Builder addConstantEntry(final EnvironmentAttribute<Value> attribute, final EnvironmentAttributeMap attributeMap) {
            EnvironmentAttributeMap.Entry<Value, ?> entry = attributeMap.get(attribute);
            if (entry == null) {
                throw new IllegalArgumentException("Missing attribute " + String.valueOf(attribute));
            }
            return addConstantLayer(attribute, new ConstantLayer(entry));
        }

        public <Value> Builder addConstantLayer(final EnvironmentAttribute<Value> attribute, final EnvironmentAttributeLayer.Constant<Value> layer) {
            return addLayer(attribute, layer);
        }

        public <Value> Builder addTimeBasedLayer(final EnvironmentAttribute<Value> attribute, final EnvironmentAttributeLayer.TimeBased<Value> layer) {
            return addLayer(attribute, layer);
        }

        public <Value> Builder addPositionalLayer(final EnvironmentAttribute<Value> attribute, final EnvironmentAttributeLayer.Positional<Value> layer) {
            return addLayer(attribute, layer);
        }

        private <Value> Builder addLayer(final EnvironmentAttribute<Value> attribute, final EnvironmentAttributeLayer<Value> layer) {
            this.layersByAttribute.computeIfAbsent(attribute, t -> {
                return new ArrayList();
            }).add(layer);
            return this;
        }

        public Builder addTimelineLayer(final Holder<Timeline> timeline, final ClockManager clockManager) {
            for (EnvironmentAttribute<?> attribute : timeline.value().attributes()) {
                addTimelineLayerForAttribute(timeline, attribute, clockManager);
            }
            return this;
        }

        private <Value> void addTimelineLayerForAttribute(final Holder<Timeline> timeline, final EnvironmentAttribute<Value> attribute, final ClockManager clockManager) {
            addTimeBasedLayer(attribute, timeline.value().createTrackSampler(attribute, clockManager));
        }

        public EnvironmentAttributeSystem build() {
            return new EnvironmentAttributeSystem(this.layersByAttribute);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeSystem$ValueSampler.class */
    public static class ValueSampler<Value> {
        private final EnvironmentAttribute<Value> attribute;
        private final Value baseValue;
        private List<EnvironmentAttributeLayer<Value>> layers;
        private final List<EnvironmentAttributeLayer<Value>> allLayers;
        private final boolean isAffectedByPosition;
        private Value cachedTickValue;
        private int cacheTickId;
        private IntSet disabledLayers;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0036: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0036: INVOKE_CUSTOM, method: net.minecraft.world.attribute.EnvironmentAttributeSystem.ValueSampler.computeValuePositional(net.minecraft.world.phys.Vec3, net.minecraft.world.attribute.SpatialAttributeInterpolator):Value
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
        private Value computeValuePositional(net.minecraft.world.phys.Vec3 r6, net.minecraft.world.attribute.SpatialAttributeInterpolator r7) {
            /*
                r5 = this;
                r0 = r5
                Value r0 = r0.baseValue
                r8 = r0
                r0 = r5
                java.util.List<net.minecraft.world.attribute.EnvironmentAttributeLayer<Value>> r0 = r0.layers
                java.util.Iterator r0 = r0.iterator()
                r9 = r0
                r0 = r9
                boolean r0 = r0.hasNext()
                if (r0 == 0) goto La1
                r0 = r9
                java.lang.Object r0 = r0.next()
                net.minecraft.world.attribute.EnvironmentAttributeLayer r0 = (net.minecraft.world.attribute.EnvironmentAttributeLayer) r0
                r10 = r0
                r0 = r10
                r1 = r0
                java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
                r11 = r0
                r0 = 0
                r12 = r0
                r0 = r11
                r1 = r12
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = r5
                r3 = -1
                r4 = r6
                short r3 = r3[r4]
                r5 = r3
                java.lang.MatchException r3 = new java.lang.MatchException
                r4 = r3
                r5 = 0
                r6 = 0
                r4.<init>(r5, r6)
                throw r3
                r0 = r11
                net.minecraft.world.attribute.EnvironmentAttributeLayer$Constant r0 = (net.minecraft.world.attribute.EnvironmentAttributeLayer.Constant) r0
                r13 = r0
                r0 = r13
                r1 = r8
                java.lang.Object r0 = r0.applyConstant(r1)
                goto L99
                r1 = r11
                net.minecraft.world.attribute.EnvironmentAttributeLayer$TimeBased r1 = (net.minecraft.world.attribute.EnvironmentAttributeLayer.TimeBased) r1
                r14 = r1
                r1 = r14
                r2 = r8
                r3 = r5
                int r3 = r3.cacheTickId
                java.lang.Object r1 = r1.applyTimeBased(r2, r3)
                goto L99
                r2 = r11
                net.minecraft.world.attribute.EnvironmentAttributeLayer$Positional r2 = (net.minecraft.world.attribute.EnvironmentAttributeLayer.Positional) r2
                r15 = r2
                r2 = r15
                r3 = r8
                r4 = r6
                java.lang.Object r4 = java.util.Objects.requireNonNull(r4)
                net.minecraft.world.phys.Vec3 r4 = (net.minecraft.world.phys.Vec3) r4
                r5 = r7
                java.lang.Object r2 = r2.applyPositional(r3, r4, r5)
                r8 = r0
                goto Lc
                r0 = r5
                net.minecraft.world.attribute.EnvironmentAttribute<Value> r0 = r0.attribute
                r0 = r8
                r-1.sanitizeValue(r0)
                return r-1
                r-1 = 1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.EnvironmentAttributeSystem.ValueSampler.computeValuePositional(net.minecraft.world.phys.Vec3, net.minecraft.world.attribute.SpatialAttributeInterpolator):java.lang.Object");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0031: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0031: INVOKE_CUSTOM, method: net.minecraft.world.attribute.EnvironmentAttributeSystem.ValueSampler.computeValueNotPositional():Value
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
        private Value computeValueNotPositional() {
            /*
                r5 = this;
                r0 = r5
                Value r0 = r0.baseValue
                r6 = r0
                r0 = r5
                java.util.List<net.minecraft.world.attribute.EnvironmentAttributeLayer<Value>> r0 = r0.layers
                java.util.Iterator r0 = r0.iterator()
                r7 = r0
                r0 = r7
                boolean r0 = r0.hasNext()
                if (r0 == 0) goto L8e
                r0 = r7
                java.lang.Object r0 = r0.next()
                net.minecraft.world.attribute.EnvironmentAttributeLayer r0 = (net.minecraft.world.attribute.EnvironmentAttributeLayer) r0
                r8 = r0
                r0 = r8
                r1 = r0
                java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
                r9 = r0
                r0 = 0
                r10 = r0
                r0 = r9
                r1 = r10
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = r5
                r3 = -1
                r4 = r7
                r5 = r4
                r6 = r3
                java.lang.MatchException r3 = new java.lang.MatchException
                r4 = r3
                r5 = 0
                r6 = 0
                r4.<init>(r5, r6)
                throw r3
                r0 = r9
                net.minecraft.world.attribute.EnvironmentAttributeLayer$Constant r0 = (net.minecraft.world.attribute.EnvironmentAttributeLayer.Constant) r0
                r11 = r0
                r0 = r11
                r1 = r6
                java.lang.Object r0 = r0.applyConstant(r1)
                goto L86
                r1 = r9
                net.minecraft.world.attribute.EnvironmentAttributeLayer$TimeBased r1 = (net.minecraft.world.attribute.EnvironmentAttributeLayer.TimeBased) r1
                r12 = r1
                r1 = r12
                r2 = r6
                r3 = r5
                int r3 = r3.cacheTickId
                java.lang.Object r1 = r1.applyTimeBased(r2, r3)
                goto L86
                r2 = r9
                net.minecraft.world.attribute.EnvironmentAttributeLayer$Positional r2 = (net.minecraft.world.attribute.EnvironmentAttributeLayer.Positional) r2
                r13 = r2
                r2 = r6
                r6 = r0
                goto Lb
                r0 = r5
                net.minecraft.world.attribute.EnvironmentAttribute<Value> r0 = r0.attribute
                r0 = r6
                r-1.sanitizeValue(r0)
                return r-1
                r-1 = 1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.EnvironmentAttributeSystem.ValueSampler.computeValueNotPositional():java.lang.Object");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0061: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0061: INVOKE_CUSTOM, method: net.minecraft.world.attribute.EnvironmentAttributeSystem.ValueSampler.getValuePerLayer(net.minecraft.world.phys.Vec3, net.minecraft.world.attribute.SpatialAttributeInterpolator):net.minecraft.world.attribute.EnvironmentAttributeLayerValues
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
        public net.minecraft.world.attribute.EnvironmentAttributeLayerValues getValuePerLayer(net.minecraft.world.phys.Vec3 r10, net.minecraft.world.attribute.SpatialAttributeInterpolator r11) {
            /*
                Method dump skipped, instructions count: 271
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.EnvironmentAttributeSystem.ValueSampler.getValuePerLayer(net.minecraft.world.phys.Vec3, net.minecraft.world.attribute.SpatialAttributeInterpolator):net.minecraft.world.attribute.EnvironmentAttributeLayerValues");
        }

        private ValueSampler(final EnvironmentAttribute<Value> attribute, final Value baseValue, final List<EnvironmentAttributeLayer<Value>> layers, final boolean isAffectedByPosition) {
            this.attribute = attribute;
            this.baseValue = baseValue;
            this.layers = layers;
            this.allLayers = layers;
            this.isAffectedByPosition = isAffectedByPosition;
        }

        public void invalidateTickCache() {
            this.cachedTickValue = null;
            this.cacheTickId++;
        }

        public Value getDimensionValue() {
            if (this.cachedTickValue != null) {
                return this.cachedTickValue;
            }
            Value result = computeValueNotPositional();
            this.cachedTickValue = result;
            return result;
        }

        public Value getValue(final Vec3 pos, final SpatialAttributeInterpolator biomeInterpolator) {
            if (!this.isAffectedByPosition) {
                return getDimensionValue();
            }
            return computeValuePositional(pos, biomeInterpolator);
        }

        private void setLayerDisabled(final int layerIndex, final boolean disabled) {
            if (this.disabledLayers == null) {
                this.disabledLayers = new IntOpenHashSet();
            }
            if (disabled) {
                this.disabledLayers.add(layerIndex);
            } else {
                this.disabledLayers.remove(layerIndex);
            }
            IntStream filter = IntStream.range(0, this.allLayers.size()).filter(i -> {
                return !this.disabledLayers.contains(i);
            });
            List<EnvironmentAttributeLayer<Value>> list = this.allLayers;
            Objects.requireNonNull(list);
            this.layers = filter.mapToObj(this::get).toList();
            invalidateTickCache();
        }

        private boolean isDisabled(final int layerIndex) {
            return this.disabledLayers != null && this.disabledLayers.contains(layerIndex);
        }
    }

    private static String describeBiomeModifier(final EnvironmentAttribute<?> attribute, final Holder<Biome> biome) {
        EnvironmentAttributeMap.Entry<?, ?> entry = biome.value().getAttributes().get(attribute);
        return biome.getRegisteredName() + (entry != null ? " " + EnvironmentAttributeDebugFormat.describeModifier(attribute.type(), entry.modifier(), entry.argument()) : LocalTime.ROOT_LOCALE);
    }
}

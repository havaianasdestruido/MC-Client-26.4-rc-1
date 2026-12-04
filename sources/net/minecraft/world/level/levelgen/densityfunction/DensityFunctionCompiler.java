package net.minecraft.world.level.levelgen.densityfunction;

import com.mojang.jtracy.TracyClient;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.generator.ConstantFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.CacheFunction;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/DensityFunctionCompiler.class */
public class DensityFunctionCompiler {
    private final DensityFunction.CompileContext context;
    private final Map<DensityFunction, DensitySampler> samplers = new ConcurrentHashMap();
    private final Function<DensityFunction, DensitySampler> optimizeAndCompile = this::optimizeAndCompile;
    private final DfRewriteRule optimizerRule = DfRewriteRule.sequence(new DfRewriteRule(this) { // from class: net.minecraft.world.level.levelgen.densityfunction.DensityFunctionCompiler.1
        final /* synthetic */ DensityFunctionCompiler this$0;

        {
            Objects.requireNonNull(this);
            this.this$0 = this;
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule
        public DensityFunction rewrite(DensityFunction function) {
            DensityFunction function2 = DfRewriteRule.INLINE_REFERENCE.rewrite(function);
            if (function2 instanceof CacheFunction) {
                CacheFunction cache = (CacheFunction) function2;
                return this.this$0.reuseOrPrepareCache(cache);
            }
            return function2.rewriteChildren(this);
        }
    }, DfRewriteRule.SLICE_UNIFORM_AXES);
    private final ReentrantLock compileLock = new ReentrantLock();
    private final Map<DensityFunction, PreparedCache> preparedCaches = new HashMap();
    private int nextCacheId;

    public DensityFunctionCompiler(final DensityFunction.CompileContext context) {
        this.context = context;
    }

    public DensitySampler getSampler(final DensityFunction function) {
        return this.samplers.computeIfAbsent(function, this.optimizeAndCompile);
    }

    private DensityFunction preprocessFunction(final DensityFunction function) {
        if (TracyClient.isAvailable()) {
            return new DfRewriteRule(this) { // from class: net.minecraft.world.level.levelgen.densityfunction.DensityFunctionCompiler.2
                {
                    Objects.requireNonNull(this);
                }

                @Override // net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule
                public DensityFunction rewrite(final DensityFunction function2) {
                    if (function2 instanceof ConstantFunction) {
                        return function2;
                    }
                    return new TracyProfiledFunction(function2.getDebugName(), function2.rewriteChildren(this));
                }
            }.rewrite(function);
        }
        return function;
    }

    private DensitySampler optimizeAndCompile(final DensityFunction function) {
        DensityFunction preprocessedFunction = preprocessFunction(function);
        this.compileLock.lock();
        try {
            DensityFunction optimizedFunction = this.optimizerRule.rewrite(preprocessedFunction);
            DensitySampler compileSampler = optimizedFunction.compileSampler(this.context);
            this.compileLock.unlock();
            return compileSampler;
        } catch (Throwable th) {
            this.compileLock.unlock();
            throw th;
        }
    }

    private DensityFunction reuseOrPrepareCache(final CacheFunction cache) {
        PreparedCache prepared = this.preparedCaches.get(cache.input());
        if (prepared == null) {
            prepared = prepareCache(cache);
            this.preparedCaches.put(cache.input(), prepared);
        }
        return prepared;
    }

    private PreparedCache prepareCache(final CacheFunction cache) {
        int id = this.nextCacheId;
        this.nextCacheId = id + 1;
        DensityFunction input = this.optimizerRule.rewrite(cache.input());
        CachingDensitySampler cachingSampler = new CachingDensitySampler(id, input.compileSampler(this.context));
        return new PreparedCache(id, input.range(), input.domainAxes(), cachingSampler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/DensityFunctionCompiler$PreparedCache.class */
    public static final class PreparedCache extends Record implements DensityFunction {
        private final int id;
        private final Interval range;
        private final int domainAxes;
        private final DensitySampler cachingSampler;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.densityfunction.DensityFunctionCompiler.PreparedCache.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.densityfunction.DensityFunctionCompiler.PreparedCache.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.densityfunction.DensityFunctionCompiler.PreparedCache.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.densityfunction.DensityFunctionCompiler.PreparedCache.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.densityfunction.DensityFunctionCompiler.PreparedCache.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.densityfunction.DensityFunctionCompiler.PreparedCache.equals(java.lang.Object):boolean");
        }

        private PreparedCache(int id, Interval range, int domainAxes, DensitySampler cachingSampler) {
            this.id = id;
            this.range = range;
            this.domainAxes = domainAxes;
            this.cachingSampler = cachingSampler;
        }

        public int id() {
            return this.id;
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
        public Interval range() {
            return this.range;
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
        public int domainAxes() {
            return this.domainAxes;
        }

        public DensitySampler cachingSampler() {
            return this.cachingSampler;
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
        public DensitySampler compileSampler(final DensityFunction.CompileContext context) {
            return this.cachingSampler;
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
        public DensityFunction rewriteChildren(final DfRewriteRule rule) {
            return this;
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
        public MapCodec<PreparedCache> codec() {
            throw new UnsupportedOperationException("PreparedCache should never be encoded");
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
        public String getDebugName() {
            return "cache";
        }
    }
}

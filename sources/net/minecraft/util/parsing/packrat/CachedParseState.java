package net.minecraft.util.parsing.packrat;

import java.util.Objects;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/CachedParseState.class */
public abstract class CachedParseState<S> implements ParseState<S> {
    private final ErrorCollector errorCollector;
    private int nextControlToReturn;
    private PositionCache[] positionCache = new PositionCache[256];
    private final Scope scope = new Scope();
    private SimpleControl[] controlCache = new SimpleControl[16];
    private final CachedParseState<S>.Silent silent = new Silent(this);

    /* JADX INFO: Access modifiers changed from: protected */
    public CachedParseState(final ErrorCollector errorCollector) {
        this.errorCollector = errorCollector;
    }

    @Override // net.minecraft.util.parsing.packrat.ParseState
    public Scope scope() {
        return this.scope;
    }

    @Override // net.minecraft.util.parsing.packrat.ParseState
    public ErrorCollector errorCollector() {
        return this.errorCollector;
    }

    @Override // net.minecraft.util.parsing.packrat.ParseState
    public <T> T parse(final NamedRule<S, T> rule) {
        CacheEntry<?> cacheEntry;
        int markBeforeParse = mark();
        PositionCache positionCache = getCacheForPosition(markBeforeParse);
        int entryIndex = positionCache.findKeyIndex(rule.name());
        if (entryIndex != -1) {
            CacheEntry<T> value = positionCache.getValue(entryIndex);
            if (value != null) {
                if (value == CacheEntry.NEGATIVE) {
                    return null;
                }
                restore(((CacheEntry) value).markAfterParse);
                return ((CacheEntry) value).value;
            }
        } else {
            entryIndex = positionCache.allocateNewEntry(rule.name());
        }
        T result = rule.value().parse(this);
        if (result == null) {
            cacheEntry = CacheEntry.negativeEntry();
        } else {
            int markAfterParse = mark();
            cacheEntry = new CacheEntry<>(result, markAfterParse);
        }
        positionCache.setValue(entryIndex, cacheEntry);
        return result;
    }

    private PositionCache getCacheForPosition(final int index) {
        int currentSize = this.positionCache.length;
        if (index >= currentSize) {
            int newSize = Util.growByHalf(currentSize, index + 1);
            PositionCache[] newCache = new PositionCache[newSize];
            System.arraycopy(this.positionCache, 0, newCache, 0, currentSize);
            this.positionCache = newCache;
        }
        PositionCache result = this.positionCache[index];
        if (result == null) {
            result = new PositionCache();
            this.positionCache[index] = result;
        }
        return result;
    }

    @Override // net.minecraft.util.parsing.packrat.ParseState
    public Control acquireControl() {
        int currentSize = this.controlCache.length;
        if (this.nextControlToReturn >= currentSize) {
            int newSize = Util.growByHalf(currentSize, this.nextControlToReturn + 1);
            SimpleControl[] newControlCache = new SimpleControl[newSize];
            System.arraycopy(this.controlCache, 0, newControlCache, 0, currentSize);
            this.controlCache = newControlCache;
        }
        int controlIndex = this.nextControlToReturn;
        this.nextControlToReturn = controlIndex + 1;
        SimpleControl entry = this.controlCache[controlIndex];
        if (entry == null) {
            entry = new SimpleControl();
            this.controlCache[controlIndex] = entry;
        } else {
            entry.reset();
        }
        return entry;
    }

    @Override // net.minecraft.util.parsing.packrat.ParseState
    public void releaseControl() {
        this.nextControlToReturn--;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/CachedParseState$PositionCache.class */
    public static class PositionCache {
        public static final int ENTRY_STRIDE = 2;
        private static final int NOT_FOUND = -1;
        private Object[] atomCache = new Object[16];
        private int nextKey;

        private PositionCache() {
        }

        public int findKeyIndex(final Atom<?> key) {
            for (int i = 0; i < this.nextKey; i += 2) {
                if (this.atomCache[i] == key) {
                    return i;
                }
            }
            return -1;
        }

        public int allocateNewEntry(final Atom<?> key) {
            int newKeyIndex = this.nextKey;
            this.nextKey += 2;
            int newValueIndex = newKeyIndex + 1;
            int currentSize = this.atomCache.length;
            if (newValueIndex >= currentSize) {
                int newSize = Util.growByHalf(currentSize, newValueIndex + 1);
                Object[] newCache = new Object[newSize];
                System.arraycopy(this.atomCache, 0, newCache, 0, currentSize);
                this.atomCache = newCache;
            }
            this.atomCache[newKeyIndex] = key;
            return newKeyIndex;
        }

        public <T> CacheEntry<T> getValue(final int keyIndex) {
            return (CacheEntry) this.atomCache[keyIndex + 1];
        }

        public void setValue(final int keyIndex, final CacheEntry<?> entry) {
            this.atomCache[keyIndex + 1] = entry;
        }
    }

    @Override // net.minecraft.util.parsing.packrat.ParseState
    public ParseState<S> silent() {
        return this.silent;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/CachedParseState$CacheEntry.class */
    public static final class CacheEntry<T> extends Record {
        private final T value;
        private final int markAfterParse;
        public static final CacheEntry<?> NEGATIVE = new CacheEntry<>(null, -1);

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.parsing.packrat.CachedParseState.CacheEntry.toString():java.lang.String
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.parsing.packrat.CachedParseState.CacheEntry.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.parsing.packrat.CachedParseState.CacheEntry.hashCode():int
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.parsing.packrat.CachedParseState.CacheEntry.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.util.parsing.packrat.CachedParseState.CacheEntry.equals(java.lang.Object):boolean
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
                r2 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.parsing.packrat.CachedParseState.CacheEntry.equals(java.lang.Object):boolean");
        }

        private CacheEntry(T value, int markAfterParse) {
            this.value = value;
            this.markAfterParse = markAfterParse;
        }

        public T value() {
            return this.value;
        }

        public int markAfterParse() {
            return this.markAfterParse;
        }

        public static <T> CacheEntry<T> negativeEntry() {
            return (CacheEntry<T>) NEGATIVE;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/CachedParseState$Silent.class */
    private class Silent implements ParseState<S> {
        private final ErrorCollector silentCollector;
        final /* synthetic */ CachedParseState this$0;

        private Silent(final CachedParseState this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.silentCollector = ErrorCollector.NOP;
        }

        @Override // net.minecraft.util.parsing.packrat.ParseState
        public ErrorCollector errorCollector() {
            return this.silentCollector;
        }

        @Override // net.minecraft.util.parsing.packrat.ParseState
        public Scope scope() {
            return this.this$0.scope();
        }

        @Override // net.minecraft.util.parsing.packrat.ParseState
        public <T> T parse(final NamedRule<S, T> rule) {
            return (T) this.this$0.parse(rule);
        }

        @Override // net.minecraft.util.parsing.packrat.ParseState
        public S input() {
            return this.this$0.input();
        }

        @Override // net.minecraft.util.parsing.packrat.ParseState
        public int mark() {
            return this.this$0.mark();
        }

        @Override // net.minecraft.util.parsing.packrat.ParseState
        public void restore(final int mark) {
            this.this$0.restore(mark);
        }

        @Override // net.minecraft.util.parsing.packrat.ParseState
        public Control acquireControl() {
            return this.this$0.acquireControl();
        }

        @Override // net.minecraft.util.parsing.packrat.ParseState
        public void releaseControl() {
            this.this$0.releaseControl();
        }

        @Override // net.minecraft.util.parsing.packrat.ParseState
        public ParseState<S> silent() {
            return this;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/CachedParseState$SimpleControl.class */
    public static class SimpleControl implements Control {
        private boolean hasCut;

        private SimpleControl() {
        }

        @Override // net.minecraft.util.parsing.packrat.Control
        public void cut() {
            this.hasCut = true;
        }

        @Override // net.minecraft.util.parsing.packrat.Control
        public boolean hasCut() {
            return this.hasCut;
        }

        public void reset() {
            this.hasCut = false;
        }
    }
}

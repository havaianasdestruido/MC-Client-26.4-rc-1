package net.minecraft.util.thread;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiFunction;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/util/thread/ParallelMapTransform.class */
public class ParallelMapTransform {
    private static final int DEFAULT_TASKS_PER_THREAD = 16;

    public static <K, U, V> CompletableFuture<Map<K, V>> schedule(final Map<K, U> input, final BiFunction<K, U, V> operation, final int maxTaskCount, final Executor executor) {
        SplitterBase<K, U, V> batchedTaskSplitter;
        int inputSize = input.size();
        if (inputSize == 0) {
            return CompletableFuture.completedFuture(Map.of());
        }
        if (inputSize == 1) {
            Map.Entry<K, U> element = input.entrySet().iterator().next();
            K key = element.getKey();
            U value = element.getValue();
            return CompletableFuture.supplyAsync(() -> {
                Object apply = operation.apply(key, value);
                return apply != null ? Map.of(key, apply) : Map.of();
            }, executor);
        }
        if (inputSize <= maxTaskCount) {
            batchedTaskSplitter = new SingleTaskSplitter<>(operation, inputSize);
        } else {
            batchedTaskSplitter = new BatchedTaskSplitter<>(operation, inputSize, maxTaskCount);
        }
        SplitterBase<K, U, V> splitter = batchedTaskSplitter;
        return splitter.scheduleTasks(input, executor);
    }

    public static <K, U, V> CompletableFuture<Map<K, V>> schedule(final Map<K, U> input, final BiFunction<K, U, V> operation, final Executor executor) {
        int maxTaskCount = Util.maxAllowedExecutorThreads() * 16;
        return schedule(input, operation, maxTaskCount, executor);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/thread/ParallelMapTransform$Container.class */
    public static final class Container<K, U, V> extends Record {
        private final BiFunction<K, U, V> operation;
        private final Object[] keys;
        private final Object[] values;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.thread.ParallelMapTransform.Container.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.thread.ParallelMapTransform.Container.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.thread.ParallelMapTransform.Container.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.thread.ParallelMapTransform.Container.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.util.thread.ParallelMapTransform.Container.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.thread.ParallelMapTransform.Container.equals(java.lang.Object):boolean");
        }

        private Container(BiFunction<K, U, V> operation, Object[] keys, Object[] values) {
            this.operation = operation;
            this.keys = keys;
            this.values = values;
        }

        public BiFunction<K, U, V> operation() {
            return this.operation;
        }

        public Object[] keys() {
            return this.keys;
        }

        public Object[] values() {
            return this.values;
        }

        public Container(final BiFunction<K, U, V> operation, final int size) {
            this(operation, new Object[size], new Object[size]);
        }

        public void put(final int index, final K key, final U input) {
            this.keys[index] = key;
            this.values[index] = input;
        }

        private K key(final int index) {
            return (K) this.keys[index];
        }

        private V output(final int index) {
            return (V) this.values[index];
        }

        private U input(final int index) {
            return (U) this.values[index];
        }

        public void applyOperation(final int index) {
            this.values[index] = this.operation.apply(key(index), input(index));
        }

        public void copyOut(final int index, final Map<K, V> output) {
            V value = output(index);
            if (value != null) {
                K key = key(index);
                output.put(key, value);
            }
        }

        public int size() {
            return this.keys.length;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/thread/ParallelMapTransform$SplitterBase.class */
    public static abstract class SplitterBase<K, U, V> {
        private int lastScheduledIndex;
        private int currentIndex;
        private final CompletableFuture<?>[] tasks;
        private int batchIndex;
        private final Container<K, U, V> container;
        static final /* synthetic */ boolean $assertionsDisabled;

        protected abstract int batchSize(int index);

        protected abstract CompletableFuture<?> scheduleBatch(Container<K, U, V> container, int startIndex, int endIndex, Executor executor);

        protected abstract CompletableFuture<Map<K, V>> scheduleFinalOperation(CompletableFuture<?> allTasksDone, Container<K, U, V> container);

        static {
            $assertionsDisabled = !ParallelMapTransform.class.desiredAssertionStatus();
        }

        private SplitterBase(final BiFunction<K, U, V> operation, final int size, final int taskCount) {
            this.container = new Container<>(operation, size);
            this.tasks = new CompletableFuture[taskCount];
        }

        private int pendingBatchSize() {
            return this.currentIndex - this.lastScheduledIndex;
        }

        public CompletableFuture<Map<K, V>> scheduleTasks(final Map<K, U> input, final Executor executor) {
            input.forEach(key, inputValue -> {
                Container<K, U, V> container = this.container;
                int i = this.currentIndex;
                this.currentIndex = i + 1;
                container.put(i, key, inputValue);
                if (pendingBatchSize() == batchSize(this.batchIndex)) {
                    CompletableFuture<?>[] completableFutureArr = this.tasks;
                    int i2 = this.batchIndex;
                    this.batchIndex = i2 + 1;
                    completableFutureArr[i2] = scheduleBatch(this.container, this.lastScheduledIndex, this.currentIndex, executor);
                    this.lastScheduledIndex = this.currentIndex;
                }
            });
            if ($assertionsDisabled || this.currentIndex == this.container.size()) {
                if ($assertionsDisabled || this.lastScheduledIndex == this.currentIndex) {
                    if ($assertionsDisabled || this.batchIndex == this.tasks.length) {
                        return scheduleFinalOperation(CompletableFuture.allOf(this.tasks), this.container);
                    }
                    throw new AssertionError();
                }
                throw new AssertionError();
            }
            throw new AssertionError();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/thread/ParallelMapTransform$SingleTaskSplitter.class */
    public static class SingleTaskSplitter<K, U, V> extends SplitterBase<K, U, V> {
        static final /* synthetic */ boolean $assertionsDisabled;

        static {
            $assertionsDisabled = !ParallelMapTransform.class.desiredAssertionStatus();
        }

        private SingleTaskSplitter(final BiFunction<K, U, V> operation, final int size) {
            super(operation, size, size);
        }

        @Override // net.minecraft.util.thread.ParallelMapTransform.SplitterBase
        protected int batchSize(final int index) {
            return 1;
        }

        @Override // net.minecraft.util.thread.ParallelMapTransform.SplitterBase
        protected CompletableFuture<?> scheduleBatch(final Container<K, U, V> container, final int startIndex, final int endIndex, final Executor executor) {
            if ($assertionsDisabled || startIndex + 1 == endIndex) {
                return CompletableFuture.runAsync(() -> {
                    container.applyOperation(startIndex);
                }, executor);
            }
            throw new AssertionError();
        }

        @Override // net.minecraft.util.thread.ParallelMapTransform.SplitterBase
        protected CompletableFuture<Map<K, V>> scheduleFinalOperation(final CompletableFuture<?> allTasksDone, final Container<K, U, V> container) {
            return (CompletableFuture<U>) allTasksDone.thenApply(ignored -> {
                HashMap hashMap = new HashMap(container.size());
                for (int i = 0; i < container.size(); i++) {
                    container.copyOut(i, hashMap);
                }
                return hashMap;
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/thread/ParallelMapTransform$BatchedTaskSplitter.class */
    public static class BatchedTaskSplitter<K, U, V> extends SplitterBase<K, U, V> {
        private final Map<K, V> result;
        private final int batchSize;
        private final int firstUndersizedBatchIndex;
        static final /* synthetic */ boolean $assertionsDisabled;

        static {
            $assertionsDisabled = !ParallelMapTransform.class.desiredAssertionStatus();
        }

        private BatchedTaskSplitter(final BiFunction<K, U, V> operation, final int size, final int maxTasks) {
            super(operation, size, maxTasks);
            this.result = new HashMap(size);
            this.batchSize = Mth.positiveCeilDiv(size, maxTasks);
            int fullCapacity = this.batchSize * maxTasks;
            int leftoverCapacity = fullCapacity - size;
            this.firstUndersizedBatchIndex = maxTasks - leftoverCapacity;
            if ($assertionsDisabled) {
                return;
            }
            if (this.firstUndersizedBatchIndex <= 0 || this.firstUndersizedBatchIndex > maxTasks) {
                throw new AssertionError();
            }
        }

        @Override // net.minecraft.util.thread.ParallelMapTransform.SplitterBase
        protected CompletableFuture<?> scheduleBatch(final Container<K, U, V> container, final int startIndex, final int endIndex, final Executor executor) {
            int batchSize = endIndex - startIndex;
            if ($assertionsDisabled || batchSize == this.batchSize || batchSize == this.batchSize - 1) {
                return CompletableFuture.runAsync(createTask(this.result, startIndex, endIndex, container), executor);
            }
            throw new AssertionError();
        }

        @Override // net.minecraft.util.thread.ParallelMapTransform.SplitterBase
        protected int batchSize(final int index) {
            return index < this.firstUndersizedBatchIndex ? this.batchSize : this.batchSize - 1;
        }

        private static <K, U, V> Runnable createTask(final Map<K, V> result, final int startIndex, final int endIndex, final Container<K, U, V> container) {
            return () -> {
                for (int i = startIndex; i < endIndex; i++) {
                    container.applyOperation(i);
                }
                synchronized (result) {
                    for (int i2 = startIndex; i2 < endIndex; i2++) {
                        container.copyOut(i2, result);
                    }
                }
            };
        }

        @Override // net.minecraft.util.thread.ParallelMapTransform.SplitterBase
        protected CompletableFuture<Map<K, V>> scheduleFinalOperation(final CompletableFuture<?> allTasksDone, final Container<K, U, V> container) {
            Map<K, V> result = this.result;
            return (CompletableFuture<U>) allTasksDone.thenApply(ignored -> {
                return result;
            });
        }
    }
}

package com.mojang.blaze3d.vertex;

import com.mojang.logging.LogUtils;
import net.minecraft.util.Mth;
import net.minecraft.util.VisibleForDebug;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/blaze3d/vertex/TlsfAllocator.class */
public class TlsfAllocator {
    private static final int SECOND_LEVEL_BIN_LOG2 = 3;
    private static final int SECOND_LEVEL_BIN_COUNT = 8;
    private static final int FIRST_LEVEL_INDEX_SHIFT = 8;
    private static final int FIRST_LEVEL_BIN_COUNT = 32;
    private static final int SMALL_BLOCK_SIZE = 256;
    private static final long MAX_ALLOCATION_SIZE = 549755813888L;
    private static final int ALIGN_SIZE = 32;
    private int firstLevelBitmap = 0;
    private final int[] secondLevelBitmap = new int[32];
    private final Block[] freeLists = new Block[256];
    private final long totalMemorySize;
    private static final Logger LOGGER;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !TlsfAllocator.class.desiredAssertionStatus();
        LOGGER = LogUtils.getLogger();
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/TlsfAllocator$Allocation.class */
    public static class Allocation {
        private final Block block;
        private final long offsetFromHeap;
        private boolean freed = false;

        private Allocation(final Block block, final long offsetFromHeap) {
            this.block = block;
            this.offsetFromHeap = offsetFromHeap;
        }

        public long getSize() {
            return this.block.getSize();
        }

        public Heap getHeap() {
            return this.block.heap;
        }

        public long getOffsetFromHeap() {
            return this.offsetFromHeap;
        }

        public boolean isFreed() {
            return this.freed;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/TlsfAllocator$Block.class */
    public static class Block {
        private long size = 0;
        public final Heap heap;
        public long offsetFromHeap;
        public Block nextFreeBlock;
        public Block previousFreeBlock;
        public Block nextPhysicalBlock;
        public Block previousPhysicalBlock;
        private static final int BLOCK_HEADER_FREE_BIT = 1;

        private Block(final long size, final Heap heap, final long offsetFromHeap, final Block nextFreeBlock, final Block previousFreeBlock, final Block nextPhysicalBlock, final Block previousPhysicalBlock) {
            this.heap = heap;
            this.offsetFromHeap = offsetFromHeap;
            this.nextFreeBlock = nextFreeBlock;
            this.previousFreeBlock = previousFreeBlock;
            this.nextPhysicalBlock = nextPhysicalBlock;
            this.previousPhysicalBlock = previousPhysicalBlock;
            setSize(size);
        }

        private boolean isFree() {
            return (this.size & 1) == 1;
        }

        private void setFree() {
            this.size |= 1;
        }

        private void setUsed() {
            this.size &= -2;
        }

        private long getSize() {
            return this.size & (-2);
        }

        private void setSize(final long size) {
            long oldSize = this.size;
            this.size = size | (oldSize & 1);
        }
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/TlsfAllocator$Heap.class */
    public static class Heap {
        private final long size;

        public Heap(final long size) {
            this.size = size;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/TlsfAllocator$IndexPair.class */
    public static final class IndexPair extends Record {
        private final int firstLevelIndex;
        private final int secondLevelIndex;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.blaze3d.vertex.TlsfAllocator.IndexPair.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.vertex.TlsfAllocator.IndexPair.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.blaze3d.vertex.TlsfAllocator.IndexPair.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.vertex.TlsfAllocator.IndexPair.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.blaze3d.vertex.TlsfAllocator.IndexPair.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.vertex.TlsfAllocator.IndexPair.equals(java.lang.Object):boolean");
        }

        private IndexPair(int firstLevelIndex, int secondLevelIndex) {
            this.firstLevelIndex = firstLevelIndex;
            this.secondLevelIndex = secondLevelIndex;
        }

        public int firstLevelIndex() {
            return this.firstLevelIndex;
        }

        public int secondLevelIndex() {
            return this.secondLevelIndex;
        }
    }

    public TlsfAllocator(final Heap heap) {
        long alignedHeapSize = alignDown(heap.size, 32L);
        Block freeBlock = new Block(alignedHeapSize, heap, 0L, null, null, null, null);
        freeBlock.setFree();
        insertFreeBlock(freeBlock);
        long remainingHeapSize = heap.size - alignedHeapSize;
        Block sentinelBlock = new Block(remainingHeapSize, heap, alignedHeapSize, null, null, null, freeBlock);
        sentinelBlock.setUsed();
        freeBlock.nextPhysicalBlock = sentinelBlock;
        this.totalMemorySize = alignedHeapSize;
    }

    private Block getBlockFromFreeList(final int firstLevelIndex, final int secondLevelIndex) {
        return this.freeLists[(firstLevelIndex * 8) + secondLevelIndex];
    }

    private void setBlockFreeList(final int firstLevelIndex, final int secondLevelIndex, final Block block) {
        this.freeLists[(firstLevelIndex * 8) + secondLevelIndex] = block;
    }

    private static long alignUp(final long x, final long align) {
        return (x + (align - 1)) & ((align - 1) ^ (-1));
    }

    private static long alignDown(final long x, final long align) {
        return x - (x & (align - 1));
    }

    private static int findLastSignificantBit(final long x) {
        return 63 - Long.numberOfLeadingZeros(x);
    }

    private static int findFirstSignificantBit(final int x) {
        return Integer.numberOfTrailingZeros(x);
    }

    private IndexPair getLevelIndex(final long size) {
        if (Long.compareUnsigned(size, 256L) < 0) {
            int secondLevelIndex = (int) Long.divideUnsigned(size, 32L);
            return new IndexPair(0, secondLevelIndex);
        }
        int firstLevelIndex = findLastSignificantBit(size);
        int secondLevelIndex2 = ((int) (size >>> (firstLevelIndex - 3))) ^ 8;
        return new IndexPair(firstLevelIndex - 7, secondLevelIndex2);
    }

    private IndexPair mappingSearch(final long size) {
        long roundedSize = size;
        if (Long.compareUnsigned(size, 256L) >= 0) {
            long round = (1 << (findLastSignificantBit(size) - 3)) - 1;
            roundedSize += round;
        }
        return getLevelIndex(roundedSize);
    }

    private void insertFreeBlock(final Block block) {
        IndexPair levelIndex = getLevelIndex(block.getSize());
        Block currentBlock = getBlockFromFreeList(levelIndex.firstLevelIndex, levelIndex.secondLevelIndex);
        if (currentBlock != null) {
            currentBlock.previousFreeBlock = block;
        }
        block.nextFreeBlock = currentBlock;
        this.firstLevelBitmap |= 1 << levelIndex.firstLevelIndex;
        int[] iArr = this.secondLevelBitmap;
        int i = levelIndex.firstLevelIndex;
        iArr[i] = iArr[i] | (1 << levelIndex.secondLevelIndex);
        setBlockFreeList(levelIndex.firstLevelIndex, levelIndex.secondLevelIndex, block);
    }

    private void removeFreeBlock(final Block block, final int firstLevel, final int secondLevel) {
        Block next = block.nextFreeBlock;
        Block previous = block.previousFreeBlock;
        if (previous != null) {
            previous.nextFreeBlock = next;
        }
        if (next != null) {
            next.previousFreeBlock = previous;
        }
        if (getBlockFromFreeList(firstLevel, secondLevel) == block) {
            setBlockFreeList(firstLevel, secondLevel, next);
            if (next == null) {
                int[] iArr = this.secondLevelBitmap;
                iArr[firstLevel] = iArr[firstLevel] & ((1 << secondLevel) ^ (-1));
                if (this.secondLevelBitmap[firstLevel] == 0) {
                    this.firstLevelBitmap &= (1 << firstLevel) ^ (-1);
                }
            }
        }
    }

    private void trimBlock(final Block block, final long size) {
        if (Long.compareUnsigned(block.getSize(), size + 256) > 0) {
            long remaining = block.getSize() - size;
            Block remainingBlock = new Block(remaining, block.heap, block.offsetFromHeap + size, null, null, block.nextPhysicalBlock, block);
            remainingBlock.setFree();
            Block next = block.nextPhysicalBlock;
            if (next != null) {
                if (!$assertionsDisabled && next.previousPhysicalBlock != block) {
                    throw new AssertionError();
                }
                next.previousPhysicalBlock = remainingBlock;
            }
            block.nextPhysicalBlock = remainingBlock;
            block.setSize(size);
            mergeBlockWithNext(remainingBlock);
            insertFreeBlock(remainingBlock);
        }
    }

    public Allocation allocate(final long size, final int align) {
        boolean isPowerOfTwo = Mth.isPowerOfTwo(align);
        int sizePadding = (!isPowerOfTwo || align > 32) ? align : 0;
        long alignedSize = alignUp(size + sizePadding, 32L);
        if ($assertionsDisabled || alignedSize <= MAX_ALLOCATION_SIZE) {
            IndexPair levelIndex = mappingSearch(alignedSize);
            int firstLevelIndex = levelIndex.firstLevelIndex;
            int secondLevelIndex = levelIndex.secondLevelIndex;
            long firstLevelSize = 1 << ((firstLevelIndex + 8) - 1);
            long secondLevelInterval = firstLevelSize / 8;
            long slotSize = firstLevelSize + (secondLevelIndex * secondLevelInterval);
            if (firstLevelIndex < 32) {
                int slBitmap = this.secondLevelBitmap[firstLevelIndex] & ((-1) << secondLevelIndex);
                if (slBitmap == 0) {
                    int flBitmap = this.firstLevelBitmap & ((-1) << (firstLevelIndex + 1));
                    if (flBitmap == 0) {
                        return null;
                    }
                    firstLevelIndex = findFirstSignificantBit(flBitmap);
                    slBitmap = this.secondLevelBitmap[firstLevelIndex];
                }
                int secondLevelIndex2 = findFirstSignificantBit(slBitmap);
                Block block = getBlockFromFreeList(firstLevelIndex, secondLevelIndex2);
                if ($assertionsDisabled || (block != null && block.getSize() >= alignedSize)) {
                    removeFreeBlock(block, firstLevelIndex, secondLevelIndex2);
                    trimBlock(block, slotSize);
                    block.setUsed();
                    long gap = Long.remainderUnsigned(block.offsetFromHeap, align);
                    long alignmentOffset = gap == 0 ? 0L : align - gap;
                    long allocationOffset = block.offsetFromHeap + alignmentOffset;
                    return new Allocation(block, allocationOffset);
                }
                throw new AssertionError();
            }
            return null;
        }
        throw new AssertionError();
    }

    private void mergeBlockWithPrevious(final Block block) {
        Block previous = block.previousPhysicalBlock;
        if (previous != null && previous.isFree()) {
            if (!$assertionsDisabled && previous.offsetFromHeap + previous.getSize() != block.offsetFromHeap) {
                throw new AssertionError();
            }
            if (!$assertionsDisabled && previous.nextPhysicalBlock != block) {
                throw new AssertionError();
            }
            IndexPair levelIndex = getLevelIndex(previous.getSize());
            removeFreeBlock(previous, levelIndex.firstLevelIndex, levelIndex.secondLevelIndex);
            Block prevprev = previous.previousPhysicalBlock;
            if (prevprev != null) {
                if (!$assertionsDisabled && prevprev.nextPhysicalBlock != previous) {
                    throw new AssertionError();
                }
                prevprev.nextPhysicalBlock = block;
            }
            block.previousPhysicalBlock = prevprev;
            block.setSize(block.getSize() + previous.getSize());
            block.offsetFromHeap = previous.offsetFromHeap;
            previous.previousPhysicalBlock = null;
            previous.nextPhysicalBlock = null;
            previous.nextFreeBlock = null;
            previous.previousFreeBlock = null;
        }
    }

    private void mergeBlockWithNext(final Block block) {
        Block next = block.nextPhysicalBlock;
        if (next != null && next.isFree()) {
            if (!$assertionsDisabled && next.offsetFromHeap - block.getSize() != block.offsetFromHeap) {
                throw new AssertionError();
            }
            if (!$assertionsDisabled && next.previousPhysicalBlock != block) {
                throw new AssertionError();
            }
            IndexPair levelIndex = getLevelIndex(next.getSize());
            removeFreeBlock(next, levelIndex.firstLevelIndex, levelIndex.secondLevelIndex);
            Block nextnext = next.nextPhysicalBlock;
            if (nextnext != null) {
                if (!$assertionsDisabled && nextnext.previousPhysicalBlock != next) {
                    throw new AssertionError();
                }
                nextnext.previousPhysicalBlock = block;
            }
            block.nextPhysicalBlock = nextnext;
            block.setSize(block.getSize() + next.getSize());
            next.previousPhysicalBlock = null;
            next.nextPhysicalBlock = null;
            next.nextFreeBlock = null;
            next.previousFreeBlock = null;
        }
    }

    public void free(final Allocation allocation) {
        if (!allocation.freed) {
            Block block = allocation.block;
            block.setFree();
            mergeBlockWithPrevious(block);
            mergeBlockWithNext(block);
            insertFreeBlock(block);
            allocation.freed = true;
        }
    }

    public boolean isCompletelyFree() {
        if (Long.bitCount(this.firstLevelBitmap) == 1) {
            int firstLevelIndex = findFirstSignificantBit(this.firstLevelBitmap);
            int slBitmap = this.secondLevelBitmap[firstLevelIndex];
            if (Long.bitCount(slBitmap) == 1) {
                int secondLevelIndex = findFirstSignificantBit(slBitmap);
                Block freeBlock = getBlockFromFreeList(firstLevelIndex, secondLevelIndex);
                return freeBlock != null && freeBlock.getSize() == this.totalMemorySize;
            }
            return false;
        }
        return false;
    }

    @VisibleForDebug
    public void printAllocatorStatistics(final String name) {
        int freeBlockCount = 0;
        long freeMemorySize = 0;
        for (int i = 0; i < 32; i++) {
            for (int j = 0; j < 8; j++) {
                int levelFreeBlockCount = 0;
                Block blockFromFreeList = getBlockFromFreeList(i, j);
                while (true) {
                    Block block = blockFromFreeList;
                    if (block != null) {
                        levelFreeBlockCount++;
                        freeMemorySize += block.getSize();
                        blockFromFreeList = block.nextFreeBlock;
                    }
                }
                freeBlockCount += levelFreeBlockCount;
            }
        }
        double unusedPercent = (freeMemorySize / this.totalMemorySize) * 100.0d;
        LOGGER.debug("Uber buffer {}, size: {} -- free-listed memory: {} -- free-block count:{}", new Object[]{name, Long.valueOf(this.totalMemorySize), Double.valueOf(unusedPercent), Integer.valueOf(freeBlockCount)});
    }
}

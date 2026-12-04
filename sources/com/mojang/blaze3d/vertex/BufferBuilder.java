package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.nio.ByteOrder;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.util.ARGB;
import org.lwjgl.system.MemoryUtil;

/* loaded from: client (1).jar:com/mojang/blaze3d/vertex/BufferBuilder.class */
public class BufferBuilder implements VertexConsumer {
    private static final int MAX_VERTEX_COUNT = 16777215;
    private static final long NOT_BUILDING = -1;
    private static final long UNKNOWN_ELEMENT = -1;
    private static final boolean IS_LITTLE_ENDIAN;
    private final ByteBufferBuilder buffer;
    private int vertices;
    private final VertexFormat format;
    private final PrimitiveTopology primitiveTopology;
    private final boolean blockFormat;
    private final boolean entityFormat;
    private final int vertexSize;
    private final int initialElementsToFill;
    private int elementsToFill;
    private static final int POSITION_SEMANTIC_ID = 0;
    private static final int COLOR_SEMANTIC_ID = 1;
    private static final int UV0_SEMANTIC_ID = 2;
    private static final int UV1_SEMANTIC_ID = 3;
    private static final int UV2_SEMANTIC_ID = 4;
    private static final int UV3_SEMANTIC_ID = 5;
    private static final int NORMAL_SEMANTIC_ID = 6;
    private static final int LINE_WIDTH_SEMANTIC_ID = 7;
    private static final String[] elementNames;
    private long vertexPointer = -1;
    private boolean building = true;
    private final VertexFormatElement[] elements = new VertexFormatElement[elementNames.length];

    static {
        IS_LITTLE_ENDIAN = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;
        elementNames = new String[]{DefaultVertexFormat.POSITION_SEMANTIC_NAME, DefaultVertexFormat.COLOR_SEMANTIC_NAME, DefaultVertexFormat.UV0_SEMANTIC_NAME, DefaultVertexFormat.UV1_SEMANTIC_NAME, DefaultVertexFormat.UV2_SEMANTIC_NAME, DefaultVertexFormat.UV3_SEMANTIC_NAME, DefaultVertexFormat.NORMAL_SEMANTIC_NAME, DefaultVertexFormat.LINE_WIDTH_SEMANTIC_NAME};
    }

    public BufferBuilder(final ByteBufferBuilder buffer, final PrimitiveTopology primitiveTopology, final VertexFormat format) {
        if (!format.contains(DefaultVertexFormat.POSITION_SEMANTIC_NAME)) {
            throw new IllegalArgumentException("Cannot build mesh with no position element");
        }
        this.buffer = buffer;
        this.primitiveTopology = primitiveTopology;
        this.format = format;
        this.vertexSize = format.getVertexSize();
        int elementsMask = 0;
        for (int i = 0; i < elementNames.length; i++) {
            String elementName = elementNames[i];
            VertexFormatElement element = format.getElement(elementName);
            if (element != null) {
                elementsMask |= 1 << i;
            }
            this.elements[i] = element;
        }
        this.initialElementsToFill = elementsMask & (-2);
        this.blockFormat = format == DefaultVertexFormat.BLOCK;
        this.entityFormat = format == DefaultVertexFormat.ENTITY;
    }

    public MeshData build() {
        ensureBuilding();
        endLastVertex();
        MeshData mesh = storeMesh();
        this.building = false;
        this.vertexPointer = -1L;
        return mesh;
    }

    public MeshData buildOrThrow() {
        MeshData buffer = build();
        if (buffer == null) {
            throw new IllegalStateException("BufferBuilder was empty");
        }
        return buffer;
    }

    private void ensureBuilding() {
        if (!this.building) {
            throw new IllegalStateException("Not building!");
        }
    }

    private MeshData storeMesh() {
        ByteBufferBuilder.Result vertexBuffer;
        if (this.vertices == 0 || (vertexBuffer = this.buffer.build()) == null) {
            return null;
        }
        int indices = this.primitiveTopology.indexCount(this.vertices);
        IndexType indexType = IndexType.least(this.vertices);
        return new MeshData(vertexBuffer, new MeshData.DrawState(this.vertices, indices, this.primitiveTopology, indexType));
    }

    private long beginVertex() {
        ensureBuilding();
        endLastVertex();
        if (this.vertices >= MAX_VERTEX_COUNT) {
            throw new IllegalStateException("Trying to write too many vertices (>16777215) into BufferBuilder");
        }
        this.vertices++;
        long pointer = this.buffer.reserve(this.vertexSize);
        this.vertexPointer = pointer;
        return pointer;
    }

    private long beginElement(final int semanticID) {
        int oldElements = this.elementsToFill;
        int newElements = oldElements & ((1 << semanticID) ^ (-1));
        VertexFormatElement element = this.elements[semanticID];
        if (newElements == oldElements || element == null) {
            return -1L;
        }
        this.elementsToFill = newElements;
        long vertexPointer = this.vertexPointer;
        if (vertexPointer == -1) {
            throw new IllegalArgumentException("Not currently building vertex");
        }
        return vertexPointer + element.offset();
    }

    private void endLastVertex() {
        if (this.vertices == 0) {
            return;
        }
        if (this.elementsToFill != 0) {
            String missingElements = (String) IntStream.range(0, elementNames.length).filter(i -> {
                return (this.elementsToFill & i) != 0;
            }).mapToObj(i2 -> {
                return elementNames[i2];
            }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT));
            throw new IllegalStateException("Missing elements in vertex: " + missingElements);
        } else if (this.primitiveTopology == PrimitiveTopology.LINES) {
            long pointer = this.buffer.reserve(this.vertexSize);
            MemoryUtil.memCopy(pointer - this.vertexSize, pointer, this.vertexSize);
            this.vertices++;
        }
    }

    private static void putRgba(final long pointer, final int argb) {
        int abgr = ARGB.toABGR(argb);
        MemoryUtil.memPutInt(pointer, IS_LITTLE_ENDIAN ? abgr : Integer.reverseBytes(abgr));
    }

    private static void putPackedUv(final long pointer, final int packedUv) {
        if (IS_LITTLE_ENDIAN) {
            MemoryUtil.memPutInt(pointer, packedUv);
            return;
        }
        MemoryUtil.memPutShort(pointer, (short) (packedUv & 65535));
        MemoryUtil.memPutShort(pointer + 2, (short) ((packedUv >> 16) & 65535));
    }

    @Override // com.mojang.blaze3d.vertex.VertexConsumer
    public VertexConsumer addVertex(final float x, final float y, final float z) {
        VertexFormatElement positionElement = this.elements[0];
        long pointer = beginVertex() + positionElement.offset();
        this.elementsToFill = this.initialElementsToFill;
        putVec3f(pointer, x, y, z);
        return this;
    }

    @Override // com.mojang.blaze3d.vertex.VertexConsumer
    public VertexConsumer setColor(final int r, final int g, final int b, final int a) {
        long pointer = beginElement(1);
        if (pointer != -1) {
            MemoryUtil.memPutByte(pointer, (byte) r);
            MemoryUtil.memPutByte(pointer + 1, (byte) g);
            MemoryUtil.memPutByte(pointer + 2, (byte) b);
            MemoryUtil.memPutByte(pointer + 3, (byte) a);
        }
        return this;
    }

    @Override // com.mojang.blaze3d.vertex.VertexConsumer
    public VertexConsumer setColor(final int color) {
        long pointer = beginElement(1);
        if (pointer != -1) {
            putRgba(pointer, color);
        }
        return this;
    }

    @Override // com.mojang.blaze3d.vertex.VertexConsumer
    public VertexConsumer setUv(final float u, final float v) {
        long pointer = beginElement(2);
        if (pointer != -1) {
            MemoryUtil.memPutFloat(pointer, u);
            MemoryUtil.memPutFloat(pointer + 4, v);
        }
        return this;
    }

    @Override // com.mojang.blaze3d.vertex.VertexConsumer
    public VertexConsumer setUv1(final int u, final int v) {
        return uvShort((short) u, (short) v, 3);
    }

    @Override // com.mojang.blaze3d.vertex.VertexConsumer
    public VertexConsumer setOverlay(final int packedOverlayCoords) {
        long pointer = beginElement(3);
        if (pointer != -1) {
            putPackedUv(pointer, packedOverlayCoords);
        }
        return this;
    }

    @Override // com.mojang.blaze3d.vertex.VertexConsumer
    public VertexConsumer setUv2(final int u, final int v) {
        return uvShort((short) u, (short) v, 4);
    }

    @Override // com.mojang.blaze3d.vertex.VertexConsumer
    public VertexConsumer setUv3(final float u, final float v) {
        long pointer = beginElement(5);
        if (pointer != -1) {
            MemoryUtil.memPutFloat(pointer, u);
            MemoryUtil.memPutFloat(pointer + 4, v);
        }
        return this;
    }

    @Override // com.mojang.blaze3d.vertex.VertexConsumer
    public VertexConsumer setLight(final int packedLightCoords) {
        long pointer = beginElement(4);
        if (pointer != -1) {
            putPackedUv(pointer, packedLightCoords);
        }
        return this;
    }

    private VertexConsumer uvShort(final short u, final short v, final int semanticID) {
        long pointer = beginElement(semanticID);
        if (pointer != -1) {
            MemoryUtil.memPutShort(pointer, u);
            MemoryUtil.memPutShort(pointer + 2, v);
        }
        return this;
    }

    @Override // com.mojang.blaze3d.vertex.VertexConsumer
    public VertexConsumer setNormal(final float x, final float y, final float z) {
        long pointer = beginElement(6);
        if (pointer != -1) {
            putNormals(pointer, x, y, z);
        }
        return this;
    }

    @Override // com.mojang.blaze3d.vertex.VertexConsumer
    public VertexConsumer setLineWidth(final float width) {
        long pointer = beginElement(7);
        if (pointer != -1) {
            MemoryUtil.memPutFloat(pointer, width);
        }
        return this;
    }

    private static byte normalIntValue(final float c) {
        return (byte) (((int) (Math.clamp(c, -1.0f, 1.0f) * 127.0f)) & 255);
    }

    private static void putVec3f(final long pointer, final float x, final float y, final float z) {
        MemoryUtil.memPutFloat(pointer, x);
        MemoryUtil.memPutFloat(pointer + 4, y);
        MemoryUtil.memPutFloat(pointer + 8, z);
    }

    private static void putNormals(final long pointer, final float nx, final float ny, final float nz) {
        MemoryUtil.memPutByte(pointer, normalIntValue(nx));
        MemoryUtil.memPutByte(pointer + 1, normalIntValue(ny));
        MemoryUtil.memPutByte(pointer + 2, normalIntValue(nz));
    }

    @Override // com.mojang.blaze3d.vertex.VertexConsumer
    public void addVertex(final float x, final float y, final float z, final int color, final float u, final float v, final int overlayCoords, final int lightCoords, final float nx, final float ny, final float nz) {
        if (this.blockFormat) {
            long pointer = beginVertex();
            putVec3f(pointer, x, y, z);
            putRgba(pointer + 12, color);
            MemoryUtil.memPutFloat(pointer + 16, u);
            MemoryUtil.memPutFloat(pointer + 20, v);
            putPackedUv(pointer + 24, lightCoords);
        } else if (this.entityFormat) {
            long pointer2 = beginVertex();
            putVec3f(pointer2, x, y, z);
            putRgba(pointer2 + 12, color);
            MemoryUtil.memPutFloat(pointer2 + 16, u);
            MemoryUtil.memPutFloat(pointer2 + 20, v);
            putPackedUv(pointer2 + 24, overlayCoords);
            putPackedUv(pointer2 + 28, lightCoords);
            putNormals(pointer2 + 32, nx, ny, nz);
        } else {
            super.addVertex(x, y, z, color, u, v, overlayCoords, lightCoords, nx, ny, nz);
        }
    }
}

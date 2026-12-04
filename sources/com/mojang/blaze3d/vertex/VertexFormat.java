package com.mojang.blaze3d.vertex;

import com.mojang.renderpearl.api.GpuFormat;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:com/mojang/blaze3d/vertex/VertexFormat.class */
public class VertexFormat {
    private static final int VERTEX_ALIGNMENT = 4;
    public static final int MAX_VERTEX_ELEMENTS = 16;
    private final Map<String, VertexFormatElement> elements = new Object2ObjectArrayMap(16);
    private final int vertexSize;
    private final int stepRate;
    private final List<VertexFormatElement> elementValues;

    private VertexFormat(final List<VertexFormatElement> elements, final int vertexSize, final int stepRate) {
        this.vertexSize = vertexSize;
        this.stepRate = stepRate;
        for (VertexFormatElement element : elements) {
            this.elements.putIfAbsent(element.name(), element);
        }
        this.elementValues = elements;
    }

    public static Builder builder(final int stepRate) {
        return new Builder(stepRate);
    }

    public String toString() {
        return "VertexFormat" + ((String) this.elementValues.stream().map((v0) -> {
            return v0.name();
        }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT, "[", "]")));
    }

    public int getVertexSize() {
        return this.vertexSize;
    }

    public int getStepRate() {
        return this.stepRate;
    }

    public List<VertexFormatElement> getElements() {
        return this.elementValues;
    }

    public VertexFormatElement getElement(final String attributeName) {
        return this.elements.get(attributeName);
    }

    public boolean contains(final String attributeName) {
        return this.elements.containsKey(attributeName);
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof VertexFormat) {
            VertexFormat format = (VertexFormat) o;
            if (this.elements.equals(format.elements) && this.vertexSize == format.vertexSize) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return this.elementValues.hashCode();
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/VertexFormat$Builder.class */
    public static class Builder {
        private final List<VertexFormatElement> elements = new ArrayList(16);
        private int offset = 0;
        private final int stepRate;

        private Builder(final int stepRate) {
            this.stepRate = stepRate;
        }

        private void createAttribute(final String name, final int offset, final GpuFormat elementFormat) {
            if (this.elements.size() >= 16) {
                throw new IllegalArgumentException("Having more than 16 attributes are not supported");
            }
            if (!Mth.isMultipleOf(offset, elementFormat.byteAlignment())) {
                throw new IllegalArgumentException(name + " is not aligned to " + elementFormat.byteAlignment() + " as required by " + String.valueOf(elementFormat));
            }
            VertexFormatElement element = new VertexFormatElement(name, offset, elementFormat);
            this.elements.add(element);
        }

        private void validateUniqueName(final String name) {
            for (VertexFormatElement element : this.elements) {
                if (element.name().equals(name)) {
                    throw new IllegalArgumentException("Another vertex attribute exists with the name " + name);
                }
            }
        }

        public Builder addAttribute(final String name, final GpuFormat elementFormat) {
            validateUniqueName(name);
            createAttribute(name, this.offset, elementFormat);
            this.offset += elementFormat.blockSize();
            return this;
        }

        public Builder addAttribute(final String name, final int stride, final GpuFormat elementFormat) {
            validateUniqueName(name);
            createAttribute(name, this.offset, elementFormat);
            this.offset += stride;
            return this;
        }

        public Builder addAttribute(final String name, final GpuFormat elementFormat, final int columnCount) {
            validateUniqueName(name);
            for (int i = 0; i < columnCount; i++) {
                createAttribute(name, this.offset, elementFormat);
                this.offset += elementFormat.blockSize();
            }
            return this;
        }

        public Builder addAttribute(final String name, final int offset, final int stride, final GpuFormat elementFormat, final int columnCount) {
            validateUniqueName(name);
            int offsetTracker = offset;
            for (int i = 0; i < columnCount; i++) {
                createAttribute(name, offsetTracker, elementFormat);
                offsetTracker += stride;
            }
            this.offset = Math.max(this.offset, offsetTracker);
            return this;
        }

        public VertexFormat build() {
            int vertexSize = this.offset;
            if (!Mth.isMultipleOf(vertexSize, 4)) {
                throw new IllegalStateException("Vertex size must be a multiple of 4, was " + vertexSize);
            }
            return new VertexFormat(this.elements, vertexSize, this.stepRate);
        }
    }
}

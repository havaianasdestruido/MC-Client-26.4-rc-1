package com.mojang.renderpearl.api.pipeline;

import com.mojang.renderpearl.util.ShaderCompileException;
import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import java.nio.ByteBuffer;
import java.util.List;

/* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/SpvModule.class */
public interface SpvModule extends UncheckedAutoCloseable {
    String name();

    ByteBuffer spv();

    ShaderType type();

    String entryPoint();

    Reflection reflect() throws ShaderCompileException;

    Reflection getReflectionInfoIfAvailable();

    /* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/SpvModule$Reflection.class */
    public interface Reflection {

        /* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/SpvModule$Reflection$Descriptor.class */
        public interface Descriptor {
            String name();

            Type type();

            int resourceType();

            int descriptorSetIndex();

            void descriptorSetIndex(int index);

            int binding();

            void binding(int location);

            int inputAttachmentIndex();
        }

        /* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/SpvModule$Reflection$PushConstant.class */
        public interface PushConstant {
            int size();
        }

        /* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/SpvModule$Reflection$Type.class */
        public interface Type {
            int baseType();

            int dimensions();

            int vectorSize();

            int arrayDimensions();

            int arrayLength(int dimensionIndex);
        }

        List<InterfaceVariable> inputs();

        List<InterfaceVariable> outputs();

        List<Descriptor> descriptors(int resourceType);

        List<Descriptor> descriptors();

        List<PushConstant> pushConstants();

        /* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/SpvModule$Reflection$InterfaceVariable.class */
        public interface InterfaceVariable {
            String name();

            Type type();

            int location();

            void location(int location);

            int decoration(int decoration);

            default boolean hasDecoration(final int decoration) {
                return decoration(decoration) != 0;
            }
        }
    }
}

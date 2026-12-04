package com.mojang.renderpearl.backend.opengl;

import com.mojang.renderpearl.backend.opengl.GlBuffer;
import java.nio.ByteBuffer;
import java.util.Set;
import org.lwjgl.opengl.GLCapabilities;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/BufferStorage.class */
public abstract class BufferStorage {
    public abstract GlBuffer createBuffer(final GlDevice device, GlHeuristics heuristics, DirectStateAccess dsa, int usage, long size);

    public abstract GlBuffer createBuffer(final GlDevice device, GlHeuristics heuristics, DirectStateAccess dsa, int usage, ByteBuffer data);

    BufferStorage() {
    }

    public static BufferStorage create(final GLCapabilities capabilities, final Set<String> enabledExtensions, final boolean forceMutable) {
        if (!forceMutable && capabilities.GL_ARB_buffer_storage && GlDevice.USE_GL_ARB_buffer_storage) {
            enabledExtensions.add("GL_ARB_buffer_storage");
            return new Immutable();
        }
        return new Mutable();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/BufferStorage$Mutable.class */
    public static class Mutable extends BufferStorage {
        private Mutable() {
        }

        @Override // com.mojang.renderpearl.backend.opengl.BufferStorage
        public GlBuffer createBuffer(final GlDevice device, final GlHeuristics heuristics, final DirectStateAccess dsa, final int usage, final long size) {
            int buffer = dsa.createBuffer();
            dsa.bufferData(buffer, size, usage);
            return new GlBuffer.Direct(device, heuristics, dsa, usage, size, buffer, false);
        }

        @Override // com.mojang.renderpearl.backend.opengl.BufferStorage
        public GlBuffer createBuffer(final GlDevice device, final GlHeuristics heuristics, final DirectStateAccess dsa, final int usage, final ByteBuffer data) {
            int buffer = dsa.createBuffer();
            int size = data.remaining();
            dsa.bufferData(buffer, data, usage);
            return new GlBuffer.Direct(device, heuristics, dsa, usage, size, buffer, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/BufferStorage$Immutable.class */
    public static class Immutable extends BufferStorage {
        private Immutable() {
        }

        @Override // com.mojang.renderpearl.backend.opengl.BufferStorage
        public GlBuffer createBuffer(final GlDevice device, final GlHeuristics heuristics, final DirectStateAccess dsa, final int usage, final long size) {
            int buffer = dsa.createBuffer();
            dsa.bufferStorage(buffer, size, usage);
            return new GlBuffer.Direct(device, heuristics, dsa, usage, size, buffer, true);
        }

        @Override // com.mojang.renderpearl.backend.opengl.BufferStorage
        public GlBuffer createBuffer(final GlDevice device, final GlHeuristics heuristics, final DirectStateAccess dsa, final int usage, final ByteBuffer data) {
            int buffer = dsa.createBuffer();
            int size = data.remaining();
            dsa.bufferStorage(buffer, data, usage);
            return new GlBuffer.Direct(device, heuristics, dsa, usage, size, buffer, true);
        }
    }
}

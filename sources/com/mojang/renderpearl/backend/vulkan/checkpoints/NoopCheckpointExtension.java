package com.mojang.renderpearl.backend.vulkan.checkpoints;

import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanQueue;
import com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension;
import java.util.List;
import java.util.function.Supplier;
import org.lwjgl.vulkan.VkCommandBuffer;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/checkpoints/NoopCheckpointExtension.class */
public class NoopCheckpointExtension implements CheckpointExtension {
    public static final NoopCheckpointExtension INSTANCE = new NoopCheckpointExtension();

    @Override // com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension
    public CheckpointExtension.CheckpointStorage createStorage(final VulkanDevice device, final VulkanQueue queue, final int maxFramesInFlight) {
        return NoopCheckpointStorage.INSTANCE;
    }

    @Override // com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension
    public List<CheckpointExtension.QueueCheckpoints> retrieveCheckpoints(final boolean isDeviceLost) {
        return List.of();
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/checkpoints/NoopCheckpointExtension$NoopCheckpointStorage.class */
    private static class NoopCheckpointStorage implements CheckpointExtension.CheckpointStorage {
        private static final NoopCheckpointStorage INSTANCE = new NoopCheckpointStorage();

        private NoopCheckpointStorage() {
        }

        @Override // com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension.CheckpointStorage
        public void rotate() {
        }

        @Override // com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension.CheckpointStorage
        public void recordCheckpoint(final VkCommandBuffer commandBuffer, final CheckpointExtension.CheckpointType type, final Supplier<String> label) {
        }
    }
}

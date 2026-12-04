package com.mojang.renderpearl.backend.vulkan.checkpoints;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer;
import com.mojang.renderpearl.backend.vulkan.VulkanQueue;
import com.mojang.renderpearl.backend.vulkan.checkpoints.AbstractCheckpointStorage;
import com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension;
import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.vulkan.AMDBufferMarker;
import org.lwjgl.vulkan.VkCommandBuffer;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/checkpoints/AmdCheckpointExtension.class */
public class AmdCheckpointExtension implements CheckpointExtension {
    private static final long[] STAGES = {1, 8192};
    private final List<AmdCheckpointStorage> storages = new ArrayList();

    @Override // com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension
    public CheckpointExtension.CheckpointStorage createStorage(final VulkanDevice device, final VulkanQueue queue, final int maxFramesInFlight) {
        AmdCheckpointStorage storage = new AmdCheckpointStorage(device, queue, maxFramesInFlight);
        this.storages.add(storage);
        return storage;
    }

    @Override // com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension
    public List<CheckpointExtension.QueueCheckpoints> retrieveCheckpoints(final boolean isDeviceLost) {
        List<CheckpointExtension.QueueCheckpoints> result = new ArrayList<>(this.storages.size());
        for (AmdCheckpointStorage storage : this.storages) {
            result.add(storage.retrieveCheckpoints());
        }
        return result;
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        for (AmdCheckpointStorage storage : this.storages) {
            storage.close();
        }
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/checkpoints/AmdCheckpointExtension$AmdCheckpointStorage.class */
    private static class AmdCheckpointStorage extends AbstractCheckpointStorage implements UncheckedAutoCloseable {
        private final VulkanGpuBuffer buffer;
        private final GpuBufferSlice.MappedView mappedView;

        protected AmdCheckpointStorage(final VulkanDevice device, final VulkanQueue queue, final int maxFramesInFlight) {
            super(queue, maxFramesInFlight);
            this.buffer = device.createBuffer(() -> {
                return "Internal marker storage";
            }, 9, AmdCheckpointExtension.STAGES.length * 4);
            this.mappedView = this.buffer.map(true, false);
        }

        @Override // com.mojang.renderpearl.backend.vulkan.checkpoints.AbstractCheckpointStorage
        protected void recordCheckpoint(final VkCommandBuffer commandBuffer, final int id) {
            for (int i = 0; i < AmdCheckpointExtension.STAGES.length; i++) {
                AMDBufferMarker.vkCmdWriteBufferMarker2AMD(commandBuffer, AmdCheckpointExtension.STAGES[i], this.buffer.vkBuffer(), i * 4, id);
            }
        }

        public CheckpointExtension.QueueCheckpoints retrieveCheckpoints() {
            List<CheckpointExtension.StageCheckpoint> stageCheckpoints = new ArrayList<>();
            for (int i = 0; i < AmdCheckpointExtension.STAGES.length; i++) {
                AbstractCheckpointStorage.Checkpoint checkpoint = findCheckpoint(this.mappedView.data().getInt(i * 4));
                if (checkpoint != null) {
                    stageCheckpoints.add(new CheckpointExtension.StageCheckpoint(AmdCheckpointExtension.STAGES[i], checkpoint.type(), checkpoint.label()));
                }
            }
            return new CheckpointExtension.QueueCheckpoints(this.queue.address(), stageCheckpoints);
        }

        @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
        public void close() {
            this.mappedView.close();
            this.buffer.close();
        }
    }
}

package com.mojang.renderpearl.backend.vulkan.checkpoints;

import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanQueue;
import com.mojang.renderpearl.backend.vulkan.checkpoints.AbstractCheckpointStorage;
import com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.NVDeviceDiagnosticCheckpoints;
import org.lwjgl.vulkan.VkCheckpointData2NV;
import org.lwjgl.vulkan.VkCommandBuffer;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/checkpoints/NvidiaCheckpointExtension.class */
public class NvidiaCheckpointExtension implements CheckpointExtension {
    private final List<NvidiaCheckpointStorage> storages = new ArrayList();

    @Override // com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension
    public CheckpointExtension.CheckpointStorage createStorage(final VulkanDevice device, final VulkanQueue queue, final int maxFramesInFlight) {
        NvidiaCheckpointStorage storage = new NvidiaCheckpointStorage(queue, maxFramesInFlight);
        this.storages.add(storage);
        return storage;
    }

    @Override // com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension
    public List<CheckpointExtension.QueueCheckpoints> retrieveCheckpoints(final boolean isDeviceLost) {
        if (!isDeviceLost) {
            return List.of();
        }
        List<CheckpointExtension.QueueCheckpoints> result = new ArrayList<>(this.storages.size());
        for (NvidiaCheckpointStorage storage : this.storages) {
            result.add(storage.retrieveCheckpoints());
        }
        return result;
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/checkpoints/NvidiaCheckpointExtension$NvidiaCheckpointStorage.class */
    private static class NvidiaCheckpointStorage extends AbstractCheckpointStorage {
        protected NvidiaCheckpointStorage(final VulkanQueue queue, final int maxFramesInFlight) {
            super(queue, maxFramesInFlight);
        }

        @Override // com.mojang.renderpearl.backend.vulkan.checkpoints.AbstractCheckpointStorage
        protected void recordCheckpoint(final VkCommandBuffer commandBuffer, final int id) {
            NVDeviceDiagnosticCheckpoints.vkCmdSetCheckpointNV(commandBuffer, id);
        }

        public CheckpointExtension.QueueCheckpoints retrieveCheckpoints() {
            List<CheckpointExtension.StageCheckpoint> stageCheckpoints = new ArrayList<>();
            MemoryStack stack = MemoryStack.stackPush();
            try {
                IntBuffer count = stack.callocInt(1);
                NVDeviceDiagnosticCheckpoints.vkGetQueueCheckpointData2NV(this.queue, count, (VkCheckpointData2NV.Buffer) null);
                VkCheckpointData2NV.Buffer data = VkCheckpointData2NV.calloc(count.get(0), stack);
                for (int i = 0; i < count.get(0); i++) {
                    data.get(i).sType$Default();
                }
                NVDeviceDiagnosticCheckpoints.vkGetQueueCheckpointData2NV(this.queue, count, data);
                while (data.remaining() > 0) {
                    VkCheckpointData2NV checkpointData = data.get();
                    AbstractCheckpointStorage.Checkpoint checkpoint = findCheckpoint((int) checkpointData.pCheckpointMarker());
                    if (checkpoint != null) {
                        stageCheckpoints.add(new CheckpointExtension.StageCheckpoint(checkpointData.stage(), checkpoint.type(), checkpoint.label()));
                    }
                }
                if (stack != null) {
                    stack.close();
                }
                return new CheckpointExtension.QueueCheckpoints(this.queue.address(), stageCheckpoints);
            } catch (Throwable th) {
                if (stack != null) {
                    try {
                        stack.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        }
    }
}

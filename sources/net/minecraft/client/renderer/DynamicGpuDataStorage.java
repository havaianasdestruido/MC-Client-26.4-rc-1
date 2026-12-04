package net.minecraft.client.renderer;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import java.nio.ByteBuffer;
import java.util.List;
import net.minecraft.client.renderer.DynamicGpuDataStorage.DynamicGpuData;

/* loaded from: client (1).jar:net/minecraft/client/renderer/DynamicGpuDataStorage.class */
public interface DynamicGpuDataStorage<T extends DynamicGpuData> extends AutoCloseable {

    /* loaded from: client (1).jar:net/minecraft/client/renderer/DynamicGpuDataStorage$DynamicGpuData.class */
    public interface DynamicGpuData {
        void write(ByteBuffer byteBuffer);
    }

    void endFrame();

    GpuBufferSlice writeData(final T gpuData);

    GpuBufferSlice[] writeData(final T[] dataArray);

    GpuBufferSlice writeDataBatched(final List<T> dataList);

    GpuBufferSlice[] writeDataBatchedMultiple(final List<List<T>> dataLists);

    int usage();

    @Override // java.lang.AutoCloseable
    void close();
}

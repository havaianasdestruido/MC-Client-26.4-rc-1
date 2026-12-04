package net.minecraft.network.syncher;

import java.util.List;
import net.minecraft.network.syncher.SynchedEntityData;

/* loaded from: client (1).jar:net/minecraft/network/syncher/SyncedDataHolder.class */
public interface SyncedDataHolder {
    void onSyncedDataUpdated(EntityDataAccessor<?> accessor);

    void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> updatedItems);
}

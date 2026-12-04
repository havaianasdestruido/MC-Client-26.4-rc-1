package net.minecraft.world.entity;

import net.minecraft.world.entity.ai.village.ReputationEventType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ReputationEventHandler.class */
public interface ReputationEventHandler {
    void onReputationEventFrom(ReputationEventType type, Entity source);
}

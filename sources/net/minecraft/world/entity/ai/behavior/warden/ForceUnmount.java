package net.minecraft.world.entity.ai.behavior.warden;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/warden/ForceUnmount.class */
public class ForceUnmount extends Behavior<LivingEntity> {
    public ForceUnmount() {
        super(ImmutableMap.of());
    }

    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    protected boolean checkExtraStartConditions(final ServerLevel level, final LivingEntity body) {
        return body.isPassenger();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final LivingEntity body, final long timestamp) {
        body.unRide();
    }
}

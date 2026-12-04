package net.minecraft.client.renderer.entity.state;

import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/state/UndeadRenderState.class */
public class UndeadRenderState extends HumanoidRenderState {
    @Override // net.minecraft.client.renderer.entity.state.ArmedEntityRenderState
    public ItemStack getUseItemStackForArm(final HumanoidArm arm) {
        return getMainHandItemStack();
    }
}

package net.minecraft.client.renderer.entity.state;

import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.world.entity.Crackiness;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/state/IronGolemRenderState.class */
public class IronGolemRenderState extends LivingEntityRenderState {
    public float attackTicksRemaining;
    public int offerFlowerTick;
    public final BlockModelRenderState flowerBlock = new BlockModelRenderState();
    public Crackiness.Level crackiness = Crackiness.Level.NONE;
}

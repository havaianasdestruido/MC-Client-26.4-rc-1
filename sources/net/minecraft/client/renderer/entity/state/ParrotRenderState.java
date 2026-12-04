package net.minecraft.client.renderer.entity.state;

import net.minecraft.client.model.animal.parrot.ParrotModel;
import net.minecraft.world.entity.animal.parrot.Parrot;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/state/ParrotRenderState.class */
public class ParrotRenderState extends LivingEntityRenderState {
    public float flapAngle;
    public Parrot.Variant variant = Parrot.Variant.RED_BLUE;
    public ParrotModel.Pose pose = ParrotModel.Pose.FLYING;
}

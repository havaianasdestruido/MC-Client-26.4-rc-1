package net.minecraft.client.renderer.entity.state;

import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.animal.rabbit.Rabbit;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/state/RabbitRenderState.class */
public class RabbitRenderState extends LivingEntityRenderState {
    public float jumpCompletion;
    public boolean isToast;
    public Rabbit.Variant variant = Rabbit.Variant.DEFAULT;
    public final AnimationState hopAnimationState = new AnimationState();
    public final AnimationState idleHeadTiltAnimationState = new AnimationState();
}

package net.minecraft.world.entity;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/* loaded from: client (1).jar:net/minecraft/world/entity/Saddleable.class */
public interface Saddleable {
    public static final Holder<SoundEvent> DEFAULT_EQUIP_SOUND = SoundEvents.HORSE_SADDLE;

    Holder<SoundEvent> getSaddleEquipSound();
}

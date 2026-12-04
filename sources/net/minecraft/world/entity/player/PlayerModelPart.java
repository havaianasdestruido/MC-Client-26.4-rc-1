package net.minecraft.world.entity.player;

import com.mojang.serialization.Codec;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/entity/player/PlayerModelPart.class */
public enum PlayerModelPart implements StringRepresentable {
    CAPE(0, "cape"),
    JACKET(1, PartNames.JACKET),
    LEFT_SLEEVE(2, "left_sleeve"),
    RIGHT_SLEEVE(3, "right_sleeve"),
    LEFT_PANTS_LEG(4, "left_pants_leg"),
    RIGHT_PANTS_LEG(5, "right_pants_leg"),
    HAT(6, PartNames.HAT);
    
    public static final Codec<PlayerModelPart> CODEC = StringRepresentable.fromEnum(PlayerModelPart::values);
    private final int bit;
    private final int mask;
    private final String id;
    private final Component name;

    PlayerModelPart(final int bit, final String name) {
        this.bit = bit;
        this.mask = 1 << bit;
        this.id = name;
        this.name = Component.translatable("options.modelPart." + name);
    }

    public int getMask() {
        return this.mask;
    }

    public int getBit() {
        return this.bit;
    }

    public String getId() {
        return this.id;
    }

    public Component getName() {
        return this.name;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.id;
    }
}

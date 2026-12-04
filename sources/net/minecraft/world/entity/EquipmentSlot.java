package net.minecraft.world.entity;

import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/entity/EquipmentSlot.class */
public enum EquipmentSlot implements StringRepresentable {
    MAINHAND(Type.HAND, 0, 0, "mainhand"),
    OFFHAND(Type.HAND, 1, 5, "offhand"),
    FEET(Type.HUMANOID_ARMOR, 0, 1, 1, PartNames.FEET),
    LEGS(Type.HUMANOID_ARMOR, 1, 1, 2, "legs"),
    CHEST(Type.HUMANOID_ARMOR, 2, 1, 3, "chest"),
    HEAD(Type.HUMANOID_ARMOR, 3, 1, 4, PartNames.HEAD),
    BODY(Type.ANIMAL_ARMOR, 0, 1, 6, PartNames.BODY),
    SADDLE(Type.SADDLE, 0, 1, 7, "saddle");
    
    public static final int NO_COUNT_LIMIT = 0;
    public static final List<EquipmentSlot> VALUES = List.of((Object[]) values());
    public static final StringRepresentable.EnumCodec<EquipmentSlot> CODEC = StringRepresentable.fromEnum(EquipmentSlot::values);
    public static final StreamCodec<ByteBuf, EquipmentSlot> STREAM_CODEC = ByteBufCodecs.enumCodec(EquipmentSlot.class, s -> {
        return s.id;
    });
    private final Type type;
    private final int index;
    private final int countLimit;
    private final int id;
    private final String name;

    /* loaded from: client (1).jar:net/minecraft/world/entity/EquipmentSlot$Type.class */
    public enum Type {
        HAND,
        HUMANOID_ARMOR,
        ANIMAL_ARMOR,
        SADDLE
    }

    EquipmentSlot(final Type type, final int index, final int countLimit, final int id, final String name) {
        this.type = type;
        this.index = index;
        this.countLimit = countLimit;
        this.id = id;
        this.name = name;
    }

    EquipmentSlot(final Type type, final int index, final int filterFlag, final String name) {
        this(type, index, 0, filterFlag, name);
    }

    public Type getType() {
        return this.type;
    }

    public int getIndex() {
        return this.index;
    }

    public int getIndex(final int base) {
        return base + this.index;
    }

    public ItemStack limit(final ItemStack toEquip) {
        return this.countLimit > 0 ? toEquip.split(this.countLimit) : toEquip;
    }

    public int getId() {
        return this.id;
    }

    public int getFilterBit(final int offset) {
        return this.id + offset;
    }

    public String getName() {
        return this.name;
    }

    public boolean isArmor() {
        return this.type == Type.HUMANOID_ARMOR || this.type == Type.ANIMAL_ARMOR;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }

    public boolean canIncreaseExperience() {
        return this.type != Type.SADDLE;
    }

    public static EquipmentSlot byName(final String name) {
        EquipmentSlot slot = (EquipmentSlot) CODEC.byName(name);
        if (slot != null) {
            return slot;
        }
        throw new IllegalArgumentException("Invalid slot '" + name + "'");
    }
}

package net.minecraft.world.entity;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EquipmentSlot;

/* loaded from: client (1).jar:net/minecraft/world/entity/EquipmentSlotGroup.class */
public enum EquipmentSlotGroup implements StringRepresentable, Iterable<EquipmentSlot> {
    ANY(0, "any", slot -> {
        return true;
    }),
    MAINHAND(1, "mainhand", EquipmentSlot.MAINHAND),
    OFFHAND(2, "offhand", EquipmentSlot.OFFHAND),
    HAND(3, "hand", slot2 -> {
        return slot2.getType() == EquipmentSlot.Type.HAND;
    }),
    FEET(4, PartNames.FEET, EquipmentSlot.FEET),
    LEGS(5, "legs", EquipmentSlot.LEGS),
    CHEST(6, "chest", EquipmentSlot.CHEST),
    HEAD(7, PartNames.HEAD, EquipmentSlot.HEAD),
    ARMOR(8, "armor", (v0) -> {
        return v0.isArmor();
    }),
    BODY(9, PartNames.BODY, EquipmentSlot.BODY),
    SADDLE(10, "saddle", EquipmentSlot.SADDLE);
    
    public static final Codec<EquipmentSlotGroup> CODEC = StringRepresentable.fromEnum(EquipmentSlotGroup::values);
    public static final StreamCodec<ByteBuf, EquipmentSlotGroup> STREAM_CODEC = ByteBufCodecs.enumCodec(EquipmentSlotGroup.class, s -> {
        return s.id;
    });
    private final int id;
    private final String key;
    private final Predicate<EquipmentSlot> predicate;
    private final List<EquipmentSlot> slots;

    EquipmentSlotGroup(final int id, final String key, final Predicate predicate) {
        this.id = id;
        this.key = key;
        this.predicate = predicate;
        this.slots = EquipmentSlot.VALUES.stream().filter(predicate).toList();
    }

    EquipmentSlotGroup(final int id, final String key, final EquipmentSlot slot) {
        this(id, key, s -> {
            return s == slot;
        });
    }

    public static EquipmentSlotGroup bySlot(final EquipmentSlot slot) {
        switch (slot) {
            case MAINHAND:
                return MAINHAND;
            case OFFHAND:
                return OFFHAND;
            case FEET:
                return FEET;
            case LEGS:
                return LEGS;
            case CHEST:
                return CHEST;
            case HEAD:
                return HEAD;
            case BODY:
                return BODY;
            case SADDLE:
                return SADDLE;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.key;
    }

    public boolean test(final EquipmentSlot slot) {
        return this.predicate.test(slot);
    }

    public List<EquipmentSlot> slots() {
        return this.slots;
    }

    @Override // java.lang.Iterable
    public Iterator<EquipmentSlot> iterator() {
        return this.slots.iterator();
    }
}

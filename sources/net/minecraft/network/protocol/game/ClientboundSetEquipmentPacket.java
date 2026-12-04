package net.minecraft.network.protocol.game;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundSetEquipmentPacket.class */
public class ClientboundSetEquipmentPacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSetEquipmentPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ClientboundSetEquipmentPacket::new);
    private static final byte CONTINUE_MASK = Byte.MIN_VALUE;
    private final int entity;
    private final List<Pair<EquipmentSlot, ItemStack>> slots;

    public ClientboundSetEquipmentPacket(final int entity, final List<Pair<EquipmentSlot, ItemStack>> slots) {
        this.entity = entity;
        this.slots = slots;
    }

    private ClientboundSetEquipmentPacket(final RegistryFriendlyByteBuf input) {
        int slotId;
        this.entity = input.readVarInt();
        this.slots = new ArrayList();
        do {
            slotId = input.readByte();
            EquipmentSlot slot = EquipmentSlot.VALUES.get(slotId & 127);
            ItemStack itemStack = ItemStack.OPTIONAL_STREAM_CODEC.decode(input);
            this.slots.add(Pair.of(slot, itemStack));
        } while ((slotId & CONTINUE_MASK) != 0);
    }

    private void write(final RegistryFriendlyByteBuf output) {
        output.writeVarInt(this.entity);
        int size = this.slots.size();
        int i = 0;
        while (i < size) {
            Pair<EquipmentSlot, ItemStack> e = this.slots.get(i);
            EquipmentSlot slotType = (EquipmentSlot) e.getFirst();
            boolean shouldContinue = i != size - 1;
            int slotId = slotType.ordinal();
            output.m1853writeByte(shouldContinue ? slotId | CONTINUE_MASK : slotId);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(output, (ItemStack) e.getSecond());
            i++;
        }
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_SET_EQUIPMENT;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handleSetEquipment(this);
    }

    public int getEntity() {
        return this.entity;
    }

    public List<Pair<EquipmentSlot, ItemStack>> getSlots() {
        return this.slots;
    }
}

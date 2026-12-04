package net.minecraft.network.protocol;

/* loaded from: client (1).jar:net/minecraft/network/protocol/PacketFlow.class */
public enum PacketFlow {
    SERVERBOUND("serverbound"),
    CLIENTBOUND("clientbound");
    
    private final String id;

    PacketFlow(final String id) {
        this.id = id;
    }

    public PacketFlow getOpposite() {
        return this == CLIENTBOUND ? SERVERBOUND : CLIENTBOUND;
    }

    public String id() {
        return this.id;
    }
}

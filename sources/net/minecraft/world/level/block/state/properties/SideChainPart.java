package net.minecraft.world.level.block.state.properties;

import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/properties/SideChainPart.class */
public enum SideChainPart implements StringRepresentable {
    UNCONNECTED("unconnected"),
    RIGHT("right"),
    CENTER("center"),
    LEFT("left");
    
    private final String name;

    SideChainPart(final String name) {
        this.name = name;
    }

    @Override // java.lang.Enum
    public String toString() {
        return getSerializedName();
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }

    public boolean isConnected() {
        return this != UNCONNECTED;
    }

    public boolean isConnectionTowards(final SideChainPart endPart) {
        return this == CENTER || this == endPart;
    }

    public boolean isChainEnd() {
        return this != CENTER;
    }

    public SideChainPart whenConnectedToTheRight() {
        switch (ordinal()) {
            case 0:
            case 3:
                return LEFT;
            case 1:
            case 2:
                return CENTER;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public SideChainPart whenConnectedToTheLeft() {
        switch (ordinal()) {
            case 0:
            case 1:
                return RIGHT;
            case 2:
            case 3:
                return CENTER;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public SideChainPart whenDisconnectedFromTheRight() {
        switch (ordinal()) {
            case 0:
            case 3:
                return UNCONNECTED;
            case 1:
            case 2:
                return RIGHT;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public SideChainPart whenDisconnectedFromTheLeft() {
        switch (ordinal()) {
            case 0:
            case 1:
                return UNCONNECTED;
            case 2:
            case 3:
                return LEFT;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}

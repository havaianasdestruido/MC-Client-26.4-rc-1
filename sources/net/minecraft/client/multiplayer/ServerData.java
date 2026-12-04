package net.minecraft.client.multiplayer;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.PngInfo;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/ServerData.class */
public class ServerData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_ICON_SIZE = 1024;
    public String name;
    public String ip;
    public Component status;
    public Component motd;
    public ServerStatus.Players players;
    public long ping;
    private byte[] iconBytes;
    private Type type;
    private int acceptedCodeOfConduct;
    public int protocol = SharedConstants.getCurrentVersion().protocolVersion();
    public Component version = Component.literal(SharedConstants.getCurrentVersion().name());
    public List<Component> playerList = Collections.emptyList();
    private ServerPackStatus packStatus = ServerPackStatus.PROMPT;
    private State state = State.INITIAL;

    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ServerData$State.class */
    public enum State {
        INITIAL,
        PINGING,
        UNREACHABLE,
        INCOMPATIBLE,
        SUCCESSFUL
    }

    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ServerData$Type.class */
    public enum Type {
        LAN,
        REALM,
        OTHER
    }

    public ServerData(final String name, final String ip, final Type type) {
        this.name = name;
        this.ip = ip;
        this.type = type;
    }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putString(JigsawBlockEntity.NAME, this.name);
        tag.putString("ip", this.ip);
        tag.storeNullable("icon", ExtraCodecs.BASE64_STRING, this.iconBytes);
        tag.store(ServerPackStatus.FIELD_CODEC, this.packStatus);
        if (this.acceptedCodeOfConduct != 0) {
            tag.putInt("acceptedCodeOfConduct", this.acceptedCodeOfConduct);
        }
        return tag;
    }

    public ServerPackStatus getResourcePackStatus() {
        return this.packStatus;
    }

    public void setResourcePackStatus(final ServerPackStatus packStatus) {
        this.packStatus = packStatus;
    }

    public static ServerData read(final CompoundTag tag) {
        ServerData server = new ServerData(tag.getStringOr(JigsawBlockEntity.NAME, LocalTime.ROOT_LOCALE), tag.getStringOr("ip", LocalTime.ROOT_LOCALE), Type.OTHER);
        server.setIconBytes((byte[]) tag.read("icon", ExtraCodecs.BASE64_STRING).orElse(null));
        server.setResourcePackStatus((ServerPackStatus) tag.read(ServerPackStatus.FIELD_CODEC).orElse(ServerPackStatus.PROMPT));
        server.acceptedCodeOfConduct = tag.getIntOr("acceptedCodeOfConduct", 0);
        return server;
    }

    public byte[] getIconBytes() {
        return this.iconBytes;
    }

    public void setIconBytes(final byte[] iconBytes) {
        this.iconBytes = iconBytes;
    }

    public boolean isLan() {
        return this.type == Type.LAN;
    }

    public boolean isRealm() {
        return this.type == Type.REALM;
    }

    public Type type() {
        return this.type;
    }

    public boolean hasAcceptedCodeOfConduct(final String codeOfConduct) {
        return this.acceptedCodeOfConduct == codeOfConduct.hashCode();
    }

    public void acceptCodeOfConduct(final String codeOfConduct) {
        this.acceptedCodeOfConduct = codeOfConduct.hashCode();
    }

    public void clearCodeOfConduct() {
        this.acceptedCodeOfConduct = 0;
    }

    public void copyNameIconFrom(final ServerData other) {
        this.ip = other.ip;
        this.name = other.name;
        this.iconBytes = other.iconBytes;
    }

    public void copyFrom(final ServerData other) {
        copyNameIconFrom(other);
        setResourcePackStatus(other.getResourcePackStatus());
        this.type = other.type;
    }

    public State state() {
        return this.state;
    }

    public void setState(final State state) {
        this.state = state;
    }

    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ServerData$ServerPackStatus.class */
    public enum ServerPackStatus {
        ENABLED("enabled"),
        DISABLED("disabled"),
        PROMPT("prompt");
        
        public static final MapCodec<ServerPackStatus> FIELD_CODEC = Codec.BOOL.optionalFieldOf("acceptTextures").xmap(acceptTextures -> {
            return (ServerPackStatus) acceptTextures.map(b -> {
                return b.booleanValue() ? ENABLED : DISABLED;
            }).orElse(PROMPT);
        }, status -> {
            switch (status.ordinal()) {
                case 0:
                    return Optional.of(true);
                case 1:
                    return Optional.of(false);
                case 2:
                    return Optional.empty();
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        });
        private final Component name;

        ServerPackStatus(final String name) {
            this.name = Component.translatable("manageServer.resourcePack." + name);
        }

        public Component getName() {
            return this.name;
        }
    }

    public static byte[] validateIcon(final byte[] bytes) {
        if (bytes != null) {
            try {
                PngInfo iconInfo = PngInfo.fromBytes(bytes);
                if (iconInfo.width() <= 1024) {
                    if (iconInfo.height() <= 1024) {
                        return bytes;
                    }
                    return null;
                }
                return null;
            } catch (IOException e) {
                LOGGER.warn("Failed to decode server icon", e);
                return null;
            }
        }
        return null;
    }
}

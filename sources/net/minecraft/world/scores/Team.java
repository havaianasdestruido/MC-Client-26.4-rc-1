package net.minecraft.world.scores;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/scores/Team.class */
public abstract class Team {
    public abstract String getName();

    public abstract MutableComponent getFormattedName(Component teamMemberName);

    public abstract boolean canSeeFriendlyInvisibles();

    public abstract boolean isAllowFriendlyFire();

    public abstract Visibility getNameTagVisibility();

    public abstract Optional<TeamColor> getColor();

    public abstract Collection<String> getPlayers();

    public abstract Visibility getDeathMessageVisibility();

    public abstract CollisionRule getCollisionRule();

    public boolean isAlliedTo(final Team other) {
        if (other != null && this == other) {
            return true;
        }
        return false;
    }

    /* loaded from: client (1).jar:net/minecraft/world/scores/Team$Visibility.class */
    public enum Visibility implements StringRepresentable {
        ALWAYS("always", 0),
        NEVER("never", 1),
        HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2),
        HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);
        
        public static final Codec<Visibility> CODEC = StringRepresentable.fromEnum(Visibility::values);
        public static final StreamCodec<ByteBuf, Visibility> STREAM_CODEC = ByteBufCodecs.enumCodec(Visibility.class, v -> {
            return v.id;
        });
        public final String name;
        public final int id;

        Visibility(final String name, final int id) {
            this.name = name;
            this.id = id;
        }

        public Component getDisplayName() {
            return Component.translatable("team.visibility." + this.name);
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/scores/Team$CollisionRule.class */
    public enum CollisionRule implements StringRepresentable {
        ALWAYS("always", 0),
        NEVER("never", 1),
        PUSH_OTHER_TEAMS("pushOtherTeams", 2),
        PUSH_OWN_TEAM("pushOwnTeam", 3);
        
        public static final Codec<CollisionRule> CODEC = StringRepresentable.fromEnum(CollisionRule::values);
        public static final StreamCodec<ByteBuf, CollisionRule> STREAM_CODEC = ByteBufCodecs.enumCodec(CollisionRule.class, r -> {
            return r.id;
        });
        public final String name;
        public final int id;

        CollisionRule(final String name, final int id) {
            this.name = name;
            this.id = id;
        }

        public Component getDisplayName() {
            return Component.translatable("team.collision." + this.name);
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }
}

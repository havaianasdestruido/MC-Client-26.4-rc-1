package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/Goal.class */
public abstract class Goal {
    private final EnumSet<Flag> flags = EnumSet.noneOf(Flag.class);

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/Goal$Flag.class */
    public enum Flag {
        MOVE,
        LOOK,
        JUMP,
        TARGET
    }

    public abstract boolean canUse();

    public boolean canContinueToUse() {
        return canUse();
    }

    public boolean isInterruptable() {
        return true;
    }

    public void start() {
    }

    public void stop() {
    }

    public boolean requiresUpdateEveryTick() {
        return false;
    }

    public void tick() {
    }

    public void setFlags(final EnumSet<Flag> requiredControlFlags) {
        this.flags.clear();
        this.flags.addAll(requiredControlFlags);
    }

    public String toString() {
        return getClass().getSimpleName();
    }

    public EnumSet<Flag> getFlags() {
        return this.flags;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int adjustedTickDelay(final int ticks) {
        return requiresUpdateEveryTick() ? ticks : reducedTickDelay(ticks);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static int reducedTickDelay(final int ticks) {
        return Mth.positiveCeilDiv(ticks, 2);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static ServerLevel getServerLevel(final Entity entity) {
        return (ServerLevel) entity.level();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static ServerLevel getServerLevel(final Level level) {
        return (ServerLevel) level;
    }
}

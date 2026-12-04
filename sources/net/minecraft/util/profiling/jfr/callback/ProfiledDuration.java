package net.minecraft.util.profiling.jfr.callback;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/callback/ProfiledDuration.class */
public interface ProfiledDuration {
    void finish(boolean success);
}

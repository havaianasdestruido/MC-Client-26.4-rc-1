package net.minecraft.commands;

import net.minecraft.world.flag.FeatureFlagSet;

/* loaded from: client (1).jar:net/minecraft/commands/CommandBuildContext.class */
public interface CommandBuildContext {
    FeatureFlagSet enabledFeatures();

    static CommandBuildContext simple(final FeatureFlagSet enabledFeatures) {
        return new CommandBuildContext() { // from class: net.minecraft.commands.CommandBuildContext.1
            @Override // net.minecraft.commands.CommandBuildContext
            public FeatureFlagSet enabledFeatures() {
                return FeatureFlagSet.this;
            }
        };
    }
}

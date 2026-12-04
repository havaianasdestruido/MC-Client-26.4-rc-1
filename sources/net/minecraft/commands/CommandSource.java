package net.minecraft.commands;

import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/commands/CommandSource.class */
public interface CommandSource {
    public static final CommandSource NULL = new CommandSource() { // from class: net.minecraft.commands.CommandSource.1
        @Override // net.minecraft.commands.CommandSource
        public void sendSystemMessage(final Component message) {
        }

        @Override // net.minecraft.commands.CommandSource
        public boolean acceptsSuccess() {
            return false;
        }

        @Override // net.minecraft.commands.CommandSource
        public boolean acceptsFailure() {
            return false;
        }

        @Override // net.minecraft.commands.CommandSource
        public boolean shouldInformAdmins() {
            return false;
        }
    };

    void sendSystemMessage(Component message);

    boolean acceptsSuccess();

    boolean acceptsFailure();

    boolean shouldInformAdmins();

    default boolean alwaysAccepts() {
        return false;
    }
}

package net.minecraft.commands;

import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/commands/FunctionInstantiationException.class */
public class FunctionInstantiationException extends Exception {
    private final Component messageComponent;

    public FunctionInstantiationException(final Component messageComponent) {
        super(messageComponent.getString());
        this.messageComponent = messageComponent;
    }

    public Component messageComponent() {
        return this.messageComponent;
    }
}

package net.minecraft.commands.arguments.selector.options;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/selector/options/SetOnceOptionState.class */
public class SetOnceOptionState {
    private boolean hasValue;

    public boolean canParse() {
        return !this.hasValue;
    }

    public void markParsed() {
        this.hasValue = true;
    }
}

package net.minecraft.commands;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/commands/CommandResultCallback.class */
public interface CommandResultCallback {
    public static final CommandResultCallback EMPTY = new CommandResultCallback() { // from class: net.minecraft.commands.CommandResultCallback.1
        @Override // net.minecraft.commands.CommandResultCallback
        public void onResult(final boolean success, final int result) {
        }

        public String toString() {
            return "<empty>";
        }
    };

    void onResult(boolean success, int result);

    default void onSuccess(final int result) {
        onResult(true, result);
    }

    default void onFailure() {
        onResult(false, 0);
    }

    static CommandResultCallback chain(final CommandResultCallback first, final CommandResultCallback second) {
        if (first == EMPTY) {
            return second;
        }
        if (second == EMPTY) {
            return first;
        }
        return success, result -> {
            first.onResult(success, result);
            second.onResult(success, result);
        };
    }
}

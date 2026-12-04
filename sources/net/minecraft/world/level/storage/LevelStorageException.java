package net.minecraft.world.level.storage;

import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/LevelStorageException.class */
public class LevelStorageException extends RuntimeException {
    private final Component messageComponent;

    public LevelStorageException(final Component message) {
        super(message.getString());
        this.messageComponent = message;
    }

    public LevelStorageException(final Component message, final Exception e) {
        super(message.getString(), e);
        this.messageComponent = message;
    }

    public Component getMessageComponent() {
        return this.messageComponent;
    }
}

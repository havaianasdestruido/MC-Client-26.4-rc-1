package net.minecraft.world.level.saveddata;

/* loaded from: client (1).jar:net/minecraft/world/level/saveddata/SavedData.class */
public abstract class SavedData {
    private boolean dirty;

    public void setDirty() {
        setDirty(true);
    }

    public void setDirty(final boolean dirty) {
        this.dirty = dirty;
    }

    public boolean isDirty() {
        return this.dirty;
    }
}

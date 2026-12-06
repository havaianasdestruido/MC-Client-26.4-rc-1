package net.minecraft.network.syncher;

/* loaded from: client (1).jar:net/minecraft/network/syncher/EntityDataAccessor.class */
public record EntityDataAccessor<T>(int id, EntityDataSerializer<T> serializer) {
    public int id() {
        return this.id;
    }

    public EntityDataSerializer<T> serializer() {
        return this.serializer;
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        EntityDataAccessor<?> that = (EntityDataAccessor) o;
        return this.id == that.id;
    }

    public int hashCode() {
        return this.id;
    }

    public String toString() {
        return "<entity data: " + this.id + ">";
    }
}

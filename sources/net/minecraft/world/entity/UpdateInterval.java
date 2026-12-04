package net.minecraft.world.entity;

/* loaded from: client (1).jar:net/minecraft/world/entity/UpdateInterval.class */
public interface UpdateInterval {
    public static final UpdateInterval NEVER = new UpdateInterval() { // from class: net.minecraft.world.entity.UpdateInterval.1
        @Override // net.minecraft.world.entity.UpdateInterval
        public boolean test(final int tick) {
            return false;
        }

        @Override // net.minecraft.world.entity.UpdateInterval
        public int nextInterval(final int tick) {
            return 0;
        }
    };

    boolean test(int tick);

    int nextInterval(int tick);

    static UpdateInterval periodic(final int period) {
        return new UpdateInterval() { // from class: net.minecraft.world.entity.UpdateInterval.2
            @Override // net.minecraft.world.entity.UpdateInterval
            public boolean test(final int tick) {
                return tick % period == 0;
            }

            @Override // net.minecraft.world.entity.UpdateInterval
            public int nextInterval(final int tick) {
                return ((tick / period) * period) + period;
            }
        };
    }
}

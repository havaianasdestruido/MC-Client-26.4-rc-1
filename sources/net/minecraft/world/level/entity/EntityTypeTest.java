package net.minecraft.world.level.entity;

/* loaded from: client (1).jar:net/minecraft/world/level/entity/EntityTypeTest.class */
public interface EntityTypeTest<B, T extends B> {
    T tryCast(B entity);

    Class<? extends B> getBaseClass();

    static <B, T extends B> EntityTypeTest<B, T> forClass(final Class<T> cls) {
        return (EntityTypeTest<B, T>) new EntityTypeTest<B, T>() { // from class: net.minecraft.world.level.entity.EntityTypeTest.1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // net.minecraft.world.level.entity.EntityTypeTest
            public T tryCast(final B entity) {
                if (cls.isInstance(entity)) {
                    return entity;
                }
                return null;
            }

            @Override // net.minecraft.world.level.entity.EntityTypeTest
            public Class<? extends B> getBaseClass() {
                return cls;
            }
        };
    }

    static <B, T extends B> EntityTypeTest<B, T> forExactClass(final Class<T> cls) {
        return (EntityTypeTest<B, T>) new EntityTypeTest<B, T>() { // from class: net.minecraft.world.level.entity.EntityTypeTest.2
            /* JADX WARN: Multi-variable type inference failed */
            @Override // net.minecraft.world.level.entity.EntityTypeTest
            public T tryCast(final B entity) {
                if (cls.equals(entity.getClass())) {
                    return entity;
                }
                return null;
            }

            @Override // net.minecraft.world.level.entity.EntityTypeTest
            public Class<? extends B> getBaseClass() {
                return cls;
            }
        };
    }
}

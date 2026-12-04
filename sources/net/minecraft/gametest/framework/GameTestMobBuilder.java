package net.minecraft.gametest.framework;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestMobBuilder.class */
public class GameTestMobBuilder<E extends Mob> extends GameTestEntityBuilder<E> {
    private boolean freeWill;

    public GameTestMobBuilder(final GameTestHelper testHelper, final EntityType<E> entityType, final Vec3 position) {
        super(testHelper, entityType, position);
        this.freeWill = true;
    }

    public GameTestMobBuilder<E> withNoFreeWill() {
        this.freeWill = false;
        return this;
    }

    @Override // net.minecraft.gametest.framework.GameTestEntityBuilder
    public E spawn() {
        E entity = (E) super.spawn();
        if (!this.freeWill) {
            entity.removeFreeWill();
        }
        return entity;
    }
}

package net.minecraft.world.level.gamerules;

import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/level/gamerules/GameRuleType.class */
public enum GameRuleType implements StringRepresentable {
    INT("integer"),
    BOOL("boolean");
    
    private final String name;

    GameRuleType(final String name) {
        this.name = name;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }
}

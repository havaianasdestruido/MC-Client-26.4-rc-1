package net.minecraft.world.level.gamerules;

/* loaded from: client (1).jar:net/minecraft/world/level/gamerules/GameRuleTypeVisitor.class */
public interface GameRuleTypeVisitor {
    default <T> void visit(final GameRule<T> gameRule) {
    }

    default void visitBoolean(final GameRule<Boolean> gameRule) {
    }

    default void visitInteger(final GameRule<Integer> gameRule) {
    }
}

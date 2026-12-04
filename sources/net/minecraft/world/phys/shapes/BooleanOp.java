package net.minecraft.world.phys.shapes;

/* loaded from: client (1).jar:net/minecraft/world/phys/shapes/BooleanOp.class */
public interface BooleanOp {
    public static final BooleanOp FALSE = first, second -> {
        return false;
    };
    public static final BooleanOp NOT_OR = first, second -> {
        return (first || second) ? false : true;
    };
    public static final BooleanOp ONLY_SECOND = first, second -> {
        return second && !first;
    };
    public static final BooleanOp NOT_FIRST = first, second -> {
        return !first;
    };
    public static final BooleanOp ONLY_FIRST = first, second -> {
        return first && !second;
    };
    public static final BooleanOp NOT_SECOND = first, second -> {
        return !second;
    };
    public static final BooleanOp NOT_SAME = first, second -> {
        return first != second;
    };
    public static final BooleanOp NOT_AND = first, second -> {
        return (first && second) ? false : true;
    };
    public static final BooleanOp AND = first, second -> {
        return first && second;
    };
    public static final BooleanOp SAME = first, second -> {
        return first == second;
    };
    public static final BooleanOp SECOND = first, second -> {
        return second;
    };
    public static final BooleanOp CAUSES = first, second -> {
        return !first || second;
    };
    public static final BooleanOp FIRST = first, second -> {
        return first;
    };
    public static final BooleanOp CAUSED_BY = first, second -> {
        return first || !second;
    };
    public static final BooleanOp OR = first, second -> {
        return first || second;
    };
    public static final BooleanOp TRUE = first, second -> {
        return true;
    };

    boolean apply(final boolean first, final boolean second);
}

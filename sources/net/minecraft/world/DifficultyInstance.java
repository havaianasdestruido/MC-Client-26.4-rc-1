package net.minecraft.world;

/* loaded from: client (1).jar:net/minecraft/world/DifficultyInstance.class */
public class DifficultyInstance {
    private static final float DIFFICULTY_TIME_GLOBAL_OFFSET = -72000.0f;
    private static final float MAX_DIFFICULTY_TIME_GLOBAL = 1440000.0f;
    private static final float MAX_DIFFICULTY_TIME_LOCAL = 3600000.0f;
    private final Difficulty base;
    private final float effectiveDifficulty;

    public DifficultyInstance(final Difficulty base, final long totalGameTime, final long localGameTime, final float moonBrightness) {
        this.base = base;
        this.effectiveDifficulty = calculateDifficulty(base, totalGameTime, localGameTime, moonBrightness);
    }

    public Difficulty getDifficulty() {
        return this.base;
    }

    public float getEffectiveDifficulty() {
        return this.effectiveDifficulty;
    }

    public boolean isHard() {
        return this.effectiveDifficulty >= ((float) Difficulty.HARD.ordinal());
    }

    public boolean isHarderThan(final float requiredDifficulty) {
        return this.effectiveDifficulty > requiredDifficulty;
    }

    public float getSpecialMultiplier() {
        if (this.effectiveDifficulty < 2.0f) {
            return 0.0f;
        }
        if (this.effectiveDifficulty > 4.0f) {
            return 1.0f;
        }
        return (this.effectiveDifficulty - 2.0f) / 2.0f;
    }

    private float calculateDifficulty(final Difficulty base, final long totalGameTime, final long localGameTime, final float moonBrightness) {
        if (base == Difficulty.PEACEFUL) {
            return 0.0f;
        }
        boolean isHard = base == Difficulty.HARD;
        float globalScale = Math.clamp((((float) totalGameTime) + DIFFICULTY_TIME_GLOBAL_OFFSET) / MAX_DIFFICULTY_TIME_GLOBAL, 0.0f, 1.0f) * 0.25f;
        float scale = 0.75f + globalScale;
        float localScale = 0.0f + (Math.clamp(((float) localGameTime) / 3600000.0f, 0.0f, 1.0f) * (isHard ? 1.0f : 0.75f)) + Math.clamp(moonBrightness * 0.25f, 0.0f, globalScale);
        if (base == Difficulty.EASY) {
            localScale *= 0.5f;
        }
        return base.getId() * (scale + localScale);
    }
}

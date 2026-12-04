package net.minecraft.client.renderer.item.properties.numeric;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/client/renderer/item/properties/numeric/NeedleDirectionHelper.class */
public abstract class NeedleDirectionHelper {
    private final boolean wobble;

    /* loaded from: client (1).jar:net/minecraft/client/renderer/item/properties/numeric/NeedleDirectionHelper$Wobbler.class */
    public interface Wobbler {
        float rotation();

        boolean shouldUpdate(long tick);

        void update(long tick, float targetRotation);
    }

    protected abstract float calculate(final ItemStack itemStack, final ClientLevel level, final int seed, final ItemOwner owner);

    /* JADX INFO: Access modifiers changed from: protected */
    public NeedleDirectionHelper(final boolean wobble) {
        this.wobble = wobble;
    }

    public float get(final ItemStack itemStack, ClientLevel clientLevel, final ItemOwner owner, final int seed) {
        if (owner == null) {
            return 0.0f;
        }
        if (clientLevel == null) {
            Level level = owner.level();
            if (level instanceof ClientLevel) {
                ClientLevel level2 = (ClientLevel) level;
                clientLevel = level2;
            }
        }
        if (clientLevel == null) {
            return 0.0f;
        }
        return calculate(itemStack, clientLevel, seed, owner);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean wobble() {
        return this.wobble;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Wobbler newWobbler(final float factor) {
        return this.wobble ? standardWobbler(factor) : nonWobbler();
    }

    public static Wobbler standardWobbler(final float factor) {
        return new Wobbler() { // from class: net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper.1
            private float rotation;
            private float deltaRotation;
            private long lastUpdateTick;

            @Override // net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper.Wobbler
            public float rotation() {
                return this.rotation;
            }

            @Override // net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper.Wobbler
            public boolean shouldUpdate(final long tick) {
                return this.lastUpdateTick != tick;
            }

            @Override // net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper.Wobbler
            public void update(final long tick, final float targetRotation) {
                this.lastUpdateTick = tick;
                float tempDeltaRotation = Mth.positiveModulo((targetRotation - this.rotation) + 0.5f, 1.0f) - 0.5f;
                this.deltaRotation += tempDeltaRotation * 0.1f;
                this.deltaRotation *= factor;
                this.rotation = Mth.positiveModulo(this.rotation + this.deltaRotation, 1.0f);
            }
        };
    }

    public static Wobbler nonWobbler() {
        return new Wobbler() { // from class: net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper.2
            private float targetValue;

            @Override // net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper.Wobbler
            public float rotation() {
                return this.targetValue;
            }

            @Override // net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper.Wobbler
            public boolean shouldUpdate(final long tick) {
                return true;
            }

            @Override // net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper.Wobbler
            public void update(final long tick, final float targetRotation) {
                this.targetValue = targetRotation;
            }
        };
    }
}

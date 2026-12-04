package net.minecraft.world.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/ItemBasedSteering.class */
public class ItemBasedSteering {
    private static final int MIN_BOOST_TIME = 140;
    private static final int MAX_BOOST_TIME = 700;
    private static final String ITEM_BASED_STEERING_TAG = "item_based_steering";
    private static final String BOOSTING_TAG = "boosting";
    private static final String BOOST_TIME_TAG = "boost_time";
    private static final String BOOST_TIME_TOTAL_TAG = "boost_time_total";
    private final SynchedEntityData entityData;
    private final EntityDataAccessor<Integer> boostTimeAccessor;
    private boolean boosting;
    private int boostTime;

    public ItemBasedSteering(final SynchedEntityData entityData, final EntityDataAccessor<Integer> boostTimeAccessor) {
        this.entityData = entityData;
        this.boostTimeAccessor = boostTimeAccessor;
    }

    public void onSynced() {
        if (boostTimeTotal() > 0) {
            this.boosting = true;
            this.boostTime = 0;
            return;
        }
        this.boosting = false;
    }

    public boolean boost(final RandomSource random) {
        if (this.boosting) {
            return false;
        }
        this.boosting = true;
        this.boostTime = 0;
        setBoostTimeTotal(random.nextIntBetweenInclusive(140, MAX_BOOST_TIME));
        return true;
    }

    public void tickBoost() {
        if (this.boosting) {
            int i = this.boostTime;
            this.boostTime = i + 1;
            if (i > boostTimeTotal()) {
                this.boosting = false;
                setBoostTimeTotal(0);
            }
        }
    }

    public float boostFactor() {
        if (this.boosting) {
            return 1.0f + (1.15f * Mth.sin((this.boostTime / boostTimeTotal()) * 3.1415927f));
        }
        return 1.0f;
    }

    private int boostTimeTotal() {
        return ((Integer) this.entityData.get(this.boostTimeAccessor)).intValue();
    }

    private void setBoostTimeTotal(final int input) {
        this.entityData.set(this.boostTimeAccessor, Integer.valueOf(input));
    }

    public void save(final ValueOutput output) {
        ValueOutput data = output.child(ITEM_BASED_STEERING_TAG);
        data.putBoolean(BOOSTING_TAG, this.boosting);
        data.putInt(BOOST_TIME_TAG, this.boostTime);
        data.putInt(BOOST_TIME_TOTAL_TAG, boostTimeTotal());
    }

    public void load(final ValueInput input) {
        ValueInput data = input.childOrEmpty(ITEM_BASED_STEERING_TAG);
        this.boosting = data.getBooleanOr(BOOSTING_TAG, false);
        this.boostTime = data.getIntOr(BOOST_TIME_TAG, 0);
        setBoostTimeTotal(!this.boosting ? 0 : data.getIntOr(BOOST_TIME_TOTAL_TAG, 0));
    }
}

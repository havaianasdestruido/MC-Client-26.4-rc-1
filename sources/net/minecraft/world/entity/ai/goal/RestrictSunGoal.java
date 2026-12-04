package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.GoalUtils;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/RestrictSunGoal.class */
public class RestrictSunGoal extends Goal {
    private final PathfinderMob mob;

    public RestrictSunGoal(final PathfinderMob mob) {
        this.mob = mob;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        return this.mob.level().isBrightOutside() && this.mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && GoalUtils.hasGroundPathNavigation(this.mob);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        PathNavigation navigation = this.mob.getNavigation();
        if (navigation instanceof GroundPathNavigation) {
            GroundPathNavigation pathNavigation = (GroundPathNavigation) navigation;
            pathNavigation.setAvoidSun(true);
        }
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        if (GoalUtils.hasGroundPathNavigation(this.mob)) {
            PathNavigation navigation = this.mob.getNavigation();
            if (navigation instanceof GroundPathNavigation) {
                GroundPathNavigation pathNavigation = (GroundPathNavigation) navigation;
                pathNavigation.setAvoidSun(false);
            }
        }
    }
}

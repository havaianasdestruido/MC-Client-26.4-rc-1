package net.minecraft.world.entity.animal.parrot;

import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueOutput;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/parrot/ShoulderRidingEntity.class */
public abstract class ShoulderRidingEntity extends TamableAnimal {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int RIDE_COOLDOWN = 100;
    private int rideCooldownCounter;

    /* JADX INFO: Access modifiers changed from: protected */
    public ShoulderRidingEntity(final EntityType<? extends ShoulderRidingEntity> type, final Level level) {
        super(type, level);
    }

    public boolean setEntityOnShoulder(final ServerPlayer player) {
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER);
        try {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registryAccess());
            saveWithoutId(output);
            output.putString("id", getEncodeId());
            if (player.setEntityOnShoulder(output.buildResult())) {
                discard();
                reporter.close();
                return true;
            }
            reporter.close();
            return false;
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        this.rideCooldownCounter++;
        super.tick();
    }

    public boolean canSitOnShoulder() {
        return this.rideCooldownCounter > 100;
    }
}

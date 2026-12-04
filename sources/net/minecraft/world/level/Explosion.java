package net.minecraft.world.level;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/Explosion.class */
public interface Explosion {
    /*  JADX ERROR: Method load error
        jadx.core.utils.exceptions.DecodeException: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.world.level.Explosion.getIndirectSourceEntity(net.minecraft.world.entity.Entity):net.minecraft.world.entity.LivingEntity, file: client (1).jar:net/minecraft/world/level/Explosion.class
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:158)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        Caused by: java.lang.ArrayIndexOutOfBoundsException
        */
    static net.minecraft.world.entity.LivingEntity getIndirectSourceEntity(net.minecraft.world.entity.Entity r0) {
        /*
        // Can't load method instructions: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.world.level.Explosion.getIndirectSourceEntity(net.minecraft.world.entity.Entity):net.minecraft.world.entity.LivingEntity, file: client (1).jar:net/minecraft/world/level/Explosion.class
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.Explosion.getIndirectSourceEntity(net.minecraft.world.entity.Entity):net.minecraft.world.entity.LivingEntity");
    }

    ServerLevel level();

    BlockInteraction getBlockInteraction();

    LivingEntity getIndirectSourceEntity();

    Entity getDirectSourceEntity();

    float radius();

    Vec3 center();

    boolean canTriggerBlocks();

    boolean shouldAffectBlocklikeEntities();

    static DamageSource getDefaultDamageSource(final Level level, final Entity source) {
        return level.damageSources().explosion(source, getIndirectSourceEntity(source));
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/Explosion$BlockInteraction.class */
    public enum BlockInteraction {
        KEEP(false),
        DESTROY(true),
        DESTROY_WITH_DECAY(true),
        TRIGGER_BLOCK(false);
        
        private final boolean shouldAffectBlocklikeEntities;

        BlockInteraction(final boolean shouldAffectBlocklikeEntities) {
            this.shouldAffectBlocklikeEntities = shouldAffectBlocklikeEntities;
        }

        public boolean shouldAffectBlocklikeEntities() {
            return this.shouldAffectBlocklikeEntities;
        }
    }
}

package net.minecraft.world.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestDimensions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/* loaded from: client (1).jar:net/minecraft/world/item/CrossbowItem.class */
public class CrossbowItem extends ProjectileWeaponItem {
    private static final float MAX_CHARGE_DURATION = 1.25f;
    public static final int DEFAULT_RANGE = 8;
    private boolean startSoundPlayed;
    private boolean midLoadSoundPlayed;
    private static final float START_SOUND_PERCENT = 0.2f;
    private static final float MID_SOUND_PERCENT = 0.5f;
    private static final float ARROW_POWER = 3.15f;
    private static final float FIREWORK_POWER = 1.6f;
    public static final float MOB_ARROW_POWER = 1.6f;
    private static final ChargingSounds DEFAULT_SOUNDS = new ChargingSounds(Optional.of(SoundEvents.CROSSBOW_LOADING_START), Optional.of(SoundEvents.CROSSBOW_LOADING_MIDDLE), Optional.of(SoundEvents.CROSSBOW_LOADING_END));

    public CrossbowItem(final Item.Properties properties) {
        super(properties);
        this.startSoundPlayed = false;
        this.midLoadSoundPlayed = false;
    }

    @Override // net.minecraft.world.item.ProjectileWeaponItem
    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return ARROW_OR_FIREWORK;
    }

    @Override // net.minecraft.world.item.ProjectileWeaponItem
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return ARROW_ONLY;
    }

    @Override // net.minecraft.world.item.Item
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        ChargedProjectiles chargedProjectiles = (ChargedProjectiles) itemStack.get(DataComponents.CHARGED_PROJECTILES);
        if (chargedProjectiles != null && !chargedProjectiles.isEmpty()) {
            performShooting(level, player, hand, itemStack, getShootingPower(chargedProjectiles), 1.0f, null);
            return InteractionResult.CONSUME;
        } else if (!player.getProjectile(itemStack).isEmpty()) {
            this.startSoundPlayed = false;
            this.midLoadSoundPlayed = false;
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        } else {
            return InteractionResult.FAIL;
        }
    }

    private static float getShootingPower(final ChargedProjectiles projectiles) {
        if (projectiles.contains(Items.FIREWORK_ROCKET)) {
            return 1.6f;
        }
        return ARROW_POWER;
    }

    @Override // net.minecraft.world.item.Item
    public boolean releaseUsing(final ItemStack itemStack, final Level level, final LivingEntity entity, final int remainingTime) {
        int timeHeld = getUseDuration(itemStack, entity) - remainingTime;
        return getPowerForTime(timeHeld, itemStack, entity) >= 1.0f && isCharged(itemStack);
    }

    private static boolean tryLoadProjectiles(final LivingEntity shooter, final ItemStack heldItem) {
        List<ItemStack> drawn = draw(heldItem, shooter.getProjectile(heldItem), shooter);
        if (!drawn.isEmpty()) {
            heldItem.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.ofNonEmpty(drawn));
            return true;
        }
        return false;
    }

    public static boolean isCharged(final ItemStack itemStack) {
        ChargedProjectiles projectiles = (ChargedProjectiles) itemStack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        return !projectiles.isEmpty();
    }

    @Override // net.minecraft.world.item.ProjectileWeaponItem
    protected void shootProjectile(final LivingEntity livingEntity, final Projectile projectileEntity, final int index, final float power, final float uncertainty, final float angle, final LivingEntity targetOverride) {
        Vector3f shotVector;
        if (targetOverride != null) {
            double xd = targetOverride.getX() - livingEntity.getX();
            double zd = targetOverride.getZ() - livingEntity.getZ();
            double distanceToTarget = Math.sqrt((xd * xd) + (zd * zd));
            double yd = (targetOverride.getY(0.3333333333333333d) - projectileEntity.getY()) + (distanceToTarget * 0.20000000298023224d);
            shotVector = getProjectileShotVector(livingEntity, new Vec3(xd, yd, zd), angle);
        } else {
            Vec3 upVector = livingEntity.getUpVector(1.0f);
            Quaternionf upQuaternion = new Quaternionf().setAngleAxis(angle * 0.017453292f, upVector.x, upVector.y, upVector.z);
            Vec3 viewVec = livingEntity.getViewVector(1.0f);
            shotVector = viewVec.toVector3f().rotate(upQuaternion);
        }
        projectileEntity.shoot(shotVector.x(), shotVector.y(), shotVector.z(), power, uncertainty);
        float soundPitch = getShotPitch(livingEntity.getRandom(), index);
        livingEntity.level().playSound((Entity) null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), SoundEvents.CROSSBOW_SHOOT, livingEntity.getSoundSource(), 1.0f, soundPitch);
    }

    private static Vector3f getProjectileShotVector(final LivingEntity body, final Vec3 originalVector, final float angle) {
        Vector3f viewVec = originalVector.toVector3f().normalize();
        Vector3f rightVectorPreRot = new Vector3f(viewVec).cross(new Vector3f(0.0f, 1.0f, 0.0f));
        if (rightVectorPreRot.lengthSquared() <= 1.0E-7d) {
            Vec3 up = body.getUpVector(1.0f);
            rightVectorPreRot = new Vector3f(viewVec).cross(up.toVector3f());
        }
        Vector3f viewVec3f = new Vector3f(viewVec).rotateAxis(1.5707964f, rightVectorPreRot.x, rightVectorPreRot.y, rightVectorPreRot.z);
        return new Vector3f(viewVec).rotateAxis(angle * 0.017453292f, viewVec3f.x, viewVec3f.y, viewVec3f.z);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.item.ProjectileWeaponItem
    public Projectile createProjectile(final Level level, final LivingEntity shooter, final ItemStack heldItem, final ItemStack projectile, final boolean isCrit) {
        if (projectile.is((ItemStack) Items.FIREWORK_ROCKET)) {
            return new FireworkRocketEntity(level, projectile, shooter, shooter.getX(), shooter.getEyeY() - 0.15000000596046448d, shooter.getZ(), true);
        }
        Projectile projectileEntity = super.createProjectile(level, shooter, heldItem, projectile, isCrit);
        if (projectileEntity instanceof AbstractArrow) {
            AbstractArrow arrow = (AbstractArrow) projectileEntity;
            arrow.setSoundEvent(SoundEvents.CROSSBOW_HIT);
        }
        return projectileEntity;
    }

    @Override // net.minecraft.world.item.ProjectileWeaponItem
    protected int getDurabilityUse(final ItemStack projectile) {
        return projectile.is((ItemStack) Items.FIREWORK_ROCKET) ? 3 : 1;
    }

    public void performShooting(final Level level, final LivingEntity shooter, final InteractionHand hand, final ItemStack weapon, final float power, final float uncertainty, final LivingEntity targetOverride) {
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        ChargedProjectiles charged = (ChargedProjectiles) weapon.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        if (charged == null || charged.isEmpty()) {
            return;
        }
        List<ItemStack> projectiles = charged.itemCopies().toList();
        shoot(serverLevel, shooter, hand, weapon, projectiles, power, uncertainty, shooter instanceof Player, targetOverride);
        if (shooter instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer) shooter;
            CriteriaTriggers.SHOT_CROSSBOW.trigger(player, weapon);
            player.awardStat(Stats.ITEM_USED.get(weapon.getItem()));
        }
    }

    private static float getShotPitch(final RandomSource random, final int index) {
        if (index == 0) {
            return 1.0f;
        }
        return getRandomShotPitch((index & 1) == 1, random);
    }

    private static float getRandomShotPitch(final boolean highPitch, final RandomSource random) {
        float rangeDecider = highPitch ? 0.63f : 0.43f;
        return (1.0f / ((random.nextFloat() * 0.5f) + 1.8f)) + rangeDecider;
    }

    @Override // net.minecraft.world.item.Item
    public void onUseTick(final Level level, final LivingEntity entity, final ItemStack itemStack, final int ticksRemaining) {
        if (!level.isClientSide()) {
            ChargingSounds sounds = getChargingSounds(itemStack);
            float tickPercent = (itemStack.getUseDuration(entity) - ticksRemaining) / getChargeDuration(itemStack, entity);
            if (tickPercent < 0.2f) {
                this.startSoundPlayed = false;
                this.midLoadSoundPlayed = false;
            }
            if (tickPercent >= 0.2f && !this.startSoundPlayed) {
                this.startSoundPlayed = true;
                sounds.start().ifPresent(sound -> {
                    level.playSound((Entity) null, entity.getX(), entity.getY(), entity.getZ(), (SoundEvent) sound.value(), SoundSource.PLAYERS, 0.5f, 1.0f);
                });
            }
            if (tickPercent >= 0.5f && !this.midLoadSoundPlayed) {
                this.midLoadSoundPlayed = true;
                sounds.mid().ifPresent(sound2 -> {
                    level.playSound((Entity) null, entity.getX(), entity.getY(), entity.getZ(), (SoundEvent) sound2.value(), SoundSource.PLAYERS, 0.5f, 1.0f);
                });
            }
            if (tickPercent >= 1.0f && !isCharged(itemStack) && tryLoadProjectiles(entity, itemStack)) {
                sounds.end().ifPresent(sound3 -> {
                    level.playSound((Entity) null, entity.getX(), entity.getY(), entity.getZ(), (SoundEvent) sound3.value(), entity.getSoundSource(), 1.0f, (1.0f / ((level.getRandom().nextFloat() * 0.5f) + 1.0f)) + 0.2f);
                });
            }
        }
    }

    @Override // net.minecraft.world.item.Item
    public int getUseDuration(final ItemStack itemStack, final LivingEntity user) {
        return 72000;
    }

    public static int getChargeDuration(final ItemStack crossbow, final LivingEntity user) {
        float duration = EnchantmentHelper.modifyCrossbowChargingTime(crossbow, user, MAX_CHARGE_DURATION);
        return Mth.floor(duration * 20.0f);
    }

    @Override // net.minecraft.world.item.Item
    public ItemUseAnimation getUseAnimation(final ItemStack itemStack) {
        return ItemUseAnimation.CROSSBOW;
    }

    private static ChargingSounds getChargingSounds(final ItemStack itemStack) {
        return (ChargingSounds) EnchantmentHelper.pickHighestLevel(itemStack, EnchantmentEffectComponents.CROSSBOW_CHARGING_SOUNDS).orElse(DEFAULT_SOUNDS);
    }

    private static float getPowerForTime(final int timeHeld, final ItemStack itemStack, final LivingEntity holder) {
        float pow = timeHeld / getChargeDuration(itemStack, holder);
        if (pow > 1.0f) {
            pow = 1.0f;
        }
        return pow;
    }

    @Override // net.minecraft.world.item.Item
    public boolean useOnRelease(final ItemStack itemStack) {
        return itemStack.is((ItemStack) this);
    }

    @Override // net.minecraft.world.item.ProjectileWeaponItem
    public int getDefaultProjectileRange() {
        return 8;
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/CrossbowItem$ChargingSounds.class */
    public static final class ChargingSounds extends Record {
        private final Optional<Holder<SoundEvent>> start;
        private final Optional<Holder<SoundEvent>> mid;
        private final Optional<Holder<SoundEvent>> end;
        public static final Codec<ChargingSounds> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(SoundEvent.CODEC.optionalFieldOf("start").forGetter((v0) -> {
                return v0.start();
            }), SoundEvent.CODEC.optionalFieldOf("mid").forGetter((v0) -> {
                return v0.mid();
            }), SoundEvent.CODEC.optionalFieldOf(GameTestDimensions.END).forGetter((v0) -> {
                return v0.end();
            })).apply(i, ChargingSounds::new);
        });

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.item.CrossbowItem.ChargingSounds.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.CrossbowItem.ChargingSounds.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.item.CrossbowItem.ChargingSounds.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.CrossbowItem.ChargingSounds.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.item.CrossbowItem.ChargingSounds.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.CrossbowItem.ChargingSounds.equals(java.lang.Object):boolean");
        }

        public ChargingSounds(Optional<Holder<SoundEvent>> start, Optional<Holder<SoundEvent>> mid, Optional<Holder<SoundEvent>> end) {
            this.start = start;
            this.mid = mid;
            this.end = end;
        }

        public Optional<Holder<SoundEvent>> start() {
            return this.start;
        }

        public Optional<Holder<SoundEvent>> mid() {
            return this.mid;
        }

        public Optional<Holder<SoundEvent>> end() {
            return this.end;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/CrossbowItem$ChargeType.class */
    public enum ChargeType implements StringRepresentable {
        NONE("none"),
        ARROW("arrow"),
        ROCKET("rocket");
        
        public static final Codec<ChargeType> CODEC = StringRepresentable.fromEnum(ChargeType::values);
        private final String name;

        ChargeType(final String name) {
            this.name = name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }
}

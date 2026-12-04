package net.minecraft.world.effect;

import com.google.common.collect.ComparisonChain;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/effect/MobEffectInstance.class */
public class MobEffectInstance implements Comparable<MobEffectInstance> {
    public static final int INFINITE_DURATION = -1;
    public static final int MIN_AMPLIFIER = 0;
    public static final int MAX_AMPLIFIER = 255;
    private final Holder<MobEffect> effect;
    private int duration;
    private int amplifier;
    private boolean ambient;
    private boolean visible;
    private boolean showIcon;
    private MobEffectInstance hiddenEffect;
    private final BlendState blendState;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<MobEffectInstance> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(MobEffect.CODEC.fieldOf("id").forGetter((v0) -> {
            return v0.getEffect();
        }), Details.MAP_CODEC.forGetter((v0) -> {
            return v0.asDetails();
        })).apply(i, MobEffectInstance::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, MobEffectInstance> STREAM_CODEC = StreamCodec.composite(MobEffect.STREAM_CODEC, (v0) -> {
        return v0.getEffect();
    }, Details.STREAM_CODEC, (v0) -> {
        return v0.asDetails();
    }, MobEffectInstance::new);

    public MobEffectInstance(final Holder<MobEffect> effect) {
        this(effect, 0, 0);
    }

    public MobEffectInstance(final Holder<MobEffect> effect, final int duration) {
        this(effect, duration, 0);
    }

    public MobEffectInstance(final Holder<MobEffect> effect, final int duration, final int amplifier) {
        this(effect, duration, amplifier, false, true);
    }

    public MobEffectInstance(final Holder<MobEffect> effect, final int duration, final int amplifier, final boolean ambient, final boolean visible) {
        this(effect, duration, amplifier, ambient, visible, visible);
    }

    public MobEffectInstance(final Holder<MobEffect> effect, final int duration, final int amplifier, final boolean ambient, final boolean visible, final boolean showIcon) {
        this(effect, duration, amplifier, ambient, visible, showIcon, null);
    }

    public MobEffectInstance(final Holder<MobEffect> effect, final int duration, final int amplifier, final boolean ambient, final boolean visible, final boolean showIcon, final MobEffectInstance hiddenEffect) {
        this.blendState = new BlendState();
        this.effect = effect;
        this.duration = duration;
        this.amplifier = Math.clamp(amplifier, 0, 255);
        this.ambient = ambient;
        this.visible = visible;
        this.showIcon = showIcon;
        this.hiddenEffect = hiddenEffect;
    }

    public MobEffectInstance(final MobEffectInstance copy) {
        this.blendState = new BlendState();
        this.effect = copy.effect;
        setDetailsFrom(copy);
    }

    private MobEffectInstance(final Holder<MobEffect> effect, final Details details) {
        this(effect, details.duration(), details.amplifier(), details.ambient(), details.showParticles(), details.showIcon(), (MobEffectInstance) details.hiddenEffect().map(hidden -> {
            return new MobEffectInstance(effect, hidden);
        }).orElse(null));
    }

    private Details asDetails() {
        return new Details(getAmplifier(), getDuration(), isAmbient(), isVisible(), showIcon(), Optional.ofNullable(this.hiddenEffect).map((v0) -> {
            return v0.asDetails();
        }));
    }

    public float getBlendFactor(final LivingEntity livingEntity, final float partialTickTime) {
        return this.blendState.getFactor(livingEntity, partialTickTime);
    }

    public ParticleOptions getParticleOptions() {
        return this.effect.value().createParticleOptions(this);
    }

    private void setDetailsFrom(final MobEffectInstance copy) {
        this.duration = copy.duration;
        this.amplifier = copy.amplifier;
        this.ambient = copy.ambient;
        this.visible = copy.visible;
        this.showIcon = copy.showIcon;
    }

    public boolean update(final MobEffectInstance takeOver) {
        if (!this.effect.equals(takeOver.effect)) {
            LOGGER.warn("This method should only be called for matching effects!");
        }
        boolean changed = false;
        if (takeOver.amplifier > this.amplifier) {
            if (takeOver.isShorterDurationThan(this)) {
                MobEffectInstance prevHiddenEffect = this.hiddenEffect;
                this.hiddenEffect = new MobEffectInstance(this);
                this.hiddenEffect.hiddenEffect = prevHiddenEffect;
            }
            this.amplifier = takeOver.amplifier;
            this.duration = takeOver.duration;
            changed = true;
        } else if (isShorterDurationThan(takeOver)) {
            if (takeOver.amplifier == this.amplifier) {
                this.duration = takeOver.duration;
                changed = true;
            } else if (this.hiddenEffect == null) {
                this.hiddenEffect = new MobEffectInstance(takeOver);
            } else {
                this.hiddenEffect.update(takeOver);
            }
        }
        if ((!takeOver.ambient && this.ambient) || changed) {
            this.ambient = takeOver.ambient;
            changed = true;
        }
        if (takeOver.visible != this.visible) {
            this.visible = takeOver.visible;
            changed = true;
        }
        if (takeOver.showIcon != this.showIcon) {
            this.showIcon = takeOver.showIcon;
            changed = true;
        }
        return changed;
    }

    private boolean isShorterDurationThan(final MobEffectInstance other) {
        return !isInfiniteDuration() && (this.duration < other.duration || other.isInfiniteDuration());
    }

    public boolean isInfiniteDuration() {
        return this.duration == -1;
    }

    public boolean endsWithin(final int ticks) {
        return !isInfiniteDuration() && this.duration <= ticks;
    }

    public MobEffectInstance withScaledDuration(final float scale) {
        MobEffectInstance copy = new MobEffectInstance(this);
        copy.duration = copy.mapDuration(duration -> {
            return Math.max(Mth.floor(duration * scale), 1);
        });
        return copy;
    }

    public int mapDuration(final Int2IntFunction mapper) {
        if (isInfiniteDuration() || this.duration == 0) {
            return this.duration;
        }
        return mapper.applyAsInt(this.duration);
    }

    public Holder<MobEffect> getEffect() {
        return this.effect;
    }

    public int getDuration() {
        return this.duration;
    }

    public int getAmplifier() {
        return this.amplifier;
    }

    public boolean isAmbient() {
        return this.ambient;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public boolean showIcon() {
        return this.showIcon;
    }

    public boolean tickServer(final ServerLevel serverLevel, final LivingEntity target, final Runnable onEffectUpdate) {
        if (!hasRemainingDuration()) {
            return false;
        }
        int tickCount = isInfiniteDuration() ? target.tickCount : this.duration;
        if (this.effect.value().shouldApplyEffectTickThisTick(tickCount, this.amplifier) && !this.effect.value().applyEffectTick(serverLevel, target, this.amplifier)) {
            return false;
        }
        tickDownDuration();
        if (downgradeToHiddenEffect()) {
            onEffectUpdate.run();
        }
        return hasRemainingDuration();
    }

    public void tickClient() {
        if (hasRemainingDuration()) {
            tickDownDuration();
            downgradeToHiddenEffect();
        }
        this.blendState.tick(this);
    }

    private boolean hasRemainingDuration() {
        return isInfiniteDuration() || this.duration > 0;
    }

    private void tickDownDuration() {
        if (this.hiddenEffect != null) {
            this.hiddenEffect.tickDownDuration();
        }
        this.duration = mapDuration(d -> {
            return d - 1;
        });
    }

    private boolean downgradeToHiddenEffect() {
        if (this.duration == 0 && this.hiddenEffect != null) {
            setDetailsFrom(this.hiddenEffect);
            this.hiddenEffect = this.hiddenEffect.hiddenEffect;
            return true;
        }
        return false;
    }

    public void onEffectStarted(final LivingEntity mob) {
        this.effect.value().onEffectStarted(mob, this.amplifier);
    }

    public void onMobRemoved(final ServerLevel level, final LivingEntity mob, final Entity.RemovalReason reason) {
        this.effect.value().onMobRemoved(level, mob, this.amplifier, reason);
    }

    public void onMobHurt(final ServerLevel level, final LivingEntity mob, final DamageSource source, final float damage) {
        this.effect.value().onMobHurt(level, mob, this.amplifier, source, damage);
    }

    public String getDescriptionId() {
        return this.effect.value().getDescriptionId();
    }

    public String toString() {
        String result;
        if (this.amplifier > 0) {
            result = getDescriptionId() + " x " + (this.amplifier + 1) + ", Duration: " + describeDuration();
        } else {
            result = getDescriptionId() + ", Duration: " + describeDuration();
        }
        if (!this.visible) {
            result = result + ", Particles: false";
        }
        if (!this.showIcon) {
            result = result + ", Show Icon: false";
        }
        return result;
    }

    private String describeDuration() {
        if (isInfiniteDuration()) {
            return "infinite";
        }
        return Integer.toString(this.duration);
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof MobEffectInstance) {
            MobEffectInstance that = (MobEffectInstance) o;
            return this.duration == that.duration && this.amplifier == that.amplifier && this.ambient == that.ambient && this.visible == that.visible && this.showIcon == that.showIcon && this.effect.equals(that.effect);
        }
        return false;
    }

    public int hashCode() {
        int result = this.effect.hashCode();
        return (31 * ((31 * ((31 * ((31 * ((31 * result) + this.duration)) + this.amplifier)) + (this.ambient ? 1 : 0))) + (this.visible ? 1 : 0))) + (this.showIcon ? 1 : 0);
    }

    @Override // java.lang.Comparable
    public int compareTo(final MobEffectInstance o) {
        if ((getDuration() > 32147 && o.getDuration() > 32147) || (isAmbient() && o.isAmbient())) {
            return ComparisonChain.start().compare(Boolean.valueOf(isAmbient()), Boolean.valueOf(o.isAmbient())).compare(getEffect().value().getColor(), o.getEffect().value().getColor()).result();
        }
        return ComparisonChain.start().compareFalseFirst(isAmbient(), o.isAmbient()).compareFalseFirst(isInfiniteDuration(), o.isInfiniteDuration()).compare(getDuration(), o.getDuration()).compare(getEffect().value().getColor(), o.getEffect().value().getColor()).result();
    }

    public void onEffectAdded(final LivingEntity livingEntity) {
        this.effect.value().onEffectAdded(livingEntity, this.amplifier);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/effect/MobEffectInstance$Details.class */
    public static final class Details extends Record {
        private final int amplifier;
        private final int duration;
        private final boolean ambient;
        private final boolean showParticles;
        private final boolean showIcon;
        private final Optional<Details> hiddenEffect;
        public static final MapCodec<Details> MAP_CODEC = MapCodec.recursive("MobEffectInstance.Details", codec -> {
            return RecordCodecBuilder.mapCodec(i -> {
                return i.group(ExtraCodecs.UNSIGNED_BYTE.optionalFieldOf("amplifier", 0).forGetter((v0) -> {
                    return v0.amplifier();
                }), Codec.INT.optionalFieldOf("duration", 0).forGetter((v0) -> {
                    return v0.duration();
                }), Codec.BOOL.optionalFieldOf("ambient", false).forGetter((v0) -> {
                    return v0.ambient();
                }), Codec.BOOL.optionalFieldOf("show_particles", true).forGetter((v0) -> {
                    return v0.showParticles();
                }), Codec.BOOL.optionalFieldOf("show_icon").forGetter(d -> {
                    return Optional.of(Boolean.valueOf(d.showIcon()));
                }), codec.optionalFieldOf("hidden_effect").forGetter((v0) -> {
                    return v0.hiddenEffect();
                })).apply(i, (v0, v1, v2, v3, v4, v5) -> {
                    return create(v0, v1, v2, v3, v4, v5);
                });
            });
        });
        public static final StreamCodec<ByteBuf, Details> STREAM_CODEC = StreamCodec.recursive(subCodec -> {
            return StreamCodec.composite(ByteBufCodecs.VAR_INT, (v0) -> {
                return v0.amplifier();
            }, ByteBufCodecs.VAR_INT, (v0) -> {
                return v0.duration();
            }, ByteBufCodecs.BOOL, (v0) -> {
                return v0.ambient();
            }, ByteBufCodecs.BOOL, (v0) -> {
                return v0.showParticles();
            }, ByteBufCodecs.BOOL, (v0) -> {
                return v0.showIcon();
            }, subCodec.apply(ByteBufCodecs::optional), (v0) -> {
                return v0.hiddenEffect();
            }, (v1, v2, v3, v4, v5, v6) -> {
                return new Details(v1, v2, v3, v4, v5, v6);
            });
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.effect.MobEffectInstance.Details.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.effect.MobEffectInstance.Details.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.effect.MobEffectInstance.Details.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.effect.MobEffectInstance.Details.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.effect.MobEffectInstance.Details.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.effect.MobEffectInstance.Details.equals(java.lang.Object):boolean");
        }

        private Details(int amplifier, int duration, boolean ambient, boolean showParticles, boolean showIcon, Optional<Details> hiddenEffect) {
            this.amplifier = amplifier;
            this.duration = duration;
            this.ambient = ambient;
            this.showParticles = showParticles;
            this.showIcon = showIcon;
            this.hiddenEffect = hiddenEffect;
        }

        public int amplifier() {
            return this.amplifier;
        }

        public int duration() {
            return this.duration;
        }

        public boolean ambient() {
            return this.ambient;
        }

        public boolean showParticles() {
            return this.showParticles;
        }

        public boolean showIcon() {
            return this.showIcon;
        }

        public Optional<Details> hiddenEffect() {
            return this.hiddenEffect;
        }

        private static Details create(final int amplifier, final int duration, final boolean ambient, final boolean showParticles, final Optional<Boolean> showIcon, final Optional<Details> hiddenEffect) {
            return new Details(amplifier, duration, ambient, showParticles, showIcon.orElse(Boolean.valueOf(showParticles)).booleanValue(), hiddenEffect);
        }
    }

    public boolean is(final Holder<MobEffect> effect) {
        return this.effect.equals(effect);
    }

    public void copyBlendState(final MobEffectInstance instance) {
        this.blendState.copyFrom(instance.blendState);
    }

    public void skipBlending() {
        this.blendState.setImmediate(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/effect/MobEffectInstance$BlendState.class */
    public static class BlendState {
        private float factor;
        private float factorPreviousFrame;

        private BlendState() {
        }

        public void setImmediate(final MobEffectInstance instance) {
            this.factor = hasEffect(instance) ? 1.0f : 0.0f;
            this.factorPreviousFrame = this.factor;
        }

        public void copyFrom(final BlendState other) {
            this.factor = other.factor;
            this.factorPreviousFrame = other.factorPreviousFrame;
        }

        public void tick(final MobEffectInstance instance) {
            this.factorPreviousFrame = this.factor;
            boolean hasEffect = hasEffect(instance);
            float target = hasEffect ? 1.0f : 0.0f;
            if (this.factor == target) {
                return;
            }
            MobEffect effect = instance.getEffect().value();
            int blendDuration = hasEffect ? effect.getBlendInDurationTicks() : effect.getBlendOutDurationTicks();
            if (blendDuration == 0) {
                this.factor = target;
                return;
            }
            float maxDeltaPerTick = 1.0f / blendDuration;
            this.factor += Math.clamp(target - this.factor, -maxDeltaPerTick, maxDeltaPerTick);
        }

        private static boolean hasEffect(final MobEffectInstance instance) {
            return !instance.endsWithin(instance.getEffect().value().getBlendOutAdvanceTicks());
        }

        public float getFactor(final LivingEntity livingEntity, final float partialTickTime) {
            if (livingEntity.isRemoved()) {
                this.factorPreviousFrame = this.factor;
            }
            return Mth.lerp(partialTickTime, this.factorPreviousFrame, this.factor);
        }
    }
}

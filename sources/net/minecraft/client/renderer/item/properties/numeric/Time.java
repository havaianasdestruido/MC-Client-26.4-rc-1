package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.MoonPhase;

/* loaded from: client (1).jar:net/minecraft/client/renderer/item/properties/numeric/Time.class */
public class Time extends NeedleDirectionHelper implements RangeSelectItemModelProperty {
    public static final MapCodec<Time> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.BOOL.optionalFieldOf("wobble", true).forGetter((v0) -> {
            return v0.wobble();
        }), TimeSource.CODEC.fieldOf("source").forGetter(o -> {
            return o.source;
        })).apply(i, (v1, v2) -> {
            return new Time(v1, v2);
        });
    });
    private final TimeSource source;
    private final RandomSource randomSource;
    private final NeedleDirectionHelper.Wobbler wobbler;

    public Time(final boolean wooble, final TimeSource source) {
        super(wooble);
        this.randomSource = RandomSource.create();
        this.source = source;
        this.wobbler = newWobbler(0.9f);
    }

    @Override // net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper
    protected float calculate(final ItemStack itemStack, final ClientLevel level, final int seed, final ItemOwner owner) {
        float targetRotation = this.source.get(level, itemStack, owner, this.randomSource);
        long gameTime = level.getGameTime();
        if (this.wobbler.shouldUpdate(gameTime)) {
            this.wobbler.update(gameTime, targetRotation);
        }
        return this.wobbler.rotation();
    }

    @Override // net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty
    public MapCodec<Time> type() {
        return MAP_CODEC;
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/item/properties/numeric/Time$TimeSource.class */
    public enum TimeSource implements StringRepresentable {
        RANDOM("random") { // from class: net.minecraft.client.renderer.item.properties.numeric.Time.TimeSource.1
            @Override // net.minecraft.client.renderer.item.properties.numeric.Time.TimeSource
            public float get(final ClientLevel level, final ItemStack itemStack, final ItemOwner owner, final RandomSource random) {
                return random.nextFloat();
            }
        },
        DAYTIME("daytime") { // from class: net.minecraft.client.renderer.item.properties.numeric.Time.TimeSource.2
            @Override // net.minecraft.client.renderer.item.properties.numeric.Time.TimeSource
            public float get(final ClientLevel level, final ItemStack itemStack, final ItemOwner owner, final RandomSource random) {
                return ((Float) level.environmentAttributes().getValue(EnvironmentAttributes.SUN_ANGLE, owner.position())).floatValue() / 360.0f;
            }
        },
        MOON_PHASE("moon_phase") { // from class: net.minecraft.client.renderer.item.properties.numeric.Time.TimeSource.3
            @Override // net.minecraft.client.renderer.item.properties.numeric.Time.TimeSource
            public float get(final ClientLevel level, final ItemStack itemStack, final ItemOwner owner, final RandomSource random) {
                return ((MoonPhase) level.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, owner.position())).index() / MoonPhase.COUNT;
            }
        };
        
        public static final Codec<TimeSource> CODEC = StringRepresentable.fromEnum(TimeSource::values);
        private final String name;

        public abstract float get(final ClientLevel level, final ItemStack itemStack, final ItemOwner owner, final RandomSource random);

        TimeSource(final String name) {
            this.name = name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }
}

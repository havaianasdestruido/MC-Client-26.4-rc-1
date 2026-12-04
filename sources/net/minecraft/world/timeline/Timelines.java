package net.minecraft.world.timeline;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.dialog.Dialogs;
import net.minecraft.util.ARGB;
import net.minecraft.util.EasingType;
import net.minecraft.util.TriState;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.modifier.BooleanModifier;
import net.minecraft.world.attribute.modifier.ColorModifier;
import net.minecraft.world.attribute.modifier.FloatModifier;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.component.OminousBottleAmplifier;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.timeline.Timeline;

/* loaded from: client (1).jar:net/minecraft/world/timeline/Timelines.class */
public interface Timelines {
    public static final float DAY_SKY_LIGHT_LEVEL = 15.0f;
    public static final float NIGHT_SKY_LIGHT_LEVEL = 4.0f;
    public static final float NIGHT_SKY_LIGHT_FACTOR = 0.24f;
    public static final int NIGHT_SKY_COLOR_MULTIPLIER = -16777216;
    public static final ResourceKey<Timeline> OVERWORLD_DAY = key("day");
    public static final ResourceKey<Timeline> MOON = key("moon");
    public static final ResourceKey<Timeline> VILLAGER_SCHEDULE = key("villager_schedule");
    public static final ResourceKey<Timeline> EARLY_GAME = key("early_game");
    public static final int NIGHT_SKY_LIGHT_COLOR = ARGB.colorFromFloat(1.0f, 0.48f, 0.48f, 1.0f);
    public static final int NIGHT_FOG_COLOR_MULTIPLIER = ARGB.colorFromFloat(1.0f, 0.06f, 0.06f, 0.09f);
    public static final int NIGHT_CLOUD_COLOR_MULTIPLIER = ARGB.colorFromFloat(1.0f, 0.1f, 0.1f, 0.15f);

    static void bootstrap(final BootstrapContext<Timeline> context) {
        Holder.Reference orThrow = context.lookup(Registries.WORLD_CLOCK).getOrThrow((ResourceKey<S>) WorldClocks.OVERWORLD);
        EasingType skyAngleEase = EasingType.symmetricCubicBezier(0.362f, 0.241f);
        context.register(OVERWORLD_DAY, Timeline.builder(orThrow).setPeriodTicks(24000).addTimeMarker(ClockTimeMarkers.DAY, 1000, true).addTimeMarker(ClockTimeMarkers.NOON, 6000, true).addTimeMarker(ClockTimeMarkers.NIGHT, 13000, true).addTimeMarker(ClockTimeMarkers.MIDNIGHT, 18000, true).addTimeMarker(ClockTimeMarkers.WAKE_UP_FROM_SLEEP, 0).addTimeMarker(ClockTimeMarkers.ROLL_VILLAGE_SIEGE, 18000).addTrack(EnvironmentAttributes.SUN_ANGLE, track -> {
            track.setEasing(skyAngleEase).addKeyframe(6000, Float.valueOf(360.0f)).addKeyframe(6000, Float.valueOf(0.0f));
        }).addTrack(EnvironmentAttributes.MOON_ANGLE, track2 -> {
            track2.setEasing(skyAngleEase).addKeyframe(6000, Float.valueOf(540.0f)).addKeyframe(6000, Float.valueOf(180.0f));
        }).addTrack(EnvironmentAttributes.STAR_ANGLE, track3 -> {
            track3.setEasing(skyAngleEase).addKeyframe(6000, Float.valueOf(360.0f)).addKeyframe(6000, Float.valueOf(0.0f));
        }).addModifierTrack(EnvironmentAttributes.FIREFLY_BUSH_SOUNDS, BooleanModifier.OR, track4 -> {
            track4.addKeyframe(12600, true).addKeyframe(23401, false);
        }).addModifierTrack(EnvironmentAttributes.FOG_COLOR, ColorModifier.MULTIPLY_RGB, track5 -> {
            track5.addKeyframe(133, ARGB.vector3fFromRGB24(-1)).addKeyframe(11867, ARGB.vector3fFromRGB24(-1)).addKeyframe(13670, ARGB.vector3fFromRGB24(NIGHT_FOG_COLOR_MULTIPLIER)).addKeyframe(22330, ARGB.vector3fFromRGB24(NIGHT_FOG_COLOR_MULTIPLIER));
        }).addModifierTrack(EnvironmentAttributes.SKY_COLOR, ColorModifier.MULTIPLY_RGB, track6 -> {
            track6.addKeyframe(133, ARGB.vector3fFromRGB24(-1)).addKeyframe(11867, ARGB.vector3fFromRGB24(-1)).addKeyframe(13670, ARGB.vector3fFromRGB24(-16777216)).addKeyframe(22330, ARGB.vector3fFromRGB24(-16777216));
        }).addModifierTrack(EnvironmentAttributes.SKY_LIGHT_COLOR, ColorModifier.MULTIPLY_RGB, track7 -> {
            track7.addKeyframe(730, ARGB.vector3fFromRGB24(-1)).addKeyframe(11270, ARGB.vector3fFromRGB24(-1)).addKeyframe(13140, ARGB.vector3fFromRGB24(NIGHT_SKY_LIGHT_COLOR)).addKeyframe(22860, ARGB.vector3fFromRGB24(NIGHT_SKY_LIGHT_COLOR));
        }).addModifierTrack(EnvironmentAttributes.SKY_LIGHT_FACTOR, FloatModifier.MULTIPLY, track8 -> {
            track8.addKeyframe(730, Float.valueOf(1.0f)).addKeyframe(11270, Float.valueOf(1.0f)).addKeyframe(13140, Float.valueOf(0.24f)).addKeyframe(22860, Float.valueOf(0.24f));
        }).addModifierTrack(EnvironmentAttributes.SKY_LIGHT_LEVEL, FloatModifier.MULTIPLY, track9 -> {
            track9.addKeyframe(133, Float.valueOf(1.0f)).addKeyframe(11867, Float.valueOf(1.0f)).addKeyframe(13670, Float.valueOf(0.26666668f)).addKeyframe(22330, Float.valueOf(0.26666668f));
        }).addTrack(EnvironmentAttributes.SUNRISE_SUNSET_COLOR, track10 -> {
            track10.addKeyframe(71, ARGB.vector4fFromARGB32(1609540403)).addKeyframe(Dialogs.BIG_BUTTON_WIDTH, ARGB.vector4fFromARGB32(703969843)).addKeyframe(565, ARGB.vector4fFromARGB32(117167155)).addKeyframe(730, ARGB.vector4fFromARGB32(16770355)).addKeyframe(11270, ARGB.vector4fFromARGB32(16770355)).addKeyframe(11397, ARGB.vector4fFromARGB32(83679283)).addKeyframe(11522, ARGB.vector4fFromARGB32(268028723)).addKeyframe(11690, ARGB.vector4fFromARGB32(703969843)).addKeyframe(11929, ARGB.vector4fFromARGB32(1609540403)).addKeyframe(12243, ARGB.vector4fFromARGB32(-1310226637)).addKeyframe(12358, ARGB.vector4fFromARGB32(-857440717)).addKeyframe(12512, ARGB.vector4fFromARGB32(-371166669)).addKeyframe(12613, ARGB.vector4fFromARGB32(-153261261)).addKeyframe(12732, ARGB.vector4fFromARGB32(-19242189)).addKeyframe(12841, ARGB.vector4fFromARGB32(-19440589)).addKeyframe(13035, ARGB.vector4fFromARGB32(-321760973)).addKeyframe(13252, ARGB.vector4fFromARGB32(-1043577037)).addKeyframe(13775, ARGB.vector4fFromARGB32(918435635)).addKeyframe(13888, ARGB.vector4fFromARGB32(532362547)).addKeyframe(14039, ARGB.vector4fFromARGB32(163001139)).addKeyframe(14192, ARGB.vector4fFromARGB32(11744051)).addKeyframe(21807, ARGB.vector4fFromARGB32(11678515)).addKeyframe(21961, ARGB.vector4fFromARGB32(163001139)).addKeyframe(22112, ARGB.vector4fFromARGB32(532362547)).addKeyframe(22225, ARGB.vector4fFromARGB32(918435635)).addKeyframe(22748, ARGB.vector4fFromARGB32(-1043577037)).addKeyframe(22965, ARGB.vector4fFromARGB32(-321760973)).addKeyframe(23159, ARGB.vector4fFromARGB32(-19440589)).addKeyframe(23272, ARGB.vector4fFromARGB32(-19242189)).addKeyframe(23488, ARGB.vector4fFromARGB32(-371166669)).addKeyframe(23642, ARGB.vector4fFromARGB32(-857440717)).addKeyframe(23757, ARGB.vector4fFromARGB32(-1310226637));
        }).addModifierTrack(EnvironmentAttributes.STAR_BRIGHTNESS, FloatModifier.MAXIMUM, track11 -> {
            track11.addKeyframe(92, Float.valueOf(0.037f)).addKeyframe(627, Float.valueOf(0.0f)).addKeyframe(11373, Float.valueOf(0.0f)).addKeyframe(11732, Float.valueOf(0.016f)).addKeyframe(11959, Float.valueOf(0.044f)).addKeyframe(12399, Float.valueOf(0.143f)).addKeyframe(12729, Float.valueOf(0.258f)).addKeyframe(13228, Float.valueOf(0.5f)).addKeyframe(22772, Float.valueOf(0.5f)).addKeyframe(23032, Float.valueOf(0.364f)).addKeyframe(23356, Float.valueOf(0.225f)).addKeyframe(23758, Float.valueOf(0.101f));
        }).addModifierTrack(EnvironmentAttributes.CLOUD_COLOR, ColorModifier.MULTIPLY_ARGB, track12 -> {
            track12.addKeyframe(133, ARGB.vector4fFromARGB32(-1)).addKeyframe(11867, ARGB.vector4fFromARGB32(-1)).addKeyframe(13670, ARGB.vector4fFromARGB32(NIGHT_CLOUD_COLOR_MULTIPLIER)).addKeyframe(22330, ARGB.vector4fFromARGB32(NIGHT_CLOUD_COLOR_MULTIPLIER));
        }).addTrack(EnvironmentAttributes.EYEBLOSSOM_OPEN, track13 -> {
            track13.addKeyframe(12600, TriState.TRUE).addKeyframe(23401, TriState.FALSE);
        }).addModifierTrack(EnvironmentAttributes.CREAKING_ACTIVE, BooleanModifier.OR, track14 -> {
            track14.addKeyframe(12600, true).addKeyframe(23401, false);
        }).addModifierTrack(EnvironmentAttributes.TURTLE_EGG_HATCH_CHANCE, FloatModifier.MAXIMUM, track15 -> {
            track15.setEasing(EasingType.CONSTANT).addKeyframe(21062, Float.valueOf(1.0f)).addKeyframe(21905, Float.valueOf(0.002f));
        }).addModifierTrack(EnvironmentAttributes.CAT_WAKING_UP_GIFT_CHANCE, FloatModifier.MAXIMUM, track16 -> {
            track16.setEasing(EasingType.CONSTANT).addKeyframe(362, Float.valueOf(0.0f)).addKeyframe(23667, Float.valueOf(0.7f));
        }).addModifierTrack(EnvironmentAttributes.BEES_STAY_IN_HIVE, BooleanModifier.OR, track17 -> {
            track17.addKeyframe(12542, true).addKeyframe(23460, false);
        }).addModifierTrack(EnvironmentAttributes.MONSTERS_BURN, BooleanModifier.OR, track18 -> {
            track18.addKeyframe(12542, false).addKeyframe(23460, true);
        }).build());
        Timeline.Builder moonPhases = Timeline.builder(orThrow).setPeriodTicks(24000 * MoonPhase.COUNT).addTrack(EnvironmentAttributes.MOON_PHASE, track19 -> {
            MoonPhase[] arr$ = MoonPhase.values();
            for (MoonPhase phase : arr$) {
                track19.addKeyframe(phase.startTick(), phase);
            }
        }).addModifierTrack(EnvironmentAttributes.SURFACE_SLIME_SPAWN_CHANCE, FloatModifier.MAXIMUM, track20 -> {
            track20.setEasing(EasingType.CONSTANT);
            MoonPhase[] arr$ = MoonPhase.values();
            for (MoonPhase phase : arr$) {
                track20.addKeyframe(phase.startTick(), Float.valueOf(DimensionType.MOON_BRIGHTNESS_PER_PHASE[phase.index()] * 0.5f));
            }
        });
        context.register(MOON, moonPhases.build());
        context.register(VILLAGER_SCHEDULE, Timeline.builder(orThrow).setPeriodTicks(24000).addTrack(EnvironmentAttributes.VILLAGER_ACTIVITY, track21 -> {
            track21.addKeyframe(10, Activity.IDLE).addKeyframe(LevelEvent.PARTICLES_SHOOT_SMOKE, Activity.WORK).addKeyframe(9000, Activity.MEET).addKeyframe(11000, Activity.IDLE).addKeyframe(12000, Activity.REST);
        }).addTrack(EnvironmentAttributes.BABY_VILLAGER_ACTIVITY, track22 -> {
            track22.addKeyframe(10, Activity.IDLE).addKeyframe(LevelEvent.ANIMATION_END_GATEWAY_SPAWN, Activity.PLAY).addKeyframe(6000, Activity.IDLE).addKeyframe(10000, Activity.PLAY).addKeyframe(12000, Activity.REST);
        }).build());
        context.register(EARLY_GAME, Timeline.builder(orThrow).addModifierTrack(EnvironmentAttributes.CAN_PILLAGER_PATROL_SPAWN, BooleanModifier.AND, track23 -> {
            track23.addKeyframe(0, false).addKeyframe(OminousBottleAmplifier.EFFECT_DURATION, true);
        }).build());
    }

    private static ResourceKey<Timeline> key(final String id) {
        return ResourceKey.create(Registries.TIMELINE, Identifier.withDefaultNamespace(id));
    }
}

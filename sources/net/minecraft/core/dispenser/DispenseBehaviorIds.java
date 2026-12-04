package net.minecraft.core.dispenser;

import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/DispenseBehaviorIds.class */
public interface DispenseBehaviorIds {
    public static final ResourceKey<List<DispenseBehavior>> ARMOR_STAND = key("armor_stand");
    public static final ResourceKey<List<DispenseBehavior>> BOAT = key("boat");
    public static final ResourceKey<List<DispenseBehavior>> BONE_MEAL = key("bone_meal");
    public static final ResourceKey<List<DispenseBehavior>> BRUSH = key("brush");
    public static final ResourceKey<List<DispenseBehavior>> CARVED_PUMPKIN = key("carved_pumpkin");
    public static final ResourceKey<List<DispenseBehavior>> CHEST = key("chest");
    public static final ResourceKey<List<DispenseBehavior>> DEFAULT = key("default");
    public static final ResourceKey<List<DispenseBehavior>> DEFAULT_PROJECTILE = key("default_projectile");
    public static final ResourceKey<List<DispenseBehavior>> DROPPER = key("dropper");
    public static final ResourceKey<List<DispenseBehavior>> EMPTY_BUCKET = key("empty_bucket");
    public static final ResourceKey<List<DispenseBehavior>> EQUIPMENT = key(LivingEntity.TAG_EQUIPMENT);
    public static final ResourceKey<List<DispenseBehavior>> FILLED_BUCKET = key("filled_bucket");
    public static final ResourceKey<List<DispenseBehavior>> FIRE_CHARGE = key("fire_charge");
    public static final ResourceKey<List<DispenseBehavior>> FIREWORK_ROCKET = key("firework_rocket");
    public static final ResourceKey<List<DispenseBehavior>> FLINT_AND_STEEL = key("flint_and_steel");
    public static final ResourceKey<List<DispenseBehavior>> GLASS_BOTTLE = key("glass_bottle");
    public static final ResourceKey<List<DispenseBehavior>> GLOWSTONE = key("glowstone");
    public static final ResourceKey<List<DispenseBehavior>> HONEYCOMB = key("honeycomb");
    public static final ResourceKey<List<DispenseBehavior>> MINECART = key("minecart");
    public static final ResourceKey<List<DispenseBehavior>> POTION = key("potion");
    public static final ResourceKey<List<DispenseBehavior>> SHEARS = key("shears");
    public static final ResourceKey<List<DispenseBehavior>> SHULKER_BOX = key("shulker_box");
    public static final ResourceKey<List<DispenseBehavior>> SPAWN_EGG = key("spawn_egg");
    public static final ResourceKey<List<DispenseBehavior>> THROWN_POTION = key("thrown_potion");
    public static final ResourceKey<List<DispenseBehavior>> TNT = key("tnt");
    public static final ResourceKey<List<DispenseBehavior>> WIND_CHARGE = key("wind_charge");
    public static final ResourceKey<List<DispenseBehavior>> WITHER_SKELETON_SKULL = key("wither_skeleton_skull");

    private static ResourceKey<List<DispenseBehavior>> key(final String id) {
        return ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.withDefaultNamespace(id));
    }
}

package net.minecraft.client.renderer.entity;

import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.animal.squid.SquidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.client.renderer.entity.DonkeyRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.UndeadHorseRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypeIds;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.PlayerModelType;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/EntityRenderers.class */
public class EntityRenderers {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static void bootstrap(final WritableRegistry<EntityRendererProvider<?>> registry) {
        register(registry, EntityTypes.ACACIA_BOAT, context -> {
            return new BoatRenderer(context, ModelLayers.ACACIA_BOAT);
        });
        register(registry, EntityTypes.ACACIA_CHEST_BOAT, context2 -> {
            return new BoatRenderer(context2, ModelLayers.ACACIA_CHEST_BOAT);
        });
        register(registry, EntityTypes.ALLAY, AllayRenderer::new);
        register(registry, EntityTypes.AREA_EFFECT_CLOUD, NoopRenderer::new);
        register(registry, EntityTypes.ARMADILLO, ArmadilloRenderer::new);
        register(registry, EntityTypes.ARMOR_STAND, ArmorStandRenderer::new);
        register(registry, EntityTypes.ARROW, TippableArrowRenderer::new);
        register(registry, EntityTypes.AXOLOTL, AxolotlRenderer::new);
        register(registry, EntityTypes.BAMBOO_CHEST_RAFT, context3 -> {
            return new RaftRenderer(context3, ModelLayers.BAMBOO_CHEST_RAFT);
        });
        register(registry, EntityTypes.BAMBOO_RAFT, context4 -> {
            return new RaftRenderer(context4, ModelLayers.BAMBOO_RAFT);
        });
        register(registry, EntityTypes.BAT, BatRenderer::new);
        register(registry, EntityTypes.BEE, BeeRenderer::new);
        register(registry, EntityTypes.BIRCH_BOAT, context5 -> {
            return new BoatRenderer(context5, ModelLayers.BIRCH_BOAT);
        });
        register(registry, EntityTypes.BIRCH_CHEST_BOAT, context6 -> {
            return new BoatRenderer(context6, ModelLayers.BIRCH_CHEST_BOAT);
        });
        register(registry, EntityTypes.BLAZE, BlazeRenderer::new);
        register(registry, EntityTypes.BLOCK_DISPLAY, DisplayRenderer.BlockDisplayRenderer::new);
        register(registry, EntityTypes.BOGGED, BoggedRenderer::new);
        register(registry, EntityTypes.BREEZE, BreezeRenderer::new);
        register(registry, EntityTypes.BREEZE_WIND_CHARGE, WindChargeRenderer::new);
        register(registry, EntityTypes.CAMEL, CamelRenderer::new);
        register(registry, EntityTypes.CAMEL_HUSK, CamelHuskRenderer::new);
        register(registry, EntityTypes.CAT, CatRenderer::new);
        register(registry, EntityTypes.CAVE_SPIDER, CaveSpiderRenderer::new);
        register(registry, EntityTypes.CHERRY_BOAT, context7 -> {
            return new BoatRenderer(context7, ModelLayers.CHERRY_BOAT);
        });
        register(registry, EntityTypes.CHERRY_CHEST_BOAT, context8 -> {
            return new BoatRenderer(context8, ModelLayers.CHERRY_CHEST_BOAT);
        });
        register(registry, EntityTypes.CHEST_MINECART, context9 -> {
            return new MinecartRenderer(context9, ModelLayers.CHEST_MINECART);
        });
        register(registry, EntityTypes.CHICKEN, ChickenRenderer::new);
        register(registry, EntityTypes.COD, CodRenderer::new);
        register(registry, EntityTypes.COMMAND_BLOCK_MINECART, context10 -> {
            return new MinecartRenderer(context10, ModelLayers.COMMAND_BLOCK_MINECART);
        });
        register(registry, EntityTypes.COPPER_GOLEM, CopperGolemRenderer::new);
        register(registry, EntityTypes.COW, CowRenderer::new);
        register(registry, EntityTypes.CREAKING, CreakingRenderer::new);
        register(registry, EntityTypes.CREEPER, CreeperRenderer::new);
        register(registry, EntityTypes.CUSHION, CushionRenderer::new);
        register(registry, EntityTypes.DARK_OAK_BOAT, context11 -> {
            return new BoatRenderer(context11, ModelLayers.DARK_OAK_BOAT);
        });
        register(registry, EntityTypes.DARK_OAK_CHEST_BOAT, context12 -> {
            return new BoatRenderer(context12, ModelLayers.DARK_OAK_CHEST_BOAT);
        });
        register(registry, EntityTypes.DOLPHIN, DolphinRenderer::new);
        register(registry, EntityTypes.DONKEY, context13 -> {
            return new DonkeyRenderer(context13, EquipmentClientInfo.LayerType.DONKEY_SADDLE, ModelLayers.DONKEY_SADDLE, DonkeyRenderer.Type.DONKEY, DonkeyRenderer.Type.DONKEY_BABY);
        });
        register(registry, EntityTypes.DRAGON_FIREBALL, DragonFireballRenderer::new);
        register(registry, EntityTypes.DROWNED, DrownedRenderer::new);
        register(registry, EntityTypes.EGG, ThrownItemRenderer::new);
        register(registry, EntityTypes.ELDER_GUARDIAN, ElderGuardianRenderer::new);
        register(registry, EntityTypes.ENDERMAN, EndermanRenderer::new);
        register(registry, EntityTypes.ENDERMITE, EndermiteRenderer::new);
        register(registry, EntityTypes.ENDER_DRAGON, EnderDragonRenderer::new);
        register(registry, EntityTypes.ENDER_PEARL, ThrownItemRenderer::new);
        register(registry, EntityTypes.END_CRYSTAL, EndCrystalRenderer::new);
        register(registry, EntityTypes.EVOKER, EvokerRenderer::new);
        register(registry, EntityTypes.EVOKER_FANGS, EvokerFangsRenderer::new);
        register(registry, EntityTypes.EXPERIENCE_BOTTLE, ThrownItemRenderer::new);
        register(registry, EntityTypes.EXPERIENCE_ORB, ExperienceOrbRenderer::new);
        register(registry, EntityTypes.EYE_OF_ENDER, context14 -> {
            return new ThrownItemRenderer(context14, 1.0f, true);
        });
        register(registry, EntityTypes.FALLING_BLOCK, FallingBlockRenderer::new);
        register(registry, EntityTypes.FIREBALL, context15 -> {
            return new ThrownItemRenderer(context15, 3.0f, true);
        });
        register(registry, EntityTypes.FIREWORK_ROCKET, FireworkEntityRenderer::new);
        register(registry, EntityTypes.FISHING_BOBBER, FishingHookRenderer::new);
        register(registry, EntityTypes.FOX, FoxRenderer::new);
        register(registry, EntityTypes.FROG, FrogRenderer::new);
        register(registry, EntityTypes.FROSTBITE, FrostbiteRenderer::new);
        register(registry, EntityTypes.FURNACE_MINECART, context16 -> {
            return new MinecartRenderer(context16, ModelLayers.FURNACE_MINECART);
        });
        register(registry, EntityTypes.GHAST, GhastRenderer::new);
        register(registry, EntityTypes.HAPPY_GHAST, HappyGhastRenderer::new);
        register(registry, EntityTypes.GIANT, context17 -> {
            return new GiantMobRenderer(context17, 6.0f);
        });
        register(registry, EntityTypes.GLOW_ITEM_FRAME, ItemFrameRenderer::new);
        register(registry, EntityTypes.GLOW_SQUID, context18 -> {
            return new GlowSquidRenderer(context18, new SquidModel(context18.bakeLayer(ModelLayers.GLOW_SQUID)), new SquidModel(context18.bakeLayer(ModelLayers.GLOW_SQUID_BABY)));
        });
        register(registry, EntityTypes.GOAT, GoatRenderer::new);
        register(registry, EntityTypes.GUARDIAN, GuardianRenderer::new);
        register(registry, EntityTypes.HOGLIN, HoglinRenderer::new);
        register(registry, EntityTypes.HOPPER_MINECART, context19 -> {
            return new MinecartRenderer(context19, ModelLayers.HOPPER_MINECART);
        });
        register(registry, EntityTypes.HORSE, HorseRenderer::new);
        register(registry, EntityTypes.HUSK, HuskRenderer::new);
        register(registry, EntityTypes.ICE_BALL, ThrownItemRenderer::new);
        register(registry, EntityTypes.ILLUSIONER, IllusionerRenderer::new);
        register(registry, EntityTypes.INTERACTION, NoopRenderer::new);
        register(registry, EntityTypes.IRON_GOLEM, IronGolemRenderer::new);
        register(registry, EntityTypes.ITEM, ItemEntityRenderer::new);
        register(registry, EntityTypes.ITEM_DISPLAY, DisplayRenderer.ItemDisplayRenderer::new);
        register(registry, EntityTypes.ITEM_FRAME, ItemFrameRenderer::new);
        register(registry, EntityTypes.JUNGLE_BOAT, context20 -> {
            return new BoatRenderer(context20, ModelLayers.JUNGLE_BOAT);
        });
        register(registry, EntityTypes.JUNGLE_CHEST_BOAT, context21 -> {
            return new BoatRenderer(context21, ModelLayers.JUNGLE_CHEST_BOAT);
        });
        register(registry, EntityTypes.LEASH_KNOT, LeashKnotRenderer::new);
        register(registry, EntityTypes.LIGHTNING_BOLT, LightningBoltRenderer::new);
        register(registry, EntityTypes.LINGERING_POTION, ThrownItemRenderer::new);
        register(registry, EntityTypes.LLAMA, context22 -> {
            return new LlamaRenderer(context22, ModelLayers.LLAMA, ModelLayers.LLAMA_BABY);
        });
        register(registry, EntityTypes.LLAMA_SPIT, LlamaSpitRenderer::new);
        register(registry, EntityTypes.MAGMA_CUBE, MagmaCubeRenderer::new);
        register(registry, EntityTypes.MANGROVE_BOAT, context23 -> {
            return new BoatRenderer(context23, ModelLayers.MANGROVE_BOAT);
        });
        register(registry, EntityTypes.MANGROVE_CHEST_BOAT, context24 -> {
            return new BoatRenderer(context24, ModelLayers.MANGROVE_CHEST_BOAT);
        });
        register(registry, EntityTypes.MARKER, NoopRenderer::new);
        register(registry, EntityTypes.MINECART, context25 -> {
            return new MinecartRenderer(context25, ModelLayers.MINECART);
        });
        register(registry, EntityTypes.MOOSHROOM, MushroomCowRenderer::new);
        register(registry, EntityTypes.MULE, context26 -> {
            return new DonkeyRenderer(context26, EquipmentClientInfo.LayerType.MULE_SADDLE, ModelLayers.MULE_SADDLE, DonkeyRenderer.Type.MULE, DonkeyRenderer.Type.MULE_BABY);
        });
        register(registry, EntityTypes.NAUTILUS, NautilusRenderer::new);
        register(registry, EntityTypes.OAK_BOAT, context27 -> {
            return new BoatRenderer(context27, ModelLayers.OAK_BOAT);
        });
        register(registry, EntityTypes.OAK_CHEST_BOAT, context28 -> {
            return new BoatRenderer(context28, ModelLayers.OAK_CHEST_BOAT);
        });
        register(registry, EntityTypes.OCELOT, OcelotRenderer::new);
        register(registry, EntityTypes.OMINOUS_ITEM_SPAWNER, OminousItemSpawnerRenderer::new);
        register(registry, EntityTypes.PAINTING, PaintingRenderer::new);
        register(registry, EntityTypes.PALE_OAK_BOAT, context29 -> {
            return new BoatRenderer(context29, ModelLayers.PALE_OAK_BOAT);
        });
        register(registry, EntityTypes.PALE_OAK_CHEST_BOAT, context30 -> {
            return new BoatRenderer(context30, ModelLayers.PALE_OAK_CHEST_BOAT);
        });
        register(registry, EntityTypes.PANDA, PandaRenderer::new);
        register(registry, EntityTypes.PARCHED, ParchedRenderer::new);
        register(registry, EntityTypes.PARROT, ParrotRenderer::new);
        register(registry, EntityTypes.PHANTOM, PhantomRenderer::new);
        register(registry, EntityTypes.PIG, PigRenderer::new);
        register(registry, EntityTypes.PIGLIN, context31 -> {
            return new PiglinRenderer(context31, ModelLayers.PIGLIN, ModelLayers.PIGLIN_BABY, ModelLayers.PIGLIN_ARMOR, ModelLayers.PIGLIN_BABY_ARMOR);
        });
        register(registry, EntityTypes.PIGLIN_BRUTE, context32 -> {
            return new PiglinRenderer(context32, ModelLayers.PIGLIN_BRUTE, ModelLayers.PIGLIN_BRUTE, ModelLayers.PIGLIN_BRUTE_ARMOR, ModelLayers.PIGLIN_BRUTE_ARMOR);
        });
        register(registry, EntityTypes.PILLAGER, PillagerRenderer::new);
        register(registry, EntityTypes.POLAR_BEAR, PolarBearRenderer::new);
        register(registry, EntityTypes.POPLAR_BOAT, context33 -> {
            return new BoatRenderer(context33, ModelLayers.POPLAR_BOAT);
        });
        register(registry, EntityTypes.POPLAR_CHEST_BOAT, context34 -> {
            return new BoatRenderer(context34, ModelLayers.POPLAR_CHEST_BOAT);
        });
        register(registry, EntityTypes.PUFFERFISH, PufferfishRenderer::new);
        register(registry, EntityTypes.RABBIT, RabbitRenderer::new);
        register(registry, EntityTypes.RAVAGER, RavagerRenderer::new);
        register(registry, EntityTypes.SALMON, SalmonRenderer::new);
        register(registry, EntityTypes.SHEEP, SheepRenderer::new);
        register(registry, EntityTypes.SHULKER, ShulkerRenderer::new);
        register(registry, EntityTypes.SHULKER_BULLET, ShulkerBulletRenderer::new);
        register(registry, EntityTypes.SILVERFISH, SilverfishRenderer::new);
        register(registry, EntityTypes.SKELETON, SkeletonRenderer::new);
        register(registry, EntityTypes.SKELETON_HORSE, context35 -> {
            return new UndeadHorseRenderer(context35, EquipmentClientInfo.LayerType.SKELETON_HORSE_SADDLE, ModelLayers.SKELETON_HORSE_SADDLE, UndeadHorseRenderer.Type.SKELETON, UndeadHorseRenderer.Type.SKELETON_BABY);
        });
        register(registry, EntityTypes.SLIME, SlimeRenderer::new);
        register(registry, EntityTypes.SMALL_FIREBALL, context36 -> {
            return new ThrownItemRenderer(context36, 0.75f, true);
        });
        register(registry, EntityTypes.SNIFFER, SnifferRenderer::new);
        register(registry, EntityTypes.SNOWBALL, ThrownItemRenderer::new);
        register(registry, EntityTypes.SNOW_GOLEM, SnowGolemRenderer::new);
        register(registry, EntityTypes.SPAWNER_MINECART, context37 -> {
            return new MinecartRenderer(context37, ModelLayers.SPAWNER_MINECART);
        });
        register(registry, EntityTypes.SPECTRAL_ARROW, SpectralArrowRenderer::new);
        register(registry, EntityTypes.SPIDER, SpiderRenderer::new);
        register(registry, EntityTypes.SPLASH_POTION, ThrownItemRenderer::new);
        register(registry, EntityTypes.SPRUCE_BOAT, context38 -> {
            return new BoatRenderer(context38, ModelLayers.SPRUCE_BOAT);
        });
        register(registry, EntityTypes.SPRUCE_CHEST_BOAT, context39 -> {
            return new BoatRenderer(context39, ModelLayers.SPRUCE_CHEST_BOAT);
        });
        register(registry, EntityTypes.SQUID, context40 -> {
            return new SquidRenderer(context40, new SquidModel(context40.bakeLayer(ModelLayers.SQUID)), new SquidModel(context40.bakeLayer(ModelLayers.SQUID_BABY)));
        });
        register(registry, EntityTypes.STRAY, StrayRenderer::new);
        register(registry, EntityTypes.STRIDER, StriderRenderer::new);
        register(registry, EntityTypes.SULFUR_CUBE, SulfurCubeRenderer::new);
        register(registry, EntityTypes.TADPOLE, TadpoleRenderer::new);
        register(registry, EntityTypes.TEXT_DISPLAY, DisplayRenderer.TextDisplayRenderer::new);
        register(registry, EntityTypes.TNT, TntRenderer::new);
        register(registry, EntityTypes.TNT_MINECART, TntMinecartRenderer::new);
        register(registry, EntityTypes.TRADER_LLAMA, context41 -> {
            return new LlamaRenderer(context41, ModelLayers.TRADER_LLAMA, ModelLayers.TRADER_LLAMA_BABY);
        });
        register(registry, EntityTypes.TRIDENT, ThrownTridentRenderer::new);
        register(registry, EntityTypes.TROPICAL_FISH, TropicalFishRenderer::new);
        register(registry, EntityTypes.TURTLE, TurtleRenderer::new);
        register(registry, EntityTypes.VEX, VexRenderer::new);
        register(registry, EntityTypes.VILLAGER, VillagerRenderer::new);
        register(registry, EntityTypes.VINDICATOR, VindicatorRenderer::new);
        register(registry, EntityTypes.WANDERING_TRADER, WanderingTraderRenderer::new);
        register(registry, EntityTypes.WARDEN, WardenRenderer::new);
        register(registry, EntityTypes.WIND_CHARGE, WindChargeRenderer::new);
        register(registry, EntityTypes.WITCH, WitchRenderer::new);
        register(registry, EntityTypes.WITHER, WitherBossRenderer::new);
        register(registry, EntityTypes.WITHER_SKELETON, WitherSkeletonRenderer::new);
        register(registry, EntityTypes.WITHER_SKULL, WitherSkullRenderer::new);
        register(registry, EntityTypes.WOLF, WolfRenderer::new);
        register(registry, EntityTypes.ZOGLIN, ZoglinRenderer::new);
        register(registry, EntityTypes.ZOMBIE, ZombieRenderer::new);
        register(registry, EntityTypes.ZOMBIE_HORSE, context42 -> {
            return new UndeadHorseRenderer(context42, EquipmentClientInfo.LayerType.ZOMBIE_HORSE_SADDLE, ModelLayers.ZOMBIE_HORSE_SADDLE, UndeadHorseRenderer.Type.ZOMBIE, UndeadHorseRenderer.Type.ZOMBIE_BABY);
        });
        register(registry, EntityTypes.ZOMBIE_NAUTILUS, ZombieNautilusRenderer::new);
        register(registry, EntityTypes.ZOMBIE_VILLAGER, ZombieVillagerRenderer::new);
        register(registry, EntityTypes.ZOMBIFIED_PIGLIN, context43 -> {
            return new ZombifiedPiglinRenderer(context43, ModelLayers.ZOMBIFIED_PIGLIN, ModelLayers.ZOMBIFIED_PIGLIN_BABY, ModelLayers.ZOMBIFIED_PIGLIN_ARMOR, ModelLayers.ZOMBIFIED_PIGLIN_BABY_ARMOR);
        });
    }

    private static <T extends Entity> EntityRendererProvider<T> register(final Registry<EntityRendererProvider<?>> registry, final EntityType<? extends T> type, final EntityRendererProvider<T> renderer) {
        return (EntityRendererProvider) Registry.register(registry, BuiltInRegistries.ENTITY_TYPE.getKey(type), renderer);
    }

    private static ResourceKey<EntityRendererProvider<?>> entityKey(final Holder.Reference<EntityType<?>> type) {
        return ResourceKey.create(ClientRegistries.ENTITY_RENDERER, type.key().identifier());
    }

    public static Map<EntityType<?>, EntityRenderer<?, ?>> createEntityRenderers(final EntityRendererProvider.Context context) {
        ImmutableMap.Builder<EntityType<?>, EntityRenderer<?, ?>> result = ImmutableMap.builder();
        for (Holder.Reference<EntityType<?>> type : BuiltInRegistries.ENTITY_TYPE.holders()) {
            ResourceKey<EntityRendererProvider<?>> key = entityKey(type);
            EntityRendererProvider<?> provider = BuiltInClientRegistries.ENTITY_RENDERER.getValue(key);
            if (provider != null) {
                try {
                    result.put(type.value(), provider.create(context));
                } catch (Exception e) {
                    throw new IllegalArgumentException("Failed to create model for " + String.valueOf(key.identifier()), e);
                }
            }
        }
        return result.build();
    }

    public static <T extends Avatar & ClientAvatarEntity> Map<PlayerModelType, AvatarRenderer<T>> createAvatarRenderers(final EntityRendererProvider.Context context) {
        try {
            return Map.of(PlayerModelType.WIDE, new AvatarRenderer(context, false), PlayerModelType.SLIM, new AvatarRenderer(context, true));
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to create avatar models", e);
        }
    }

    public static boolean validateRegistrations() {
        return !collectMissingEntityRenderers().isEmpty();
    }

    public static List<ResourceKey<EntityRendererProvider<?>>> collectMissingEntityRenderers() {
        List<ResourceKey<EntityRendererProvider<?>>> missingEntityKeys = new ArrayList<>();
        for (Holder.Reference<EntityType<?>> type : BuiltInRegistries.ENTITY_TYPE.holders()) {
            if (!type.is(EntityTypeIds.PLAYER) && !type.is(EntityTypeIds.MANNEQUIN)) {
                ResourceKey<EntityRendererProvider<?>> key = entityKey(type);
                if (BuiltInClientRegistries.ENTITY_RENDERER.getValue(key) == null) {
                    LOGGER.warn("No renderer registered for {}", key);
                    missingEntityKeys.add(key);
                }
            }
        }
        return missingEntityKeys;
    }
}

package net.minecraft.world.entity.npc.wanderingtrader;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Continuation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds;
import net.minecraft.world.entity.animal.equine.TraderLlama;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.WanderingTraderData;
import net.minecraft.world.level.storage.SavedDataStorage;

/* loaded from: client (1).jar:net/minecraft/world/entity/npc/wanderingtrader/WanderingTraderSpawner.class */
public class WanderingTraderSpawner implements CustomSpawner {
    private static final int DEFAULT_TICK_DELAY = 1200;
    public static final int DEFAULT_SPAWN_DELAY = 24000;
    public static final int MIN_SPAWN_CHANCE = 25;
    private static final int MAX_SPAWN_CHANCE = 75;
    private static final int SPAWN_CHANCE_INCREASE = 25;
    private static final int SPAWN_ONE_IN_X_CHANCE = 10;
    private static final int NUMBER_OF_SPAWN_ATTEMPTS = 10;
    private final SavedDataStorage savedDataStorage;
    private final RandomSource random = RandomSource.create();
    private int tickDelay = 1200;
    private WanderingTraderData traderData = null;

    public WanderingTraderSpawner(final SavedDataStorage savedDataStorage) {
        this.savedDataStorage = savedDataStorage;
    }

    @Override // net.minecraft.world.level.CustomSpawner
    public void tick(final ServerLevel level, final boolean spawnEnemies) {
        if (!((Boolean) level.getGameRules().get(GameRules.SPAWN_WANDERING_TRADERS)).booleanValue()) {
            return;
        }
        int i = this.tickDelay - 1;
        this.tickDelay = i;
        if (i > 0) {
            return;
        }
        this.tickDelay = 1200;
        WanderingTraderData data = getTraderData();
        int spawnDelay = data.spawnDelay() - 1200;
        data.setSpawnDelay(spawnDelay);
        if (spawnDelay > 0) {
            return;
        }
        data.setSpawnDelay(24000);
        int chanceToSpawn = data.spawnChance();
        int newSpawnChance = Math.clamp(chanceToSpawn + 25, 25, 75);
        data.setSpawnChance(newSpawnChance);
        if (this.random.nextInt(100) <= chanceToSpawn && spawn(level)) {
            data.setSpawnChance(25);
        }
    }

    private WanderingTraderData getTraderData() {
        if (this.traderData == null) {
            this.traderData = (WanderingTraderData) this.savedDataStorage.computeIfAbsent(WanderingTraderData.TYPE);
        }
        return this.traderData;
    }

    private boolean spawn(final ServerLevel level) {
        WanderingTrader trader;
        Player player = level.getRandomPlayer();
        if (player == null) {
            return true;
        }
        if (this.random.nextInt(10) != 0) {
            return false;
        }
        BlockPos playerPos = player.blockPosition();
        PoiManager poiManager = level.getPoiManager();
        Optional<BlockPos> poiPos = poiManager.find(p -> {
            return p.is(PoiTypeIds.MEETING);
        }, p2 -> {
            return true;
        }, playerPos, 48, PoiManager.Occupancy.ANY);
        BlockPos referencePos = poiPos.orElse(playerPos);
        BlockPos spawnPosition = findSpawnPositionNear(level, referencePos, 48);
        if (spawnPosition != null && hasEnoughSpace(level, spawnPosition) && !level.getBiome(spawnPosition).is(BiomeTags.WITHOUT_WANDERING_TRADER_SPAWNS) && (trader = EntityTypes.WANDERING_TRADER.spawn(level, spawnPosition, EntitySpawnReason.EVENT)) != null) {
            for (int i = 0; i < 2; i++) {
                tryToSpawnLlamaFor(level, trader, 4);
            }
            trader.setDespawnDelay(48000);
            trader.setWanderTarget(referencePos);
            trader.setHomeTo(referencePos, 16);
            return true;
        }
        return false;
    }

    private void tryToSpawnLlamaFor(final ServerLevel level, final WanderingTrader trader, final int radius) {
        TraderLlama llama;
        BlockPos spawnPosition = findSpawnPositionNear(level, trader.blockPosition(), radius);
        if (spawnPosition == null || (llama = EntityTypes.TRADER_LLAMA.spawn(level, spawnPosition, EntitySpawnReason.EVENT)) == null) {
            return;
        }
        llama.setLeashedTo(trader, true);
    }

    private BlockPos findSpawnPositionNear(final LevelReader level, final BlockPos referencePosition, final int radius) {
        BlockPos spawnPosition = null;
        SpawnPlacementType wanderingTraderSpawnType = SpawnPlacements.getPlacementType(EntityTypes.WANDERING_TRADER);
        int i = 0;
        while (true) {
            if (i >= 10) {
                break;
            }
            int xPosition = (referencePosition.getX() + this.random.nextInt(radius * 2)) - radius;
            int zPosition = (referencePosition.getZ() + this.random.nextInt(radius * 2)) - radius;
            int yPosition = level.getHeight(SpawnPlacements.getHeightmapType(EntityTypes.WANDERING_TRADER), xPosition, zPosition);
            BlockPos spawnPos = new BlockPos(xPosition, yPosition, zPosition);
            if (!wanderingTraderSpawnType.isSpawnPositionOk(level, spawnPos, EntityTypes.WANDERING_TRADER)) {
                i++;
            } else {
                spawnPosition = spawnPos;
                break;
            }
        }
        return spawnPosition;
    }

    private boolean hasEnoughSpace(final LevelReader level, final BlockPos spawnPos) {
        return !level.findBlocksIn(spawnPos, spawnPos.offset(1, 2, 1)).forEachUntil(pos, state -> {
            return Continuation.continueIf(state.getCollisionShape(level, pos).isEmpty());
        });
    }
}

package net.minecraft.world.entity.ai.village.poi;

import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.SectionTracker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.util.DevUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.debug.DebugPoiInfo;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SectionStorage;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/village/poi/PoiManager.class */
public class PoiManager extends SectionStorage<PoiSection, PoiSection.Packed> {
    public static final int MAX_VILLAGE_DISTANCE = 6;
    public static final int VILLAGE_SECTION_SIZE = 1;
    private final DistanceTracker distanceTracker;
    private final LongSet loadedChunks;

    public PoiManager(final RegionStorageInfo info, final Path folder, final DataFixer fixerUpper, final boolean sync, final HolderGetter.Provider registryAccess, final ServerLevel level) {
        super(new SimpleRegionStorage(info, folder, fixerUpper, sync, DataFixTypes.POI_CHUNK), PoiSection.Packed.CODEC, (v0) -> {
            return v0.pack();
        }, (v0, v1) -> {
            return v0.unpack(v1);
        }, PoiSection::new, registryAccess, level.getServer(), level);
        this.loadedChunks = new LongOpenHashSet();
        this.distanceTracker = new DistanceTracker(this);
    }

    public PoiRecord add(final BlockPos pos, final Holder<PoiType> type) {
        return getOrCreate(SectionPos.asLong(pos)).add(pos, type);
    }

    public void remove(final BlockPos pos) {
        getOrLoad(SectionPos.asLong(pos)).ifPresent(poiSection -> {
            poiSection.remove(pos);
        });
    }

    public long getCountInRange(final Predicate<Holder<PoiType>> predicate, final BlockPos center, final int radius, final Occupancy occupancy) {
        return getInRange(predicate, center, radius, occupancy).count();
    }

    public boolean existsAtPosition(final ResourceKey<PoiType> poiType, final BlockPos blockPos) {
        return exists(blockPos, p -> {
            return p.is(poiType);
        });
    }

    public Stream<PoiRecord> getInSquare(final Predicate<Holder<PoiType>> predicate, final BlockPos center, final int radius, final Occupancy occupancy) {
        int chunkRadius = Math.floorDiv(radius, 16) + 1;
        return ChunkPos.rangeClosed(ChunkPos.containing(center), chunkRadius).flatMap(pos -> {
            return getInChunk(predicate, pos, occupancy);
        }).filter(record -> {
            BlockPos pos2 = record.getPos();
            return Math.abs(pos2.getX() - center.getX()) <= radius && Math.abs(pos2.getZ() - center.getZ()) <= radius;
        });
    }

    public Stream<PoiRecord> getInRange(final Predicate<Holder<PoiType>> predicate, final BlockPos center, final int radius, final Occupancy occupancy) {
        int radiusSqr = radius * radius;
        return getInSquare(predicate, center, radius, occupancy).filter(r -> {
            return r.getPos().distSqr(center) <= ((double) radiusSqr);
        });
    }

    @VisibleForDebug
    public Stream<PoiRecord> getInChunk(final Predicate<Holder<PoiType>> predicate, final ChunkPos chunkPos, final Occupancy occupancy) {
        return IntStream.rangeClosed(this.levelHeightAccessor.getMinSectionY(), this.levelHeightAccessor.getMaxSectionY()).boxed().map(sectionY -> {
            return getOrLoad(SectionPos.of(chunkPos, sectionY.intValue()).asLong());
        }).filter((v0) -> {
            return v0.isPresent();
        }).flatMap(poiSection -> {
            return ((PoiSection) poiSection.get()).getRecords(predicate, occupancy);
        });
    }

    public Stream<BlockPos> findAll(final Predicate<Holder<PoiType>> predicate, final Predicate<BlockPos> filter, final BlockPos center, final int radius, final Occupancy occupancy) {
        return getInRange(predicate, center, radius, occupancy).map((v0) -> {
            return v0.getPos();
        }).filter(filter);
    }

    public Stream<Pair<Holder<PoiType>, BlockPos>> findAllWithType(final Predicate<Holder<PoiType>> predicate, final Predicate<BlockPos> filter, final BlockPos center, final int radius, final Occupancy occupancy) {
        return getInRange(predicate, center, radius, occupancy).filter(p -> {
            return filter.test(p.getPos());
        }).map(p2 -> {
            return Pair.of(p2.getPoiType(), p2.getPos());
        });
    }

    public Stream<Pair<Holder<PoiType>, BlockPos>> findAllClosestFirstWithType(final Predicate<Holder<PoiType>> predicate, final Predicate<BlockPos> filter, final BlockPos center, final int radius, final Occupancy occupancy) {
        return findAllWithType(predicate, filter, center, radius, occupancy).sorted(Comparator.comparingDouble(p -> {
            return ((BlockPos) p.getSecond()).distSqr(center);
        }));
    }

    public Optional<BlockPos> find(final Predicate<Holder<PoiType>> predicate, final Predicate<BlockPos> filter, final BlockPos center, final int radius, final Occupancy occupancy) {
        return findAll(predicate, filter, center, radius, occupancy).findFirst();
    }

    public Optional<BlockPos> findClosest(final Predicate<Holder<PoiType>> predicate, final BlockPos center, final int radius, final Occupancy occupancy) {
        return getInRange(predicate, center, radius, occupancy).map((v0) -> {
            return v0.getPos();
        }).min(Comparator.comparingDouble(pos -> {
            return pos.distSqr(center);
        }));
    }

    public Optional<Pair<Holder<PoiType>, BlockPos>> findClosestWithType(final Predicate<Holder<PoiType>> predicate, final BlockPos center, final int radius, final Occupancy occupancy) {
        return getInRange(predicate, center, radius, occupancy).min(Comparator.comparingDouble(r -> {
            return r.getPos().distSqr(center);
        })).map(p -> {
            return Pair.of(p.getPoiType(), p.getPos());
        });
    }

    public Optional<BlockPos> findClosest(final Predicate<Holder<PoiType>> predicate, final Predicate<BlockPos> filter, final BlockPos center, final int radius, final Occupancy occupancy) {
        return getInRange(predicate, center, radius, occupancy).map((v0) -> {
            return v0.getPos();
        }).filter(filter).min(Comparator.comparingDouble(pos -> {
            return pos.distSqr(center);
        }));
    }

    public Optional<BlockPos> take(final Predicate<Holder<PoiType>> predicate, final BiPredicate<Holder<PoiType>, BlockPos> filter, final BlockPos center, final int radius) {
        return getInRange(predicate, center, radius, Occupancy.HAS_SPACE).filter(poi -> {
            return filter.test(poi.getPoiType(), poi.getPos());
        }).findFirst().map(r -> {
            r.acquireTicket();
            return r.getPos();
        });
    }

    public Optional<BlockPos> getRandom(final Predicate<Holder<PoiType>> predicate, final Predicate<BlockPos> filter, final Occupancy occupancy, final BlockPos center, final int radius, final RandomSource random) {
        List<PoiRecord> collect = Util.toShuffledList(getInRange(predicate, center, radius, occupancy), random);
        return collect.stream().filter(poi -> {
            return filter.test(poi.getPos());
        }).findFirst().map((v0) -> {
            return v0.getPos();
        });
    }

    public boolean release(final BlockPos pos) {
        return ((Boolean) getOrLoad(SectionPos.asLong(pos)).map(section -> {
            return Boolean.valueOf(section.release(pos));
        }).orElseThrow(() -> {
            return (IllegalStateException) DevUtil.pauseInIde(new IllegalStateException("POI never registered at " + String.valueOf(pos)));
        })).booleanValue();
    }

    public boolean exists(final BlockPos pos, final Predicate<Holder<PoiType>> predicate) {
        return ((Boolean) getOrLoad(SectionPos.asLong(pos)).map(s -> {
            return Boolean.valueOf(s.exists(pos, predicate));
        }).orElse(false)).booleanValue();
    }

    public Optional<Holder<PoiType>> getType(final BlockPos pos) {
        return getOrLoad(SectionPos.asLong(pos)).flatMap(section -> {
            return section.getType(pos);
        });
    }

    @VisibleForDebug
    public DebugPoiInfo getDebugPoiInfo(final BlockPos pos) {
        return (DebugPoiInfo) getOrLoad(SectionPos.asLong(pos)).flatMap(section -> {
            return section.getDebugPoiInfo(pos);
        }).orElse(null);
    }

    public int sectionsToVillage(final SectionPos sectionPos) {
        this.distanceTracker.runAllUpdates();
        return this.distanceTracker.getLevel(sectionPos.asLong());
    }

    private boolean isVillageCenter(final long sectionPos) {
        Optional<PoiSection> section = get(sectionPos);
        if (section == null) {
            return false;
        }
        return ((Boolean) section.map(s -> {
            return Boolean.valueOf(s.getRecords(e -> {
                return e.is(PoiTypeTags.VILLAGE);
            }, Occupancy.IS_OCCUPIED).findAny().isPresent());
        }).orElse(false)).booleanValue();
    }

    @Override // net.minecraft.world.level.chunk.storage.SectionStorage
    public void tick(final BooleanSupplier haveTime) {
        super.tick(haveTime);
        this.distanceTracker.runAllUpdates();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.chunk.storage.SectionStorage
    public void setDirty(final long sectionPos) {
        super.setDirty(sectionPos);
        this.distanceTracker.update(sectionPos, this.distanceTracker.getLevelFromSource(sectionPos), false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.chunk.storage.SectionStorage
    public void onSectionLoad(final PoiSection poiSection, final long sectionPos) {
        this.distanceTracker.update(sectionPos, this.distanceTracker.getLevelFromSource(sectionPos), false);
    }

    public void checkConsistencyWithBlocks(final SectionPos sectionPos, final LevelChunkSection blockSection) {
        Util.ifElse(getOrLoad(sectionPos.asLong()), section -> {
            section.refresh(output -> {
                if (mayHavePoi(blockSection)) {
                    updateFromSection(blockSection, sectionPos, output);
                }
            });
        }, () -> {
            if (mayHavePoi(blockSection)) {
                PoiSection newSection = getOrCreate(sectionPos.asLong());
                Objects.requireNonNull(newSection);
                updateFromSection(blockSection, sectionPos, this::add);
            }
        });
    }

    private static boolean mayHavePoi(final LevelChunkSection blockSection) {
        return blockSection.maybeHas(PoiTypes::hasPoi);
    }

    private void updateFromSection(final LevelChunkSection blockSection, final SectionPos pos, final BiConsumer<BlockPos, Holder<PoiType>> output) {
        pos.blocksInside().forEach(blockPos -> {
            BlockState state = blockSection.getBlockState(SectionPos.sectionRelative(blockPos.getX()), SectionPos.sectionRelative(blockPos.getY()), SectionPos.sectionRelative(blockPos.getZ()));
            PoiTypes.forState(state).ifPresent(type -> {
                output.accept(blockPos, type);
            });
        });
    }

    public void ensureLoadedAndValid(final LevelReader reader, final BlockPos center, final int radius) {
        SectionPos.aroundChunk(ChunkPos.containing(center), Math.floorDiv(radius, 16), this.levelHeightAccessor.getMinSectionY(), this.levelHeightAccessor.getMaxSectionY()).map(pos -> {
            return Pair.of(pos, getOrLoad(pos.asLong()));
        }).filter(poiSection -> {
            return !((Boolean) ((Optional) poiSection.getSecond()).map((v0) -> {
                return v0.isValid();
            }).orElse(false)).booleanValue();
        }).map(p -> {
            return ((SectionPos) p.getFirst()).chunk();
        }).filter(pos2 -> {
            return this.loadedChunks.add(pos2.pack());
        }).forEach(pos3 -> {
            reader.getChunk(pos3.x(), pos3.z(), ChunkStatus.EMPTY);
        });
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/village/poi/PoiManager$Occupancy.class */
    public enum Occupancy {
        HAS_SPACE((v0) -> {
            return v0.hasSpace();
        }),
        IS_OCCUPIED((v0) -> {
            return v0.isOccupied();
        }),
        ANY(poiRecord -> {
            return true;
        });
        
        private final Predicate<? super PoiRecord> test;

        Occupancy(final Predicate test) {
            this.test = test;
        }

        public Predicate<? super PoiRecord> getTest() {
            return this.test;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/village/poi/PoiManager$DistanceTracker.class */
    public final class DistanceTracker extends SectionTracker {
        private final Long2ByteMap levels;
        final /* synthetic */ PoiManager this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        DistanceTracker(final PoiManager this$0) {
            super(7, 16, 256);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.levels = new Long2ByteOpenHashMap();
            this.levels.defaultReturnValue((byte) 7);
        }

        @Override // net.minecraft.server.level.SectionTracker
        protected int getLevelFromSource(final long to) {
            return this.this$0.isVillageCenter(to) ? 0 : 7;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
        public int getLevel(final long node) {
            return this.levels.get(node);
        }

        @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
        protected void setLevel(final long node, final int level) {
            if (level > 6) {
                this.levels.remove(node);
            } else {
                this.levels.put(node, (byte) level);
            }
        }

        public void runAllUpdates() {
            super.runUpdates(Integer.MAX_VALUE);
        }
    }
}

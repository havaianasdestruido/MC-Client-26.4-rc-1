package net.minecraft.util.datafix.fixes;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ParticleUnflatteningFix.class */
public class ParticleUnflatteningFix extends DataFix {
    private static final Logger LOGGER = LogUtils.getLogger();

    public ParticleUnflatteningFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> oldType = getInputSchema().getType(References.PARTICLE);
        Type<?> newType = getOutputSchema().getType(References.PARTICLE);
        return writeFixAndRead("ParticleUnflatteningFix", oldType, newType, this::fix);
    }

    private <T> Dynamic<T> fix(final Dynamic<T> input) {
        Optional<String> maybeString = input.asString().result();
        if (maybeString.isEmpty()) {
            return input;
        }
        String particleDescription = maybeString.get();
        String[] parts = particleDescription.split(" ", 2);
        String id = NamespacedSchema.ensureNamespaced(parts[0]);
        Dynamic<T> result = input.createMap(Map.of(input.createString(ChunkRegionIoEvent.Fields.TYPE), input.createString(id)));
        boolean z = true;
        switch (id.hashCode()) {
            case -2042272551:
                if (id.equals("minecraft:block_marker")) {
                    z = true;
                    break;
                }
                break;
            case -1401801828:
                if (id.equals("minecraft:sculk_charge")) {
                    z = true;
                    break;
                }
                break;
            case -1371459830:
                if (id.equals("minecraft:dust_pillar")) {
                    z = true;
                    break;
                }
                break;
            case -1149887360:
                if (id.equals("minecraft:block")) {
                    z = true;
                    break;
                }
                break;
            case -1006856097:
                if (id.equals("minecraft:dust")) {
                    z = true;
                    break;
                }
                break;
            case -1006708544:
                if (id.equals("minecraft:item")) {
                    z = false;
                    break;
                }
                break;
            case -803673249:
                if (id.equals("minecraft:shriek")) {
                    z = true;
                    break;
                }
                break;
            case -669022697:
                if (id.equals("minecraft:falling_dust")) {
                    z = true;
                    break;
                }
                break;
            case -535503983:
                if (id.equals("minecraft:dust_color_transition")) {
                    z = true;
                    break;
                }
                break;
            case 1767512325:
                if (id.equals("minecraft:vibration")) {
                    z = true;
                    break;
                }
                break;
        }
        switch (z) {
            case false:
                return parts.length > 1 ? updateItem(result, parts[1]) : result;
            case true:
            case true:
            case true:
            case true:
                return parts.length > 1 ? updateBlock(result, parts[1]) : result;
            case true:
                return parts.length > 1 ? updateDust(result, parts[1]) : result;
            case true:
                return parts.length > 1 ? updateDustTransition(result, parts[1]) : result;
            case true:
                return parts.length > 1 ? updateSculkCharge(result, parts[1]) : result;
            case true:
                return parts.length > 1 ? updateVibration(result, parts[1]) : result;
            case true:
                return parts.length > 1 ? updateShriek(result, parts[1]) : result;
            default:
                return result;
        }
    }

    private <T> Dynamic<T> updateItem(final Dynamic<T> result, final String contents) {
        Dynamic<T> itemStack;
        int tagPartStart = contents.indexOf("{");
        Dynamic<T> itemStack2 = result.createMap(Map.of(result.createString("Count"), result.createInt(1)));
        if (tagPartStart == -1) {
            itemStack = itemStack2.set("id", result.createString(contents));
        } else {
            itemStack = itemStack2.set("id", result.createString(contents.substring(0, tagPartStart)));
        }
        return result.set(DecoratedPotBlockEntity.TAG_ITEM, itemStack);
    }

    private <T> Dynamic<T> updateBlock(final Dynamic<T> result, final String contents) {
        Dynamic<T> blockState;
        int statePartStart = contents.indexOf("[");
        Dynamic<T> blockState2 = result.emptyMap();
        if (statePartStart == -1) {
            blockState = blockState2.set(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, result.createString(NamespacedSchema.ensureNamespaced(contents)));
        } else {
            blockState = blockState2.set(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, result.createString(NamespacedSchema.ensureNamespaced(contents.substring(0, statePartStart))));
            Map<Dynamic<T>, Dynamic<T>> properties = parseBlockProperties(result, contents.substring(statePartStart));
            if (!properties.isEmpty()) {
                blockState = blockState.set(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG, result.createMap(properties));
            }
        }
        return result.set(Display.BlockDisplay.TAG_BLOCK_STATE, blockState);
    }

    private static <T> Map<Dynamic<T>, Dynamic<T>> parseBlockProperties(final Dynamic<T> dynamic, final String contents) {
        try {
            Map<Dynamic<T>, Dynamic<T>> result = new HashMap<>();
            StringReader reader = new StringReader(contents);
            reader.expect('[');
            reader.skipWhitespace();
            while (reader.canRead() && reader.peek() != ']') {
                reader.skipWhitespace();
                String key = reader.readString();
                reader.skipWhitespace();
                reader.expect('=');
                reader.skipWhitespace();
                String value = reader.readString();
                reader.skipWhitespace();
                result.put(dynamic.createString(key), dynamic.createString(value));
                if (reader.canRead()) {
                    if (reader.peek() != ',') {
                        break;
                    }
                    reader.skip();
                }
            }
            reader.expect(']');
            return result;
        } catch (Exception e) {
            LOGGER.warn("Failed to parse block properties: {}", contents, e);
            return Map.of();
        }
    }

    private static <T> Dynamic<T> readVector(final Dynamic<T> result, final StringReader reader) throws CommandSyntaxException {
        float x = reader.readFloat();
        reader.expect(' ');
        float y = reader.readFloat();
        reader.expect(' ');
        float z = reader.readFloat();
        Stream of = Stream.of((Object[]) new Float[]{Float.valueOf(x), Float.valueOf(y), Float.valueOf(z)});
        Objects.requireNonNull(result);
        return result.createList(of.map((v1) -> {
            return r2.createFloat(v1);
        }));
    }

    private <T> Dynamic<T> updateDust(final Dynamic<T> result, final String contents) {
        try {
            StringReader reader = new StringReader(contents);
            Dynamic<T> vector = readVector(result, reader);
            reader.expect(' ');
            float scale = reader.readFloat();
            return result.set("color", vector).set("scale", result.createFloat(scale));
        } catch (Exception e) {
            LOGGER.warn("Failed to parse particle options: {}", contents, e);
            return result;
        }
    }

    private <T> Dynamic<T> updateDustTransition(final Dynamic<T> result, final String contents) {
        try {
            StringReader reader = new StringReader(contents);
            Dynamic<T> from = readVector(result, reader);
            reader.expect(' ');
            float scale = reader.readFloat();
            reader.expect(' ');
            Dynamic<T> to = readVector(result, reader);
            return result.set("from_color", from).set("to_color", to).set("scale", result.createFloat(scale));
        } catch (Exception e) {
            LOGGER.warn("Failed to parse particle options: {}", contents, e);
            return result;
        }
    }

    private <T> Dynamic<T> updateSculkCharge(final Dynamic<T> result, final String contents) {
        try {
            StringReader reader = new StringReader(contents);
            float roll = reader.readFloat();
            return result.set("roll", result.createFloat(roll));
        } catch (Exception e) {
            LOGGER.warn("Failed to parse particle options: {}", contents, e);
            return result;
        }
    }

    private <T> Dynamic<T> updateVibration(final Dynamic<T> result, final String contents) {
        try {
            StringReader reader = new StringReader(contents);
            float destX = (float) reader.readDouble();
            reader.expect(' ');
            float destY = (float) reader.readDouble();
            reader.expect(' ');
            float destZ = (float) reader.readDouble();
            reader.expect(' ');
            int arrivalInTicks = reader.readInt();
            Dynamic<T> blockPos = result.createIntList(IntStream.of((int) Math.floor(destX), (int) Math.floor(destY), (int) Math.floor(destZ)));
            Dynamic<T> positionSource = result.createMap(Map.of(result.createString(ChunkRegionIoEvent.Fields.TYPE), result.createString("minecraft:block"), result.createString("pos"), blockPos));
            return result.set("destination", positionSource).set("arrival_in_ticks", result.createInt(arrivalInTicks));
        } catch (Exception e) {
            LOGGER.warn("Failed to parse particle options: {}", contents, e);
            return result;
        }
    }

    private <T> Dynamic<T> updateShriek(final Dynamic<T> result, final String contents) {
        try {
            StringReader reader = new StringReader(contents);
            int delay = reader.readInt();
            return result.set("delay", result.createInt(delay));
        } catch (Exception e) {
            LOGGER.warn("Failed to parse particle options: {}", contents, e);
            return result;
        }
    }
}

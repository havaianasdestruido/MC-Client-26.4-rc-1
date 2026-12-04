package net.minecraft.util.eventlog;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.Reader;

/* loaded from: client (1).jar:net/minecraft/util/eventlog/JsonEventLogReader.class */
public interface JsonEventLogReader<T> extends Closeable {
    T next() throws IOException;

    static <T> JsonEventLogReader<T> create(final Codec<T> codec, final Reader reader) {
        final JsonReader jsonReader = new JsonReader(reader);
        jsonReader.setStrictness(Strictness.LENIENT);
        return new JsonEventLogReader<T>() { // from class: net.minecraft.util.eventlog.JsonEventLogReader.1
            @Override // net.minecraft.util.eventlog.JsonEventLogReader
            public T next() throws IOException {
                try {
                    if (!jsonReader.hasNext()) {
                        return null;
                    }
                    JsonElement json = JsonParser.parseReader(jsonReader);
                    return (T) codec.parse(JsonOps.INSTANCE, json).getOrThrow(IOException::new);
                } catch (JsonParseException e) {
                    throw new IOException((Throwable) e);
                } catch (EOFException e2) {
                    return null;
                }
            }

            @Override // java.io.Closeable, java.lang.AutoCloseable
            public void close() throws IOException {
                jsonReader.close();
            }
        };
    }
}

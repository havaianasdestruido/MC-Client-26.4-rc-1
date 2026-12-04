package net.minecraft.world.level.saveddata;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixTypes;

/* loaded from: client (1).jar:net/minecraft/world/level/saveddata/WeatherData.class */
public final class WeatherData extends SavedData {
    public static final Codec<WeatherData> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(Codec.INT.fieldOf("clear_weather_time").forGetter((v0) -> {
            return v0.getClearWeatherTime();
        }), Codec.INT.fieldOf("rain_time").forGetter((v0) -> {
            return v0.getRainTime();
        }), Codec.INT.fieldOf("thunder_time").forGetter((v0) -> {
            return v0.getThunderTime();
        }), Codec.BOOL.fieldOf("raining").forGetter((v0) -> {
            return v0.isRaining();
        }), Codec.BOOL.fieldOf("thundering").forGetter((v0) -> {
            return v0.isThundering();
        })).apply(i, (v1, v2, v3, v4, v5) -> {
            return new WeatherData(v1, v2, v3, v4, v5);
        });
    });
    public static final SavedDataType<WeatherData> TYPE = new SavedDataType<>(Identifier.withDefaultNamespace("weather"), WeatherData::new, CODEC, DataFixTypes.SAVED_DATA_WEATHER);
    private int clearWeatherTime;
    private int rainTime;
    private int thunderTime;
    private boolean raining;
    private boolean thundering;

    public WeatherData() {
    }

    public WeatherData(final int clearWeatherTime, final int rainTime, final int thunderTime, final boolean raining, final boolean thundering) {
        this.clearWeatherTime = clearWeatherTime;
        this.rainTime = rainTime;
        this.thunderTime = thunderTime;
        this.raining = raining;
        this.thundering = thundering;
    }

    public int getClearWeatherTime() {
        return this.clearWeatherTime;
    }

    public void setClearWeatherTime(final int clearWeatherTime) {
        this.clearWeatherTime = clearWeatherTime;
        setDirty();
    }

    public boolean isThundering() {
        return this.thundering;
    }

    public void setThundering(final boolean thundering) {
        this.thundering = thundering;
        setDirty();
    }

    public int getThunderTime() {
        return this.thunderTime;
    }

    public void setThunderTime(final int thunderTime) {
        this.thunderTime = thunderTime;
        setDirty();
    }

    public boolean isRaining() {
        return this.raining;
    }

    public void setRaining(final boolean raining) {
        this.raining = raining;
        setDirty();
    }

    public int getRainTime() {
        return this.rainTime;
    }

    public void setRainTime(final int rainTime) {
        this.rainTime = rainTime;
        setDirty();
    }
}

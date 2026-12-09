package weather.provider;

import shared.WeatherReading;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/** Proxy: avoids repeat public API requests for the same location. */
public class CachingWeatherProxy implements WeatherProvider {
    private record Key(double latitude, double longitude) {}
    private record Entry(WeatherReading reading, Instant expires) {}
    private final Map<Key, Entry> cache = new HashMap<>();
    private final WeatherProvider provider;
    private final Clock clock;
    private final Duration ttl;

    public CachingWeatherProxy(WeatherProvider provider, Clock clock, Duration ttl) {
        this.provider = provider;
        this.clock = clock;
        this.ttl = ttl;
    }

    @Override
    public synchronized WeatherReading getWeather(double latitude, double longitude) throws Exception {
        Key key = new Key(latitude, longitude);
        Instant now = clock.instant();
        cache.entrySet().removeIf(entry -> !entry.getValue().expires().isAfter(now));
        Entry existing = cache.get(key);
        if (existing != null) {
            return existing.reading();
        }
        WeatherReading reading = provider.getWeather(latitude, longitude);
        if (cache.size() >= 1000) {
            cache.clear();
        }
        cache.put(key, new Entry(reading, clock.instant().plus(ttl)));
        return reading;
    }
}

package weather.service;

import shared.WeatherReading;
import shared.WeatherAlert;
import weather.provider.WeatherProvider;
import weather.strategy.AlertStrategy;
import weather.observer.AlertSubject;
import java.util.ArrayList;
import java.util.List;

/** Facade: exposes a single operation for retrieving, evaluating and publishing weather. */
public class WeatherFacade {
    private final WeatherProvider provider;
    private final List<AlertStrategy> strategies;
    private final AlertSubject subject;

    public WeatherFacade(WeatherProvider provider, List<AlertStrategy> strategies, AlertSubject subject) {
        this.provider = provider;
        this.strategies = List.copyOf(strategies);
        this.subject = subject;
    }

    public WeatherResult check(double latitude, double longitude) throws Exception {
        if (!Double.isFinite(latitude) || !Double.isFinite(longitude)
                || latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Invalid coordinates");
        }
        WeatherReading reading = provider.getWeather(latitude, longitude);
        List<WeatherAlert> alerts = new ArrayList<>();
        for (AlertStrategy strategy : strategies) {
            var result = strategy.evaluate(reading);
            if (result.isPresent()) {
                WeatherAlert alert = result.get();
                subject.publish(alert);
                alerts.add(alert);
            }
        }
        return new WeatherResult(reading, List.copyOf(alerts));
    }

    // A deterministic demonstration uses the same rules and real broker, not the public API.
    public WeatherResult demo() throws Exception {
        WeatherReading reading = new WeatherReading(34.05, -118.25, 40, 65);
        List<WeatherAlert> alerts = new ArrayList<>();
        for (AlertStrategy strategy : strategies) {
            var result = strategy.evaluate(reading);
            if (result.isPresent()) {
                WeatherAlert alert = result.get();
                subject.publish(alert);
                alerts.add(alert);
            }
        }
        return new WeatherResult(reading, List.copyOf(alerts));
    }
}

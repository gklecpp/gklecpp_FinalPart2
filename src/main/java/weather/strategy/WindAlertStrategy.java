package weather.strategy;

import shared.WeatherAlert;
import shared.WeatherReading;
import java.util.Optional;

/** Strategy: independently evaluates one type of weather condition. */
public class WindAlertStrategy implements AlertStrategy {
    @Override
    public Optional<WeatherAlert> evaluate(WeatherReading reading) {
        if (reading.windSpeed() >= 50) {
            return Optional.of(new WeatherAlert.Builder()
                    .type("WIND")
                    .message("Strong wind: " + reading.windSpeed() + " km/h")
                    .location(reading.latitude(), reading.longitude())
                    .build());
        }
        return Optional.empty();
    }
}

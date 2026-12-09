package weather.strategy;

import shared.WeatherAlert;
import shared.WeatherReading;
import java.util.Optional;

/** Strategy: independently evaluates one type of weather condition. */
public class HeatAlertStrategy implements AlertStrategy {
    @Override
    public Optional<WeatherAlert> evaluate(WeatherReading reading) {
        if (reading.temperature() >= 35) {
            return Optional.of(new WeatherAlert.Builder()
                    .type("HEAT")
                    .message("High temperature: " + reading.temperature() + " C")
                    .location(reading.latitude(), reading.longitude())
                    .build());
        }
        return Optional.empty();
    }
}

package weather.strategy;

import shared.WeatherAlert;
import shared.WeatherReading;
import java.util.Optional;

public interface AlertStrategy {
    Optional<WeatherAlert> evaluate(WeatherReading reading);
}

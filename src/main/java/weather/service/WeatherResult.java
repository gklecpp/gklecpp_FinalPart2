package weather.service;

import shared.WeatherAlert;
import shared.WeatherReading;
import java.util.List;

public record WeatherResult(WeatherReading reading, List<WeatherAlert> alerts) {
}

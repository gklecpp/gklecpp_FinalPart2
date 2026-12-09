package shared;

public record WeatherReading(double latitude, double longitude,
                             double temperature, double windSpeed) {
}

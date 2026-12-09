package weather.provider;

import shared.WeatherReading;

public interface WeatherProvider {
    WeatherReading getWeather(double latitude, double longitude) throws Exception;
}

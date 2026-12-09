package weather.observer;

import shared.WeatherAlert;

public interface AlertObserver {
    void onAlert(WeatherAlert alert) throws Exception;
}

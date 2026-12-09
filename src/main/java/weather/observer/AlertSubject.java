package weather.observer;

import shared.WeatherAlert;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Observer: sends each new alert to registered listeners. */
public class AlertSubject {
    private final List<AlertObserver> observers = new CopyOnWriteArrayList<>();

    public void subscribe(AlertObserver observer) {
        observers.add(observer);
    }

    public void publish(WeatherAlert alert) throws Exception {
        for (AlertObserver observer : observers) {
            observer.onAlert(alert);
        }
    }
}

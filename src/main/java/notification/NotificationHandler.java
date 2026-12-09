package notification;

import shared.WeatherAlert;

public interface NotificationHandler {
    String format(WeatherAlert alert);
}

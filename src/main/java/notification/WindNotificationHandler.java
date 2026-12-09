package notification;

import shared.WeatherAlert;

public class WindNotificationHandler implements NotificationHandler {
    @Override
    public String format(WeatherAlert alert) {
        return "[WIND ALERT] " + alert.message() + " | ID: " + alert.id();
    }
}

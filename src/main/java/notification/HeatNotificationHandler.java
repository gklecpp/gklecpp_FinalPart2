package notification;

import shared.WeatherAlert;

public class HeatNotificationHandler implements NotificationHandler {
    @Override
    public String format(WeatherAlert alert) {
        return "[HEAT ALERT] " + alert.message() + " | ID: " + alert.id();
    }
}

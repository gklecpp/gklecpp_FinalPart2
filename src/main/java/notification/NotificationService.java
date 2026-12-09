package notification;

import shared.WeatherAlert;

public class NotificationService {
    public String handle(WeatherAlert alert) {
        NotificationFactory factory;
        switch (alert.type()) {
            case "HEAT" -> factory = new HeatNotificationFactory();
            case "WIND" -> factory = new WindNotificationFactory();
            default -> throw new IllegalArgumentException("Unknown alert type: " + alert.type());
        }
        return factory.createHandler().format(alert);
    }
}

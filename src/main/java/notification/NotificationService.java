package notification;

import shared.WeatherAlert;

import java.util.Map;

public class NotificationService {

    private final Map<String, NotificationFactory> factories;

    public NotificationService() {
        this(Map.of(
                "HEAT", new HeatNotificationFactory(),
                "WIND", new WindNotificationFactory()
        ));
    }

    public NotificationService(
            Map<String, NotificationFactory> factories) {

        this.factories = Map.copyOf(factories);
    }

    public String handle(WeatherAlert alert) {

        NotificationFactory factory =
                factories.get(alert.type());

        if (factory == null) {
            throw new IllegalArgumentException(
                    "Unknown alert type: " + alert.type());
        }

        return factory.createHandler().format(alert);
    }
}

package notification;

public class HeatNotificationFactory extends NotificationFactory {
    @Override
    public NotificationHandler createHandler() {
        return new HeatNotificationHandler();
    }
}

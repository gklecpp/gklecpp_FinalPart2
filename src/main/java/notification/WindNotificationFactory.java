package notification;

public class WindNotificationFactory extends NotificationFactory {
    @Override
    public NotificationHandler createHandler() {
        return new WindNotificationHandler();
    }
}

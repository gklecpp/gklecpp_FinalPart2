package notification;

/** Factory Method: subclasses choose which notification handler to create. */
public abstract class NotificationFactory {
    public abstract NotificationHandler createHandler();
}

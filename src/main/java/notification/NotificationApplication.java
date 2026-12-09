package notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import shared.BrokerConfig;
import shared.WeatherAlert;
import java.util.concurrent.CountDownLatch;

/** Independent JVM process consuming alerts from RabbitMQ. */
public class NotificationApplication {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        NotificationService service = new NotificationService();
        try (Connection connection = BrokerConfig.factory().newConnection();
             Channel channel = connection.createChannel()) {
            BrokerConfig.declare(channel);
            channel.basicQos(1);
            System.out.println("Notification service waiting for weather alerts...");
            channel.basicConsume(BrokerConfig.QUEUE, false, (tag, delivery) -> {
                long deliveryTag = delivery.getEnvelope().getDeliveryTag();
                try {
                    WeatherAlert alert = mapper.readValue(delivery.getBody(), WeatherAlert.class);
                    System.out.println(service.handle(alert));
                    channel.basicAck(deliveryTag, false);
                } catch (Exception ex) {
                    System.err.println("Invalid alert: " + ex.getMessage());
                    channel.basicNack(deliveryTag, false, false);
                }
            }, tag -> System.out.println("Consumer cancelled: " + tag));
            new CountDownLatch(1).await();
        }
    }
}

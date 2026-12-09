package weather.observer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.MessageProperties;
import shared.BrokerConfig;
import shared.WeatherAlert;

public class RabbitAlertPublisher implements AlertObserver {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void onAlert(WeatherAlert alert) throws Exception {
        try (Connection connection = BrokerConfig.factory().newConnection();
             Channel channel = connection.createChannel()) {
            BrokerConfig.declare(channel);
            channel.confirmSelect();
            channel.basicPublish("", BrokerConfig.QUEUE,
                    MessageProperties.PERSISTENT_TEXT_PLAIN, mapper.writeValueAsBytes(alert));
            channel.waitForConfirmsOrDie(5000);
        }
    }
}

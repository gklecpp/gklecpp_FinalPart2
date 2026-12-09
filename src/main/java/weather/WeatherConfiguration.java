package weather;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import weather.observer.AlertSubject;
import weather.observer.RabbitAlertPublisher;
import weather.provider.CachingWeatherProxy;
import weather.provider.OpenMeteoAdapter;
import weather.provider.WeatherProvider;
import weather.service.WeatherFacade;
import weather.strategy.HeatAlertStrategy;
import weather.strategy.WindAlertStrategy;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

@Configuration
public class WeatherConfiguration {

    @Bean
    public WeatherProvider weatherProvider() {

        return new CachingWeatherProxy(
                new OpenMeteoAdapter(),
                Clock.systemUTC(),
                Duration.ofMinutes(1)
        );
    }

    @Bean
    public AlertSubject alertSubject() {

        AlertSubject subject = new AlertSubject();

        subject.subscribe(new RabbitAlertPublisher());

        subject.subscribe(alert ->
                System.out.println(
                        "Published alert: " + alert.id()));

        return subject;
    }

    @Bean
    public WeatherFacade weatherFacade(
            WeatherProvider provider,
            AlertSubject subject) {

        return new WeatherFacade(
                provider,
                List.of(
                        new HeatAlertStrategy(),
                        new WindAlertStrategy()
                ),
                subject
        );
    }
}

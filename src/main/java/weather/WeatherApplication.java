package weather;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import weather.observer.AlertSubject;
import weather.observer.RabbitAlertPublisher;
import weather.provider.CachingWeatherProxy;
import weather.provider.OpenMeteoAdapter;
import weather.service.WeatherFacade;
import weather.strategy.HeatAlertStrategy;
import weather.strategy.WindAlertStrategy;
import java.time.Clock;
import java.time.Duration;
import java.util.List;

@SpringBootApplication
public class WeatherApplication {
    public static void main(String[] args) {
        SpringApplication.run(WeatherApplication.class, args);
    }

    @Bean
    WeatherFacade weatherFacade() {
        AlertSubject subject = new AlertSubject();
        subject.subscribe(new RabbitAlertPublisher());
        subject.subscribe(alert -> System.out.println("Published alert: " + alert.id()));
        return new WeatherFacade(
                new CachingWeatherProxy(new OpenMeteoAdapter(), Clock.systemUTC(), Duration.ofMinutes(1)),
                List.of(new HeatAlertStrategy(), new WindAlertStrategy()), subject);
    }
}

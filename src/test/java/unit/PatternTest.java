package unit;

import notification.HeatNotificationFactory;
import notification.WindNotificationFactory;
import org.junit.jupiter.api.Test;
import shared.WeatherAlert;
import shared.WeatherReading;
import weather.observer.AlertSubject;
import weather.provider.CachingWeatherProxy;
import weather.provider.OpenMeteoAdapter;
import weather.service.WeatherFacade;
import weather.strategy.HeatAlertStrategy;
import weather.strategy.WindAlertStrategy;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class PatternTest {
    private final WeatherReading severe = new WeatherReading(34, -118, 40, 65);

    @Test
    void adapter() throws Exception {
        var reading = new OpenMeteoAdapter().parse(
                "{\"current\":{\"temperature_2m\":40,\"wind_speed_10m\":65}}", 34, -118);
        assertEquals(severe, reading);
    }

    @Test
    void proxy() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        var proxy = new CachingWeatherProxy((lat, lon) -> {
            calls.incrementAndGet();
            return severe;
        }, Clock.systemUTC(), Duration.ofMinutes(1));
        assertEquals(severe, proxy.getWeather(34, -118));
        assertEquals(severe, proxy.getWeather(34, -118));
        assertEquals(1, calls.get());
    }

    @Test
    void strategy() {
        assertEquals("HEAT", new HeatAlertStrategy().evaluate(severe).orElseThrow().type());
        assertEquals("WIND", new WindAlertStrategy().evaluate(severe).orElseThrow().type());
        assertTrue(new HeatAlertStrategy().evaluate(new WeatherReading(34, -118, 20, 10)).isEmpty());
    }

    @Test
    void builder() {
        var alert = new WeatherAlert.Builder().type("HEAT").message("Hot")
                .location(34, -118).build();
        assertEquals("HEAT", alert.type());
        assertEquals("Hot", alert.message());
        assertEquals(34.0, alert.latitude());
        assertNotNull(alert.id());
    }

    @Test
    void observer() throws Exception {
        var subject = new AlertSubject();
        var first = new ArrayList<WeatherAlert>();
        var second = new ArrayList<WeatherAlert>();
        subject.subscribe(first::add);
        subject.subscribe(second::add);
        var alert = new HeatAlertStrategy().evaluate(severe).orElseThrow();
        subject.publish(alert);
        assertEquals(List.of(alert), first);
        assertEquals(first, second);
    }

    @Test
    void factoryMethod() {
        var heat = new HeatAlertStrategy().evaluate(severe).orElseThrow();
        var wind = new WindAlertStrategy().evaluate(severe).orElseThrow();
        assertTrue(new HeatNotificationFactory().createHandler().format(heat).startsWith("[HEAT ALERT]"));
        assertTrue(new WindNotificationFactory().createHandler().format(wind).startsWith("[WIND ALERT]"));
    }

    @Test
    void facade() throws Exception {
        var subject = new AlertSubject();
        var published = new ArrayList<WeatherAlert>();
        subject.subscribe(published::add);
        var facade = new WeatherFacade((lat, lon) -> severe,
                List.of(new HeatAlertStrategy(), new WindAlertStrategy()), subject);
        var result = facade.check(34, -118);
        assertEquals(severe, result.reading());
        assertEquals(2, result.alerts().size());
        assertEquals(result.alerts(), published);
    }
}

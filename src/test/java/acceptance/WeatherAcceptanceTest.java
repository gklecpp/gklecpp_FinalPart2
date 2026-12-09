package acceptance;

import notification.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import shared.WeatherReading;
import weather.api.WeatherController;
import weather.observer.AlertSubject;
import weather.provider.WeatherProvider;
import weather.service.WeatherFacade;
import weather.strategy.HeatAlertStrategy;
import weather.strategy.WindAlertStrategy;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** In-process acceptance scenarios with a deterministic provider and observer transport. */
class WeatherAcceptanceTest {
    private final List<String> notifications = new ArrayList<>();

    private MockMvc app(WeatherProvider provider) {
        var subject = new AlertSubject();
        var notification = new NotificationService();
        subject.subscribe(alert -> notifications.add(notification.handle(alert)));
        var facade = new WeatherFacade(provider,
                List.of(new HeatAlertStrategy(), new WindAlertStrategy()), subject);
        return MockMvcBuilders.standaloneSetup(new WeatherController(facade)).build();
    }

    @Test
    void severeWeatherProducesNotifications() throws Exception {
        app((lat, lon) -> new WeatherReading(lat, lon, 40, 65))
                .perform(post("/api/weather/check").param("lat", "34").param("lon", "-118"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alerts.length()").value(2));
        assertEquals(2, notifications.size());
        assertTrue(notifications.get(0).startsWith("[HEAT ALERT]"));
        assertTrue(notifications.get(1).startsWith("[WIND ALERT]"));
    }

    @Test
    void normalWeatherProducesNoAlerts() throws Exception {
        app((lat, lon) -> new WeatherReading(lat, lon, 20, 10))
                .perform(post("/api/weather/check").param("lat", "34").param("lon", "-118"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alerts.length()").value(0));
        assertTrue(notifications.isEmpty());
    }

    @Test
    void invalidCoordinatesRejected() throws Exception {
        app((lat, lon) -> { throw new AssertionError("Provider must not be called"); })
                .perform(post("/api/weather/check").param("lat", "100").param("lon", "-118"))
                .andExpect(status().isBadRequest());
        assertTrue(notifications.isEmpty());
    }
}

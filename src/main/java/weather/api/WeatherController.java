package weather.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import weather.service.WeatherFacade;
import weather.service.WeatherResult;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {
    private final WeatherFacade facade;

    public WeatherController(WeatherFacade facade) {
        this.facade = facade;
    }

    @PostMapping("/check")
    public WeatherResult check(@RequestParam("lat") double latitude,
                               @RequestParam("lon") double longitude) {
        try {
            return facade.check(latitude, longitude);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Weather or broker unavailable", ex);
        }
    }

    @PostMapping("/demo")
    public WeatherResult demo() {
        try {
            return facade.demo();
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Broker unavailable", ex);
        }
    }

    @GetMapping("/health")
    public String health() {
        return "Weather service running";
    }
}

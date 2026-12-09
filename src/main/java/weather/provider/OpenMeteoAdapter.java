package weather.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import shared.WeatherReading;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Adapter: translates Open-Meteo JSON into our internal weather model. */
public class OpenMeteoAdapter implements WeatherProvider {
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public WeatherReading getWeather(double latitude, double longitude) throws Exception {
        URI uri = URI.create("https://api.open-meteo.com/v1/forecast?latitude="
                + latitude + "&longitude=" + longitude
                + "&current=temperature_2m,wind_speed_10m&temperature_unit=celsius&wind_speed_unit=kmh");
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(15)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Open-Meteo returned HTTP " + response.statusCode());
        }
        return parse(response.body(), latitude, longitude);
    }

    public WeatherReading parse(String json, double latitude, double longitude) throws Exception {
        JsonNode current = mapper.readTree(json).path("current");
        JsonNode temperature = current.path("temperature_2m");
        JsonNode wind = current.path("wind_speed_10m");
        if (!temperature.isNumber() || !wind.isNumber()) {
            throw new IllegalStateException("Missing weather values");
        }
        return new WeatherReading(latitude, longitude, temperature.asDouble(), wind.asDouble());
    }
}

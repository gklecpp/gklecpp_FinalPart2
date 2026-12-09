package shared;

import java.util.Objects;
import java.util.UUID;

/** Builder: constructs a complete alert from several attributes. */
public record WeatherAlert(String id, String type, String message,
                           double latitude, double longitude) {
    public WeatherAlert {
        Objects.requireNonNull(id);
        Objects.requireNonNull(type);
        Objects.requireNonNull(message);
    }

    public static class Builder {
        private String type;
        private String message;
        private double latitude;
        private double longitude;

        public Builder type(String value) {
            type = value;
            return this;
        }

        public Builder message(String value) {
            message = value;
            return this;
        }

        public Builder location(double lat, double lon) {
            latitude = lat;
            longitude = lon;
            return this;
        }

        public WeatherAlert build() {
            return new WeatherAlert(UUID.randomUUID().toString(), type,
                    message, latitude, longitude);
        }
    }
}

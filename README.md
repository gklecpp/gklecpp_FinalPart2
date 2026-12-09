# CS 5800 Final Project – Part 2
## Distributed Weather Alert System (initial implementation)

The weather service retrieves current conditions from Open-Meteo, evaluates heat and wind rules and publishes alerts to RabbitMQ. An independently running notification service consumes JSON alerts and prints them. This is an educational demonstration, not an official weather warning service.

### Setup
1. Install Java 21, Maven (or use IntelliJ's bundled Maven), and Docker Desktop. Open this folder in IntelliJ and load Maven.
2. Start Docker Desktop. From the project terminal run `docker compose up -d --wait`.
3. Run `notification.NotificationApplication` in IntelliJ. Leave it running.
4. Run `weather.WeatherApplication` separately in IntelliJ. Leave both JVMs running.
5. In the terminal run the following requests (or use requests.http with an HTTP client):

```bash
curl http://localhost:8080/api/weather/health
curl -X POST 'http://localhost:8080/api/weather/check?lat=34.05&lon=-118.25'
curl -X POST 'http://localhost:8080/api/weather/demo'
curl -X POST 'http://localhost:8080/api/weather/check?lat=100&lon=-118.25'
```

The live check calls Open-Meteo on a cache miss. It may produce zero alerts. The demo uses explicitly simulated weather (40 C, 65 km/h) and should produce two real broker messages and two console notifications. Inspect RabbitMQ at http://localhost:15672 (guest / guest, local development only). Stop both applications before `docker compose down`.

CLI alternative: in separate terminals run `mvn compile exec:java -Dexec.mainClass=notification.NotificationApplication` and `mvn compile exec:java -Dexec.mainClass=weather.WeatherApplication`.

### Patterns
- Adapter: OpenMeteoAdapter translates external JSON.
- Proxy: CachingWeatherProxy caches readings for one minute.
- Strategy: HeatAlertStrategy and WindAlertStrategy evaluate independent rules.
- Builder: WeatherAlert.Builder creates alerts.
- Observer: AlertSubject dispatches to RabbitAlertPublisher and a logging subscriber.
- Facade: WeatherFacade coordinates weather retrieval, rules and publishing.
- Factory Method: NotificationFactory subclasses create notification handlers.

### Service boundaries
Weather service owns API retrieval, cache, rule evaluation and message publishing. RabbitMQ buffers durable messages on weather.alerts. Notification service owns message consumption and notification formatting, with manual acknowledgement. No shared database. Messages may be duplicated on retry; no deduplication or official alert integration is implemented. The thresholds (35 C and 50 km/h) are illustrative. The public API requires internet access. The REST API and broker are bound to localhost for demonstration.

### Tests
Run `mvn test` or run all tests in IntelliJ. Seven pattern tests and three in-process acceptance tests use deterministic inputs and an in-memory observer instead of the broker; the manual requests above verify the real public API and broker integration separately. Record actual results after running them.

### Initial baseline
Commit this version before refactoring. A planned improvement is to extract the duplicate rule evaluation and publishing loop in WeatherFacade.check and demo. Final diagrams, refactoring summary and test evidence will be added after verification.

# CS 5800 Final Project – Part 2
## Distributed Weather Alert System

**Author:** Grace Le

### Project Context

The Distributed Weather Alert System retrieves weather information from an external API, evaluates weather conditions, and generates alerts for high temperatures and strong winds. The application uses two independent Java services that communicate through RabbitMQ.

### Requirements and Use Cases

- Retrieve real weather data from Open-Meteo.
- Provide a REST API for weather requests.
- Detect high temperatures and strong winds.
- Publish weather alerts through RabbitMQ.
- Receive and display weather notifications.
- Cache weather responses to reduce unnecessary API calls.
- Validate geographic coordinates.
- Support simulated weather conditions for testing.

The application is designed to be maintainable, extensible, and loosely coupled.

### Distributed Architecture

The application consists of the following components:

- **Weather Service:** Handles REST requests, retrieves weather data, evaluates conditions, and publishes alerts.
- **Open-Meteo API:** Provides external weather information.
- **RabbitMQ:** Handles asynchronous message delivery between services.
- **Notification Service:** Receives alerts and creates formatted notifications.

The Weather Service manages weather readings, cached data, and alert generation. RabbitMQ manages queued messages, while the Notification Service handles notification processing.

A distributed architecture was selected to separate weather processing from notification delivery and allow the services to operate independently.

The UML and architecture diagrams are located in `docs/uml`.

### Design Patterns

| Pattern | Implementation | Purpose |
|---|---|---|
| Adapter | OpenMeteoAdapter | Converts external API responses into internal weather objects. |
| Proxy | CachingWeatherProxy | Reduces repeated external API requests through caching. |
| Strategy | AlertStrategy | Supports different weather alert conditions. |
| Builder | WeatherAlert.Builder | Simplifies weather alert construction. |
| Observer | AlertSubject, AlertObserver | Notifies registered observers when alerts are generated. |
| Factory Method | NotificationFactory | Creates appropriate notification handlers. |
| Facade | WeatherFacade | Simplifies weather retrieval, evaluation, and publishing. |

### Refactoring

Three major refactoring changes were implemented.

1. **WeatherFacade:** Extracted weather processing into smaller reusable methods to improve readability and reduce duplication.
2. **NotificationService:** Replaced conditional factory selection with a configurable factory registry to improve extensibility and follow the Open/Closed Principle.
3. **WeatherApplication:** Moved component configuration into WeatherConfiguration to separate application startup from dependency configuration.

All seven design patterns were preserved during refactoring.

### Application and Message Flow

The client sends a REST request to the Weather Service. The service retrieves weather information through the caching proxy and Open-Meteo adapter.

Alert strategies evaluate the weather conditions. Matching alerts are constructed using the Builder pattern and published through registered observers.

RabbitMQ delivers the messages asynchronously to the Notification Service. The appropriate notification handler is created using Factory Method, and the formatted notification is displayed.

### Testing

| Test Type | Passed | Failed |
|---|---:|---:|
| Unit Tests | 7 | 0 |
| Acceptance Tests | 3 | 0 |
| Total | 10 | 0 |

All ten tests passed after each refactoring change.

Live integration testing also verified successful REST requests, external API communication, RabbitMQ message publishing, and notification delivery between the two services.

### Setup Instructions

Requirements:

- Java 21
- IntelliJ IDEA
- Maven
- Docker Desktop
- Internet connection for Open-Meteo

Start Rabbit
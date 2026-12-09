# AI-Assisted Development

**Project:** Distributed Weather Alert System  
**Course:** CS 5800 – Advanced Software Engineering  
**Author:** Grace Le  
**AI Tool:** ChatGPT

## 1. Distributed System Design

**Summarized AI instructions:**

Design a distributed weather alert application using two independent Java services, a REST API, an open public API, RabbitMQ, and seven software design patterns.

**Purpose:**

Establish service boundaries, component responsibilities, and communication methods.

**Outcome:**

A distributed architecture was selected that separates weather processing from notification delivery using asynchronous messaging.

## 2. Initial Implementation

**Summarized AI instructions:**

Generate a Java application using Spring Boot, Maven, Open-Meteo, and RabbitMQ. Incorporate Adapter, Proxy, Strategy, Builder, Observer, Factory Method, and Facade.

**Outcome:**

The initial implementation was imported into IntelliJ. Docker and RabbitMQ were configured, and both Java services were successfully executed.

## 3. Refactoring

**Summarized AI instructions:**

Identify opportunities to improve code organization, maintainability, and extensibility while preserving the existing functionality and design patterns.

**Outcome:**

Three refactoring improvements were implemented:

- Extracted reusable methods in WeatherFacade.
- Introduced a configurable factory registry in NotificationService.
- Separated Spring Boot startup from component configuration.

The initial implementation was preserved in GitHub to document the before-and-after changes.

## 4. Testing and Integration

**Summarized AI instructions:**

Provide unit tests, acceptance tests, and live integration scenarios to verify weather retrieval, alert generation, REST communication, and RabbitMQ message delivery.

**Outcome:**

Seven unit tests and three acceptance tests passed after each refactoring change.

Live integration testing confirmed successful communication between the Weather Service and Notification Service. Matching alert IDs were observed in both service consoles.

## 5. UML and Architecture Documentation

**Summarized AI instructions:**

Create UML diagrams representing class relationships, user interactions, distributed service boundaries, and asynchronous message flow.

**Outcome:**

Class, use case, sequence, and architecture diagrams were created to document the system design.

## 6. Developer Responsibilities

AI was used as a resource for implementation, design recommendations, and troubleshooting. I was responsible for integrating the code, configuring the development environment, implementing refactoring changes, running the services, verifying message delivery, executing tests, and managing the GitHub repository.

The application was validated through actual execution and testing rather than relying solely on AI-generated results.
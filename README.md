# booking-hub

## Business domain
Manages meeting room bookings.

## Tech stack
Java 25 LTS, Spring Boot 4.2.1

## Running locally
Java 25 and Docker Desktop are required to start the app. To start the app, run the class BookingHubApplication as Spring Boot App (or Java Application if you don't work with Spring Tools). You need Docker to run the tests. Before running the tests, run mvn verify on the app. Both Docker and mvn verify use Testcontainers.
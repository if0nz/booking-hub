# booking-hub

## Business domain
Manages meeting room bookings.

## Tech stack
Java 25 LTS, Spring Boot 4.2.1

## Running locally
- Java 25 and Docker Desktop are required to start the app.
- To start the app, run the class `BookingHubApplication` as Spring Boot App (or Java Application if Spring Tools is not installed).
- Use Maven with goal `verify` to run the tests. You can do it in your IDE, with `mvnw.cmd verify` on Windows, with `./mvnw verify` on Linux and macOS. `mvnw.cmd` and `mvnw` are included in the project.
- Tests use Testcontainers, which requires Docker.
- The app starts its own PostgreSQL container through Docker Compose.
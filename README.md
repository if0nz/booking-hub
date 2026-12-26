# Booking Hub
The application manages meeting room bookings.
![CI](https://github.com/if0nz/booking-hub/actions/workflows/ci.yml/badge.svg)

## Features
- Create a new room
- Book a room in a time slot
- Cancel an existing booking, freeing the time slot from the booked room

## Tech stack
Java 25, Spring Boot 4.2.1, PostgreSQL 18, Flyway, Testcontainers, Docker

## Getting started
- You can start the app entirely through Docker by running the command `docker compose --profile app up --build` in your shell. Docker Desktop is required to start the app this way.
- Alternatively, run it locally (requires Java 25 and Docker Desktop): start `BookingHubApplication` from your IDE with the `dev` profile, or run `mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev` (`./mvnw` on Linux and macOS).
- The app starts its own PostgreSQL container through Docker Compose.

## API
| Method | Path | Purpose | Error codes |
| --------|-------|----------|--------------|
| GET | /api/rooms | Retrieves all rooms, sorted by name | No error codes |
| POST | /api/rooms | Creates a new room | 400 (bad request: both fields are mandatory and capacity must be positive), 409 (a room with the same name already exists) |
| POST | /api/bookings | Books a room in a given time slot | 400 (missing fields, or end not after start), 404 (room not found), 409 (time slot already booked) |
| POST | /api/bookings/{id}/cancel | Cancels a booking | 404 (booking not found), 409 (booking is already cancelled) |

Endpoints can be tested locally with [Swagger UI](http://localhost:8080/swagger-ui/index.html)

## Design decisions
- **Overlaps are rejected by the database.** An application-level check alone lets two concurrent requests both pass; a PostgreSQL exclusion constraint makes this impossible.
- **Time slots include the start time and exclude the end time.** A booking from 10:00 to 11:00 can be followed by one starting at exactly 11:00.
- **Errors use the `ProblemDetail` format (RFC 9457).** Clients can handle every error in the same way.
- **Flyway owns the schema.** Changes are versioned and repeatable; `ddl-auto=validate` stops the application if the entities do not match.
- **Tests run on real PostgreSQL through Testcontainers.** An in-memory database would not verify PostgreSQL features such as the exclusion constraint.

## Tests
- The project includes integration tests, controller tests, service tests and repository tests.
- Use Maven with goal `verify` to run the tests. You can do it in your IDE, with `mvnw.cmd verify` on Windows, with `./mvnw verify` on Linux and macOS. `mvnw.cmd` and `mvnw` are included in the project.
- Tests use Testcontainers, which requires Docker.

## Known limitations
- You can cancel a booking when it's over (no check on end time)
- Two concurrent booking cancellations may both return `200`
- Authentication is not implemented yet

## License
[MIT License](https://github.com/if0nz/booking-hub/blob/main/LICENSE)
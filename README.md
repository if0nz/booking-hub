# Booking Hub
The appalication manages meeting room bookings.
![CI](https://github.com/if0nz/booking-hub/actions/workflows/ci.yml/badge.svg)

## Features
- Create a new room
- Book a room in a time slot
- Cancel an existing booking, freeing the time slot from the booked room

## Tech stack
Java 25, Spring Boot 4.2.1, PostgreSQL 18, Flyway, Testcontainers, Docker

## Getting started
- Java 25 and Docker Desktop are required to start the app.
- You can start the app entirely through Docker with prompting the command `docker compose --profile app up --build` in your shell
- You can also start the app as Spring Boot App (or Java Application if Spring Tools is not installed) by running the class `BookingHubApplication` with `dev` profile.
- The app starts its own PostgreSQL container through Docker Compose.

## API
| Method | Path | Purpose | Error codes | SwaggerUI path |
| -------------------------------------------------------------|
| GET | /api/rooms | Retrieves all rooms, sorted by name | No error codes | http://localhost:8080/swagger-ui/index.html#/room-controller/listRooms |
| POST | /api/rooms | Creates a new room | 404 (room not found), 409 (a room with the same name already exists) | http://localhost:8080/swagger-ui/index.html#/room-controller/createRoom |
| POST | /api/bookings	| Books a room in a given time slot | 404 (room not found), 409 (the room is already booken within the time slot) | http://localhost:8080/swagger-ui/index.html#/booking-controller/createBooking |
| POST | /api/bookings/{id}/cancel | Cancels a booking | 404 (booking not found), 409 (booking is already cancelled) | http://localhost:8080/swagger-ui/index.html#/booking-controller/cancelBooking |

## Design decisions
- Booking's potential overlap check is implemented in the database to prevent overbooking due to concurrent creations
- Time slots intervals include the start time and exlucdes the end time
- Errors are returnd in the `ProblemDetail` format

## Tests
- The project includes integration tests, controller tests, service tests and repository tests.
- Use Maven with goal `verify` to run the tests. You can do it in your IDE, with `mvnw.cmd verify` on Windows, with `./mvnw verify` on Linux and macOS. `mvnw.cmd` and `mvnw` are included in the project.
- Tests use Testcontainers, which requires Docker.

## Known limitations
- You can cancel a booking when it's over (no check on end time)
- Two concurrent booking cancellations may both return `200`
- Authenticaion is not implemented yet

## License
MIT License
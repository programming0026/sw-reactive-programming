# spring-webflux-academy-functional

Same students/courses API as `spring-webflux-academy`, written with the **functional** WebFlux model (`RouterFunction` + handlers) on R2DBC and MySQL.

## Stack

Java 21, Spring Boot 4.2.0, Spring WebFlux, Project Reactor, Spring Data R2DBC (`io.asyncer:r2dbc-mysql`), Bean Validation (Jakarta), springdoc-openapi 3.2.1, Actuator, Lombok

## Prerequisites

- JDK 21 and Apache Maven 3.9+ (to build locally)
- Docker (optional, to run it as a container)
- MySQL with the `reactive_programming` schema (see [`scripts-mysql`](../scripts-mysql/reactive_programming.sql))

## Configuration

`src/main/resources/application.properties`:

| Property | Default |
|----------|---------|
| `server.port` | `8082` |
| `spring.r2dbc.url` | `${R2DBC_URL}`, default `r2dbc:mysql://localhost:3306/reactive_programming` |
| `spring.r2dbc.username` | `${R2DBC_USERNAME}`, default `root` |
| `spring.r2dbc.password` | `${R2DBC_PASSWORD}`, **no default (required)** |
| `spring.r2dbc.pool.*` | initial 5, max 20 connections |

The connection is read from the `R2DBC_URL`, `R2DBC_USERNAME` and `R2DBC_PASSWORD` environment variables; the URL and the user fall back to the defaults above, but **the password has no default**: set `R2DBC_PASSWORD` before starting the service (e.g. `export R2DBC_PASSWORD=<password>`, or `$env:R2DBC_PASSWORD="<password>"` in PowerShell). Without it the service starts but every database call fails with `Failed to obtain R2DBC Connection`. Any other property can also be overridden with an environment variable (e.g. `SERVER_PORT`).

## Endpoints

Base path: `/api/v2`

| Method | Path | Description |
|--------|------|-------------|
| GET | `/students` | List all the students |
| GET | `/students/{id}` | Get a student by id (404 if missing) |
| POST | `/students/save` | Create a student (validated, 201 + `Location`) |
| PUT | `/students/update` | Update a student (validated) |
| DELETE | `/students/delete/{id}` | Delete a student (204, or 404 if missing) |
| GET | `/courses` | List all the courses |
| GET | `/courses/{id}` | Get a course by id |
| POST | `/courses/save` | Create a course (validated) |
| PUT | `/courses/update` | Update a course (validated) |
| DELETE | `/courses/delete/{id}` | Delete a course |

Routes are declared in `RouterConfig`; the request handling lives in `StudentHandler` and `CourseHandler`.

* Swagger UI: <http://localhost:8082/swagger-ui.html>
* OpenAPI JSON: <http://localhost:8082/v3/api-docs>
* Actuator: <http://localhost:8082/actuator>

## Health check

Spring Boot Actuator exposes `health` and `info` (see `management.*` in `application.properties`):

* <http://localhost:8082/actuator/health>
* Probes: `/actuator/health/liveness` and `/actuator/health/readiness`

The `docker-compose.yml` healthcheck of this service calls `/actuator/health` with `curl` (installed in the image).

## Environment variables

All the variables this service reads are listed in [`.env.sample`](.env.sample). Copy it to `.env` and adjust the values:

```shell
cp .env.sample .env
```

`.env` is read by Spring Boot when the service starts from this folder, and can be passed to Docker with `--env-file .env`. It is ignored by git and by the Docker build context.

## Build and run

```shell
cd spring-webflux-academy-functional
mvn clean package
java -jar target/spring-webflux-academy-functional-*.jar
```

Or during development: `mvn spring-boot:run`. The service listens on <http://localhost:8082>.

## Run with Docker

```shell
docker build -t spring-webflux-academy-functional .
docker run --rm -p 8082:8082 \
  -e R2DBC_URL=r2dbc:mysql://host.docker.internal:3306/reactive_programming \
  -e R2DBC_USERNAME=root \
  -e R2DBC_PASSWORD=<password> \
  spring-webflux-academy-functional
```

`host.docker.internal` lets the container reach the MySQL running on the host (Docker Desktop). If MySQL runs in another container, put both on the same Docker network and use its container name instead.

## Tests

```shell
mvn test
```

Unit tests need no database or running service: they use Mockito, `StepVerifier` and `WebTestClient`.

## Package layout (`com.juniverse`)

config (routes, CORS), handler (request handlers), service, repository (R2DBC), model, util (request validation), exception (global error handler).

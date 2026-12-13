# spring-webflux-client-academy

Reactive HTTP **client** for the two academy services. On start-up it creates, reads, updates and deletes a course (through `WebClient`, v1 service) and a student (through a declarative reactive Feign client, v2 service).

## Stack

Java 21, Spring Boot 4.2.0, Spring WebFlux, Project Reactor, `WebClient`, reactive Feign (`feign-reactor` 5.0.0 + Spring Cloud 2026.0.0), Lombok

## Prerequisites

- JDK 21 and Apache Maven 3.9+ (to build locally)
- Docker (optional, to run it as a container)

## Configuration

| Property | Default | Meaning |
|----------|---------|---------|
| `academy.service.url` | `http://localhost:8081/api` | Base URL of `spring-webflux-academy` (used by `WebClient`) |
| `academy.service.url.v2` | `http://localhost:8082/api/v2` | Base URL of `spring-webflux-academy-functional` (used by the reactive Feign clients) |

## Clients

* `WebClientCourseClient`: hand-written `WebClient` calls (courses, annotated API).
* `FeignStudentClient`: a declarative reactive Feign interface annotated with `@ReactiveFeignClient` (library [`feign-reactor`](https://github.com/PlaytikaOSS/feign-reactive) 5.0.0 with Spring Cloud 2026.0.0). It is enabled with `@EnableReactiveFeignClients` and returns `Mono`/`Flux`.

The demo runs once at start-up, so **both academy services must be running first**.

## Health check

Spring Boot Actuator exposes `health` and `info` (see `management.*` in `application.properties`):

* <http://localhost:8083/actuator/health>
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
cd spring-webflux-client-academy
mvn clean package
java -jar target/spring-webflux-client-academy-*.jar
```

Or during development: `mvn spring-boot:run`. The service listens on <http://localhost:8083>.

## Run with Docker

```shell
docker build -t spring-webflux-client-academy .
docker run --rm -p 8083:8083 \
  -e ACADEMY_SERVICE_URL=http://host.docker.internal:8081/api \
  -e ACADEMY_SERVICE_URL_V2=http://host.docker.internal:8082/api/v2 \
  spring-webflux-client-academy
```

`host.docker.internal` lets the container reach the MySQL running on the host (Docker Desktop). If MySQL runs in another container, put both on the same Docker network and use its container name instead.

## Tests

```shell
mvn test
```

Unit tests need no database or running service: they use Mockito, `StepVerifier` and `WebTestClient`.

## Package layout (`com.juniverse`)

client/api (the `WebClientCourseClient` and `FeignStudentClient` HTTP clients), client/config (`WebClientConfig`), client/demo (demo flows), client/dto.

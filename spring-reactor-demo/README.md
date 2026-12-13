# spring-reactor-demo

Hands-on catalogue of **Project Reactor** operators. On start-up it runs each operator against sample data and prints the result to the log. It exposes no business endpoints and does not need a database.

## Stack

Java 21, Spring Boot 4.2.0, Spring WebFlux, Project Reactor, Lombok

## Prerequisites

- JDK 21 and Apache Maven 3.9+ (to build locally)
- Docker (optional, to run it as a container)

## Configuration

Only `server.port=8080` is set in `src/main/resources/application.properties`.

## What it demonstrates

All the demos live in `SpringReactorDemoApplication` and run in order from its `CommandLineRunner`. Each one logs a `==name==` header followed by its output.

| Category | Operators |
|----------|-----------|
| Creation | `just`, `fromIterable`, `range`, `justOrEmpty`, `defer`, `interval` |
| Transformation | `map`, `flatMap`, `concatMap`, `buffer`, `groupBy`, `scan`, `sort`, `startWith` |
| Filtering | `filter`, `take`, `takeLast`, `takeWhile`, `skip`, `distinct` |
| Combining | `zipWith`, `Mono.zip`, `merge`, `concat`, `then` |
| Aggregation | `count`, `reduce`, `collectList`, `collectMap`, `any`, `all` |
| Defaults and fallbacks | `defaultIfEmpty`, `switchIfEmpty`, `timeout` |
| Errors | `onErrorReturn`, `onErrorResume`, `onErrorMap`, `doOnError`, `retry`, `retryWhen` |
| Side effects | `doOnNext`, `doFinally` |
| Threads and time | `subscribeOn`, `publishOn`, `delayElements`, `cache` |

> The last demo (`delayElements`) blocks the start-up thread for 20 seconds on purpose to let the delayed output print. The time and thread demos (`timeout`, `interval`, `subscribeOn`/`publishOn`, `retryWhen`) block until they finish so their output stays in order.

## Health check

Spring Boot Actuator exposes `health` and `info` (see `management.*` in `application.properties`):

* <http://localhost:8080/actuator/health>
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
cd spring-reactor-demo
mvn clean package
java -jar target/spring-reactor-demo-*.jar
```

Or during development: `mvn spring-boot:run`. The service listens on <http://localhost:8080>.

## Run with Docker

```shell
docker build -t spring-reactor-demo .
docker run --rm -p 8080:8080 \
  spring-reactor-demo
```

The image is a multi-stage build: Maven compiles the jar and a slim Java 21 JRE runs it as a non-root user.

## Tests

```shell
mvn test
```

Unit tests need no database or running service: they use Mockito, `StepVerifier` and `WebTestClient`.

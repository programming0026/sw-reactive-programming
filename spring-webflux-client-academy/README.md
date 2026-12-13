# spring-webflux-client-academy

**Cliente** HTTP reactivo de los dos servicios academy. Al arrancar crea, lee, actualiza y elimina un curso (con `WebClient`, servicio v1) y un estudiante (con un cliente Feign reactivo declarativo, servicio v2).

## Tecnologías

Java 21, Spring Boot 4.2.0, Spring WebFlux, Project Reactor, `WebClient`, Feign reactivo (`feign-reactor` 5.0.0 + Spring Cloud 2026.0.0), Lombok

## Requisitos

- JDK 21 y Apache Maven 3.9+ (para compilar en local)
- Docker (opcional, para ejecutarlo como contenedor)

## Configuración

| Propiedad | Valor por defecto | Significado |
|-----------|-------------------|-------------|
| `academy.service.url` | `http://localhost:8081/api` | URL base de `spring-webflux-academy` (la usa `WebClient`) |
| `academy.service.url.v2` | `http://localhost:8082/api/v2` | URL base de `spring-webflux-academy-functional` (la usan los clientes Feign reactivos) |

## Clientes

* `WebClientCourseClient`: llamadas escritas a mano con `WebClient` (cursos, API anotada).
* `FeignStudentClient`: una interfaz Feign reactiva declarativa anotada con `@ReactiveFeignClient` (librería [`feign-reactor`](https://github.com/PlaytikaOSS/feign-reactive) 5.0.0 con Spring Cloud 2026.0.0). Se activa con `@EnableReactiveFeignClients` y devuelve `Mono`/`Flux`.

El demo se ejecuta una sola vez al arrancar, así que **los dos servicios academy deben estar en ejecución antes**.

## Health check

Spring Boot Actuator expone `health` e `info` (véase `management.*` en `application.properties`):

* <http://localhost:8083/actuator/health>
* Probes: `/actuator/health/liveness` y `/actuator/health/readiness`

El healthcheck de este servicio en el `docker-compose.yml` llama a `/actuator/health` con `curl` (instalado en la imagen).

## Variables de entorno

Todas las variables que lee este servicio están en [`.env.sample`](.env.sample). Cópialo a `.env` y ajusta los valores:

```shell
cp .env.sample .env
```

Spring Boot lee el `.env` cuando el servicio se inicia desde esta carpeta, y también se puede pasar a Docker con `--env-file .env`. Git lo ignora, igual que el contexto de construcción de Docker.

## Compilar y ejecutar

```shell
cd spring-webflux-client-academy
mvn clean package
java -jar target/spring-webflux-client-academy-*.jar
```

O durante el desarrollo: `mvn spring-boot:run`. El servicio escucha en <http://localhost:8083>.

## Ejecutar con Docker

```shell
docker build -t spring-webflux-client-academy .
docker run --rm -p 8083:8083 \
  -e ACADEMY_SERVICE_URL=http://host.docker.internal:8081/api \
  -e ACADEMY_SERVICE_URL_V2=http://host.docker.internal:8082/api/v2 \
  spring-webflux-client-academy
```

`host.docker.internal` permite que el contenedor llegue a los servicios academy que corren en el equipo anfitrión (Docker Desktop). Si corren en otros contenedores, pon todos en la misma red de Docker y usa el nombre de cada contenedor.

## Pruebas

```shell
mvn test
```

Las pruebas unitarias no necesitan base de datos ni ningún servicio en ejecución: usan Mockito, `StepVerifier` y `WebTestClient`.

## Estructura de paquetes (`com.juniverse`)

client/api (los clientes HTTP `WebClientCourseClient` y `FeignStudentClient`), client/config (`WebClientConfig`), client/demo (flujos del demo), client/dto.

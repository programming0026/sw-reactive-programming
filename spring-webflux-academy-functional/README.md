# spring-webflux-academy-functional

La misma API de estudiantes y cursos que `spring-webflux-academy`, escrita con el modelo **funcional** de WebFlux (`RouterFunction` + handlers) sobre R2DBC y MySQL.

## Tecnologías

Java 21, Spring Boot 4.2.0, Spring WebFlux, Project Reactor, Spring Data R2DBC (`io.asyncer:r2dbc-mysql`), Bean Validation (Jakarta), springdoc-openapi 3.2.1, Actuator, Lombok

## Requisitos

- JDK 21 y Apache Maven 3.9+ (para compilar en local)
- Docker (opcional, para ejecutarlo como contenedor)
- MySQL con el esquema `reactive_programming` (véase [`scripts-mysql`](../scripts-mysql/reactive_programming.sql))

## Configuración

`src/main/resources/application.properties`:

| Propiedad | Valor por defecto |
|-----------|-------------------|
| `server.port` | `8082` |
| `spring.r2dbc.url` | `${R2DBC_URL}`, por defecto `r2dbc:mysql://localhost:3306/reactive_programming` |
| `spring.r2dbc.username` | `${R2DBC_USERNAME}`, por defecto `root` |
| `spring.r2dbc.password` | `${R2DBC_PASSWORD}`, **sin valor por defecto (obligatoria)** |
| `spring.r2dbc.pool.*` | 5 conexiones iniciales, máximo 20 |

La conexión se lee de las variables de entorno `R2DBC_URL`, `R2DBC_USERNAME` y `R2DBC_PASSWORD`. La URL y el usuario usan los valores por defecto de arriba, pero **la contraseña no tiene valor por defecto**: define `R2DBC_PASSWORD` antes de iniciar el servicio (por ejemplo `export R2DBC_PASSWORD=<contraseña>`, o `$env:R2DBC_PASSWORD="<contraseña>"` en PowerShell). Sin ella el servicio arranca, pero cada llamada a la base de datos falla con `Failed to obtain R2DBC Connection`. Cualquier otra propiedad también se puede sobrescribir con una variable de entorno (por ejemplo `SERVER_PORT`).

## Endpoints

Ruta base: `/api/v2`

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/students` | Lista todos los estudiantes |
| GET | `/students/{id}` | Obtiene un estudiante por id (404 si no existe) |
| POST | `/students/save` | Crea un estudiante (validado, 201 + `Location`) |
| PUT | `/students/update` | Actualiza un estudiante (validado) |
| DELETE | `/students/delete/{id}` | Elimina un estudiante (204, o 404 si no existe) |
| GET | `/courses` | Lista todos los cursos |
| GET | `/courses/{id}` | Obtiene un curso por id |
| POST | `/courses/save` | Crea un curso (validado) |
| PUT | `/courses/update` | Actualiza un curso (validado) |
| DELETE | `/courses/delete/{id}` | Elimina un curso |

Las rutas se declaran en `RouterConfig`; la atención de las peticiones está en `StudentHandler` y `CourseHandler`. Los ids que no son enteros positivos responden `400 Bad Request`.

* Swagger UI: <http://localhost:8082/swagger-ui.html>
* OpenAPI JSON: <http://localhost:8082/v3/api-docs>
* Actuator: <http://localhost:8082/actuator>

## Health check

Spring Boot Actuator expone `health` e `info` (véase `management.*` en `application.properties`):

* <http://localhost:8082/actuator/health>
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
cd spring-webflux-academy-functional
mvn clean package
java -jar target/spring-webflux-academy-functional-*.jar
```

O durante el desarrollo: `mvn spring-boot:run`. El servicio escucha en <http://localhost:8082>.

## Ejecutar con Docker

```shell
docker build -t spring-webflux-academy-functional .
docker run --rm -p 8082:8082 \
  -e R2DBC_URL=r2dbc:mysql://host.docker.internal:3306/reactive_programming \
  -e R2DBC_USERNAME=root \
  -e R2DBC_PASSWORD=<contraseña> \
  spring-webflux-academy-functional
```

`host.docker.internal` permite que el contenedor llegue al MySQL que corre en el equipo anfitrión (Docker Desktop). Si MySQL corre en otro contenedor, pon ambos en la misma red de Docker y usa el nombre de ese contenedor.

## Pruebas

```shell
mvn test
```

Las pruebas unitarias no necesitan base de datos ni ningún servicio en ejecución: usan Mockito, `StepVerifier` y `WebTestClient`.

## Estructura de paquetes (`com.juniverse`)

config (rutas, CORS), handler (manejadores de peticiones), service, repository (R2DBC), model, util (validación de peticiones), exception (manejador global de errores).

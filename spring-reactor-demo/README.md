# spring-reactor-demo

Catálogo práctico de operadores de **Project Reactor**. Al arrancar ejecuta cada operador con datos de ejemplo y muestra el resultado en el log. No expone endpoints de negocio y no necesita base de datos.

## Tecnologías

Java 21, Spring Boot 4.2.0, Spring WebFlux, Project Reactor, Lombok

## Requisitos

- JDK 21 y Apache Maven 3.9+ (para compilar en local)
- Docker (opcional, para ejecutarlo como contenedor)

## Configuración

En `src/main/resources/application.properties` se define el puerto (`server.port=${SERVER_PORT:8080}`), la lectura opcional de un `.env` y la exposición de Actuator.

## Qué demuestra

Todos los demos están en `SpringReactorDemoApplication` y se ejecutan en orden desde su `CommandLineRunner`. Cada uno escribe en el log un encabezado `==nombre==` seguido de su salida.

| Categoría | Operadores |
|-----------|------------|
| Creación | `just`, `fromIterable`, `range`, `justOrEmpty`, `defer`, `interval` |
| Transformación | `map`, `flatMap`, `concatMap`, `buffer`, `groupBy`, `scan`, `sort`, `startWith` |
| Filtrado | `filter`, `take`, `takeLast`, `takeWhile`, `skip`, `distinct` |
| Combinación | `zipWith`, `Mono.zip`, `merge`, `concat`, `then` |
| Agregación | `count`, `reduce`, `collectList`, `collectMap`, `any`, `all` |
| Valores por defecto y alternativas | `defaultIfEmpty`, `switchIfEmpty`, `timeout` |
| Errores | `onErrorReturn`, `onErrorResume`, `onErrorMap`, `doOnError`, `retry`, `retryWhen` |
| Efectos secundarios | `doOnNext`, `doFinally` |
| Hilos y tiempo | `subscribeOn`, `publishOn`, `delayElements`, `cache` |

> El último demo (`delayElements`) bloquea a propósito el hilo de arranque durante 20 segundos para que se imprima la salida retrasada. Los demos de tiempo e hilos (`timeout`, `interval`, `subscribeOn`/`publishOn`, `retryWhen`) bloquean hasta terminar para que su salida quede en orden.

## Health check

Spring Boot Actuator expone `health` e `info` (véase `management.*` en `application.properties`):

* <http://localhost:8080/actuator/health>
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
cd spring-reactor-demo
mvn clean package
java -jar target/spring-reactor-demo-*.jar
```

O durante el desarrollo: `mvn spring-boot:run`. El servicio escucha en <http://localhost:8080>.

## Ejecutar con Docker

```shell
docker build -t spring-reactor-demo .
docker run --rm -p 8080:8080 spring-reactor-demo
```

La imagen se construye en varias etapas: Maven compila el jar y un JRE 21 ligero lo ejecuta con un usuario sin privilegios.

## Pruebas

```shell
mvn test
```

Las pruebas unitarias no necesitan base de datos ni ningún servicio en ejecución: usan Mockito, `StepVerifier` y `WebTestClient`.

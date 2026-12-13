# Programación reactiva con Spring WebFlux

Material de práctica de programación reactiva con **Java 21**, **Spring Boot 4.2**, **Spring WebFlux**, **Project Reactor** y **R2DBC (MySQL)**.
Contiene cuatro proyectos Maven independientes que trabajan juntos, un script de MySQL y un archivo de Docker Compose que levanta todo.

Cada proyecto tiene su propio `README.md`, `Dockerfile` y `.env.sample`.

| Proyecto | Puerto | Descripción |
|----------|--------|-------------|
| [spring-reactor-demo](spring-reactor-demo) | 8080 | Demo de operadores de Reactor (sin base de datos) |
| [spring-webflux-academy](spring-webflux-academy) | 8081 | API REST con controladores anotados (`/api`) |
| [spring-webflux-academy-functional](spring-webflux-academy-functional) | 8082 | La misma API REST con endpoints funcionales (`/api/v2`) |
| [spring-webflux-client-academy](spring-webflux-client-academy) | 8083 | Cliente que consume las dos APIs con `WebClient` y Feign reactivo |

## Contenido

- [Requisitos](#requisitos)
- [Inicio rápido con Docker Compose](#inicio-rápido-con-docker-compose)
- [Arquitectura](#arquitectura)
- [Base de datos](#base-de-datos)
- [Diagramas UML](#diagramas-uml)
- [Ejecutar cada proyecto sin Docker](#ejecutar-cada-proyecto-sin-docker)
- [Configuración](#configuración)
- [Pruebas](#pruebas)
- [Detener y limpiar](#detener-y-limpiar)

## Requisitos

| Herramienta | Versión | Para qué se necesita |
|-------------|---------|----------------------|
| JDK | 21 | Compilar y ejecutar los proyectos en local |
| Apache Maven | 3.9+ | Compilar los proyectos en local |
| Docker con Compose | reciente | MySQL y el arranque de todo junto |

## Inicio rápido con Docker Compose

Levanta MySQL 8.4 (que carga `scripts-mysql/reactive_programming.sql` la primera vez) y las cuatro aplicaciones:

```shell
cp .env.sample .env          # define DB_PASSWORD (PowerShell: Copy-Item .env.sample .env)
docker compose up --build
docker compose ps            # todos los servicios deben estar "healthy"
docker compose down -v       # detiene todo y elimina el volumen de la base de datos
```

| Servicio | URL |
|----------|-----|
| MySQL | `localhost:3306` (usuario `root`, contraseña = `DB_PASSWORD` del `.env`) |
| spring-webflux-academy | <http://localhost:8081/swagger-ui.html> |
| spring-webflux-academy-functional | <http://localhost:8082/swagger-ui.html> |
| spring-webflux-client-academy | <http://localhost:8083/actuator/health> (ejecuta su demo al arrancar) |
| spring-reactor-demo | <http://localhost:8080/actuator/health> |

Cada servicio define un healthcheck en `/actuator/health`, así que `docker compose ps` muestra `healthy` cuando está listo, y los servicios que dependen de él lo esperan.
El script SQL solo se ejecuta cuando se crea el volumen `mysql-data`; usa `docker compose down -v` para ejecutarlo de nuevo.

> `docker-compose.yml` lee la contraseña de la base de datos de `DB_PASSWORD` en el `.env`, que git ignora. Compose se detiene con un error si no está definida. Usa un valor solo para laboratorio.

## Arquitectura

Las dos APIs exponen el mismo CRUD de **estudiantes** (`student`) y **cursos** (`courses`) sobre la misma base de datos MySQL. El cliente llama a las dos, y el demo de Reactor es un espacio de pruebas independiente.

```mermaid
flowchart LR
    subgraph net["Red de Docker Compose"]
        client["spring-webflux-client-academy<br/>:8083<br/>WebClient + reactive Feign"]
        annotated["spring-webflux-academy<br/>:8081 /api<br/>controladores anotados"]
        functional["spring-webflux-academy-functional<br/>:8082 /api/v2<br/>endpoints funcionales"]
        db[("MySQL 8.4<br/>reactive_programming<br/>:3306")]
        demo["spring-reactor-demo<br/>:8080<br/>demo de operadores"]
    end
    client -- "cursos: WebClient" --> annotated
    client -- "estudiantes: Feign reactivo" --> functional
    annotated -- "R2DBC" --> db
    functional -- "R2DBC" --> db
    user(["Navegador / curl"]) -- "Swagger UI, REST" --> annotated
    user -- "Swagger UI, REST" --> functional
```

Recorrido de una petición por la API anotada. Ningún paso bloquea un hilo: cada capa devuelve un `Mono` o un `Flux`.

```mermaid
sequenceDiagram
    actor C as Client
    participant Ctl as StudentController
    participant Svc as StudentServicesImpl
    participant Repo as StudentRepository
    participant DB as MySQL (R2DBC)

    C->>Ctl: GET /api/students/{id}
    Note over Ctl: @Positive valida el id
    Ctl->>Svc: findById(id)
    Svc->>Repo: findById(id)
    Repo->>DB: SELECT ... (sin bloqueo)
    DB-->>Repo: fila (más tarde)
    Repo-->>Svc: Mono de Student
    Svc-->>Ctl: Mono de Student
    alt estudiante encontrado
        Ctl-->>C: 200 OK + JSON
    else Mono vacío
        Ctl-->>C: 404 Not Found
    end
```

## Base de datos

Dos tablas creadas por `scripts-mysql/reactive_programming.sql`. `student.courses_id` admite nulos y el modelo Java no lo usa.

```mermaid
erDiagram
    COURSES {
        int courses_id PK
        varchar name
        varchar acronym
        boolean status
        datetime creation_datetime
        datetime modification_datetime
    }
    STUDENT {
        int student_id PK
        int courses_id "admite nulos, no mapeado"
        varchar names
        varchar surnames
        varchar curp
        int age
        datetime creation_datetime
        datetime modification_datetime
    }
    COURSES |o--o{ STUDENT : "courses_id (sin clave foránea)"
```

## Diagramas UML

### spring-webflux-academy (controladores anotados)

```mermaid
classDiagram
    direction LR

    class StudentController {
        -StudentServices service
        +list() Mono~ResponseEntity~
        +listById(Integer id) Mono~ResponseEntity~
        +save(Student, ServerHttpRequest) Mono~ResponseEntity~
        +update(Student) Mono~ResponseEntity~
        +delete(Integer id) Mono~ResponseEntity~
    }
    class CoursesController {
        -CoursesServices service
        +list() Mono~ResponseEntity~
        +listById(Integer id) Mono~ResponseEntity~
        +save(Courses, ServerHttpRequest) Mono~ResponseEntity~
        +update(Courses) Mono~ResponseEntity~
        +delete(Integer id) Mono~ResponseEntity~
    }
    class ServiceReactive~T,I~ {
        <<interface>>
        +save(T) Mono~T~
        +update(T) Mono~T~
        +findAll() Flux~T~
        +findById(I) Mono~T~
        +delete(I) Mono~Void~
    }
    class ServiceReactiveImpl~T,I~ {
        <<abstract>>
        #getRepository() GenericRepository~T,I~
    }
    class StudentServices {
        <<interface>>
    }
    class CoursesServices {
        <<interface>>
    }
    class StudentServicesImpl
    class CoursesServicesImpl
    class GenericRepository~T,I~ {
        <<interface>>
    }
    class StudentRepository {
        <<interface>>
    }
    class CoursesRepository {
        <<interface>>
    }
    class ReactiveCrudRepository~T,ID~ {
        <<interface>>
    }
    class Student {
        -Integer studentId
        -String name
        -String surnames
        -String curp
        -Integer age
        -LocalDateTime creationDatetime
        -LocalDateTime modificationDatetime
    }
    class Courses {
        -Integer coursesId
        -String name
        -String acronym
        -boolean status
        -LocalDateTime creationDatetime
        -LocalDateTime modificationDatetime
    }
    class GlobalErrorWebExceptionHandler {
        +getRoutingFunction() RouterFunction
    }
    class CorsConfig {
        +corsWebFilter() CorsWebFilter
    }

    StudentController --> StudentServices
    CoursesController --> CoursesServices
    StudentServices --|> ServiceReactive
    CoursesServices --|> ServiceReactive
    ServiceReactiveImpl ..|> ServiceReactive
    StudentServicesImpl --|> ServiceReactiveImpl
    CoursesServicesImpl --|> ServiceReactiveImpl
    StudentServicesImpl ..|> StudentServices
    CoursesServicesImpl ..|> CoursesServices
    ServiceReactiveImpl --> GenericRepository
    StudentServicesImpl --> StudentRepository
    CoursesServicesImpl --> CoursesRepository
    GenericRepository --|> ReactiveCrudRepository
    StudentRepository --|> GenericRepository
    CoursesRepository --|> GenericRepository
    StudentRepository ..> Student : gestiona
    CoursesRepository ..> Courses : gestiona
    StudentController ..> Student
    CoursesController ..> Courses
```

### spring-webflux-academy-functional (endpoints funcionales)

Las capas de servicio, repositorio y modelo son las mismas que en el proyecto anotado. Solo cambia la capa web.

```mermaid
classDiagram
    direction LR

    class RouterConfig {
        +pathsStudents(StudentHandler) RouterFunction
        +pathsCourses(CourseHandler) RouterFunction
    }
    class StudentHandler {
        -StudentServices service
        -RequestValidator validator
        +list(ServerRequest) Mono~ServerResponse~
        +listById(ServerRequest) Mono~ServerResponse~
        +save(ServerRequest) Mono~ServerResponse~
        +update(ServerRequest) Mono~ServerResponse~
        +delete(ServerRequest) Mono~ServerResponse~
    }
    class CourseHandler {
        -CoursesServices service
        -RequestValidator validator
        +list(ServerRequest) Mono~ServerResponse~
        +listById(ServerRequest) Mono~ServerResponse~
        +save(ServerRequest) Mono~ServerResponse~
        +update(ServerRequest) Mono~ServerResponse~
        +delete(ServerRequest) Mono~ServerResponse~
    }
    class RequestValidator {
        -Validator validador
        +validate(T) Mono~T~
        +validateId(String) Mono~Integer~
    }
    class ServiceReactive~T,I~ {
        <<interface>>
    }
    class StudentServices {
        <<interface>>
    }
    class CoursesServices {
        <<interface>>
    }
    class StudentRepository {
        <<interface>>
    }
    class CoursesRepository {
        <<interface>>
    }
    class GlobalErrorWebExceptionHandler {
        +getRoutingFunction() RouterFunction
    }

    RouterConfig --> StudentHandler : enruta a
    RouterConfig --> CourseHandler : enruta a
    StudentHandler --> RequestValidator
    CourseHandler --> RequestValidator
    StudentHandler --> StudentServices
    CourseHandler --> CoursesServices
    StudentServices --|> ServiceReactive
    CoursesServices --|> ServiceReactive
    StudentServices ..> StudentRepository : mediante StudentServicesImpl
    CoursesServices ..> CoursesRepository : mediante CoursesServicesImpl
```

### spring-webflux-client-academy (clientes)

```mermaid
classDiagram
    direction LR

    class SpringWebfluxClientAcademyApplication {
        <<CommandLineRunner>>
        +run(String...) void
        -coursesFlow() Mono~Void~
        -studentFlow() Mono~Void~
    }
    class WebClientConfig {
        +getWebClient() WebClient
    }
    class WebClientCoursesDemo {
        +getAll() Mono~Void~
        +post() Mono~Integer~
        +get(Integer) Mono~Void~
        +put(Integer) Mono~Void~
        +delete(Integer) Mono~Void~
    }
    class FeignStudentDemo {
        +getAll() Mono~Void~
        +post() Mono~Integer~
        +get(Integer) Mono~Void~
        +put(Integer) Mono~Void~
        +delete(Integer) Mono~Void~
    }
    class WebClientCourseClient {
        -WebClient webClient
        +getAllCourses() Flux~CoursesDTO~
        +getCourse(int) Mono~CoursesDTO~
        +saveCourse(CoursesDTO) Mono~CoursesDTO~
        +updateCourse(CoursesDTO) Mono~CoursesDTO~
        +deleteCourse(int) Mono~Void~
    }
    class FeignStudentClient {
        <<ReactiveFeignClient>>
        +getAllStudents() Flux~StudentDTO~
        +getStudent(Integer) Mono~StudentDTO~
        +saveStudent(StudentDTO) Mono~StudentDTO~
        +updateStudent(StudentDTO) Mono~StudentDTO~
        +deleteStudent(Integer) Mono~Void~
    }
    class CoursesDTO {
        -Integer coursesId
        -String name
        -String acronym
        -boolean status
    }
    class StudentDTO {
        -Integer studentId
        -String name
        -String surnames
        -String curp
        -Integer age
    }

    SpringWebfluxClientAcademyApplication --> WebClientCoursesDemo : cursos (API anotada)
    SpringWebfluxClientAcademyApplication --> FeignStudentDemo : estudiantes (API funcional)
    WebClientCoursesDemo --> WebClientCourseClient
    FeignStudentDemo --> FeignStudentClient
    WebClientCourseClient --> WebClientConfig : bean de WebClient
    WebClientCourseClient ..> CoursesDTO
    FeignStudentClient ..> StudentDTO
```

Los cursos se consumen con `WebClient` y los estudiantes con Feign reactivo, así que las dos tecnologías se muestran en un flujo real.

### spring-reactor-demo (operadores)

Una sola clase, `SpringReactorDemoApplication`, agrupa los operadores por familia. `run()` los llama en orden cuando arranca la aplicación. Las familias de abajo son solo una organización de sus métodos (no son clases de Java).

```mermaid
flowchart TB
    run["SpringReactorDemoApplication.run()<br/>CommandLineRunner"]
    run --> creating
    run --> transforming
    run --> filtering
    run --> combining
    run --> errors
    run --> aggregating
    run --> timing

    creating["Creación<br/>just, range, fromIterable,<br/>justOrEmpty, defer"]
    transforming["Transformación<br/>map, flatMap, concatMap, buffer,<br/>groupBy, startWith, sort, scan"]
    filtering["Filtrado<br/>filter, take, takeLast,<br/>takeWhile, skip, distinct"]
    combining["Combinación<br/>merge, concat, zip, zipWith, then"]
    errors["Manejo de errores<br/>onErrorReturn, onErrorResume,<br/>onErrorMap, retry, retryWhen, timeout"]
    aggregating["Agregación<br/>count, reduce, collectList,<br/>collectMap, any, all"]
    timing["Tiempo e hilos<br/>delayElements, interval,<br/>subscribeOn, publishOn"]
```

## Ejecutar cada proyecto sin Docker

Se necesitan Apache Maven y el Java Development Kit (JDK) 21. Las dos APIs necesitan MySQL. Levanta solo ese servicio con Compose; carga `scripts-mysql/reactive_programming.sql` por sí solo la primera vez:

```shell
docker compose up -d mysql
```

Define la contraseña de la base de datos (no tiene valor por defecto a propósito) e inicia el proyecto:

```shell
export R2DBC_PASSWORD=<el valor de DB_PASSWORD>      # PowerShell: $env:R2DBC_PASSWORD="..."

cd spring-webflux-academy             # o spring-webflux-academy-functional
mvn clean package
java -jar target/*.jar
```

El cliente necesita que las dos APIs estén en ejecución antes:

```shell
cd spring-webflux-client-academy
mvn clean package
java -jar target/*.jar
```

El demo de Reactor no necesita nada más:

```shell
cd spring-reactor-demo
mvn clean package
java -jar target/*.jar
```

## Configuración

Todo lo que cambia entre entornos se lee de variables de entorno. Cada proyecto incluye un `.env.sample`; cópialo a `.env` (git lo ignora) y ajústalo.

| Proyecto | Variables |
|----------|-----------|
| spring-webflux-academy | `R2DBC_URL`, `R2DBC_USERNAME`, `R2DBC_PASSWORD` (obligatoria), `SERVER_PORT` |
| spring-webflux-academy-functional | `R2DBC_URL`, `R2DBC_USERNAME`, `R2DBC_PASSWORD` (obligatoria), `SERVER_PORT` |
| spring-webflux-client-academy | `ACADEMY_SERVICE_URL`, `ACADEMY_SERVICE_URL_V2`, `SERVER_PORT` |
| spring-reactor-demo | `SERVER_PORT` (opcional) |

## Pruebas

Las pruebas unitarias no necesitan MySQL ni ningún servicio en ejecución:

```shell
cd spring-webflux-academy && mvn test
```

| Proyecto | Pruebas |
|----------|---------|
| spring-reactor-demo | 54 |
| spring-webflux-academy | 37 |
| spring-webflux-academy-functional | 48 |
| spring-webflux-client-academy | 12 |

## Detener y limpiar

```shell
docker compose down -v          # detiene los contenedores y borra el volumen de la base de datos

# Elimina los archivos compilados de cada proyecto
for d in spring-*; do (cd $d && mvn clean); done
```

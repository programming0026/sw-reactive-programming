# Reactive Programming with Spring WebFlux

Training material for reactive programming with **Java 21**, **Spring Boot 4.2**, **Spring WebFlux**, **Project Reactor** and **R2DBC (MySQL)**.
It contains four independent Maven projects that work together, a MySQL script and a Docker Compose file that starts everything.

Each project has its own `README.md`, `Dockerfile` and `.env.sample`.

| Project | Port | Description |
|---------|------|-------------|
| [spring-reactor-demo](spring-reactor-demo) | 8080 | Reactor operators demo (no database) |
| [spring-webflux-academy](spring-webflux-academy) | 8081 | REST API with annotated controllers (`/api`) |
| [spring-webflux-academy-functional](spring-webflux-academy-functional) | 8082 | The same REST API with functional endpoints (`/api/v2`) |
| [spring-webflux-client-academy](spring-webflux-client-academy) | 8083 | Client that consumes both APIs with `WebClient` and reactive Feign |

## Contents

- [Requirements](#requirements)
- [Quick start with Docker Compose](#quick-start-with-docker-compose)
- [Architecture](#architecture)
- [Database](#database)
- [UML diagrams](#uml-diagrams)
- [Run each project without Docker](#run-each-project-without-docker)
- [Configuration](#configuration)
- [Tests](#tests)
- [Stop and clean](#stop-and-clean)

## Requirements

| Tool | Version | Needed for |
|------|---------|------------|
| JDK | 21 | Building and running the projects locally |
| Apache Maven | 3.9+ | Building the projects locally |
| Docker with Compose | recent | MySQL and the all-in-one start |

## Quick start with Docker Compose

Starts MySQL 8.4 (loading `scripts-mysql/reactive_programming.sql` on first run) and the four applications:

```shell
cp .env.sample .env          # set DB_PASSWORD (PowerShell: Copy-Item .env.sample .env)
docker compose up --build
docker compose ps            # every service should be "healthy"
docker compose down -v       # stop everything and remove the database volume
```

| Service | URL |
|---------|-----|
| MySQL | `localhost:3306` (user `root`, password = `DB_PASSWORD` from `.env`) |
| spring-webflux-academy | <http://localhost:8081/swagger-ui.html> |
| spring-webflux-academy-functional | <http://localhost:8082/swagger-ui.html> |
| spring-webflux-client-academy | <http://localhost:8083/actuator/health> (runs its demo at start-up) |
| spring-reactor-demo | <http://localhost:8080/actuator/health> |

Every service defines a healthcheck on `/actuator/health`, so `docker compose ps` shows `healthy` once it is ready, and dependent services wait for it.
The SQL script only runs when the `mysql-data` volume is created; use `docker compose down -v` to run it again.

> `docker-compose.yml` reads the database password from `DB_PASSWORD` in `.env`, which is ignored by git. Compose stops with an error if it is not defined. Use a lab-only value.

## Architecture

The two APIs expose the same CRUD for **students** and **courses** over the same MySQL database. The client calls both of them, and the Reactor demo is a standalone playground.

```mermaid
flowchart LR
    subgraph net["Docker Compose network"]
        client["spring-webflux-client-academy<br/>:8083<br/>WebClient + reactive Feign"]
        annotated["spring-webflux-academy<br/>:8081 /api<br/>annotated controllers"]
        functional["spring-webflux-academy-functional<br/>:8082 /api/v2<br/>functional endpoints"]
        db[("MySQL 8.4<br/>reactive_programming<br/>:3306")]
        demo["spring-reactor-demo<br/>:8080<br/>operators demo"]
    end
    client -- "courses: WebClient" --> annotated
    client -- "students: reactive Feign" --> functional
    annotated -- "R2DBC" --> db
    functional -- "R2DBC" --> db
    user(["Browser / curl"]) -- "Swagger UI, REST" --> annotated
    user -- "Swagger UI, REST" --> functional
```

How a request travels through the annotated API. No step blocks a thread: every layer returns a `Mono` or a `Flux`.

```mermaid
sequenceDiagram
    actor C as Client
    participant Ctl as StudentController
    participant Svc as StudentServicesImpl
    participant Repo as StudentRepository
    participant DB as MySQL (R2DBC)

    C->>Ctl: GET /api/students/{id}
    Note over Ctl: @Positive validates the id
    Ctl->>Svc: findById(id)
    Svc->>Repo: findById(id)
    Repo->>DB: SELECT ... (non-blocking)
    DB-->>Repo: row (later)
    Repo-->>Svc: Mono of Student
    Svc-->>Ctl: Mono of Student
    alt student found
        Ctl-->>C: 200 OK + JSON
    else empty Mono
        Ctl-->>C: 404 Not Found
    end
```

## Database

Two tables created by `scripts-mysql/reactive_programming.sql`. `student.courses_id` is nullable and unused by the Java model.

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
        int courses_id "nullable, not mapped"
        varchar names
        varchar surnames
        varchar curp
        int age
        datetime creation_datetime
        datetime modification_datetime
    }
    COURSES |o--o{ STUDENT : "courses_id (no foreign key)"
```

## UML diagrams

### spring-webflux-academy (annotated controllers)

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
    StudentRepository ..> Student : manages
    CoursesRepository ..> Courses : manages
    StudentController ..> Student
    CoursesController ..> Courses
```

### spring-webflux-academy-functional (functional endpoints)

The service, repository and model layers are the same as in the annotated project. Only the web layer changes.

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

    RouterConfig --> StudentHandler : routes to
    RouterConfig --> CourseHandler : routes to
    StudentHandler --> RequestValidator
    CourseHandler --> RequestValidator
    StudentHandler --> StudentServices
    CourseHandler --> CoursesServices
    StudentServices --|> ServiceReactive
    CoursesServices --|> ServiceReactive
    StudentServices ..> StudentRepository : via StudentServicesImpl
    CoursesServices ..> CoursesRepository : via CoursesServicesImpl
```

### spring-webflux-client-academy (clients)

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

    SpringWebfluxClientAcademyApplication --> WebClientCoursesDemo : courses (annotated API)
    SpringWebfluxClientAcademyApplication --> FeignStudentDemo : students (functional API)
    WebClientCoursesDemo --> WebClientCourseClient
    FeignStudentDemo --> FeignStudentClient
    WebClientCourseClient --> WebClientConfig : WebClient bean
    WebClientCourseClient ..> CoursesDTO
    FeignStudentClient ..> StudentDTO
```

Courses are consumed with `WebClient` and students with reactive Feign, so both technologies are shown in a real flow.

### spring-reactor-demo (operators)

A single class, `SpringReactorDemoApplication`, groups the operators by family. `run()` calls them in order when the application starts. The families below are only an organisation of its methods (they are not Java classes).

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

    creating["Creating<br/>just, range, fromIterable,<br/>justOrEmpty, defer"]
    transforming["Transforming<br/>map, flatMap, concatMap, buffer,<br/>groupBy, startWith, sort, scan"]
    filtering["Filtering<br/>filter, take, takeLast,<br/>takeWhile, skip, distinct"]
    combining["Combining<br/>merge, concat, zip, zipWith, then"]
    errors["Error handling<br/>onErrorReturn, onErrorResume,<br/>onErrorMap, retry, retryWhen, timeout"]
    aggregating["Aggregating<br/>count, reduce, collectList,<br/>collectMap, any, all"]
    timing["Time and threads<br/>delayElements, interval,<br/>subscribeOn, publishOn"]
```

## Run each project without Docker

Apache Maven and Java Development Kit (JDK) 21 are required. The two APIs need MySQL. Start only that service with Compose; it loads `scripts-mysql/reactive_programming.sql` by itself the first time:

```shell
docker compose up -d mysql
```

Define the database password (it has no default value on purpose) and start the project:

```shell
export R2DBC_PASSWORD=<the DB_PASSWORD value>      # PowerShell: $env:R2DBC_PASSWORD="..."

cd spring-webflux-academy             # or spring-webflux-academy-functional
mvn clean package
java -jar target/*.jar
```

The client needs both APIs to be running first:

```shell
cd spring-webflux-client-academy
mvn clean package
java -jar target/*.jar
```

The Reactor demo needs nothing else:

```shell
cd spring-reactor-demo
mvn clean package
java -jar target/*.jar
```

## Configuration

Everything that changes between environments is read from environment variables. Each project includes a `.env.sample`; copy it to `.env` (ignored by git) and adjust it.

| Project | Variables |
|---------|-----------|
| spring-webflux-academy | `R2DBC_URL`, `R2DBC_USERNAME`, `R2DBC_PASSWORD` (required), `SERVER_PORT` |
| spring-webflux-academy-functional | `R2DBC_URL`, `R2DBC_USERNAME`, `R2DBC_PASSWORD` (required), `SERVER_PORT` |
| spring-webflux-client-academy | `ACADEMY_SERVICE_URL`, `ACADEMY_SERVICE_URL_V2`, `SERVER_PORT` |
| spring-reactor-demo | `SERVER_PORT` (optional) |

## Tests

Unit tests do not need MySQL or any running service:

```shell
cd spring-webflux-academy && mvn test
```

| Project | Tests |
|---------|-------|
| spring-reactor-demo | 54 |
| spring-webflux-academy | 37 |
| spring-webflux-academy-functional | 48 |
| spring-webflux-client-academy | 12 |

## Stop and clean

```shell
docker compose down -v          # stops the containers and deletes the database volume

# Remove the build output of every project
for d in spring-*; do (cd $d && mvn clean); done
```

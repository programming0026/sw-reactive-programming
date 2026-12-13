package com.juniverse.client;

import com.juniverse.client.demo.WebClientCoursesDemo;
import com.juniverse.client.demo.FeignStudentDemo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import reactivefeign.spring.config.EnableReactiveFeignClients;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * The Class SpringWebfluxClientAcademyApplication.
 *
 * @author ajuarez
 */
@Slf4j
@SpringBootApplication
@EnableReactiveFeignClients
@AllArgsConstructor
public class SpringWebfluxClientAcademyApplication implements CommandLineRunner {

    /** The courses demo. */
    private final WebClientCoursesDemo coursesDemo;
    
    /** The student demo. */
    private final FeignStudentDemo studentDemo;

    /**
     * Starts the Spring Boot application.
     *
     * @param args the arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringWebfluxClientAcademyApplication.class, args);
    }

    /**
     * Runs the demo scenarios once the application context is ready. The whole flow is
     * subscribed without blocking: the courses demo runs first and then the students demo.
     *
     * @param args the args
     */
    @Override
    public void run(String... args) {
        coursesFlow()
                .then(studentFlow())
                .subscribe(
                        unused -> { },
                        ex -> log.error("The demos failed", ex),
                        () -> log.info("------------- Demos completed -------------"));
    }

    /**
     * Builds the students demo: creates a student and then reads, updates, reads again and deletes it.
     *
     * @return a {@code Mono} that completes when the whole demo has finished
     */
    private Mono<Void> studentFlow() {
        return Mono.fromRunnable(() -> log.info("------------- Student Client -------------"))
                .then(studentDemo.post())
                .doOnNext(id -> log.info("Id: {}", id))
                .flatMap(id -> Flux.concat(
                        studentDemo.getAll(),
                        studentDemo.get(id),
                        studentDemo.put(id),
                        studentDemo.get(id),
                        studentDemo.delete(id)).then())
                .onErrorResume(ex -> {
                    log.error("The students demo failed", ex);
                    return Mono.empty();
                });
    }

    /**
     * Builds the courses demo: creates a course and then reads, updates, reads again and deletes it.
     *
     * @return a {@code Mono} that completes when the whole demo has finished
     */
    private Mono<Void> coursesFlow() {
        return Mono.fromRunnable(() -> log.info("------------- Courses Client -------------"))
                .then(coursesDemo.post())
                .doOnNext(id -> log.info("Id: {}", id))
                .flatMap(id -> Flux.concat(
                        coursesDemo.getAll(),
                        coursesDemo.get(id),
                        coursesDemo.put(id),
                        coursesDemo.get(id),
                        coursesDemo.delete(id)).then())
                .onErrorResume(ex -> {
                    log.error("The courses demo failed", ex);
                    return Mono.empty();
                });
    }

}

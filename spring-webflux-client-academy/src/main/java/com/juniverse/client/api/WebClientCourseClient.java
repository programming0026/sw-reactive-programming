package com.juniverse.client.api;

import com.juniverse.client.dto.CoursesDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import lombok.AllArgsConstructor;

/**
 * The Class WebClientCourseClient.
 *
 * @author ajuarez
 */
@Component
@AllArgsConstructor
public class WebClientCourseClient {

    /** The web client. */
    private final WebClient webClient;

    /**
     * Returns the {@link WebClient} used to call the remote service.
     *
     * @return the client
     */
    private WebClient getClient() {
        return webClient;
    }

    /**
     * Calls the remote service to retrieve all the courses.
     *
     * @return the all courses
     */
    public Flux<CoursesDTO> getAllCourses() {
        return getClient()
                .get()
                .uri("/courses")
                .retrieve()
                .bodyToFlux(CoursesDTO.class);
    }

    /**
     * Calls the remote service to retrieve the course with the given id.
     *
     * @param id the id
     * @return the course
     */
    public Mono<CoursesDTO> getCourse(int id) {
        return getClient()
                .get()
                .uri(String.format("/courses/%d", id))
                .retrieve()
                .bodyToMono(CoursesDTO.class);
    }

    /**
     * Calls the remote service to create a new course.
     *
     * @param courseDto the course dto
     * @return a {@code Mono} that emits the result
     */
    public Mono<CoursesDTO> saveCourse(CoursesDTO courseDto) {
        return getClient()
                .post()
                .uri("/courses/save")
                .body(Mono.just(courseDto), CoursesDTO.class)
                .retrieve()
                .bodyToMono(CoursesDTO.class);
    }

    /**
     * Calls the remote service to update an existing course.
     *
     * @param courseDto the course dto
     * @return a {@code Mono} that emits the result
     */
    public Mono<CoursesDTO> updateCourse(CoursesDTO courseDto) {
        return getClient()
                .put()
                .uri("/courses/update")
                .body(Mono.just(courseDto), CoursesDTO.class)
                .retrieve()
                .bodyToMono(CoursesDTO.class);
    }

    /**
     * Calls the remote service to delete the course with the given id.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    public Mono<Void> deleteCourse(int id) {
        return getClient()
                .delete()
                .uri(String.format("/courses/delete/%d", id))
                .retrieve()
                .bodyToMono(Void.class);
    }
}

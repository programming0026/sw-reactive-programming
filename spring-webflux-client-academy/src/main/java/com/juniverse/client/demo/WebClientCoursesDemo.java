package com.juniverse.client.demo;

import com.juniverse.client.api.WebClientCourseClient;
import com.juniverse.client.dto.CoursesDTO;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * The Class WebClientCoursesDemo.
 *
 * @author ajuarez
 */
@Slf4j
@Component
@AllArgsConstructor
public class WebClientCoursesDemo {

    /** The courses client. */
    private final WebClientCourseClient coursesClient;

    /**
     * Retrieves and logs all the courses.
     *
     * @return the all
     */
    public Mono<Void> getAll() {
        return coursesClient.getAllCourses()
                .doOnNext(item -> log.info("{}", item))
                .doFinally(s -> log.info("------------- GET All completed ------------------"))
                .then();
    }
    
    /**
     * Creates a sample course through the remote service without blocking.
     *
     * @return a {@code Mono} that emits the generated id, or 0 when none is returned
     */
    public Mono<Integer> post() {
        CoursesDTO courseDto = CoursesDTO.builder()
                .acronym("MAT")
                .name("Matematicas")
                .status(true)
                .build();
        return coursesClient.saveCourse(courseDto)
                .doFinally(s -> log.info("------------- POST Course completed ------------------"))
                .mapNotNull(CoursesDTO::getCoursesId)
                .defaultIfEmpty(0);
    }

    /**
     * Retrieves and logs the course with the given id.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    public Mono<Void> get(Integer id) {
        return coursesClient.getCourse(id)
                .doOnNext(item -> log.info("{}", item))
                .doFinally(s -> log.info("------------- GET Course completed ------------------"))
                .then();
    }

    /**
     * Updates the sample course through the remote service and logs the result.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    public Mono<Void> put(Integer id) {
        CoursesDTO courseDto = CoursesDTO.builder()
                .acronym("MATH")
                .name("Matematicas")
                .status(true)
                .coursesId(id)
                .build();
        return coursesClient.updateCourse(courseDto)
                .doOnNext(item -> log.info("{}", item))
                .doFinally(s -> log.info("------------- Course updated ------------------"))
                .then();
    }

    /**
     * Deletes the course created by the demo and logs the result.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    public Mono<Void> delete(Integer id) {
        return coursesClient.deleteCourse(id)
                .doOnNext(item -> log.info("{}", item))
                .doFinally(s -> log.info("------------- Course deleted ------------------"))
                .then();
    }
}

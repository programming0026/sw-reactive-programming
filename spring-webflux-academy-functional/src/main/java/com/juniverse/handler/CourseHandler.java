package com.juniverse.handler;

import com.juniverse.model.Courses;
import com.juniverse.service.CoursesServices;
import com.juniverse.util.RequestValidator;
import java.net.URI;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import static org.springframework.web.reactive.function.BodyInserters.fromValue;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import lombok.AllArgsConstructor;

/**
 * The Class CourseHandler.
 *
 * @author ajuarez
 */
@Component
@AllArgsConstructor
public class CourseHandler {

    /** The service. */
    private final CoursesServices service;

    /** The validator. */
    private final RequestValidator validator;

    /**
     * Returns all the courses as a JSON array.
     *
     * @param req the req
     * @return a {@code Mono} that emits the result
     */
    public Mono<ServerResponse> list(ServerRequest req) {
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(service.findAll(), Courses.class);
    }

    /**
     * Returns the course with the given id, or 404 Not Found when it does not exist.
     *
     * @param req the req
     * @return a {@code Mono} that emits the result
     */
    public Mono<ServerResponse> listById(ServerRequest req) {
        return validator.validateId(req.pathVariable("id"))
                .flatMap(service::findById)
                .flatMap(p -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(p)))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    /**
     * Creates a new course from the request body and answers 201 Created with its location.
     *
     * @param req the req
     * @return a {@code Mono} that emits the result
     */
    public Mono<ServerResponse> save(ServerRequest req) {
        Mono<Courses> monoCourses = req.bodyToMono(Courses.class);
        return monoCourses.flatMap(validator::validate)
                .flatMap(service::save)
                .flatMap(p -> ServerResponse.created(URI.create(req.uri().toString()
                .concat("/")
                .concat(String.valueOf(p.getCoursesId()))))
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(p)));
    }

    /**
     * Updates the course sent in the request body.
     *
     * @param req the req
     * @return a {@code Mono} that emits the result
     */
    public Mono<ServerResponse> update(ServerRequest req) {
        Mono<Courses> monoCourses = req.bodyToMono(Courses.class);
        return monoCourses.flatMap(validator::validate)
                .flatMap(incoming -> service.findById(incoming.getCoursesId())
                .map(existing -> {
                    existing.setName(incoming.getName());
                    existing.setAcronym(incoming.getAcronym());
                    existing.setStatus(incoming.isStatus());
                    return existing;
                }))
                .flatMap(service::update)
                .flatMap(p -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(p)))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    /**
     * Deletes the course with the given id and answers 204 No Content, or 404 Not Found when it does not exist.
     *
     * @param req the req
     * @return a {@code Mono} that emits the result
     */
    public Mono<ServerResponse> delete(ServerRequest req) {
        return validator.validateId(req.pathVariable("id"))
                .flatMap(service::findById)
                .flatMap(p -> service.delete(p.getCoursesId())
                .then(ServerResponse.noContent().build())
                )
                .switchIfEmpty(ServerResponse.notFound().build());
    }
}

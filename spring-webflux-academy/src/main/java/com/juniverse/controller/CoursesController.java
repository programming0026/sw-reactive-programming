package com.juniverse.controller;

import com.juniverse.model.Courses;
import com.juniverse.service.CoursesServices;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import java.net.URI;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;

/**
 * The Class CoursesController.
 *
 * @author ajuarez
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Servicio que realiza el CRUD de los cursos")
@AllArgsConstructor
public class CoursesController {

    /** The service. */
    private final CoursesServices service;

    /**
     * Returns all the courses as a JSON array.
     *
     * @return a {@code Mono} that emits the result
     */
    @Operation(summary = "Servicio para listar los cursos")
    @GetMapping(path = "/courses", produces = {MediaType.APPLICATION_JSON_VALUE})
    public Mono<ResponseEntity<Flux<Courses>>> list() {
        return Mono.just(ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(service.findAll()));
    }

    /**
     * Returns the course with the given id, or 404 Not Found when it does not exist.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    @Operation(summary = "Servicio para listar los cursos por id")
    @GetMapping(path = "/courses/{id}", produces = {MediaType.APPLICATION_JSON_VALUE})
    public Mono<ResponseEntity<Courses>> listById(@PathVariable("id") @Positive(message = "The id must be a positive number") Integer id) {
        return service.findById(id)
                .map(p -> ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(p))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    /**
     * Creates a new course from the request body and answers 201 Created with its location.
     *
     * @param courses the courses
     * @param req the req
     * @return a {@code Mono} that emits the result
     */
    @Operation(summary = "Servicio para registrar los cursos")
    @PostMapping(path = "/courses/save", produces = {MediaType.APPLICATION_JSON_VALUE}, consumes = {MediaType.APPLICATION_JSON_VALUE})
    public Mono<ResponseEntity<Courses>> save(@Valid @RequestBody Courses courses,
            @Parameter(hidden = true) ServerHttpRequest req) {
        courses.setCoursesId(null);
        return service.save(courses)
                .map(p -> ResponseEntity.created(URI.create(req.getURI().toString()
                .concat("/")
                .concat(String.valueOf(p.getCoursesId()))))
                .contentType(MediaType.APPLICATION_JSON)
                .body(p));
    }

    /**
     * Updates the course sent in the request body, or answers 404 Not Found when it does not exist.
     *
     * @param courses the courses
     * @return a {@code Mono} that emits the result
     */
    @Operation(summary = "Servicio para modificar los cursos")
    @PutMapping(path = "/courses/update", produces = {MediaType.APPLICATION_JSON_VALUE}, consumes = {MediaType.APPLICATION_JSON_VALUE})
    public Mono<ResponseEntity<Courses>> update(@Valid @RequestBody Courses courses) {
        Mono<Courses> monoCourses = Mono.just(courses);
        return service.findById(courses.getCoursesId())
                .flatMap(c -> monoCourses.map(u -> {
                    c.setName(u.getName());
                    c.setAcronym(u.getAcronym());
                    c.setStatus(u.isStatus());
                    return c;
                }))
                .flatMap(service::update)
                .map(c -> ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(c))
                .defaultIfEmpty(ResponseEntity.notFound().build());
                
    }

    /**
     * Deletes the course with the given id and answers 204 No Content, or 404 Not Found when it does not exist.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    @Operation(summary = "Servicio para eliminar un curso")
    @DeleteMapping(path = "/courses/delete/{id}", produces = {MediaType.APPLICATION_JSON_VALUE})
    public Mono<ResponseEntity<Void>> delete(@PathVariable("id") @Positive(message = "The id must be a positive number") Integer id) {
        return service.findById(id)
                .flatMap(p -> {
                    return service.delete(p.getCoursesId())
                            .then(Mono.just(new ResponseEntity<Void>(HttpStatus.NO_CONTENT)));
                })
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

}

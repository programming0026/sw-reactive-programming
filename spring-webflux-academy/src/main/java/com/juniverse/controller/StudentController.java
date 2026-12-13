package com.juniverse.controller;

import com.juniverse.model.Student;
import com.juniverse.service.StudentServices;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import org.springframework.web.bind.annotation.PutMapping;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;

/**
 * The Class StudentController.
 *
 * @author ajuarez
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Servicio que realiza el CRUD de los estudiantes")
@AllArgsConstructor
public class StudentController {

    /** The service. */
    private final StudentServices service;


    /**
     * Returns all the students as a JSON array.
     *
     * @return a {@code Mono} that emits the result
     */
    @Operation(summary = "Servicio para listar los estudiantes")
    @GetMapping(path = "/students", produces = {MediaType.APPLICATION_JSON_VALUE})
    public Mono<ResponseEntity<Flux<Student>>> list() {
        return Mono.just(ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(service.findAll()));

    }

    /**
     * Returns the student with the given id, or 404 Not Found when it does not exist.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    @Operation(summary = "Servicio para listar los estudiantes por id")
    @GetMapping(path = "/students/{id}", produces = {MediaType.APPLICATION_JSON_VALUE})
    public Mono<ResponseEntity<Student>> listById(@PathVariable("id") @Positive(message = "The id must be a positive number") Integer id) {
        return service.findById(id)
                .map(p -> ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(p))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    /**
     * Deletes the student with the given id and answers 204 No Content, or 404 Not Found when it does not exist.
     *
     * @param id the id
     * @return a {@code Mono} that emits the result
     */
    @Operation(summary = "Servicio para eliminar un estudiante")
    @DeleteMapping("/students/delete/{id}")
    public Mono<ResponseEntity<Void>> delete(@PathVariable("id") @Positive(message = "The id must be a positive number") Integer id) {
        return service.findById(id)
                .flatMap(p -> {
                    return service.delete(p.getStudentId())
                            .then(Mono.just(new ResponseEntity<Void>(HttpStatus.NO_CONTENT)));
                })
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    /**
     * Creates a new student from the request body and answers 201 Created with its location.
     *
     * @param student the student
     * @param req the req
     * @return a {@code Mono} that emits the result
     */
    @Operation(summary = "Servicio para registrar los estudiantes")
    @PostMapping(path = "/students/save", produces = {MediaType.APPLICATION_JSON_VALUE}, consumes = {MediaType.APPLICATION_JSON_VALUE})
    public Mono<ResponseEntity<Student>> save(@RequestBody @Valid Student student, @Parameter(hidden = true) final ServerHttpRequest req) {
        student.setStudentId(null);
        return service.save(student)
                .map(p -> ResponseEntity.created(URI.create(req.getURI().toString()
                .concat("/")
                .concat(String.valueOf(p.getStudentId()))))
                .contentType(MediaType.APPLICATION_JSON)
                .body(p));
    }

    /**
     * Updates the student sent in the request body, or answers 404 Not Found when it does not exist.
     *
     * @param student the student
     * @return a {@code Mono} that emits the result
     */
    @Operation(summary = "Servicio para modificar los estudiantes")
    @PutMapping(path = "/students/update", produces = {MediaType.APPLICATION_JSON_VALUE}, consumes = {MediaType.APPLICATION_JSON_VALUE})
    public Mono<ResponseEntity<Student>> update(@RequestBody @Valid Student student) {
        Mono<Student> monoStudent = Mono.just(student);
      
        return service.findById(student.getStudentId())
                .flatMap(s -> monoStudent.map(u -> {
                    s.setAge(u.getAge());
                    s.setCurp(u.getCurp());
                    s.setName(u.getName()) ;
                    s.setSurnames(u.getSurnames());
                    return s;
                }))
                .flatMap(s -> service.update(s)
                .map(p -> ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(p)))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

}

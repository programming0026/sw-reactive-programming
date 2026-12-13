package com.juniverse.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.juniverse.model.Student;
import com.juniverse.service.StudentServices;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.config.EnableWebFlux;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * @author ajuarez
 */
@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

    /** Mocked students service used by the controller. */
    @Mock
    private StudentServices service;

    /** Test client bound to the controller. */
    private WebTestClient client;

    /**
     * Prepares the fixtures used by every test.
     */
    @BeforeEach
    void setUp() {
        var ctx = new AnnotationConfigApplicationContext();
        ctx.register(WebConfig.class);
        ctx.registerBean(StudentServices.class, () -> service);
        ctx.registerBean(StudentController.class);
        ctx.refresh();
        client = WebTestClient.bindToApplicationContext(ctx).build();
    }

    /**
     * Builds a sample instance or the object under test.
     */
    private Student build(Integer id) {
        Student s = new Student();
        s.setStudentId(id); s.setName("Ana"); s.setSurnames("Lopez"); s.setCurp("AAAA11122AAA"); s.setAge(20);
        return s;
    }

    /**
     * Verifies that list returns all.
     */
    @Test
    void listReturnsAll() {
        when(service.findAll()).thenReturn(Flux.just(build(1), build(2)));
        client.get().uri("/api/students").exchange()
                .expectStatus().isOk()
                .expectBodyList(Student.class).hasSize(2);
    }

    /**
     * Verifies that list by id found.
     */
    @Test
    void listByIdFound() {
        when(service.findById(1)).thenReturn(Mono.just(build(1)));
        client.get().uri("/api/students/1").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.studentId").isEqualTo(1);
    }

    /**
     * Verifies that list by id not found.
     */
    @Test
    void listByIdNotFound() {
        when(service.findById(99)).thenReturn(Mono.empty());
        client.get().uri("/api/students/99").exchange().expectStatus().isNotFound();
    }

    /**
     * Verifies that save returns created.
     */
    @Test
    void saveReturnsCreated() {
        when(service.save(any(Student.class))).thenReturn(Mono.just(build(5)));
        client.post().uri("/api/students/save")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Ana\",\"surnames\":\"Lopez\",\"curp\":\"AAAA11122AAA\",\"age\":20}")
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().exists("Location");
    }

    /**
     * Verifies that update modifies existing.
     */
    @Test
    void updateModifiesExisting() {
        when(service.findById(1)).thenReturn(Mono.just(build(1)));
        when(service.update(any(Student.class))).thenAnswer(i -> Mono.just(i.getArgument(0)));
        client.put().uri("/api/students/update")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"studentId\":1,\"name\":\"Maria\",\"surnames\":\"Lopez\",\"curp\":\"AAAA11122AAA\",\"age\":20}")
                .exchange()
                .expectStatus().isOk();
    }

    /**
     * Verifies that delete existing returns no content.
     */
    @Test
    void deleteExistingReturnsNoContent() {
        when(service.findById(1)).thenReturn(Mono.just(build(1)));
        when(service.delete(1)).thenReturn(Mono.empty());
        client.delete().uri("/api/students/delete/1").exchange().expectStatus().isNoContent();
    }

    /**
     * Verifies that delete missing returns not found.
     */
    @Test
    void deleteMissingReturnsNotFound() {
        when(service.findById(99)).thenReturn(Mono.empty());
        client.delete().uri("/api/students/delete/99").exchange().expectStatus().isNotFound();
    }

    /**
     * Verifies that invalid id returns bad request.
     */
    @Test
    void invalidIdReturnsBadRequest() {
        client.get().uri("/api/students/0").exchange().expectStatus().isBadRequest();
    }

    @Configuration
    @EnableWebFlux
    private static class WebConfig {
    }
}

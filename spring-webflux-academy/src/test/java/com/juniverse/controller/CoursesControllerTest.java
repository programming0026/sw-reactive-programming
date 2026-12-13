package com.juniverse.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.juniverse.model.Courses;
import com.juniverse.service.CoursesServices;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * @author ajuarez
 */
@ExtendWith(MockitoExtension.class)
class CoursesControllerTest {

    /** Mocked courses service used by the controller. */
    @Mock
    private CoursesServices service;

    /** Test client bound to the controller. */
    private WebTestClient client;

    /**
     * Prepares the fixtures used by every test.
     */
    @BeforeEach
    void setUp() {
        var ctx = new org.springframework.context.annotation.AnnotationConfigApplicationContext();
        ctx.register(WebConfig.class);
        ctx.registerBean(CoursesServices.class, () -> service);
        ctx.registerBean(CoursesController.class);
        ctx.refresh();
        client = WebTestClient.bindToApplicationContext(ctx).build();
    }

    /**
     * Builds a sample instance or the object under test.
     */
    private Courses build(Integer id) {
        Courses s = new Courses();
        s.setCoursesId(id); s.setName("Matematicas"); s.setAcronym("MAT"); s.setStatus(true);
        return s;
    }

    /**
     * Verifies that list returns all.
     */
    @Test
    void listReturnsAll() {
        when(service.findAll()).thenReturn(Flux.just(build(1), build(2)));
        client.get().uri("/api/courses").exchange()
                .expectStatus().isOk()
                .expectBodyList(Courses.class).hasSize(2);
    }

    /**
     * Verifies that list by id found.
     */
    @Test
    void listByIdFound() {
        when(service.findById(1)).thenReturn(Mono.just(build(1)));
        client.get().uri("/api/courses/1").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.coursesId").isEqualTo(1);
    }

    /**
     * Verifies that list by id not found.
     */
    @Test
    void listByIdNotFound() {
        when(service.findById(99)).thenReturn(Mono.empty());
        client.get().uri("/api/courses/99").exchange().expectStatus().isNotFound();
    }

    /**
     * Verifies that save returns created.
     */
    @Test
    void saveReturnsCreated() {
        when(service.save(any(Courses.class))).thenReturn(Mono.just(build(5)));
        client.post().uri("/api/courses/save")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Matematicas\",\"acronym\":\"MAT\",\"status\":true}")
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
        when(service.update(any(Courses.class))).thenAnswer(i -> Mono.just(i.getArgument(0)));
        client.put().uri("/api/courses/update")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"coursesId\":1,\"name\":\"Fisica\",\"acronym\":\"MAT\",\"status\":true}")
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
        client.delete().uri("/api/courses/delete/1").exchange().expectStatus().isNoContent();
    }

    /**
     * Verifies that delete missing returns not found.
     */
    @Test
    void deleteMissingReturnsNotFound() {
        when(service.findById(99)).thenReturn(Mono.empty());
        client.delete().uri("/api/courses/delete/99").exchange().expectStatus().isNotFound();
    }

    /**
     * Verifies that invalid id returns bad request.
     */
    @Test
    void invalidIdReturnsBadRequest() {
        client.get().uri("/api/courses/0").exchange().expectStatus().isBadRequest();
    }

    /**
     * Verifies that save with invalid body returns bad request.
     */
    @Test
    void saveWithInvalidBodyReturnsBadRequest() {
        client.post().uri("/api/courses/save")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"A\",\"acronym\":\"MAT\",\"status\":true}")
                .exchange()
                .expectStatus().isBadRequest();
    }

    @org.springframework.context.annotation.Configuration
    @org.springframework.web.reactive.config.EnableWebFlux
    static class WebConfig {
    }
}

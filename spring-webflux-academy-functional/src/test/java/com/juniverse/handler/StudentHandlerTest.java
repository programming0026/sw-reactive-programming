package com.juniverse.handler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.juniverse.config.RouterConfig;
import com.juniverse.model.Student;
import com.juniverse.service.StudentServices;
import com.juniverse.util.RequestValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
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
class StudentHandlerTest {

    /** Mocked students service used by the handler. */
    @Mock
    private StudentServices service;

    /** Mocked validator for incoming request bodies. */
    @Mock
    private RequestValidator validator;

    /** Handler under test, with the mocks injected. */
    @InjectMocks
    private StudentHandler handler;

    /** Test client bound to the handler routes. */
    private WebTestClient client;

    /**
     * Prepares the fixtures used by every test.
     */
    @BeforeEach
    void setUp() {
        lenient().when(validator.validate(any())).thenAnswer(i -> Mono.just(i.getArgument(0)));
        lenient().when(validator.validateId(any()))
                .thenAnswer(i -> new RequestValidator(null).validateId(i.getArgument(0)));
        client = WebTestClient.bindToRouterFunction(new RouterConfig().pathsStudents(handler)).build();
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
        client.get().uri("/api/v2/students").exchange()
                .expectStatus().isOk()
                .expectBodyList(Student.class).hasSize(2);
    }

    /**
     * Verifies that list by id found.
     */
    @Test
    void listByIdFound() {
        when(service.findById(1)).thenReturn(Mono.just(build(1)));
        client.get().uri("/api/v2/students/1").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.studentId").isEqualTo(1);
    }

    /**
     * Verifies that list by id not found.
     */
    @Test
    void listByIdNotFound() {
        when(service.findById(99)).thenReturn(Mono.empty());
        client.get().uri("/api/v2/students/99").exchange().expectStatus().isNotFound();
    }

    /**
     * Verifies that save returns created.
     */
    @Test
    void saveReturnsCreated() {
        when(service.save(any(Student.class))).thenReturn(Mono.just(build(5)));
        client.post().uri("/api/v2/students/save")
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
        client.put().uri("/api/v2/students/update")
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
        client.delete().uri("/api/v2/students/delete/1").exchange().expectStatus().isNoContent();
    }

    /**
     * Verifies that delete missing returns not found.
     */
    @Test
    void deleteMissingReturnsNotFound() {
        when(service.findById(99)).thenReturn(Mono.empty());
        client.delete().uri("/api/v2/students/delete/99").exchange().expectStatus().isNotFound();
    }

    /**
     * Verifies that update of a missing element returns not found.
     */
    @Test
    void updateMissingReturnsNotFound() {
        when(service.findById(99)).thenReturn(Mono.empty());
        client.put().uri("/api/v2/students/update")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"studentId\":99,\"name\":\"Maria\",\"surnames\":\"Lopez\",\"curp\":\"AAAA11122AAA\",\"age\":20}")
                .exchange()
                .expectStatus().isNotFound();
    }

    /**
     * Verifies that a non positive or non numeric id is rejected with 400 before reaching the service.
     */
    @ParameterizedTest(name = "id \"{0}\" is rejected")
    @ValueSource(strings = {"0", "-5", "abc"})
    void invalidIdsAreRejectedWithBadRequest(String id) {
        client.get().uri("/api/v2/students/" + id).exchange().expectStatus().isBadRequest();
        client.delete().uri("/api/v2/students/delete/" + id).exchange().expectStatus().isBadRequest();
        org.mockito.Mockito.verifyNoInteractions(service);
    }
}

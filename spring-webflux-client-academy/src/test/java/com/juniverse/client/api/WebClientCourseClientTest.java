package com.juniverse.client.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.juniverse.client.StubWebClient;
import com.juniverse.client.dto.CoursesDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.test.StepVerifier;

/**
 * @author ajuarez
 */
class WebClientCourseClientTest {

    /**
     * Builds a sample instance or the object under test.
     */
    private WebClientCourseClient build(StubWebClient stub) {
        return new WebClientCourseClient(stub.client);
    }

    /**
     * Verifies that get all returns list.
     */
    @Test
    void getAllReturnsList() {
        var stub = new StubWebClient(200, "[{\"coursesId\":1,\"name\":\"Mat\",\"status\":true},{\"coursesId\":2,\"name\":\"Fis\",\"status\":true}]");
        StepVerifier.create(build(stub).getAllCourses()).expectNextCount(2).verifyComplete();
        assertEquals(HttpMethod.GET, stub.lastRequest.get().method());
        assertEquals("/courses", stub.lastRequest.get().url().getPath());
    }

    /**
     * Verifies that get by id returns element.
     */
    @Test
    void getByIdReturnsElement() {
        var stub = new StubWebClient(200, "{\"coursesId\":1,\"name\":\"Matematicas\",\"acronym\":\"MAT\",\"status\":true}");
        StepVerifier.create(build(stub).getCourse(1))
                .expectNextMatches(d -> d.getCoursesId() == 1)
                .verifyComplete();
        assertEquals("/courses/1", stub.lastRequest.get().url().getPath());
    }

    /**
     * Verifies that get by id propagates not found.
     */
    @Test
    void getByIdPropagatesNotFound() {
        var stub = new StubWebClient(404, null);
        StepVerifier.create(build(stub).getCourse(9))
                .expectError(WebClientResponseException.NotFound.class).verify();
    }

    /**
     * Verifies that save posts to save endpoint.
     */
    @Test
    void savePostsToSaveEndpoint() {
        var stub = new StubWebClient(200, "{\"coursesId\":1,\"name\":\"Matematicas\",\"acronym\":\"MAT\",\"status\":true}");
        StepVerifier.create(build(stub).saveCourse(CoursesDTO.builder().name("x").build()))
                .expectNextCount(1).verifyComplete();
        assertEquals(HttpMethod.POST, stub.lastRequest.get().method());
        assertEquals("/courses/save", stub.lastRequest.get().url().getPath());
    }

    /**
     * Verifies that update puts to update endpoint.
     */
    @Test
    void updatePutsToUpdateEndpoint() {
        var stub = new StubWebClient(200, "{\"coursesId\":1,\"name\":\"Matematicas\",\"acronym\":\"MAT\",\"status\":true}");
        StepVerifier.create(build(stub).updateCourse(CoursesDTO.builder().name("x").build()))
                .expectNextCount(1).verifyComplete();
        assertEquals(HttpMethod.PUT, stub.lastRequest.get().method());
        assertEquals("/courses/update", stub.lastRequest.get().url().getPath());
    }

    /**
     * Verifies that delete calls delete endpoint.
     */
    @Test
    void deleteCallsDeleteEndpoint() {
        var stub = new StubWebClient(204, null);
        StepVerifier.create(build(stub).deleteCourse(3)).verifyComplete();
        assertEquals(HttpMethod.DELETE, stub.lastRequest.get().method());
        assertEquals("/courses/delete/3", stub.lastRequest.get().url().getPath());
    }
}

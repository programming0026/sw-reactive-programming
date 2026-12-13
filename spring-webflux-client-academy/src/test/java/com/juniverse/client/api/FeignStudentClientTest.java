package com.juniverse.client.api;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.juniverse.client.StubServer;
import com.juniverse.client.dto.StudentDTO;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import reactor.test.StepVerifier;

/** Exercises the reactive Feign client against a local stub server.
 * @author ajuarez
 * */
@SpringBootTest(properties = "spring.main.web-application-type=reactive")
class FeignStudentClientTest {

    /** Shared stub server that plays the remote students API. */
    private static final StubServer SERVER = new StubServer();

    /** Feign client under test, pointed at the stub server. */
    @Autowired
    private FeignStudentClient client;

    /**
     * Points the client to the stub server.
     */
    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("academy.service.url.v2", SERVER::url);
        registry.add("academy.service.url", SERVER::url);
    }

    /**
     * Stops the stub server.
     */
    @AfterAll
    static void tearDown() {
        SERVER.close();
    }

    /**
     * Verifies that get all calls the list endpoint and maps every element.
     */
    @Test
    void getAll() {
        SERVER.respond(200, "[{\"studentId\":1,\"name\":\"A\",\"status\":true},{\"studentId\":2,\"name\":\"B\",\"status\":true}]");
        StepVerifier.create(client.getAllStudents()).expectNextCount(2).verifyComplete();
        SERVER.await("GET", "/students");
    }

    /**
     * Verifies that get by id sends the id in the path.
     */
    @Test
    void getById() {
        SERVER.respond(200, "{\"studentId\":1,\"name\":\"A\",\"status\":true}");
        StepVerifier.create(client.getStudent(1)).expectNextCount(1).verifyComplete();
        SERVER.await("GET", "/students/1");
    }

    /**
     * Verifies that save posts the body as JSON to the save endpoint.
     */
    @Test
    void save() {
        SERVER.respond(200, "{\"studentId\":1,\"name\":\"A\",\"status\":true}");
        StepVerifier.create(client.saveStudent(StudentDTO.builder().name("x").build())).expectNextCount(1).verifyComplete();
        assertNotNull(SERVER.await("POST", "/students/save", "\"name\":\"x\""));
    }

    /**
     * Verifies that update puts the body to the update endpoint.
     */
    @Test
    void update() {
        SERVER.respond(200, "{\"studentId\":1,\"name\":\"A\",\"status\":true}");
        StepVerifier.create(client.updateStudent(StudentDTO.builder().name("x").build())).expectNextCount(1).verifyComplete();
        SERVER.await("PUT", "/students/update");
    }

    /**
     * Verifies that delete calls the delete endpoint with the id.
     */
    @Test
    void delete() {
        SERVER.respond(204, "");
        StepVerifier.create(client.deleteStudent(3)).verifyComplete();
        SERVER.await("DELETE", "/students/delete/3");
    }
}

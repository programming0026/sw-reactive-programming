package com.juniverse.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.webflux.error.DefaultErrorAttributes;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.test.web.reactive.server.HttpHandlerConnector;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.adapter.WebHttpHandlerBuilder;
import reactor.core.publisher.Mono;

import java.io.Serial;

/** Verifies how every kind of failure is rendered by the global error handler.
 * @author ajuarez
 * */
class GlobalErrorWebExceptionHandlerTest {

    /** Failure that maps to 400 without being a {@link ResponseStatusException}. */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    private static class CustomBadRequest extends RuntimeException {
        @Serial
        private static final long serialVersionUID = 1L;
    }

    /** Exception that the test route throws to exercise the error handler. */
    private Throwable failure;
    /** Test client bound to the controller that uses the error handler. */
    private WebTestClient client;

    /**
     * Wires the handler in a minimal web handler chain that always fails with {@code failure}.
     */
    @BeforeEach
    void setUp() throws Exception {
        var handler = new GlobalErrorWebExceptionHandler(new DefaultErrorAttributes(),
                new WebProperties(), new GenericApplicationContext(), ServerCodecConfigurer.create());
        handler.afterPropertiesSet();
        var httpHandler = WebHttpHandlerBuilder
                .webHandler(exchange -> Mono.error(failure))
                .exceptionHandler(handler)
                .build();
        client = WebTestClient.bindToServer(new HttpHandlerConnector(httpHandler))
                .baseUrl("http://localhost").build();
    }

    /**
     * Verifies that a status exception with 400 is rendered as 400 with its message.
     */
    @Test
    void badRequestStatusExceptionIsRenderedAs400() {
        failure = new ResponseStatusException(HttpStatus.BAD_REQUEST, "The id 0 is not valid");
        client.get().uri("/x").exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.exception").value(m -> org.junit.jupiter.api.Assertions
                        .assertTrue(m.toString().contains("The id 0 is not valid")))
                .jsonPath("$.timestamp").exists();
    }

    /**
     * Verifies that a 400 that is not a status exception gets the generic message.
     */
    @Test
    void otherBadRequestGetsGenericMessage() {
        failure = new CustomBadRequest();
        client.get().uri("/x").exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.exception").isEqualTo("Incorrect request");
    }

    /**
     * Verifies that an unexpected exception is rendered as 500 with its message.
     */
    @Test
    void unexpectedExceptionIsRenderedAs500() {
        failure = new IllegalStateException("boom");
        client.get().uri("/x").exchange()
                .expectStatus().is5xxServerError()
                .expectBody()
                .jsonPath("$.status").isEqualTo(500)
                .jsonPath("$.exception").isEqualTo("boom");
    }

    /**
     * Verifies that any other status is rendered as 409 keeping the original status in the body.
     */
    @Test
    void otherStatusIsRenderedAs409() {
        failure = new ResponseStatusException(HttpStatus.NOT_FOUND, "nothing here");
        client.get().uri("/x").exchange()
                .expectStatus().isEqualTo(HttpStatus.CONFLICT)
                .expectBody()
                .jsonPath("$.status").isEqualTo("404");
    }
}

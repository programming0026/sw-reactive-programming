package com.juniverse.util;

import java.util.Set;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import lombok.AllArgsConstructor;

/**
 * The Class RequestValidator.
 *
 * @author ajuarez
 */
@Component
@AllArgsConstructor
@Slf4j
public class RequestValidator {

    /** Message returned when an id is not a positive number (same text as the annotated API). */
    private static final String ID_MESSAGE = "The id must be a positive number";

    /**
     * The validador.
     */
    private final Validator validador;

    /**
     * Validates the object with Bean Validation and emits it, or fails with 400 Bad Request when it is null or invalid.
     *
     * @param <T> the generic type
     * @param obj the obj
     * @return a {@code Mono} that emits the result
     */
    public <T> Mono<T> validate(T obj) {

        if (obj == null) {
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST));
        }

        Set<ConstraintViolation<T>> violations = this.validador.validate(obj);
        if (violations == null || violations.isEmpty()) {
            return Mono.just(obj);
        }

        return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST));
    }

    /**
     * Parses a path variable as an id and emits it, or fails with 400 Bad Request when it is not a positive integer.
     *
     * @param id the raw path variable
     * @return a {@code Mono} that emits the positive id
     */
    public Mono<Integer> validateId(String id) {
        try {
            int value = Integer.parseInt(id);
            if (value > 0) {
                return Mono.just(value);
            }
        } catch (NumberFormatException ex) {
            log.error("Error: {}", ex.getMessage());
        }
        return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, ID_MESSAGE));
    }
}

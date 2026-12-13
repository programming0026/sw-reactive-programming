package com.juniverse.util;

import com.juniverse.model.Student;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.test.StepVerifier;

/**
 * @author ajuarez
 */
class RequestValidatorTest {

    /** Validator under test, built with a real bean validator. */
    private final RequestValidator validator = new RequestValidator(
            Validation.buildDefaultValidatorFactory().getValidator());

    /**
     * Builds a sample student with the given name.
     */
    private Student student(String name) {
        Student s = new Student();
        s.setName(name);
        s.setSurnames("Lopez");
        s.setCurp("AAAA11122AAA");
        s.setAge(20);
        return s;
    }

    /**
     * Verifies that valid object is returned.
     */
    @Test
    void validObjectIsReturned() {
        Student s = student("Ana");
        StepVerifier.create(validator.validate(s)).expectNext(s).verifyComplete();
    }

    /**
     * Verifies that invalid object fails with bad request.
     */
    @Test
    void invalidObjectFailsWithBadRequest() {
        StepVerifier.create(validator.validate(student("A")))
                .expectErrorMatches(e -> e instanceof ResponseStatusException r
                        && r.getStatusCode() == HttpStatus.BAD_REQUEST)
                .verify();
    }

    /**
     * Verifies that null fails with bad request.
     */
    @Test
    void nullFailsWithBadRequest() {
        StepVerifier.create(validator.validate(null))
                .expectError(ResponseStatusException.class).verify();
    }

    /**
     * Verifies that a positive numeric id is parsed.
     */
    @Test
    void positiveIdIsParsed() {
        StepVerifier.create(validator.validateId("7")).expectNext(7).verifyComplete();
    }

    /**
     * Verifies that zero, negative and non numeric ids fail with 400 and the shared message.
     */
    @ParameterizedTest(name = "id \"{0}\" is rejected")
    @ValueSource(strings = {"0", "-5", "abc", "", "1.5"})
    void invalidIdsFailWithBadRequest(String id) {
        StepVerifier.create(validator.validateId(id))
                .expectErrorMatches(e -> e instanceof ResponseStatusException r
                        && r.getStatusCode() == HttpStatus.BAD_REQUEST
                        && "The id must be a positive number".equals(r.getReason()))
                .verify();
    }
}

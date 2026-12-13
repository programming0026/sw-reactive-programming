package com.juniverse.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

/**
 * @author ajuarez
 */
class ModelValidationTest {

    /** Bean validator that checks the constraint annotations of the models. */
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    /**
     * Verifies that valid student has no violations.
     */
    @Test
    void validStudentHasNoViolations() {
        Student s = new Student();
        s.setName("Ana");
        s.setSurnames("Lopez");
        s.setCurp("AAAA11122AAA");
        s.setAge(20);
        assertTrue(validator.validate(s).isEmpty());
    }

    /**
     * Verifies that student without data has violations.
     */
    @Test
    void studentWithoutDataHasViolations() {
        assertEquals(4, validator.validate(new Student()).size());
    }

    /**
     * Verifies that valid course has no violations.
     */
    @Test
    void validCourseHasNoViolations() {
        Courses c = new Courses();
        c.setName("Matematicas");
        c.setAcronym("MAT");
        c.setStatus(true);
        assertTrue(validator.validate(c).isEmpty());
    }

    /**
     * Verifies that course with long acronym has violation.
     */
    @Test
    void courseWithLongAcronymHasViolation() {
        Courses c = new Courses();
        c.setName("Matematicas");
        c.setAcronym("MATEMATICAS");
        assertEquals(1, validator.validate(c).size());
    }
}

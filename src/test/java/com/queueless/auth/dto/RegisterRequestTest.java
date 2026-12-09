
package com.queueless.auth.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

class RegisterRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {

        validatorFactory =
                Validation.buildDefaultValidatorFactory();

        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void shouldAcceptValidRegistrationRequest() {

        // Arrange
        RegisterRequest request = new RegisterRequest(
                "Test User",
                "test@example.com",
                "TestPassword123",
                "9999999999"
        );

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations =
                validator.validate(request);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectBlankName() {

        RegisterRequest request = new RegisterRequest(
                " ",
                "test@example.com",
                "TestPassword123",
                null
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath()
                        .toString().equals("name")
        ));
    }

    @Test
    void shouldRejectInvalidEmail() {

        RegisterRequest request = new RegisterRequest(
                "Test User",
                "invalid-email",
                "TestPassword123",
                null
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath()
                        .toString().equals("email")
        ));
    }

    @Test
    void shouldRejectShortPassword() {

        RegisterRequest request = new RegisterRequest(
                "Test User",
                "test@example.com",
                "abc123",
                null
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath()
                        .toString().equals("password")
        ));
    }

    @Test
    void shouldAcceptNullPhone() {

        RegisterRequest request = new RegisterRequest(
                "Test User",
                "test@example.com",
                "TestPassword123",
                null
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldNotExposePasswordInToString() {

        RegisterRequest request = new RegisterRequest(
                "Test User",
                "test@example.com",
                "TestPassword123",
                null
        );

        String result = request.toString();

        assertFalse(result.contains("TestPassword123"));

        assertEquals(
                "RegisterRequest[password=REDACTED]",
                result
        );
    }
}

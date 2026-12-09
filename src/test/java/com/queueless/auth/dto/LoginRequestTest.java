
package com.queueless.auth.dto;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

class LoginRequestTest {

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
    void shouldAcceptValidLoginRequest() {

        LoginRequest request = new LoginRequest(
                "test@example.com",
                "TestPassword123"
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankEmail() {

        LoginRequest request = new LoginRequest(
                " ",
                "TestPassword123"
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath()
                        .toString().equals("email")
        ));
    }

    @Test
    void shouldRejectInvalidEmail() {

        LoginRequest request = new LoginRequest(
                "invalid-email",
                "TestPassword123"
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath()
                        .toString().equals("email")
        ));
    }

    @Test
    void shouldRejectBlankPassword() {

        LoginRequest request = new LoginRequest(
                "test@example.com",
                " "
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath()
                        .toString().equals("password")
        ));
    }

    @Test
    void shouldRejectPasswordExceedingMaximumLength() {

        LoginRequest request = new LoginRequest(
                "test@example.com",
                "a".repeat(65)
        );

        var violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath()
                        .toString().equals("password")
        ));
    }

    @Test
    void shouldAcceptPasswordAtMaximumLength() {

        LoginRequest request = new LoginRequest(
                "test@example.com",
                "a".repeat(64)
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldNotEnforceRegistrationMinimumLength() {

        LoginRequest request = new LoginRequest(
                "test@example.com",
                "abc"
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldNotExposePasswordInToString() {

        String password = "TestPassword123";

        LoginRequest request = new LoginRequest(
                "test@example.com",
                password
        );

        assertFalse(request.toString().contains(password));
        assertTrue(request.toString().contains("REDACTED"));
    }
}

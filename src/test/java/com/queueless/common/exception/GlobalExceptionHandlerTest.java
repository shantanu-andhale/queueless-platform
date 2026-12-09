package com.queueless.common.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.queueless.auth.dto.RegisterRequest;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(new TestController())
                .setControllerAdvice(
                        new GlobalExceptionHandler()
                )
                .build();
    }

    @RestController
    static class TestController {

        @GetMapping("/test/unexpected")
        public void throwUnexpectedException() {

            throw new IllegalStateException(
                    "Sensitive internal information"
            );
        }

        @GetMapping("/test/not-found")
        public void throwResourceNotFoundException() {

            throw new ResourceNotFoundException(
                    "User not found"
            );
        }

        @GetMapping("/test/conflict")
        public void throwResourceConflictException() {

            throw new ResourceConflictException(
                    "Queue session is already closed"
            );
        }

        @GetMapping("/test/duplicate-email")
        public void throwEmailAlreadyExistsException() {

            throw new EmailAlreadyExistsException();
        }

        @PostMapping(
                value = "/test/register",
                consumes = MediaType.APPLICATION_JSON_VALUE
        )
        public void register(
                @Valid @RequestBody RegisterRequest request) {

            // No business logic is required.
            // This endpoint exists only for testing
            // request deserialization and validation.
        }

    }



    @Test
    void shouldHandleUnexpectedException() throws Exception {

        mockMvc.perform(get("/test/unexpected"))

                .andExpect(status().isInternalServerError())

                .andExpect(jsonPath("$.success").value(false))

                .andExpect(jsonPath("$.status").value(500))

                .andExpect(jsonPath("$.errorCode")
                        .value("INTERNAL_SERVER_ERROR"))

                .andExpect(jsonPath("$.message")
                        .value("An unexpected error occurred. Please try again later."))

                .andExpect(jsonPath("$.path")
                        .value("/test/unexpected"))

                .andExpect(jsonPath("$.timestamp").isNotEmpty())

                .andExpect(jsonPath("$.fieldErrors").isEmpty())

                .andExpect(jsonPath("$.trace").doesNotExist())

                .andExpect(content().string(
                        org.hamcrest.Matchers.not(
                                org.hamcrest.Matchers.containsString(
                                        "Sensitive internal information"
                                )
                        )
                ));
    }

    @Test
    void shouldHandleResourceNotFoundException()
            throws Exception {

        mockMvc.perform(get("/test/not-found"))

                .andExpect(status().isNotFound())

                .andExpect(jsonPath("$.success")
                        .value(false))

                .andExpect(jsonPath("$.status")
                        .value(404))

                .andExpect(jsonPath("$.errorCode")
                        .value("RESOURCE_NOT_FOUND"))

                .andExpect(jsonPath("$.message")
                        .value("User not found"))

                .andExpect(jsonPath("$.path")
                        .value("/test/not-found"))

                .andExpect(jsonPath("$.timestamp")
                        .isNotEmpty())

                .andExpect(jsonPath("$.fieldErrors")
                        .isEmpty());
    }

    @Test
    void shouldHandleResourceConflictException()
            throws Exception {

        mockMvc.perform(get("/test/conflict"))

                .andExpect(status().isConflict())

                .andExpect(jsonPath("$.success")
                        .value(false))

                .andExpect(jsonPath("$.status")
                        .value(409))

                .andExpect(jsonPath("$.errorCode")
                        .value("RESOURCE_CONFLICT"))

                .andExpect(jsonPath("$.message")
                        .value("Queue session is already closed"))

                .andExpect(jsonPath("$.path")
                        .value("/test/conflict"))

                .andExpect(jsonPath("$.timestamp")
                        .isNotEmpty())

                .andExpect(jsonPath("$.fieldErrors")
                        .isEmpty());
    }

    @Test
    void shouldHandleEmailAlreadyExistsException()
            throws Exception {

        mockMvc.perform(get("/test/duplicate-email"))

                .andExpect(status().isConflict())

                .andExpect(jsonPath("$.success")
                        .value(false))

                .andExpect(jsonPath("$.status")
                        .value(409))

                .andExpect(jsonPath("$.errorCode")
                        .value("EMAIL_ALREADY_EXISTS"))

                .andExpect(jsonPath("$.message")
                        .isNotEmpty())

                .andExpect(jsonPath("$.path")
                        .value("/test/duplicate-email"))

                .andExpect(jsonPath("$.timestamp")
                        .isNotEmpty())

                .andExpect(jsonPath("$.fieldErrors")
                        .isEmpty());
    }

    @Test
    void shouldHandleValidationFailure()
            throws Exception {

        // Arrange
        String json = """
                {
                    "name": "",
                    "email": "invalid-email",
                    "password": "abc123"
                }
                """;

        // Act and Assert
        mockMvc.perform(
                post("/test/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        )
                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.success")
                        .value(false))

                .andExpect(jsonPath("$.status")
                        .value(400))

                .andExpect(jsonPath("$.errorCode")
                        .value("VALIDATION_FAILED"))

                .andExpect(jsonPath("$.path")
                        .value("/test/register"))

                .andExpect(jsonPath("$.fieldErrors.name")
                        .value("Name is required"))

                .andExpect(jsonPath("$.fieldErrors.email")
                        .value("Enter a valid email address"))

                .andExpect(jsonPath("$.fieldErrors.password")
                        .value("Password must contain 8 to 64 characters"))

                .andExpect(jsonPath("$.timestamp")
                        .isNotEmpty())

                .andExpect(content().string(
                        org.hamcrest.Matchers.not(
                                org.hamcrest.Matchers.containsString(
                                        "abc123"
                                )
                        )
                ));
    }

    @Test
    void shouldHandleMalformedJson()
            throws Exception {

        // Arrange: deliberately incomplete JSON
        String json = """
                {
                    "name": "Test User",
                    "email": "test@example.com",
                    "password": "SensitiveTestPassword123"
                """;

        // Act and Assert
        mockMvc.perform(
                post("/test/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        )
                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.success")
                        .value(false))

                .andExpect(jsonPath("$.status")
                        .value(400))

                .andExpect(jsonPath("$.errorCode")
                        .value("MALFORMED_REQUEST"))

                .andExpect(jsonPath("$.message")
                        .isNotEmpty())

                .andExpect(jsonPath("$.path")
                        .value("/test/register"))

                .andExpect(jsonPath("$.fieldErrors")
                        .isEmpty())

                .andExpect(jsonPath("$.timestamp")
                        .isNotEmpty())

                .andExpect(content().string(
                        org.hamcrest.Matchers.not(
                                org.hamcrest.Matchers.containsString(
                                        "SensitiveTestPassword123"
                                )
                        )
                ));
    }

    @Test
    void shouldHandleMissingRequestBody()
            throws Exception {

        mockMvc.perform(
                post("/test/register")
                        .contentType(MediaType.APPLICATION_JSON)
        )
                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.success")
                        .value(false))

                .andExpect(jsonPath("$.status")
                        .value(400))

                .andExpect(jsonPath("$.errorCode")
                        .value("MALFORMED_REQUEST"))

                .andExpect(jsonPath("$.message")
                        .isNotEmpty())

                .andExpect(jsonPath("$.path")
                        .value("/test/register"))

                .andExpect(jsonPath("$.fieldErrors")
                        .isEmpty())

                .andExpect(jsonPath("$.timestamp")
                        .isNotEmpty());
    }

    @Test
    void shouldPreserveMethodNotAllowed()
            throws Exception {

        mockMvc.perform(
                get("/test/register")
        )
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string(
                        "Allow",
                        org.hamcrest.Matchers.containsString("POST")
                ));
    }

    @Test
    void shouldPreserveUnsupportedMediaType()
            throws Exception {

        mockMvc.perform(
                post("/test/register")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Invalid content type")
        )
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void shouldPreserveNotFoundForUnknownEndpoint()
            throws Exception {

        mockMvc.perform(
                get("/test/non-existent-endpoint")
        )
                .andExpect(status().isNotFound());
    }



}

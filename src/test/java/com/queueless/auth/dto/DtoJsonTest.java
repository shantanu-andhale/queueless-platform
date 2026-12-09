
package com.queueless.auth.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import com.queueless.user.dto.UserResponse;
import com.queueless.user.enums.PlatformRole;
import com.queueless.user.enums.UserStatus;

class DtoJsonTest {

    private final JsonMapper jsonMapper =
            JsonMapper.builder().build();

    @Test
    void shouldDeserializeRegisterRequest() {

        // Arrange
        String json = """
                {
                    "name": "Test User",
                    "email": "test@example.com",
                    "password": "TestPassword123",
                    "phone": "9999999999"
                }
                """;

        // Act
        RegisterRequest request =
                jsonMapper.readValue(
                        json,
                        RegisterRequest.class
                );

        // Assert
        assertEquals("Test User", request.name());

        assertEquals(
                "test@example.com",
                request.email()
        );

        assertEquals(
                "TestPassword123",
                request.password()
        );

        assertEquals(
                "9999999999",
                request.phone()
        );
    }

    @Test
    void shouldDeserializeLoginRequest() {

        // Arrange
        String json = """
                {
                    "email": "test@example.com",
                    "password": "TestPassword123"
                }
                """;

        // Act
        LoginRequest request =
                jsonMapper.readValue(
                        json,
                        LoginRequest.class
                );

        // Assert
        assertEquals(
                "test@example.com",
                request.email()
        );

        assertEquals(
                "TestPassword123",
                request.password()
        );
    }

    @Test
    void shouldSerializeUserResponseWithoutPassword() {

        // Arrange
    	Instant now =
    	        Instant.parse("2026-12-09T15:30:00Z");

        UserResponse response = new UserResponse(
                1L,
                "Test User",
                "test@example.com",
                "9999999999",
                PlatformRole.USER,
                UserStatus.ACTIVE,
                now,
                now
        );

        // Act
        String json =
                jsonMapper.writeValueAsString(response);

        JsonNode jsonNode =
                jsonMapper.readTree(json);

        // Assert
        assertEquals(
                1L,
                jsonNode.get("id").asLong()
        );

        assertEquals(
                "Test User",
                jsonNode.get("name").stringValue()
        );

        assertEquals(
                "test@example.com",
                jsonNode.get("email").stringValue()
        );

        assertEquals(
                "9999999999",
                jsonNode.get("phone").stringValue()
        );

        assertEquals(
                "USER",
                jsonNode.get("platformRole").stringValue()
        );

        assertEquals(
                "ACTIVE",
                jsonNode.get("status").stringValue()
        );

        assertEquals(
                "2026-12-09T15:30:00Z",
                jsonNode.get("createdAt").stringValue()
        );

        assertEquals(
                "2026-12-09T15:30:00Z",
                jsonNode.get("updatedAt").stringValue()
        );

        assertFalse(jsonNode.has("password"));
        assertFalse(jsonNode.has("passwordHash"));

        assertEquals(8, jsonNode.size());
    }
}

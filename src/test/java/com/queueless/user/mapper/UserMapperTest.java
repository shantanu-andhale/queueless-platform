package com.queueless.user.mapper;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.queueless.user.dto.UserResponse;
import com.queueless.user.entity.User;
import com.queueless.user.enums.PlatformRole;
import com.queueless.user.enums.UserStatus;

class UserMapperTest {

    @Test
    void shouldMapUserToUserResponse() {

        // Arrange
        User user = new User(
                "Test User",
                "test@example.com",
                "dummy-test-hash",
                "9999999999"
        );

        // Act
        UserResponse response =
                UserMapper.toResponse(user);

        // Assert
        assertNotNull(response);

        assertEquals(user.getId(), response.id());
        assertEquals(user.getName(), response.name());
        assertEquals(user.getEmail(), response.email());
        assertEquals(user.getPhone(), response.phone());

        assertEquals(PlatformRole.USER,
                response.platformRole());

        assertEquals(UserStatus.ACTIVE,
                response.status());

        assertNull(response.createdAt());
        assertNull(response.updatedAt());
    }

    @Test
    void shouldMapUserWithNullPhone() {

        // Arrange
        User user = new User(
                "Test User",
                "test@example.com",
                "dummy-test-hash",
                null
        );

        // Act
        UserResponse response =
                UserMapper.toResponse(user);

        // Assert
        assertNull(response.phone());
    }

    @Test
    void shouldNotExposePasswordFields() {

        // Act
        boolean containsPasswordField =
                Arrays.stream(
                        UserResponse.class.getRecordComponents()
                )
                .anyMatch(component ->
                        component.getName()
                                .toLowerCase(java.util.Locale.ROOT)
                                .contains("password")
                );

        // Assert
        assertFalse(containsPasswordField);
    }
    
    @Test
    void shouldConvertTimestampsToUtcInstants() {

        // Arrange
        User user = mock(User.class);

        when(user.getCreatedAt()).thenReturn(
                LocalDateTime.of(2026, 12, 9, 15, 30)
        );

        when(user.getUpdatedAt()).thenReturn(
                LocalDateTime.of(2026, 12, 9, 16, 45)
        );

        // Act
        UserResponse response =
                UserMapper.toResponse(user);

        // Assert
        assertEquals(
                Instant.parse("2026-12-09T15:30:00Z"),
                response.createdAt()
        );

        assertEquals(
                Instant.parse("2026-12-09T16:45:00Z"),
                response.updatedAt()
        );
    }
    
}
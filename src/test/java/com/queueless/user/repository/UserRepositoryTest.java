package com.queueless.user.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.queueless.user.entity.User;
import com.queueless.user.enums.PlatformRole;
import com.queueless.user.enums.UserStatus;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void verifyTestDatabase() {

        String databaseName = (String) entityManager
                .createNativeQuery("SELECT DATABASE()")
                .getSingleResult();

        assertEquals("queueless_test_db", databaseName);
    }

    @Test
    void shouldSaveAndRetrieveUser() {

        // Arrange
        User user = new User(
                "Test User",
                "test@example.com",
                "dummy-test-hash",
                "9999999999"
        );

        // Act
        User savedUser = userRepository.saveAndFlush(user);

        Long userId = savedUser.getId();

        entityManager.clear();

        Optional<User> result =
                userRepository.findById(userId);

        // Assert
        assertNotNull(userId);
        assertTrue(result.isPresent());

        User retrievedUser = result.orElseThrow();

        assertEquals("Test User", retrievedUser.getName());
        assertEquals("test@example.com", retrievedUser.getEmail());
        assertEquals("dummy-test-hash", retrievedUser.getPasswordHash());
        assertEquals("9999999999", retrievedUser.getPhone());

        assertEquals(PlatformRole.USER,
                retrievedUser.getPlatformRole());

        assertEquals(UserStatus.ACTIVE,
                retrievedUser.getStatus());

        assertNotNull(retrievedUser.getCreatedAt());
        assertNotNull(retrievedUser.getUpdatedAt());
    }
}

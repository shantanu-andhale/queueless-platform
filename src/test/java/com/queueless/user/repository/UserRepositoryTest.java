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
import org.springframework.dao.DataIntegrityViolationException;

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
    
    @Test
    void shouldFindUserByEmail() {

        // Arrange
        User user = new User(
                "Email Test User",
                "emailtest@example.com",
                "dummy-test-hash",
                null
        );

        userRepository.saveAndFlush(user);

        entityManager.clear();

        // Act
        Optional<User> result =
                userRepository.findByEmail(
                        "emailtest@example.com"
                );

        // Assert
        assertTrue(result.isPresent());

        User retrievedUser = result.orElseThrow();

        assertEquals("Email Test User",
                retrievedUser.getName());

        assertEquals("emailtest@example.com",
                retrievedUser.getEmail());
    }
    
    @Test
    void shouldReturnEmptyWhenEmailDoesNotExist() {

        // Act
        Optional<User> result =
                userRepository.findByEmail(
                        "nonexistent@example.com"
                );

        // Assert
        assertTrue(result.isEmpty());
    }
    
    @Test
    void shouldCheckWhetherEmailExists() {

        // Arrange
        User user = new User(
                "Existence Test User",
                "exists@example.com",
                "dummy-test-hash",
                null
        );

        userRepository.saveAndFlush(user);

        entityManager.clear();

        // Act and Assert
        assertTrue(
                userRepository.existsByEmail(
                        "exists@example.com"
                )
        );

        assertFalse(
                userRepository.existsByEmail(
                        "missing@example.com"
                )
        );
    }
    
    @Test
    void shouldRejectDuplicateEmail() {

        // Arrange
        User firstUser = new User(
                "First User",
                "duplicate@example.com",
                "dummy-test-hash",
                null
        );

        userRepository.saveAndFlush(firstUser);

        User secondUser = new User(
                "Second User",
                "duplicate@example.com",
                "another-dummy-hash",
                null
        );

        // Act and Assert
        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(secondUser)
        );
    }
    
    
    
}


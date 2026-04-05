package com.taskmanager.service;

import com.taskmanager.model.User;
import com.taskmanager.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registerUser_ShouldEncodePasswordAndSave() {
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@test.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("$2a$hashed");
        User saved = new User("Alice", "alice", "alice@test.com", "$2a$hashed", User.Role.MEMBER);
        saved.setId(1L);
        when(userRepository.save(any(User.class))).thenReturn(saved);

        User result = userService.registerUser("Alice", "alice", "alice@test.com", "password", User.Role.MEMBER);

        assertNotNull(result);
        assertEquals("alice", result.getUsername());
        verify(passwordEncoder, times(1)).encode("password");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerUser_WithExistingUsername_ShouldThrow() {
        when(userRepository.existsByUsername("alice")).thenReturn(true);

        assertThrows(RuntimeException.class,
            () -> userService.registerUser("Alice", "alice", "new@test.com", "pw", User.Role.MEMBER));
    }

    @Test
    void findByUsername_WhenExists_ShouldReturn() {
        User user = new User("Bob", "bob", "bob@test.com", "pw", User.Role.MEMBER);
        when(userRepository.findByUsername("bob")).thenReturn(Optional.of(user));

        Optional<User> result = userService.findByUsername("bob");

        assertTrue(result.isPresent());
        assertEquals("bob", result.get().getUsername());
    }

    @Test
    void getInitials_ShouldReturnCorrectInitials() {
        User user = new User("John Doe", "jdoe", "jd@test.com", "pw", User.Role.MEMBER);
        assertEquals("JD", user.getInitials());
    }

    @Test
    void getInitials_SingleName_ShouldReturnFirst() {
        User user = new User("Alice", "alice", "a@test.com", "pw", User.Role.MEMBER);
        assertEquals("A", user.getInitials());
    }
}

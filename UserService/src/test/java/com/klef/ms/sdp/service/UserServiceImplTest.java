package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.RegisterRequest;
import com.klef.ms.sdp.dto.RegisterResponse;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.repository.UserRepository;
import com.klef.ms.sdp.security.JwtUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {

        userService =
                new UserServiceImpl(
                        userRepository,
                        passwordEncoder,
                        jwtUtil
                );
    }

    @Test
    void registerUserSuccessfully() {

        RegisterRequest request =
                new RegisterRequest();

        request.setUsername("user1");
        request.setEmail("user1@gmail.com");
        request.setPassword("password123");
        request.setRole("USER");

        when(
                userRepository
                        .existsByUsername("user1")
        ).thenReturn(false);

        when(
                userRepository
                        .existsByEmail(
                                "user1@gmail.com"
                        )
        ).thenReturn(false);

        when(
                passwordEncoder
                        .encode("password123")
        ).thenReturn("encodedPassword");

        User savedUser =
                new User(
                        1L,
                        "user1",
                        "user1@gmail.com",
                        "encodedPassword",
                        "USER"
                );

        when(
                userRepository
                        .save(any(User.class))
        ).thenReturn(savedUser);

        RegisterResponse response =
                userService.register(request);

        assertNotNull(response);

        assertEquals(
                "User registered successfully",
                response.getMessage()
        );

        assertEquals(
                "user1",
                response.getUsername()
        );

        assertEquals(
                "USER",
                response.getRole()
        );

        verify(userRepository)
                .save(any(User.class));
    }

    @Test
    void registerShouldRejectDuplicateUsername() {

        RegisterRequest request =
                new RegisterRequest();

        request.setUsername("user1");
        request.setEmail("user1@gmail.com");
        request.setPassword("password123");
        request.setRole("USER");

        when(
                userRepository
                        .existsByUsername("user1")
        ).thenReturn(true);

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () ->
                                userService
                                        .register(request)
                );

        assertEquals(
                "Username already exists",
                exception.getMessage()
        );

        verify(
                userRepository,
                never()
        ).save(any(User.class));
    }

    @Test
    void registerShouldRejectInvalidRole() {

        RegisterRequest request =
                new RegisterRequest();

        request.setUsername("user1");
        request.setEmail("user1@gmail.com");
        request.setPassword("password123");
        request.setRole("SUPERUSER");

        when(
                userRepository
                        .existsByUsername("user1")
        ).thenReturn(false);

        when(
                userRepository
                        .existsByEmail(
                                "user1@gmail.com"
                        )
        ).thenReturn(false);

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () ->
                                userService
                                        .register(request)
                );

        assertEquals(
                "Role must be USER or ADMIN",
                exception.getMessage()
        );
    }

    @Test
    void loginSuccessfully() {

        LoginRequest request =
                new LoginRequest();

        request.setUsername("user1");
        request.setPassword("password123");

        User user =
                new User(
                        10L,
                        "user1",
                        "user1@gmail.com",
                        "encodedPassword",
                        "USER"
                );

        when(
                userRepository
                        .findByUsername("user1")
        ).thenReturn(
                Optional.of(user)
        );

        when(
                passwordEncoder.matches(
                        "password123",
                        "encodedPassword"
                )
        ).thenReturn(true);

        when(
                jwtUtil.generateToken(
                        10L,
                        "user1",
                        "USER"
                )
        ).thenReturn(
                "sample.jwt.token"
        );

        UserResponse response =
                userService.login(request);

        assertNotNull(response);

        assertEquals(
                "sample.jwt.token",
                response.getToken()
        );

        assertEquals(
                10L,
                response.getUserId()
        );

        assertEquals(
                "user1",
                response.getUsername()
        );

        assertEquals(
                "USER",
                response.getRole()
        );
    }

    @Test
    void loginShouldRejectWrongPassword() {

        LoginRequest request =
                new LoginRequest();

        request.setUsername("user1");
        request.setPassword("wrongPassword");

        User user =
                new User(
                        10L,
                        "user1",
                        "user1@gmail.com",
                        "encodedPassword",
                        "USER"
                );

        when(
                userRepository
                        .findByUsername("user1")
        ).thenReturn(
                Optional.of(user)
        );

        when(
                passwordEncoder.matches(
                        "wrongPassword",
                        "encodedPassword"
                )
        ).thenReturn(false);

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () ->
                                userService.login(request)
                );

        assertEquals(
                "Invalid username or password",
                exception.getMessage()
        );
    }
}
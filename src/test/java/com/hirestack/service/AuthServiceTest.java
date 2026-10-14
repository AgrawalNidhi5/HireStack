package com.hirestack.service;

import com.hirestack.dto.AuthResponse;
import com.hirestack.dto.LoginRequest;
import com.hirestack.dto.RegisterRequest;
import com.hirestack.entity.Role;
import com.hirestack.entity.User;
import com.hirestack.repository.UserRepository;
import com.hirestack.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private User sampleStudent;
    private User sampleRecruiter;

    @BeforeEach
    void setUp() {
        sampleStudent = new User("Alice Student", "alice@test.com", "encodedPassword123", Role.STUDENT);
        sampleStudent.setId(10L);

        sampleRecruiter = new User("Bob Recruiter", "bob@test.com", "encodedPassword123", Role.RECRUITER);
        sampleRecruiter.setId(20L);
    }

    @Test
    @DisplayName("register() - Successfully registers a STUDENT and returns JWT")
    void register_Success_Student() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Alice Student");
        request.setEmail("alice@test.com");
        request.setPassword("Password@123");
        request.setRole("STUDENT");

        when(userRepository.existsByEmail("alice@test.com")).thenReturn(false);
        when(passwordEncoder.encode("Password@123")).thenReturn("encodedPassword123");
        when(userRepository.save(any(User.class))).thenReturn(sampleStudent);
        when(jwtService.generateToken("alice@test.com", "STUDENT")).thenReturn("mock-jwt-token-student");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("Registration successful", response.getMessage());
        assertEquals("alice@test.com", response.getEmail());
        assertEquals("STUDENT", response.getRole());
        assertEquals("mock-jwt-token-student", response.getToken());

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("register() - Successfully registers a RECRUITER and returns JWT")
    void register_Success_Recruiter() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Bob Recruiter");
        request.setEmail("bob@test.com");
        request.setPassword("Password@123");
        request.setRole("RECRUITER");

        when(userRepository.existsByEmail("bob@test.com")).thenReturn(false);
        when(passwordEncoder.encode("Password@123")).thenReturn("encodedPassword123");
        when(userRepository.save(any(User.class))).thenReturn(sampleRecruiter);
        when(jwtService.generateToken("bob@test.com", "RECRUITER")).thenReturn("mock-jwt-token-recruiter");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("RECRUITER", response.getRole());
        assertEquals("bob@test.com", response.getEmail());
        assertEquals("mock-jwt-token-recruiter", response.getToken());
    }

    @Test
    @DisplayName("register() - Throws 409 CONFLICT if email is already taken")
    void register_ThrowsConflict_WhenEmailExists() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Alice Student");
        request.setEmail("alice@test.com");
        request.setPassword("Password@123");
        request.setRole("STUDENT");

        when(userRepository.existsByEmail("alice@test.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                authService.register(request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertTrue(ex.getReason().contains("already registered"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("register() - Throws 403 FORBIDDEN if public user attempts ADMIN self-registration")
    void register_ThrowsForbidden_WhenRoleIsAdmin() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Malicious Actor");
        request.setEmail("hacker@test.com");
        request.setPassword("Password@123");
        request.setRole("ADMIN");

        when(userRepository.existsByEmail("hacker@test.com")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                authService.register(request));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        assertTrue(ex.getReason().contains("Public registration for ADMIN role is not permitted"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("register() - Throws 400 BAD REQUEST if role string is invalid")
    void register_ThrowsBadRequest_WhenRoleInvalid() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Unknown Role");
        request.setEmail("unknown@test.com");
        request.setPassword("Password@123");
        request.setRole("SUPERUSER");

        when(userRepository.existsByEmail("unknown@test.com")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                authService.register(request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertTrue(ex.getReason().contains("Invalid role"));
    }

    @Test
    @DisplayName("register() - Throws 400 BAD REQUEST if mandatory fields are missing")
    void register_ThrowsBadRequest_WhenFieldsMissing() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("");
        request.setPassword("123");
        request.setName("Test");
        request.setRole("STUDENT");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                authService.register(request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    @DisplayName("login() - Returns AuthResponse with JWT token when credentials match")
    void login_Success() {
        LoginRequest request = new LoginRequest("alice@test.com", "Password@123");

        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(sampleStudent));
        when(passwordEncoder.matches("Password@123", "encodedPassword123")).thenReturn(true);
        when(jwtService.generateToken("alice@test.com", "STUDENT")).thenReturn("mock-valid-login-jwt");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("Login successful", response.getMessage());
        assertEquals("alice@test.com", response.getEmail());
        assertEquals("mock-valid-login-jwt", response.getToken());
    }

    @Test
    @DisplayName("login() - Throws 401 UNAUTHORIZED when user is not found")
    void login_ThrowsUnauthorized_WhenUserNotFound() {
        LoginRequest request = new LoginRequest("ghost@test.com", "Password@123");

        when(userRepository.findByEmail("ghost@test.com")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                authService.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("Invalid email or password", ex.getReason());
    }

    @Test
    @DisplayName("login() - Throws 401 UNAUTHORIZED when password does not match BCrypt hash")
    void login_ThrowsUnauthorized_WhenPasswordIncorrect() {
        LoginRequest request = new LoginRequest("alice@test.com", "WrongPassword!");

        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(sampleStudent));
        when(passwordEncoder.matches("WrongPassword!", "encodedPassword123")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                authService.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("Invalid email or password", ex.getReason());
        verify(jwtService, never()).generateToken(anyString(), anyString());
    }

    @Test
    @DisplayName("getProfile() - Returns User entity for authenticated email")
    void getProfile_Success() {
        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(sampleStudent));

        User profile = authService.getProfile("alice@test.com");

        assertNotNull(profile);
        assertEquals("alice@test.com", profile.getEmail());
        assertEquals(Role.STUDENT, profile.getRole());
    }

    @Test
    @DisplayName("getProfile() - Throws 404 NOT FOUND if user does not exist")
    void getProfile_ThrowsNotFound() {
        when(userRepository.findByEmail("notfound@test.com")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                authService.getProfile("notfound@test.com"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}

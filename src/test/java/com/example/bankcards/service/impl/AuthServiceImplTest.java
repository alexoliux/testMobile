package com.example.bankcards.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.example.bankcards.config.JwtProperties;
import com.example.bankcards.dto.request.LoginRequest;
import com.example.bankcards.dto.request.RegisterUserRequest;
import com.example.bankcards.dto.response.JwtResponse;
import com.example.bankcards.dto.response.UserResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.UserRole;
import com.example.bankcards.exception.ConflictException;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private JwtProperties jwtProperties;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        jwtProperties = new JwtProperties();
        jwtProperties.setSecret("test-secret-change-me-test-secret-change-me");
        jwtProperties.setExpirationSeconds(7200);
        authService = new AuthServiceImpl(authenticationManager, jwtService, userRepository, passwordEncoder, jwtProperties);
    }

    @Test
    void login_ShouldReturnJwtToken() {
        UserDetails userDetails = org.springframework.security.core.userdetails.User.withUsername("demo")
            .password("encoded")
            .roles("USER")
            .build();
        Authentication authentication = new UsernamePasswordAuthenticationToken(
            userDetails,
            null,
            userDetails.getAuthorities()
        );
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(jwtService.generateToken(userDetails)).thenReturn("jwt-token");

        JwtResponse response = authService.login(new LoginRequest("demo", "password"));

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.expiresInSeconds()).isEqualTo(7200);
        assertThat(response.tokenType()).isEqualTo("Bearer");
    }

    @Test
    void register_ShouldPersistUserWithUserRole() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(5L);
            return user;
        });

        RegisterUserRequest request = new RegisterUserRequest("newuser", "password123", "New User");
        UserResponse response = authService.register(request);

        assertThat(response.id()).isEqualTo(5L);
        assertThat(response.username()).isEqualTo("newuser");
        assertThat(response.roles()).contains(UserRole.USER);
    }

    @Test
    void register_ShouldThrow_WhenUsernameExists() {
        when(userRepository.existsByUsername("existing")).thenReturn(true);

        RegisterUserRequest request = new RegisterUserRequest("existing", "password123", "Existing User");

        assertThatThrownBy(() -> authService.register(request))
            .isInstanceOf(ConflictException.class);
    }
}

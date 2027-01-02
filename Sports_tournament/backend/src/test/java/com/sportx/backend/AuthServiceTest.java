package com.sportx.backend;

import com.sportx.backend.dto.auth.AuthResponse;
import com.sportx.backend.dto.auth.GoogleLoginRequest;
import com.sportx.backend.dto.auth.RegisterRequest;
import com.sportx.backend.entity.RoleEntity;
import com.sportx.backend.entity.UserEntity;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ConflictException;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.RoleRepository;
import com.sportx.backend.repository.UserRepository;
import com.sportx.backend.security.IdentityTokenVerifier;
import com.sportx.backend.security.VerifiedIdentity;
import com.sportx.backend.security.JwtTokenProvider;
import com.sportx.backend.security.RefreshGrants;
import com.sportx.backend.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private RefreshGrants grants;
    @Mock
    private JwtTokenProvider tokenProvider;
    @Mock
    private IdentityTokenVerifier identityTokenVerifier;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                authenticationManager,
                userRepository,
                roleRepository,
                passwordEncoder,
                grants,
                tokenProvider,
                identityTokenVerifier
        );
    }

    @Test
    void registerRejectsDuplicateUsernameOrEmailAndAdminRole() {
        RegisterRequest duplicateUser = RegisterRequest.builder()
                .username("existing")
                .email("new@sportx.test")
                .password("password123")
                .fullName("Test User")
                .build();
        when(userRepository.existsByUsername("existing")).thenReturn(true);
        assertThrows(ConflictException.class, () -> authService.register(duplicateUser));

        RegisterRequest duplicateEmail = RegisterRequest.builder()
                .username("fresh")
                .email("used@sportx.test")
                .password("password123")
                .fullName("Test User")
                .build();
        when(userRepository.existsByUsername("fresh")).thenReturn(false);
        when(userRepository.existsByEmail("used@sportx.test")).thenReturn(true);
        assertThrows(ConflictException.class, () -> authService.register(duplicateEmail));

        RegisterRequest adminRequest = RegisterRequest.builder()
                .username("fresh2")
                .email("fresh2@sportx.test")
                .password("password123")
                .fullName("Admin Attempt")
                .role("ROLE_ADMIN")
                .build();
        when(userRepository.existsByUsername("fresh2")).thenReturn(false);
        when(userRepository.existsByEmail("fresh2@sportx.test")).thenReturn(false);
        assertThrows(BadRequestException.class, () -> authService.register(adminRequest));
    }

    @Test
    void loginWithGoogleProvisionsNewPlayerAndRejectsInactiveUser() {
        when(identityTokenVerifier.verify("valid-token"))
                .thenReturn(new VerifiedIdentity(
                        "student@college.edu", "Student Name", "sub-123", ""));
        when(userRepository.findByEmail("student@college.edu")).thenReturn(Optional.empty());
        when(userRepository.existsByUsername("student")).thenReturn(false);
        RoleEntity playerRole = new RoleEntity(4L, "ROLE_PLAYER", "Player");
        when(roleRepository.findByName("ROLE_PLAYER")).thenReturn(Optional.of(playerRole));
        when(passwordEncoder.encode(any(String.class))).thenReturn("encoded-random");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> {
            UserEntity saved = inv.getArgument(0);
            saved.setId(42L);
            return saved;
        });
        when(tokenProvider.generateTokenFromUsername("student", 42L, "ROLE_PLAYER")).thenReturn("jwt-access");
        when(tokenProvider.getExpirationMs()).thenReturn(300000L);
        when(grants.issue("student")).thenReturn("refresh-token");

        AuthResponse response = authService.loginWithGoogle(
                GoogleLoginRequest.builder().credential("valid-token").build());

        assertEquals("jwt-access", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals("ROLE_PLAYER", response.getUser().getRole());

        UserEntity inactive = UserEntity.builder()
                .id(55L)
                .username("inactive")
                .email("inactive@college.edu")
                .active(false)
                .role(playerRole)
                .build();
        when(identityTokenVerifier.verify("inactive-token"))
                .thenReturn(new VerifiedIdentity(
                        "inactive@college.edu", "Inactive", "sub-456", ""));
        when(userRepository.findByEmail("inactive@college.edu")).thenReturn(Optional.of(inactive));

        assertThrows(BadCredentialsException.class,
                () -> authService.loginWithGoogle(
                        GoogleLoginRequest.builder().credential("inactive-token").build()));
    }

    @Test
    void changeRoleAndGetCurrentUserValidateInputs() {
        assertThrows(BadRequestException.class, () -> authService.changeRole(1L, "ROLE_SUPERUSER"));

        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> authService.changeRole(999L, "ROLE_REFEREE"));

        Authentication unauthenticated = mock(Authentication.class);
        when(unauthenticated.isAuthenticated()).thenReturn(false);
        assertThrows(BadRequestException.class, () -> authService.getCurrentUser(unauthenticated));

        assertNotNull(authService);
        verify(userRepository).findById(999L);
    }
}

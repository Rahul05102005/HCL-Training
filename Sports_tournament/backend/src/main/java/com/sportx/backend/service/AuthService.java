package com.sportx.backend.service;

import com.sportx.backend.dto.auth.*;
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
import com.sportx.backend.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Handles user registration, JWT login, Google Sign-In, refresh-token rotation, and role administration.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private static final String TOKEN_TYPE_BEARER = "Bearer";
    private static final String DEFAULT_ROLE = "ROLE_VIEWER";
    private static final String ROLE_PLAYER = "ROLE_PLAYER";
    private static final String ROLE_PREFIX = "ROLE_";
    private static final long MILLIS_PER_SECOND = 1000L;
    private static final Set<String> SELF_REGISTRATION_ROLES = Set.of(
            "ROLE_ORGANIZER", "ROLE_REFEREE", ROLE_PLAYER, DEFAULT_ROLE, "ROLE_TEAM_MANAGER");
    private static final Set<String> ALL_SYSTEM_ROLES = Set.of(
            "ROLE_ADMIN", "ROLE_ORGANIZER", "ROLE_REFEREE", ROLE_PLAYER, "ROLE_TEAM_MANAGER", DEFAULT_ROLE);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshGrants grants;
    private final JwtTokenProvider tokenProvider;
    private final IdentityTokenVerifier identityTokenVerifier;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        final Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
        } catch (org.springframework.security.core.AuthenticationException ex) {
            // Omit the submitted username and credentials from failed-login logs.
            log.warn("Password authentication rejected reason={}", ex.getClass().getSimpleName());
            throw ex;
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        String accessToken = tokenProvider.generateToken(authentication);
        String refreshToken = grants.issue(principal.getUsername());
        String role = principal.getAuthorities().iterator().next().getAuthority();

        UserSummaryDto userSummary = UserSummaryDto.builder()
                .id(principal.getId())
                .username(principal.getUsername())
                .email(principal.getEmail())
                .fullName(userRepository.findById(principal.getId()).map(UserEntity::getFullName).orElse(principal.getUsername()))
                .role(role)
                .build();

        log.info("Authenticated user username={} role={}", principal.getUsername(), role);
        return buildAuthResponse(accessToken, refreshToken, userSummary);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email is already registered");
        }

        String requestedRole = request.getRole() == null || request.getRole().isBlank()
                ? DEFAULT_ROLE
                : request.getRole().trim().toUpperCase(Locale.ROOT);
        final String roleName = requestedRole.startsWith(ROLE_PREFIX) ? requestedRole : ROLE_PREFIX + requestedRole;
        if (!SELF_REGISTRATION_ROLES.contains(roleName)) {
            throw new BadRequestException("Unsupported registration role");
        }

        RoleEntity role = roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(RoleEntity.builder().name(roleName).build()));

        UserEntity user = UserEntity.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(role)
                .active(true)
                .build();

        userRepository.save(user);
        log.info("Registered new user username={} role={}", user.getUsername(), roleName);

        return login(new LoginRequest(request.getUsername(), request.getPassword()));
    }

    @Transactional
    public AuthResponse loginWithGoogle(GoogleLoginRequest request) {
        VerifiedIdentity googleUser = identityTokenVerifier.verify(request.getCredential());
        String email = googleUser.email().trim().toLowerCase(Locale.ROOT);
        UserEntity user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            String baseUsername = email.contains("@")
                    ? email.substring(0, email.indexOf('@')).replaceAll("[^a-zA-Z0-9_]", "_")
                    : "user";
            String candidateUsername = baseUsername;
            int suffix = 1;
            while (userRepository.existsByUsername(candidateUsername)) {
                candidateUsername = baseUsername + suffix++;
            }

            RoleEntity playerRole = roleRepository.findByName(ROLE_PLAYER)
                    .orElseGet(() -> roleRepository.save(RoleEntity.builder().name(ROLE_PLAYER).build()));

            String fullName = (!googleUser.name().isBlank())
                    ? googleUser.name().trim()
                    : baseUsername;

            user = UserEntity.builder()
                    .username(candidateUsername)
                    .email(email)
                    .fullName(fullName)
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .role(playerRole)
                    .active(true)
                    .build();

            user = userRepository.save(user);
            log.info("Auto-provisioned Google account username={} role={}", user.getUsername(), ROLE_PLAYER);
        } else if (!Boolean.TRUE.equals(user.getActive())) {
            throw new BadCredentialsException("Google account is inactive");
        }

        String accessToken = tokenProvider.generateTokenFromUsername(
                user.getUsername(), user.getId(), user.getRole().getName());
        String refreshToken = grants.issue(user.getUsername());
        log.info("Authenticated Google user username={}", user.getUsername());
        return buildAuthResponse(accessToken, refreshToken, buildUserSummary(user));
    }

    public void logout(RefreshTokenRequest request) {
        grants.consume(request.getRefreshToken());
    }

    @Transactional
    public void changeRole(Long id, String role) {
        if (!ALL_SYSTEM_ROLES.contains(role)) {
            throw new BadRequestException("Unknown role");
        }
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setRole(roleRepository.findByName(role)
                .orElseGet(() -> roleRepository.save(RoleEntity.builder().name(role).build())));
        log.info("Updated role for userId={} to {}", id, role);
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String username = grants.consume(request.getRefreshToken());
        UserEntity user = userRepository.findByUsername(username)
                .filter(account -> Boolean.TRUE.equals(account.getActive()))
                .orElseThrow(() -> new BadCredentialsException("Invalid account"));

        String newAccessToken = tokenProvider.generateTokenFromUsername(
                user.getUsername(), user.getId(), user.getRole().getName());
        String newRefreshToken = grants.issue(user.getUsername());
        log.debug("Rotated refresh grant for username={}", username);
        return buildAuthResponse(newAccessToken, newRefreshToken, buildUserSummary(user));
    }

    @Transactional(readOnly = true)
    public UserSummaryDto getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new BadRequestException("User is not authenticated");
        }
        UserEntity user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + principal.getId()));
        return buildUserSummary(user);
    }

    private AuthResponse buildAuthResponse(String accessToken, String refreshToken, UserSummaryDto userSummary) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType(TOKEN_TYPE_BEARER)
                .expiresIn(tokenProvider.getExpirationMs() / MILLIS_PER_SECOND)
                .user(userSummary)
                .build();
    }

    private UserSummaryDto buildUserSummary(UserEntity user) {
        return UserSummaryDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().getName())
                .build();
    }
}

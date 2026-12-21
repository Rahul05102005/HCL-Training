package com.sportx.backend.service;

import com.sportx.backend.dto.auth.*;
import com.sportx.backend.entity.RoleEntity;
import com.sportx.backend.entity.UserEntity;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ConflictException;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.RoleRepository;
import com.sportx.backend.repository.UserRepository;
import com.sportx.backend.security.JwtTokenProvider;
import com.sportx.backend.security.GoogleTokenVerifier;
import com.sportx.backend.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final com.sportx.backend.security.RefreshGrants grants;
    private final JwtTokenProvider tokenProvider;
    private final GoogleTokenVerifier googleTokenVerifier;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        String accessToken = tokenProvider.generateToken(authentication);
        String refreshToken = grants.issue(principal.getUsername());

        UserSummaryDto userSummary = UserSummaryDto.builder()
                .id(principal.getId())
                .username(principal.getUsername())
                .email(principal.getEmail())
                .fullName(userRepository.findById(principal.getId()).map(UserEntity::getFullName).orElse(principal.getUsername()))
                .role(principal.getAuthorities().iterator().next().getAuthority())
                .build();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationMs() / 1000)
                .user(userSummary)
                .build();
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
                ? "ROLE_VIEWER"
                : request.getRole().trim().toUpperCase();
        final String roleName = requestedRole.startsWith("ROLE_") ? requestedRole : "ROLE_" + requestedRole;
        if (!java.util.Set.of("ROLE_ORGANIZER", "ROLE_REFEREE", "ROLE_PLAYER", "ROLE_VIEWER", "ROLE_TEAM_MANAGER").contains(roleName)) {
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

        user = userRepository.save(user);

        return login(new LoginRequest(request.getUsername(), request.getPassword()));
    }

    @Transactional
    public AuthResponse loginWithGoogle(GoogleLoginRequest request) {
        GoogleTokenVerifier.VerifiedGoogleUser googleUser = googleTokenVerifier.verify(request.getCredential());
        String email = googleUser.email().trim().toLowerCase(java.util.Locale.ROOT);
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

            RoleEntity playerRole = roleRepository.findByName("ROLE_PLAYER")
                    .orElseGet(() -> roleRepository.save(RoleEntity.builder().name("ROLE_PLAYER").build()));

            String fullName = (!googleUser.name().isBlank())
                    ? googleUser.name().trim()
                    : baseUsername;

            user = UserEntity.builder()
                    .username(candidateUsername)
                    .email(email)
                    .fullName(fullName)
                    .password(passwordEncoder.encode(java.util.UUID.randomUUID().toString()))
                    .role(playerRole)
                    .active(true)
                    .build();

            user = userRepository.save(user);
        } else if (!Boolean.TRUE.equals(user.getActive())) {
            throw new org.springframework.security.authentication.BadCredentialsException("Google account is inactive");
        }

        String accessToken = tokenProvider.generateTokenFromUsername(user.getUsername(), user.getId(), user.getRole().getName());
        String refreshToken = grants.issue(user.getUsername());

        UserSummaryDto userSummary = UserSummaryDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().getName())
                .build();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationMs() / 1000)
                .user(userSummary)
                .build();
    }

    public void logout(RefreshTokenRequest request) {
        grants.consume(request.getRefreshToken());
    }

    @Transactional
    public void changeRole(Long id, String role) {
        if (!java.util.Set.of("ROLE_ADMIN", "ROLE_ORGANIZER", "ROLE_REFEREE", "ROLE_PLAYER",
                "ROLE_TEAM_MANAGER", "ROLE_VIEWER").contains(role)) throw new BadRequestException("Unknown role");
        var user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setRole(roleRepository.findByName(role)
                .orElseGet(() -> roleRepository.save(RoleEntity.builder().name(role).build())));
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String username = grants.consume(request.getRefreshToken());
        UserEntity user = userRepository.findByUsername(username)
                .filter(account -> Boolean.TRUE.equals(account.getActive()))
                .orElseThrow(() -> new org.springframework.security.authentication.BadCredentialsException("Invalid account"));

        String newAccessToken = tokenProvider.generateTokenFromUsername(user.getUsername(), user.getId(), user.getRole().getName());
        String newRefreshToken = grants.issue(user.getUsername());

        UserSummaryDto userSummary = UserSummaryDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().getName())
                .build();

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationMs() / 1000)
                .user(userSummary)
                .build();
    }

    @Transactional(readOnly = true)
    public UserSummaryDto getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BadRequestException("User is not authenticated");
        }
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        UserEntity user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + principal.getId()));

        return UserSummaryDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().getName())
                .build();
    }
}

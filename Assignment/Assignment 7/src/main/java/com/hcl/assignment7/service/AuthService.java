package com.hcl.assignment7.service;

import com.hcl.assignment7.dto.*;
import com.hcl.assignment7.entity.AppUser;
import com.hcl.assignment7.repository.UserRepository;
import com.hcl.assignment7.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager; private final UserDetailsService userDetailsService; private final JwtService jwt;
    public AuthService(UserRepository users, PasswordEncoder encoder, AuthenticationManager authenticationManager,
                       UserDetailsService userDetailsService, JwtService jwt) {
        this.users = users; this.encoder = encoder; this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService; this.jwt = jwt;
    }
    public UserResponse register(RegisterRequest request) {
        if (users.existsByUsername(request.username())) throw new IllegalArgumentException("Username is already registered");
        AppUser saved = users.save(new AppUser(request.username(), encoder.encode(request.password()), "STUDENT"));
        return new UserResponse(saved.getId(), saved.getUsername(), saved.getRole(), "Registration successful");
    }
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        var user = users.findByUsername(request.username()).orElseThrow();
        var details = userDetailsService.loadUserByUsername(user.getUsername());
        return new AuthResponse(jwt.generateToken(details), "Bearer", jwt.getExpirationSeconds(), user.getId(), user.getUsername(), user.getRole());
    }
}

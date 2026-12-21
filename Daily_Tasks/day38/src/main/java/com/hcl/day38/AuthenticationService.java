package com.hcl.day38;

import com.hcl.books.LibraryUsers;
import com.hcl.books.RefreshGrants;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthenticationService {
    private final JwtService jwt;
    private final LibraryUsers users;
    private final PasswordEncoder passwords;
    private final RefreshGrants grants;

    public LoginResponse login(LoginRequest request) {
        var user = users.loadUserByUsername(request.username());
        if (!passwords.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        return pair(user.getUsername());
    }

    public LoginResponse refresh(String token) {
        return pair(users.loadUserByUsername(grants.consume(token)).getUsername());
    }

    public void logout(String token) {
        grants.consume(token);
    }

    private LoginResponse pair(String username) {
        return new LoginResponse(jwt.issue(username, 300), grants.issue(username), 300);
    }
}

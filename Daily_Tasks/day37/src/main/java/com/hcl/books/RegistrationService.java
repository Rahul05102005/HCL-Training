package com.hcl.books;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegistrationService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Transactional
    public void register(String username, String password) {
        users.saveAndFlush(new LibraryUser(username, encoder.encode(password), LibraryUser.Role.USER));
    }

    @Transactional
    public void seedAdmin(String password) {
        if (password.length() < 10) throw new IllegalArgumentException("Use at least ten characters");
        if (users.findByUsername("admin").isEmpty()) {
            users.save(new LibraryUser("admin", encoder.encode(password), LibraryUser.Role.ADMIN));
        }
    }
}

package com.hcl.books;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LibraryUsers implements UserDetailsService {
    private final UserRepository users;

    @Override
    public UserDetails loadUserByUsername(String name) {
        var user = users.findByUsername(name)
                .orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
        return User.withUsername(user.getUsername()).password(user.getPasswordHash())
                .roles(user.getRole().name()).build();
    }
}

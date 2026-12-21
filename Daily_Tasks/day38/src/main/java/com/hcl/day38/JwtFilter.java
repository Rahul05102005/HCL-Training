package com.hcl.day38;

import com.hcl.books.AccessPolicy;
import com.hcl.books.LibraryUsers;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final LibraryUsers users;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                var account = users.loadUserByUsername(jwt.subject(header.substring(7)));
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(account, null, account.getAuthorities()));
            } catch (io.jsonwebtoken.JwtException | IllegalArgumentException |
                     org.springframework.security.core.userdetails.UsernameNotFoundException ex) {
                AccessPolicy.reject(request, response, 401);
                return;
            }
        }
        chain.doFilter(request, response);
    }
}

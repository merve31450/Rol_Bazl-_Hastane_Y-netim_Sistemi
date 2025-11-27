package com.backend.hastane.security;

import com.backend.hastane.repository.UserRepository;
import com.backend.hastane.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepo;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        String path = req.getServletPath();
        return "OPTIONS".equalsIgnoreCase(req.getMethod())
                || path.startsWith("/api/auth/")
                || path.equals("/error");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain)
            throws ServletException, IOException {

        String header = req.getHeader(HttpHeaders.AUTHORIZATION);
        System.out.println(" Header: " + header);

        if (header == null || !header.startsWith("Bearer ")) {
            System.out.println("Bearer token eksik veya yanlış");
            chain.doFilter(req, res);
            return;
        }

        String token = header.substring(7);
        String email = jwtUtil.extractClaims(token).getSubject();
        System.out.println(" Email (token'dan): " + email);

        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            userRepo.findByEmail(email).ifPresentOrElse(user -> {
                System.out.println(" Kullanıcı bulundu: " + user.getEmail());
                System.out.println(" Rol: " + user.getRole());

                if (jwtUtil.validateToken(token, user)) {
                    String roleName = "ROLE_" + user.getRole().name();
                    var authorities = List.of(new SimpleGrantedAuthority(roleName));

                    var principal = new SessionUser(user.getId(), user.getRole(), user.getFirstName() + " " + user.getLastName());

                    var auth = new UsernamePasswordAuthenticationToken(principal, token, authorities);
                    SecurityContextHolder.getContext().setAuthentication(auth);
                    System.out.println("Authenticated as " + principal.fullName() + " with " + roleName);
                } else {
                    System.out.println("Token geçersiz");
                }
            }, () -> {
                System.out.println("Kullanıcı veritabanında bulunamadı");
            });
        }

        chain.doFilter(req, res);
    }



}

// src/main/java/com/backend/hastane/service/AuthService.java
package com.backend.hastane.service;

import com.backend.hastane.dto.*;
import com.backend.hastane.model.*;
import com.backend.hastane.repository.*;
import com.backend.hastane.util.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor @Transactional
public class AuthService {

    private final UserRepository    userRepo;
    private final PatientRepository patientRepo;
    private final DoctorRepository  doctorRepo;
    private final JwtUtil           jwtUtil;
    private final PasswordEncoder   passwordEncoder;

    /* ═════════ REGISTER ═════════ */
    public AuthResponse register(RegisterRequest req) {

        /* e-posta tekilliği */
        if (userRepo.findByEmail(req.getEmail()).isPresent())
            throw new IllegalArgumentException("Bu e-posta zaten kayıtlı");

        Role role = req.getRole() != null ? req.getRole() : Role.PATIENT;

        User user = userRepo.save(User.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(role)
                .build());

        switch (role) {
            case PATIENT -> patientRepo.save(Patient.builder()
                    .user(user)
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .build());

            case DOCTOR  -> doctorRepo.save(Doctor.builder()
                    .user(user)
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .department(
                            (req.getDepartment()!=null && !req.getDepartment().isBlank())
                                    ? req.getDepartment().trim()
                                    : "Genel")
                    .build());
            default -> { /* ADMIN vs. */ }
        }
        return new AuthResponse(jwtUtil.generateToken(user));
    }

    /* ═════════ LOGIN ═════════ */
    public AuthResponse login(LoginRequest req) {

        User user = userRepo.findByEmail(req.getEmail())          // ← getEmail()
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) // ← getPassword()
            throw new BadCredentialsException("Şifre yanlış");

        return new AuthResponse(jwtUtil.generateToken(user));
    }

}

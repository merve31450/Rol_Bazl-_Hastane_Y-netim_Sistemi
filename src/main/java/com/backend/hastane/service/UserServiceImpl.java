package com.backend.hastane.service;

import com.backend.hastane.dto.UserRequest;
import com.backend.hastane.dto.UserResponse;
import com.backend.hastane.model.Role;
import com.backend.hastane.model.User;
import com.backend.hastane.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    @Override
    public UserResponse create(UserRequest req) {
        if (repo.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        User u = User.builder()
                .firstName(req.firstName())
                .lastName(req.lastName())
                .email(req.email())
                .password(encoder.encode(req.password()))
                .role(parseRole(req.role()))   // geçersiz/boş roller USER olur
                .build();

        u = repo.save(u);

        return new UserResponse(
                u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(), u.getRole().name()
        );
    }

    @Override
    public Page<UserResponse> getAll(Pageable pageable) {
        return repo.findAll(pageable).map(u ->
                new UserResponse(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(), u.getRole().name())
        );
    }

    private Role parseRole(String r) {
        if (r == null || r.isBlank()) return Role.USER;
        try { return Role.valueOf(r.trim().toUpperCase()); }
        catch (IllegalArgumentException ex) { return Role.USER; } // toleranslı
    }
}

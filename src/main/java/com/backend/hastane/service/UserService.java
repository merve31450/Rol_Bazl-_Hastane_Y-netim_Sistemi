package com.backend.hastane.service;

import com.backend.hastane.dto.UserRequest;
import com.backend.hastane.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserResponse create(UserRequest req);
    Page<UserResponse> getAll(Pageable pageable);
}

package com.backend.hastane.controller;

import com.backend.hastane.dto.UserRequest;
import com.backend.hastane.dto.UserResponse;
import com.backend.hastane.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    private final UserService service;
    public UserController(UserService service){ this.service = service; }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserResponse> create(@Valid @RequestBody UserRequest req){
        var saved = service.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public List<UserResponse> all(){
        return service.getAll(org.springframework.data.domain.Pageable.unpaged()).getContent();
    }
}

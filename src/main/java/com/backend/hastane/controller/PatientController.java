package com.backend.hastane.controller;

import com.backend.hastane.dto.PatientRequest;
import com.backend.hastane.dto.PatientResponse;
import com.backend.hastane.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService service;

    @PostMapping
    public PatientResponse create(@RequestBody PatientRequest req) {
        return service.create(req);
    }

    @GetMapping
    public List<PatientResponse> all() {
        return service.list();
    }
}

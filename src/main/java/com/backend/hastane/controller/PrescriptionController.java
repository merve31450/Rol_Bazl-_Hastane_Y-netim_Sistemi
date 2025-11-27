package com.backend.hastane.controller;

import com.backend.hastane.dto.PrescriptionRequest;
import com.backend.hastane.dto.PrescriptionResponse;
import com.backend.hastane.security.SessionUser;
import com.backend.hastane.service.PrescriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prescriptions")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class PrescriptionController {

    private final PrescriptionService service;

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public PrescriptionResponse create(@RequestBody PrescriptionRequest dto,
                                       @AuthenticationPrincipal SessionUser u) {
        return service.create(dto, u.id());
    }

    @GetMapping("/{id}/pdf")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<byte[]> download(@PathVariable Long id) throws Exception {
        byte[] pdf = service.pdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=recete_"+id+".pdf")
                .body(pdf);
    }
}

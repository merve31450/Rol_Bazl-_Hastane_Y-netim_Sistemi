package com.backend.hastane.controller;

import com.backend.hastane.dto.DoctorRequest;
import com.backend.hastane.dto.DoctorResponse;
import com.backend.hastane.dto.PatientBrief;
import com.backend.hastane.security.SessionUser;
import com.backend.hastane.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService service;

    /* CREATE – oturumdaki kullanıcı (ROLE_DOCTOR) */
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public DoctorResponse create(@RequestBody DoctorRequest req,
                                 @AuthenticationPrincipal SessionUser user) {
        return service.create(req, user.id());
    }

    /* UPDATE */
    @PutMapping("/{id}")
    public DoctorResponse update(@PathVariable Long id,
                                 @RequestBody DoctorRequest req) {
        return service.update(id, req);
    }

    /* GET ONE */
    @GetMapping("/{id}")
    public DoctorResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    /* LIST */
    @GetMapping
    public List<DoctorResponse> list() {
        return service.list();
    }

    /* DELETE */
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
    @GetMapping("/me/patients")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<PatientBrief> myPatients(@AuthenticationPrincipal SessionUser user) {
        return service.listPatientsOfDoctor(user.id());
    }

}

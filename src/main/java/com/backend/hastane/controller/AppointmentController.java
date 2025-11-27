package com.backend.hastane.controller;

import com.backend.hastane.dto.AppointmentRequest;
import com.backend.hastane.dto.AppointmentResponse;
import com.backend.hastane.model.Appointment;
import com.backend.hastane.model.Role;
import com.backend.hastane.security.SessionUser;
import com.backend.hastane.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.FORBIDDEN;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService service;

    /* ───────── CREATE ───────── */
    @PostMapping
    public AppointmentResponse create(@RequestBody AppointmentRequest req,
                                      @AuthenticationPrincipal SessionUser user) {
        if (user.role() != Role.PATIENT)
            throw new ResponseStatusException(FORBIDDEN, "Sadece hastalar işlem yapabilir");
        return service.createAppointment(req, user.id());
    }

    /* ───────── LIST (mine) ───────── */
    @GetMapping("/mine")
    public List<AppointmentResponse> mine(@AuthenticationPrincipal SessionUser user) {
        if (user.role() == Role.PATIENT) return service.listForPatient(user.id());
        if (user.role() == Role.DOCTOR)  return service.listForDoctor(user.id());
        throw new ResponseStatusException(FORBIDDEN, "Geçersiz rol");
    }

    /* ───────── UPDATE ───────── */
    @PutMapping("/{id}")
    public AppointmentResponse update(@PathVariable Long id,
                                      @RequestBody AppointmentRequest req,
                                      @AuthenticationPrincipal SessionUser u) {
        return service.update(id, req, u.id(), u.role());
    }

    /* ───────── DELETE ───────── */
    // ───────── DELETE ─────────
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','PATIENT')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id,
                       @AuthenticationPrincipal SessionUser u) {
        service.deleteByOwner(id, u.id(), u.role());
    }


    /* ───────── DOCTOR APPROVE / DECLINE ───────── */
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('DOCTOR')")
    public AppointmentResponse approve(@PathVariable Long id,
                                       @AuthenticationPrincipal SessionUser u) {
        return service.changeStatus(id, u.id(), Appointment.Status.APPROVED);
    }

    @PutMapping("/{id}/decline")
    @PreAuthorize("hasRole('DOCTOR')")
    public AppointmentResponse decline(@PathVariable Long id,
                                       @AuthenticationPrincipal SessionUser u) {
        return service.changeStatus(id, u.id(), Appointment.Status.DECLINED);
    }
}

